package com.github.dirtpowered.betatorelease.network.codec;

import com.github.dirtpowered.betaprotocollib.BetaLib;
import com.github.dirtpowered.betaprotocollib.model.AbstractPacket;
import com.github.dirtpowered.betaprotocollib.model.Packet;
import com.github.dirtpowered.betaprotocollib.packet.Version_B1_7.data.V1_7_3RespawnPacketData;
import com.github.dirtpowered.betatorelease.Main;
import com.github.dirtpowered.betatorelease.network.session.Session;
import com.github.dirtpowered.betatorelease.legacy164.codec.LegacyFlags;
import com.github.dirtpowered.betatorelease.utils.Utils;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ReplayingDecoder;

import java.io.IOException;
import java.util.List;

public class PacketDecoder extends ReplayingDecoder<Packet<?>> {

    @Override
    protected void decode(ChannelHandlerContext context, ByteBuf buffer, List<Object> list) throws IOException {
        int packetId = buffer.readUnsignedByte();

        final boolean alpha = Boolean.TRUE.equals(context.channel().attr(LegacyFlags.ALPHA_CLIENT).get());

        if (alpha && packetId == 0x0E) {
            // Alpha 1.2.6 的挖掘状态码和 b1.7.3 不同：0=开始挖、1=挖掘中每 tick 上报、2=松手取消、3=方块挖掉。
            // b1.7.3：0=开始、1=取消、2=挖掉。这里 0→0、3→2；1（进度心跳）和 2（取消）不用发给服务端。
            int status = buffer.readByte();
            int x = buffer.readInt();
            int y = buffer.readByte();
            int z = buffer.readInt();
            int face = buffer.readByte();
            if (status == 0) {
                list.add(new com.github.dirtpowered.betaprotocollib.packet.Version_B1_7.data.V1_7_3BlockDigPacketData(x, y, z, face, 0));
            } else if (status == 3) {
                list.add(new com.github.dirtpowered.betaprotocollib.packet.Version_B1_7.data.V1_7_3BlockDigPacketData(x, y, z, face, 2));
            } else {
                Main.LOGGER.debug("[Alpha] 挖掘状态 {}（x{} y{} z{} f{}）不发服务端", status, x, y, z, face);
            }
            return;
        }

        if (alpha && packetId == 0x0F) {
            // Alpha 1.2.6 的 0x0F（放置方块）是 12 字节：short 物品id、int x、byte y、int z、byte 朝向。
            // b1.7.3 的是 15 字节（字段顺序不同：int x、byte y、int z、byte 朝向、short 物品id、byte 数量、short 耐久），
            // 按 b1.7.3 读会多吃 3 字节导致整条流错位。
            short itemId = buffer.readShort();
            int x = buffer.readInt();
            int y = buffer.readByte();
            int z = buffer.readInt();
            int face = buffer.readByte();
            Main.LOGGER.debug("[Alpha] 放置方块 item={} at {}/{}/{} face={}", itemId, x, y, z, face);
            list.add(new com.github.dirtpowered.betaprotocollib.packet.Version_B1_7.data.V1_7_3BlockPlacePacketData(
                    x, y, z, face, itemId < 0 ? null
                    : new com.github.dirtpowered.betaprotocollib.data.BetaItemStack(itemId & 0xFFFF, 1, 0)));
            return;
        }

        if (alpha && packetId == 0x03) {
            // Alpha 1.2.6 的聊天是 Java writeUTF（2 字节字节长度 + modified UTF-8），
            // b1.7.3 的 0x03 是 UTF-16BE（每字符 2 字节）；按 b1.7.3 读会错位。
            int strLen = buffer.readUnsignedShort();
            byte[] raw = new byte[strLen + 2];
            raw[0] = (byte) (strLen >>> 8);
            raw[1] = (byte) strLen;
            buffer.readBytes(raw, 2, strLen);
            String message = new java.io.DataInputStream(new java.io.ByteArrayInputStream(raw)).readUTF();
            list.add(new com.github.dirtpowered.betaprotocollib.packet.Version_B1_7.data.V1_7_3ChatPacketData(message));
            return;
        }

        if (alpha && packetId == 0x10) {
            // Alpha 1.2.6 的 0x10 不是 b1.7.3 的“切换快捷栏槽位（short 2 字节）”，而是“手持物品通知”：
            // int 实体 id（0 = 自己）+ short 手持物品 id（0 = 空手），共 6 字节。按 b1.7.3 读会漏掉 4 字节，整条流错位。
            int entityId = buffer.readInt();
            int itemId = buffer.readShort();
            Main.LOGGER.debug("[Alpha] 手持物品通知 entity={} item={}", entityId, itemId);
            if (entityId == 0) {
                Session session = context.channel().pipeline().get(Session.class);
                if (session != null) {
                    session.alphaHeldItemChanged(itemId);
                }
            }
            return;
        }

        if (alpha && packetId == 0x09) {
            // Alpha 1.2.6 的“重生”是空包（0 字节负载）。若按 b1.7.3 去读 1 字节 dimension，
            // 会把下一个包的字节吃掉导致整条字节流错位（点 Respawn 后无法复活）。
            list.add(new V1_7_3RespawnPacketData((byte) 0));
            return;
        }

        if (alpha && packetId == 0x05) {
            // Alpha 1.2.6 的 0x05 是“背包数组”：int 实体id（-1 主背包 / -2、-3 护甲）、short 格数，
            // 每格 short 物品id（<0 为空）+ byte 数量 + short 耐久。客户端每秒对比一次背包，变了就发这三条。
            // b1.7.3 的 0x05 是 (实体, 槽位, 物品, 耐久) 的定长包，按它读会把后面的字节全读乱，必须按 Alpha 布局消费。
            int entityId = buffer.readInt();
            int count = buffer.readShort();
            for (int i = 0; i < count; i++) {
                short id = buffer.readShort();
                if (id < 0) {
                    continue;
                }
                buffer.readByte();
                buffer.readShort();
            }
            Main.LOGGER.debug("[Alpha] 客户端背包快照 id={} 格数={}", entityId, count);
            return;
        }

        if (alpha && packetId == 0x15) {
            // Alpha 1.2.6 客户端按 Q 丢物品时发 0x15（23 字节：int 实体id、short 物品id、byte 数量、
            // int x/y/z、byte vx/vy/vz）。b1.7.3 的 0x15 是 25 字节（多一个 short data），
            // 按 b1.7.3 解会多读 2 字节而错位；这里按 Alpha 布局整包吃掉，保持字节流同步。
            int entityId = buffer.readInt();
            int itemId = buffer.readShort();
            int count = buffer.readUnsignedByte();
            int x = buffer.readInt();
            int y = buffer.readInt();
            int z = buffer.readInt();
            buffer.skipBytes(3);
            // 转成现代“丢物品”动作（由 DropItemPacketHandler 发出）：数量 1 → 丢一个，>1 → 丢一整组。
            Main.LOGGER.info("[Alpha] 客户端丢物品 item={} x{} → 转发为现代丢物品动作", itemId, count);
            list.add(new com.github.dirtpowered.betaprotocollib.packet.Version_B1_7.data.V1_7_3PickupSpawnPacketData(
                    entityId, x, y, z, 0, 0, 0,
                    new com.github.dirtpowered.betaprotocollib.data.BetaItemStack(itemId, Math.max(1, count), 0)));
            return;
        }

        if (!BetaLib.getRegistry().hasPacket(packetId)) {
            Main.LOGGER.warn("Packet {}[{}] is not registered", Utils.toHex(packetId), packetId);
            list.add(Unpooled.EMPTY_BUFFER);
            return;
        }

        AbstractPacket<?> abstractPacket = BetaLib.getRegistry().createOrGetInstance(packetId);
        Object o = abstractPacket.readPacketData(buffer);
        list.add(o);
    }
}

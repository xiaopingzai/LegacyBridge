package com.github.dirtpowered.betatorelease.network.codec;

import com.github.dirtpowered.betaprotocollib.BetaLib;
import com.github.dirtpowered.betaprotocollib.model.AbstractPacket;
import com.github.dirtpowered.betaprotocollib.model.Packet;
import com.github.dirtpowered.betaprotocollib.packet.Version_B1_7.data.V1_7_3RespawnPacketData;
import com.github.dirtpowered.betatorelease.Main;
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

        if (alpha && packetId == 0x09) {
            // Alpha 1.2.6 的“重生”是空包（0 字节负载）。若按 b1.7.3 去读 1 字节 dimension，
            // 会把下一个包的字节吃掉导致整条字节流错位（点 Respawn 后无法复活）。
            list.add(new V1_7_3RespawnPacketData((byte) 0));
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
            Main.LOGGER.info("[Alpha] 客户端丢物品（实体 {} 物品 {} x{} @ {}/{}/{})，服务端不同步", entityId, itemId, count, x, y, z);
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

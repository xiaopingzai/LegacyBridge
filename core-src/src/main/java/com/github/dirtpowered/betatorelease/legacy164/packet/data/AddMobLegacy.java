package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import com.github.steveice10.mc.protocol.data.game.entity.metadata.EntityMetadata;
import com.github.steveice10.mc.protocol.data.game.entity.type.MobType;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;

/**
 * 多世代 SpawnMob（0x18）编码器。
 * <p>
 * 头部按世代分四种（见 {@code LegacyDialect#addMobKind()}）：
 * <ul>
 *   <li>kind 0（1.6.x）：int id + byte type + xyz + byte pitch + byte headPitch + 3 short 速度</li>
 *   <li>kind 1（1.3–1.5）：int id + byte type + xyz + byte yaw + byte pitch + byte headYaw + 3 short 速度</li>
 *   <li>kind 2（1.2.x）：int id + short type + xyz + byte yaw + byte pitch</li>
 *   <li>kind 3（1.0/1.1）：int id + byte type + xyz + byte yaw + byte pitch</li>
 * </ul>
 * 之后统一跟 metadata 列表（空列表 0x7F 终止，全版本通用）。
 */
public class AddMobLegacy implements Legacy164OutboundPacket {

    private final int kind;
    private final int entityId;
    private final byte type;
    private final int x;
    private final int y;
    private final int z;
    private final byte yaw;
    private final byte pitch;
    private final byte headYaw;
    private final short velX;
    private final short velY;
    private final short velZ;
    private final EntityMetadata[] metadata;
    private final MobType mobType;

    public AddMobLegacy(int kind, int entityId, byte type, int x, int y, int z,
                        byte yaw, byte pitch, byte headYaw, short velX, short velY, short velZ) {
        this(kind, entityId, type, x, y, z, yaw, pitch, headYaw, velX, velY, velZ, null);
    }

    public AddMobLegacy(int kind, int entityId, byte type, int x, int y, int z,
                        byte yaw, byte pitch, byte headYaw, short velX, short velY, short velZ,
                        EntityMetadata[] metadata) {
        this(kind, entityId, type, x, y, z, yaw, pitch, headYaw, velX, velY, velZ, metadata, null);
    }

    public AddMobLegacy(int kind, int entityId, byte type, int x, int y, int z,
                        byte yaw, byte pitch, byte headYaw, short velX, short velY, short velZ,
                        EntityMetadata[] metadata, MobType mobType) {
        this.kind = kind;
        this.entityId = entityId;
        this.type = type;
        this.x = x;
        this.y = y;
        this.z = z;
        this.yaw = yaw;
        this.pitch = pitch;
        this.headYaw = headYaw;
        this.velX = velX;
        this.velY = velY;
        this.velZ = velZ;
        this.metadata = metadata == null ? new EntityMetadata[0] : metadata;
        this.mobType = mobType;
    }

    @Override
    public void write(ByteBuf buf) {
        PacketTypes164.writeInt(buf, this.entityId);
        if (this.kind == 2) {
            PacketTypes164.writeShort(buf, (short) (this.type & 0xFF));
        } else {
            PacketTypes164.writeByte(buf, this.type);
        }
        PacketTypes164.writeInt(buf, this.x);
        PacketTypes164.writeInt(buf, this.y);
        PacketTypes164.writeInt(buf, this.z);
        if (this.kind <= 1) {
            // 1.3–1.6：bodyYaw + pitch + headYaw + 三速度（实测 1.6.4 需要 yaw，
            // 少写一字节会让后续包整体错位）。
            PacketTypes164.writeByte(buf, this.yaw);
            PacketTypes164.writeByte(buf, this.pitch);
            PacketTypes164.writeByte(buf, this.headYaw);
            PacketTypes164.writeShort(buf, this.velX);
            PacketTypes164.writeShort(buf, this.velY);
            PacketTypes164.writeShort(buf, this.velZ);
        } else if (this.kind == 4) {
            // 1.2.x：byte type + yaw + pitch + headYaw
            PacketTypes164.writeByte(buf, this.yaw);
            PacketTypes164.writeByte(buf, this.pitch);
            PacketTypes164.writeByte(buf, this.headYaw);
        } else {
            // b1.8 / 1.0 / 1.1：yaw + pitch
            PacketTypes164.writeByte(buf, this.yaw);
            PacketTypes164.writeByte(buf, this.pitch);
        }
        // 1.6.4 客户端对"空 metadata"的 SpawnMob 会 NPE（DataWatcher 返回 null 后无条件取列表），
        // 因此至少带一条 index 0 的 byte 标志位，再写 0x7F 终止。
        if (this.kind >= 3) {
            // 1.0–1.2 客户端允许空 metadata 列表。
            PacketTypes164.writeByte(buf, (byte) 127);
            return;
        }
        final ByteBuf metadataBuf = Unpooled.buffer();
        try {
            EntityMetadata164.writeMetadata(metadataBuf, this.mobType, this.metadata);
            if (metadataBuf.readableBytes() <= 1) {
                // 没有任何可映射字段时，仍写 flags=0，避免 1.6.x 的 DataWatcher 拿到 null。
                PacketTypes164.writeByte(buf, (byte) 0x00);
                PacketTypes164.writeByte(buf, (byte) 0x00);
                PacketTypes164.writeByte(buf, (byte) 127);
            } else {
                buf.writeBytes(metadataBuf);
            }
        } finally {
            metadataBuf.release();
        }
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.ADD_MOB.getId();
    }
}

package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/**
 * 1.6.4 下行 ADD_MOB（0x18）：生物生成。
 * 线格式（1.6.4 客户端 {@code Packet24MobSpawn}）：int entityId，byte type，int x/y/z(×32)，
 * byte yaw，byte pitch，<b>byte headYaw</b>，short 速度×3，metadata 列表（0x7F 终止）。
 * headYaw 是 1.6.x 才有的字段，少写会让 metadata 与后续包整体错位。
 */
public class AddMob164 implements Legacy164OutboundPacket {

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

    public AddMob164(int entityId, byte type, int x, int y, int z,
                     byte yaw, byte pitch, byte headYaw, short velX, short velY, short velZ) {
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
    }

    @Override
    public void write(ByteBuf buf) {
        PacketTypes164.writeInt(buf, this.entityId);
        PacketTypes164.writeByte(buf, this.type);
        PacketTypes164.writeInt(buf, this.x);
        PacketTypes164.writeInt(buf, this.y);
        PacketTypes164.writeInt(buf, this.z);
        PacketTypes164.writeByte(buf, this.yaw);
        PacketTypes164.writeByte(buf, this.pitch);
        PacketTypes164.writeByte(buf, this.headYaw);
        PacketTypes164.writeShort(buf, this.velX);
        PacketTypes164.writeShort(buf, this.velY);
        PacketTypes164.writeShort(buf, this.velZ);
        PacketTypes164.writeByte(buf, (byte) 0x00); // index 0
        PacketTypes164.writeByte(buf, (byte) 0x00); // type 0 = byte, value 0
        PacketTypes164.writeByte(buf, (byte) 127); // metadata 列表终止
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.ADD_MOB.getId();
    }
}

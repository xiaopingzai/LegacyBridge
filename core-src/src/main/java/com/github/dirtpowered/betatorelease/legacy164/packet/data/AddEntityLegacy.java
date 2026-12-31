package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/**
 * 多世代 SpawnObject（0x17）编码器。
 * <p>
 * 1.0–1.4.4 的线格式为 int id + byte type + xyz + int data（data&gt;0 时才追加 6 字节速度），
 * <strong>没有</strong> yaw/pitch；1.4.6 起在 xyz 之后、data 之前插入 pitch、yaw 两个字节。
 * data 对箭是射手实体 id、对掉落方块是 blockId|meta&lt;&lt;12、对矿车是矿车类型。
 */
public class AddEntityLegacy implements Legacy164OutboundPacket {

    private final boolean rotation;
    private final int entityId;
    private final byte type;
    private final int x;
    private final int y;
    private final int z;
    private final byte yaw;
    private final byte pitch;
    private final int data;
    private final short velX;
    private final short velY;
    private final short velZ;

    public AddEntityLegacy(boolean rotation, int entityId, byte type, int x, int y, int z,
                           byte yaw, byte pitch) {
        this(rotation, entityId, type, x, y, z, yaw, pitch, 0, (short) 0, (short) 0, (short) 0);
    }

    public AddEntityLegacy(boolean rotation, int entityId, byte type, int x, int y, int z,
                           byte yaw, byte pitch, int data, short velX, short velY, short velZ) {
        this.rotation = rotation;
        this.entityId = entityId;
        this.type = type;
        this.x = x;
        this.y = y;
        this.z = z;
        this.yaw = yaw;
        this.pitch = pitch;
        this.data = data;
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
        if (this.rotation) {
            // 1.4.6–1.6.4 客户端按先后顺序读入 pitch（赋给 B）、yaw（赋给 A）。
            PacketTypes164.writeByte(buf, this.pitch);
            PacketTypes164.writeByte(buf, this.yaw);
        }
        PacketTypes164.writeInt(buf, this.data);
        if (this.data > 0) {
            // data 非 0 时客户端才会继续读三轴速度；data=0 时不能多写 6 字节。
            PacketTypes164.writeShort(buf, this.velX);
            PacketTypes164.writeShort(buf, this.velY);
            PacketTypes164.writeShort(buf, this.velZ);
        }
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.ADD_ENTITY.getId();
    }
}

package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/** 1.6.4 下行 LEVEL_PARTICLES（0x3F）：粒子名字 + 坐标 + 偏移 + 速度 + 数量（无长距离/数据字段）。 */
public class Particle164 implements Legacy164OutboundPacket {

    private final String name;
    private final float x;
    private final float y;
    private final float z;
    private final float offsetX;
    private final float offsetY;
    private final float offsetZ;
    private final float speed;
    private final int count;

    public Particle164(String name, float x, float y, float z, float offsetX, float offsetY,
                       float offsetZ, float speed, int count) {
        this.name = name;
        this.x = x;
        this.y = y;
        this.z = z;
        this.offsetX = offsetX;
        this.offsetY = offsetY;
        this.offsetZ = offsetZ;
        this.speed = speed;
        this.count = Math.max(1, count);
    }

    @Override
    public void write(ByteBuf buf) {
        PacketTypes164.writeString(buf, this.name, 64);
        PacketTypes164.writeFloat(buf, this.x);
        PacketTypes164.writeFloat(buf, this.y);
        PacketTypes164.writeFloat(buf, this.z);
        PacketTypes164.writeFloat(buf, this.offsetX);
        PacketTypes164.writeFloat(buf, this.offsetY);
        PacketTypes164.writeFloat(buf, this.offsetZ);
        PacketTypes164.writeFloat(buf, this.speed);
        PacketTypes164.writeInt(buf, this.count);
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.LEVEL_PARTICLES.getId();
    }
}

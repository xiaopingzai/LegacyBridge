package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/**
 * 1.6.4 下行 ADD_ENTITY（0x17）：载具/投射物/掉落物等对象生成。
 * 线格式（ViaLegacy r1_6_4 核对）：int entityId，byte type，int x/y/z(×32)，
 * byte yaw，byte pitch，int throwerId；throwerId &gt; 0 时再附 short 速度×3。
 * 首版 throwerId 固定 0，不写速度段。
 */
public class AddEntity164 implements Legacy164OutboundPacket {

    private final int entityId;
    private final byte type;
    private final int x;
    private final int y;
    private final int z;
    private final byte yaw;
    private final byte pitch;

    public AddEntity164(int entityId, byte type, int x, int y, int z, byte yaw, byte pitch) {
        this.entityId = entityId;
        this.type = type;
        this.x = x;
        this.y = y;
        this.z = z;
        this.yaw = yaw;
        this.pitch = pitch;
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
        PacketTypes164.writeInt(buf, 0); // throwerId = 0，无速度段
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.ADD_ENTITY.getId();
    }
}

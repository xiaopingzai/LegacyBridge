package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/**
 * 1.6.4 下行 MOVE_ENTITY_ROT（0x20）：实体视角变化。
 * 线格式：int entityId，byte yaw，byte pitch。
 */
public class MoveEntityRot164 implements Legacy164OutboundPacket {

    private final int entityId;
    private final byte yaw;
    private final byte pitch;

    public MoveEntityRot164(int entityId, byte yaw, byte pitch) {
        this.entityId = entityId;
        this.yaw = yaw;
        this.pitch = pitch;
    }

    @Override
    public void write(ByteBuf buf) {
        PacketTypes164.writeInt(buf, this.entityId);
        PacketTypes164.writeByte(buf, this.yaw);
        PacketTypes164.writeByte(buf, this.pitch);
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.MOVE_ENTITY_ROT.getId();
    }
}

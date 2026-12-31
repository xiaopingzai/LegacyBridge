package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/**
 * 1.6.4 下行 MOVE_ENTITY_POS_ROT（0x21）：实体相对位移 + 视角。
 * 线格式：int entityId，byte dx/dy/dz，byte yaw，byte pitch。
 */
public class MoveEntityPosRot164 implements Legacy164OutboundPacket {

    private final int entityId;
    private final byte dx;
    private final byte dy;
    private final byte dz;
    private final byte yaw;
    private final byte pitch;

    public MoveEntityPosRot164(int entityId, byte dx, byte dy, byte dz, byte yaw, byte pitch) {
        this.entityId = entityId;
        this.dx = dx;
        this.dy = dy;
        this.dz = dz;
        this.yaw = yaw;
        this.pitch = pitch;
    }

    @Override
    public void write(ByteBuf buf) {
        PacketTypes164.writeInt(buf, this.entityId);
        PacketTypes164.writeByte(buf, this.dx);
        PacketTypes164.writeByte(buf, this.dy);
        PacketTypes164.writeByte(buf, this.dz);
        PacketTypes164.writeByte(buf, this.yaw);
        PacketTypes164.writeByte(buf, this.pitch);
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.MOVE_ENTITY_POS_ROT.getId();
    }
}

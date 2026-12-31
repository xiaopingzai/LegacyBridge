package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/**
 * 1.6.4 下行 MOVE_ENTITY_POS（0x1F）：实体相对位移。
 * 线格式：int entityId，byte dx，byte dy，byte dz（×32 定长增量）。
 */
public class MoveEntityPos164 implements Legacy164OutboundPacket {

    private final int entityId;
    private final byte dx;
    private final byte dy;
    private final byte dz;

    public MoveEntityPos164(int entityId, byte dx, byte dy, byte dz) {
        this.entityId = entityId;
        this.dx = dx;
        this.dy = dy;
        this.dz = dz;
    }

    @Override
    public void write(ByteBuf buf) {
        PacketTypes164.writeInt(buf, this.entityId);
        PacketTypes164.writeByte(buf, this.dx);
        PacketTypes164.writeByte(buf, this.dy);
        PacketTypes164.writeByte(buf, this.dz);
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.MOVE_ENTITY_POS.getId();
    }
}

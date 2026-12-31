package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/**
 * 1.6.4 下行 SET_ENTITY_MOTION（0x1C）：实体速度。
 * 线格式：int entityId，short 速度×3（×8000 定长）。
 */
public class EntityMotion164 implements Legacy164OutboundPacket {

    private final int entityId;
    private final short velX;
    private final short velY;
    private final short velZ;

    public EntityMotion164(int entityId, short velX, short velY, short velZ) {
        this.entityId = entityId;
        this.velX = velX;
        this.velY = velY;
        this.velZ = velZ;
    }

    @Override
    public void write(ByteBuf buf) {
        PacketTypes164.writeInt(buf, this.entityId);
        PacketTypes164.writeShort(buf, this.velX);
        PacketTypes164.writeShort(buf, this.velY);
        PacketTypes164.writeShort(buf, this.velZ);
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.SET_ENTITY_MOTION.getId();
    }
}

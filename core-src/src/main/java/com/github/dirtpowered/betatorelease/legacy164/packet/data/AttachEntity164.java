package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/**
 * 多世代 SET_ENTITY_LINK（0x27）。
 * <p>
 * 1.0–1.5.2：int entityId + int vehicleId（8 字节，无动作字节）；
 * 1.6.1+：int entityId + int vehicleId + byte action（0=骑乘，1=拴绳）。
 */
public class AttachEntity164 implements Legacy164OutboundPacket {

    private final int entityId;
    private final int vehicleId;
    private final boolean hasActionByte;
    private final byte action;

    public AttachEntity164(int entityId, int vehicleId, boolean hasActionByte, boolean leash) {
        this.entityId = entityId;
        this.vehicleId = vehicleId;
        this.hasActionByte = hasActionByte;
        this.action = (byte) (leash ? 1 : 0);
    }

    @Override
    public void write(ByteBuf buf) {
        PacketTypes164.writeInt(buf, this.entityId);
        PacketTypes164.writeInt(buf, this.vehicleId);
        if (this.hasActionByte) {
            PacketTypes164.writeUnsignedByte(buf, this.action & 0xFF);
        }
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.SET_ENTITY_LINK.getId();
    }
}

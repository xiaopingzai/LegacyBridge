package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/**
 * 1.6.4 下行 ROTATE_HEAD（0x23）：实体头部朝向。
 * 线格式：int entityId，byte headYaw。
 */
public class RotateHead164 implements Legacy164OutboundPacket {

    private final int entityId;
    private final byte headYaw;

    public RotateHead164(int entityId, byte headYaw) {
        this.entityId = entityId;
        this.headYaw = headYaw;
    }

    @Override
    public void write(ByteBuf buf) {
        PacketTypes164.writeInt(buf, this.entityId);
        PacketTypes164.writeByte(buf, this.headYaw);
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.ROTATE_HEAD.getId();
    }
}

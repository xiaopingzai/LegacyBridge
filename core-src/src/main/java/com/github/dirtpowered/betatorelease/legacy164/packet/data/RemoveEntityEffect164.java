package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/** 1.6.4 下行 REMOVE_MOB_EFFECT（0x2A）：实体 id + 效果 id。 */
public class RemoveEntityEffect164 implements Legacy164OutboundPacket {

    private final int entityId;
    private final byte effectId;

    public RemoveEntityEffect164(int entityId, int effectId) {
        this.entityId = entityId;
        this.effectId = (byte) effectId;
    }

    @Override
    public void write(ByteBuf buf) {
        PacketTypes164.writeInt(buf, this.entityId);
        PacketTypes164.writeByte(buf, this.effectId);
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.REMOVE_MOB_EFFECT.getId();
    }
}

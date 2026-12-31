package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/** 1.6.4 下行 UPDATE_MOB_EFFECT（0x29）：实体 id + 效果 id + 等级 + 持续时间 short。 */
public class EntityEffect164 implements Legacy164OutboundPacket {

    private final int entityId;
    private final byte effectId;
    private final byte amplifier;
    private final short duration;

    public EntityEffect164(int entityId, int effectId, int amplifier, int duration) {
        this.entityId = entityId;
        this.effectId = (byte) effectId;
        this.amplifier = (byte) Math.max(0, Math.min(255, amplifier));
        this.duration = (short) Math.max(0, Math.min(Short.MAX_VALUE, duration));
    }

    @Override
    public void write(ByteBuf buf) {
        PacketTypes164.writeInt(buf, this.entityId);
        PacketTypes164.writeByte(buf, this.effectId);
        PacketTypes164.writeByte(buf, this.amplifier);
        PacketTypes164.writeShort(buf, this.duration);
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.UPDATE_MOB_EFFECT.getId();
    }
}

package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/**
 * 1.6.4 下行 SET_HEALTH（0x08）：血量 float、饱食度 short、饱和度 float。
 */
public class UpdateHealthPacket164 implements Legacy164OutboundPacket {

    private final float health;
    private final short food;
    private final float saturation;

    public UpdateHealthPacket164(float health, short food, float saturation) {
        this.health = health;
        this.food = food;
        this.saturation = saturation;
    }

    public void write(ByteBuf buf) {
        PacketTypes164.writeFloat(buf, this.health);
        PacketTypes164.writeShort(buf, this.food);
        PacketTypes164.writeFloat(buf, this.saturation);
    }

    public int getPacketId() {
        return ClientboundPackets164.SET_HEALTH.getId();
    }
}

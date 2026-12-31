package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/**
 * 1.2.x 下行 PLAYER_ABILITIES（0xCA）。
 * <p>
 * 1.2.x 的能力包是四个独立 boolean：无敌、飞行中、允许飞行、创造模式。
 * 1.3 起改为一字节掩码 + 两个 byte 速度，1.6 起速度改为 float（见 Abilities152/164）。
 */
public class AbilitiesBoolean implements Legacy164OutboundPacket {

    private final boolean invulnerable;
    private final boolean flying;
    private final boolean allowFlying;
    private final boolean creative;

    public AbilitiesBoolean(boolean invulnerable, boolean flying, boolean allowFlying, boolean creative) {
        this.invulnerable = invulnerable;
        this.flying = flying;
        this.allowFlying = allowFlying;
        this.creative = creative;
    }

    @Override
    public void write(ByteBuf buf) {
        PacketTypes164.writeByte(buf, (byte) (this.invulnerable ? 1 : 0));
        PacketTypes164.writeByte(buf, (byte) (this.flying ? 1 : 0));
        PacketTypes164.writeByte(buf, (byte) (this.allowFlying ? 1 : 0));
        PacketTypes164.writeByte(buf, (byte) (this.creative ? 1 : 0));
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.PLAYER_ABILITIES.getId();
    }
}

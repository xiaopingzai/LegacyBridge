package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/**
 * 1.5.0 – 1.5.2 下行 PLAYER_ABILITIES（0xCA）。
 * <p>
 * 与 1.6.4 的差异：两个速度字段是 byte（0–255 映射 0.0–1.0）而非 float。
 * ViaLegacy r1_5_2tor1_6_1 口径：float 速度 = byte / 255F。
 * 标志位语义两版一致：0x01 无敌 / 0x02 飞行中 / 0x04 允许飞行 / 0x08 创造。
 */
public class Abilities152 implements Legacy164OutboundPacket {

    private final byte flags;
    private final float flySpeed;
    private final float walkSpeed;

    public Abilities152(byte flags, float flySpeed, float walkSpeed) {
        this.flags = flags;
        this.flySpeed = flySpeed;
        this.walkSpeed = walkSpeed;
    }

    private static byte encodeSpeed(float speed) {
        final float clamped = Math.max(0.0F, Math.min(1.0F, speed));
        return (byte) Math.round(clamped * 255.0F);
    }

    @Override
    public void write(ByteBuf buf) {
        PacketTypes164.writeByte(buf, this.flags);
        PacketTypes164.writeByte(buf, encodeSpeed(this.flySpeed));
        PacketTypes164.writeByte(buf, encodeSpeed(this.walkSpeed));
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.PLAYER_ABILITIES.getId();
    }
}

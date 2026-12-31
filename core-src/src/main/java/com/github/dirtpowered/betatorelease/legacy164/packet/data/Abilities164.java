package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/**
 * 1.6.4 下行 PLAYER_ABILITIES（0xCA）：玩家能力。
 * 线格式：byte 标志位（0x1 无敌 / 0x2 可飞行 / 0x4 正在飞行 / 0x8 创造），
 * float 飞行速度，float 行走速度。
 */
public class Abilities164 implements Legacy164OutboundPacket {

    private final byte flags;
    private final float flySpeed;
    private final float walkSpeed;

    public Abilities164(byte flags, float flySpeed, float walkSpeed) {
        this.flags = flags;
        this.flySpeed = flySpeed;
        this.walkSpeed = walkSpeed;
    }

    @Override
    public void write(ByteBuf buf) {
        PacketTypes164.writeByte(buf, this.flags);
        PacketTypes164.writeFloat(buf, this.flySpeed);
        PacketTypes164.writeFloat(buf, this.walkSpeed);
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.PLAYER_ABILITIES.getId();
    }
}

package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/** 1.0–1.6.4 下行 MOVE_PLAYER_ROT（0x0C）：yaw/pitch + onGround（9 字节）。 */
public class MovePlayerRot164 implements Legacy164OutboundPacket {
    private final float yaw;
    private final float pitch;
    private final boolean onGround;

    public MovePlayerRot164(float yaw, float pitch, boolean onGround) {
        this.yaw = yaw;
        this.pitch = pitch;
        this.onGround = onGround;
    }

    @Override
    public void write(ByteBuf buf) {
        buf.writeFloat(this.yaw);
        buf.writeFloat(this.pitch);
        buf.writeBoolean(this.onGround);
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.MOVE_PLAYER_ROT.getId();
    }
}
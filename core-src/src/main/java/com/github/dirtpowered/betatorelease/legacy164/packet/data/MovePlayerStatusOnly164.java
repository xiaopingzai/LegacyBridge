package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/** 1.0–1.6.4 下行 MOVE_PLAYER_STATUS_ONLY（0x0A）：1 字节 onGround。 */
public class MovePlayerStatusOnly164 implements Legacy164OutboundPacket {
    private final boolean onGround;

    public MovePlayerStatusOnly164(boolean onGround) {
        this.onGround = onGround;
    }

    @Override
    public void write(ByteBuf buf) {
        buf.writeBoolean(this.onGround);
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.MOVE_PLAYER_STATUS_ONLY.getId();
    }
}
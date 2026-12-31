package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/** 1.0–1.6.4 下行 MOVE_PLAYER_POS（0x0B）：x/y/stance/z + onGround（33 字节）。 */
public class MovePlayerPos164 implements Legacy164OutboundPacket {
    private final double x;
    private final double y;
    private final double z;
    private final boolean onGround;

    public MovePlayerPos164(double x, double y, double z, boolean onGround) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.onGround = onGround;
    }

    @Override
    public void write(ByteBuf buf) {
        buf.writeDouble(this.x);
        buf.writeDouble(this.y);
        buf.writeDouble(this.y + 1.62D);
        buf.writeDouble(this.z);
        buf.writeBoolean(this.onGround);
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.MOVE_PLAYER_POS.getId();
    }
}
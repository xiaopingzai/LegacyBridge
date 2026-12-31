package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/** 1.6.4 下行 GAME_EVENT（0x46）：原因 byte + 值 byte（1.7 起值变 float）。 */
public class GameEvent164 implements Legacy164OutboundPacket {

    private final byte reason;
    private final byte value;

    public GameEvent164(int reason, int value) {
        this.reason = (byte) reason;
        this.value = (byte) value;
    }

    @Override
    public void write(ByteBuf buf) {
        PacketTypes164.writeByte(buf, this.reason);
        PacketTypes164.writeByte(buf, this.value);
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.GAME_EVENT.getId();
    }
}

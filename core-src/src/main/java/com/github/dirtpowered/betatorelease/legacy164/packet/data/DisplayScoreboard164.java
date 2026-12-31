package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/** 1.6.4 下行 SET_DISPLAY_OBJECTIVE（0xD0）：位置 byte + 目标名。 */
public class DisplayScoreboard164 implements Legacy164OutboundPacket {

    private final int position;
    private final String objective;

    public DisplayScoreboard164(int position, String objective) {
        this.position = position;
        this.objective = objective == null ? "" : objective;
    }

    @Override
    public void write(ByteBuf buf) {
        PacketTypes164.writeByte(buf, (byte) this.position);
        PacketTypes164.writeString(buf, this.objective, 16);
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.SET_DISPLAY_OBJECTIVE.getId();
    }
}

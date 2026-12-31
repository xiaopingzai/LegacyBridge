package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/**
 * 1.6.4 下行 DISCONNECT（0xFF）：断开原因字符串。
 */
public class DisconnectPacket164 implements Legacy164OutboundPacket {

    private final String reason;

    public DisconnectPacket164(String reason) {
        this.reason = reason == null ? "Disconnected" : reason;
    }

    public void write(ByteBuf buf) {
        PacketTypes164.writeString(buf, this.reason, 256);
    }

    public int getPacketId() {
        return ClientboundPackets164.DISCONNECT.getId();
    }

    public String getReason() {
        return reason;
    }
}

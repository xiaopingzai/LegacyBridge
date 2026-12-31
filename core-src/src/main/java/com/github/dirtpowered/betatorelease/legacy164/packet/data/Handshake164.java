package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/** 1.0–1.2 下行 HANDSHAKE（0x02）：服务器离线校验字符串（通常为 "-"）。 */
public class Handshake164 implements Legacy164OutboundPacket {
    private final String serverId;

    public Handshake164(String serverId) {
        this.serverId = serverId == null ? "-" : serverId;
    }

    @Override
    public void write(ByteBuf buf) {
        PacketTypes164.writeString(buf, this.serverId);
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.HANDSHAKE.getId();
    }
}
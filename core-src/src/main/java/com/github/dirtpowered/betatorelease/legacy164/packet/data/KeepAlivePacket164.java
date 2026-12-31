package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/**
 * 1.6.4 下行 KEEP_ALIVE（0x00）：心跳 id。
 */
public class KeepAlivePacket164 implements Legacy164OutboundPacket {

    private final int id;

    public KeepAlivePacket164(int id) {
        this.id = id;
    }

    public void write(ByteBuf buf) {
        PacketTypes164.writeInt(buf, this.id);
    }

    public int getPacketId() {
        return ClientboundPackets164.KEEP_ALIVE.getId();
    }

    public int getId() {
        return id;
    }
}

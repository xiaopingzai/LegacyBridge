package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/** CloseWindow（0x65）：byte windowId，1.0–1.6.4 结构一致。 */
public class CloseWindow164 implements Legacy164OutboundPacket {

    private final byte windowId;

    public CloseWindow164(int windowId) {
        this.windowId = (byte) windowId;
    }

    @Override
    public void write(ByteBuf buf) {
        PacketTypes164.writeByte(buf, this.windowId);
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.CONTAINER_CLOSE.getId();
    }
}

package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/** 1.6.4 下行 CONTAINER_ACK（0x6A）：窗口 id(byte) + 动作号 short + 是否接受。 */
public class ConfirmTransaction164 implements Legacy164OutboundPacket {

    private final int windowId;
    private final short actionId;
    private final boolean accepted;

    public ConfirmTransaction164(int windowId, int actionId, boolean accepted) {
        this.windowId = windowId;
        this.actionId = (short) actionId;
        this.accepted = accepted;
    }

    @Override
    public void write(ByteBuf buf) {
        PacketTypes164.writeByte(buf, (byte) this.windowId);
        PacketTypes164.writeShort(buf, this.actionId);
        PacketTypes164.writeByte(buf, (byte) (this.accepted ? 1 : 0));
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.CONTAINER_ACK.getId();
    }
}

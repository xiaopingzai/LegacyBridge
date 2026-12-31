package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/** 1.6.4 下行 CONTAINER_SET_DATA（0x69）：窗口 id(byte) + 属性 short + 值 short。 */
public class WindowProperty164 implements Legacy164OutboundPacket {

    private final int windowId;
    private final short property;
    private final short value;

    public WindowProperty164(int windowId, int property, int value) {
        this.windowId = windowId;
        this.property = (short) property;
        this.value = (short) value;
    }

    @Override
    public void write(ByteBuf buf) {
        PacketTypes164.writeByte(buf, (byte) this.windowId);
        PacketTypes164.writeShort(buf, this.property);
        PacketTypes164.writeShort(buf, this.value);
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.CONTAINER_SET_DATA.getId();
    }
}

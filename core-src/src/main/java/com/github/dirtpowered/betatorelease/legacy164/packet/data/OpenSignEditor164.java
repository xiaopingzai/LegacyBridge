package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/** 1.6.4 下行 OPEN_SIGN_EDITOR（0x85）：坐标 int/int/int。 */
public class OpenSignEditor164 implements Legacy164OutboundPacket {

    private final int x;
    private final int y;
    private final int z;

    public OpenSignEditor164(int x, int y, int z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    @Override
    public void write(ByteBuf buf) {
        PacketTypes164.writeByte(buf, (byte) 0);
        PacketTypes164.writeInt(buf, this.x);
        PacketTypes164.writeInt(buf, this.y);
        PacketTypes164.writeInt(buf, this.z);
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.OPEN_SIGN_EDITOR.getId();
    }
}

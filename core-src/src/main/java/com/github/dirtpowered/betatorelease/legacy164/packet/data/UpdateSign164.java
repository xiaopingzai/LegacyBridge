package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/** 1.6.4 下行 UPDATE_SIGN（0x82）：坐标 int/short/int + 四行文本。 */
public class UpdateSign164 implements Legacy164OutboundPacket {

    private final int x;
    private final short y;
    private final int z;
    private final String[] lines;

    public UpdateSign164(int x, int y, int z, String[] lines) {
        this.x = x;
        this.y = (short) y;
        this.z = z;
        this.lines = new String[4];
        for (int i = 0; i < 4; i++) {
            this.lines[i] = lines != null && i < lines.length && lines[i] != null ? lines[i] : "";
        }
    }

    public int getX() {
        return this.x;
    }

    public int getY() {
        return this.y;
    }

    public int getZ() {
        return this.z;
    }

    public String[] getLines() {
        return this.lines;
    }

    @Override
    public void write(ByteBuf buf) {
        PacketTypes164.writeInt(buf, this.x);
        PacketTypes164.writeShort(buf, this.y);
        PacketTypes164.writeInt(buf, this.z);
        for (String line : this.lines) {
            PacketTypes164.writeString(buf, line, 15);
        }
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.UPDATE_SIGN.getId();
    }
}

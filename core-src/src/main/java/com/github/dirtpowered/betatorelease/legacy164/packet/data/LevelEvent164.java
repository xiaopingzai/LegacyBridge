package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/** 1.6.4 下行 LEVEL_EVENT（0x3D）：世界事件 id + 坐标（y 为 byte）+ 数据。 */
public class LevelEvent164 implements Legacy164OutboundPacket {

    private final int event;
    private final int x;
    private final byte y;
    private final int z;
    private final int data;
    private final boolean trailingBoolean;

    public LevelEvent164(int event, int x, int y, int z, int data, boolean trailingBoolean) {
        this.trailingBoolean = trailingBoolean;
        this.event = event;
        this.x = x;
        this.y = (byte) y;
        this.z = z;
        this.data = data;
    }

    @Override
    public void write(ByteBuf buf) {
        PacketTypes164.writeInt(buf, this.event);
        PacketTypes164.writeInt(buf, this.x);
        PacketTypes164.writeByte(buf, this.y);
        PacketTypes164.writeInt(buf, this.z);
        PacketTypes164.writeInt(buf, this.data);
        if (this.trailingBoolean) {
            PacketTypes164.writeByte(buf, (byte) 0);
        }
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.LEVEL_EVENT.getId();
    }
}

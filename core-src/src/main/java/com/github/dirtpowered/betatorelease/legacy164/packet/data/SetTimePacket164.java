package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/**
 * 1.6.4 下行 SET_TIME（0x04）：世界年龄 long、当前时刻 long。
 */
public class SetTimePacket164 implements Legacy164OutboundPacket {

    private final long worldAge;
    private final long timeOfDay;

    public SetTimePacket164(long worldAge, long timeOfDay) {
        this.worldAge = worldAge;
        this.timeOfDay = timeOfDay;
    }

    public void write(ByteBuf buf) {
        PacketTypes164.writeLong(buf, this.worldAge);
        PacketTypes164.writeLong(buf, this.timeOfDay);
    }

    public int getPacketId() {
        return ClientboundPackets164.SET_TIME.getId();
    }
}

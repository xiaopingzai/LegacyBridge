package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/**
 * b1.8 – 1.2.x 下行 SET_TIME（0x04）：只有当前时刻 long（8 字节），
 * 世界年龄字段是 1.3 才加入的。
 */
public class SetTimeLegacy implements Legacy164OutboundPacket {

    private final long timeOfDay;

    public SetTimeLegacy(long timeOfDay) {
        this.timeOfDay = timeOfDay;
    }

    @Override
    public void write(ByteBuf buf) {
        PacketTypes164.writeLong(buf, this.timeOfDay);
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.SET_TIME.getId();
    }
}

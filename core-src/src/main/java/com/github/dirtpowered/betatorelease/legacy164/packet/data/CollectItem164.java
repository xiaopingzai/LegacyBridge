package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/** 1.6.4 下行 TAKE_ITEM_ENTITY（0x16）：被拾取实体 + 拾取者，只有两个 int。 */
public class CollectItem164 implements Legacy164OutboundPacket {

    private final int collected;
    private final int collector;

    public CollectItem164(int collected, int collector) {
        this.collected = collected;
        this.collector = collector;
    }

    @Override
    public void write(ByteBuf buf) {
        PacketTypes164.writeInt(buf, this.collected);
        PacketTypes164.writeInt(buf, this.collector);
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.TAKE_ITEM_ENTITY.getId();
    }
}

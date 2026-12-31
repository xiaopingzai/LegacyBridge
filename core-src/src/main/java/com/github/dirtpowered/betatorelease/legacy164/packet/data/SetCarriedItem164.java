package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/**
 * 下行 SET_CARRIED_ITEM（0x10）：服务端切换玩家手持槽位。
 * 1.3–1.4.2 为 byte 槽位，1.4.4+ 改为 short。
 */
public class SetCarriedItem164 implements Legacy164OutboundPacket {

    private final short slot;
    private final boolean wide;

    public SetCarriedItem164(int slot) {
        this(slot, true);
    }

    public SetCarriedItem164(int slot, boolean wide) {
        this.slot = (short) Math.max(0, Math.min(8, slot));
        this.wide = wide;
    }

    @Override
    public void write(ByteBuf buf) {
        if (this.wide) {
            PacketTypes164.writeShort(buf, this.slot);
        } else {
            PacketTypes164.writeByte(buf, (byte) this.slot);
        }
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.SET_CARRIED_ITEM.getId();
    }
}

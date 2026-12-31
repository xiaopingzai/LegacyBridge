package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.ItemStack164;
import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.LegacyDialect;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/** 1.0–1.6.4 下行 SET_CREATIVE_MODE_SLOT（0x6B）：short slot + ItemStack。 */
public class SetCreativeSlot164 implements Legacy164OutboundPacket {
    private final short slot;
    private final ItemStack164 item;
    private final LegacyDialect dialect;

    public SetCreativeSlot164(short slot, ItemStack164 item, LegacyDialect dialect) {
        this.slot = slot;
        this.item = item;
        this.dialect = dialect;
    }

    @Override
    public void write(ByteBuf buf) {
        PacketTypes164.writeShort(buf, this.slot);
        (this.item == null ? new ItemStack164() : this.item)
                .write(buf, this.dialect == null ? 2 : this.dialect.itemStackNbtMode(), this.dialect);
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.SET_CREATIVE_MODE_SLOT.getId();
    }
}
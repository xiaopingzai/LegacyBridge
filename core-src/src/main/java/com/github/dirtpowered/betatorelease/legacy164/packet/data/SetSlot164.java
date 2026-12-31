package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.ItemStack164;
import com.github.dirtpowered.betatorelease.legacy164.codec.LegacyDialect;
import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/**
 * 1.6.4 下行 CONTAINER_SET_SLOT（0x67）：单个槽位物品。
 * 线格式：byte windowId，short slot，{@link ItemStack164}。
 */
public class SetSlot164 implements Legacy164OutboundPacket {

    private final byte windowId;
    private final short slot;
    private final ItemStack164 item;
    private final LegacyDialect dialect;

    public SetSlot164(int windowId, int slot, ItemStack164 item) {
        this(windowId, slot, item, (LegacyDialect) null);
    }

    public SetSlot164(int windowId, int slot, ItemStack164 item, LegacyDialect dialect) {
        this.dialect = dialect;
        this.windowId = (byte) windowId;
        this.slot = (short) slot;
        this.item = item;
    }

    @Override
    public void write(ByteBuf buf) {
        PacketTypes164.writeByte(buf, this.windowId);
        PacketTypes164.writeShort(buf, this.slot);
        this.item.write(buf, this.dialect == null ? 2 : this.dialect.itemStackNbtMode(), this.dialect);
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.CONTAINER_SET_SLOT.getId();
    }
}

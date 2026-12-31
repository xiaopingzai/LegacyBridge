package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.ItemStack164;
import com.github.dirtpowered.betatorelease.legacy164.codec.LegacyDialect;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import io.netty.buffer.ByteBuf;
import lombok.Getter;

/** 1.6.4 上行 SET_CREATIVE_MODE_SLOT（0x6B）：short slot、物品栈。 */
@Getter
public class ClientCreativeSlot164 {
    private final int slot;
    private final ItemStack164 item;
    public ClientCreativeSlot164(int slot, ItemStack164 item) { this.slot = slot; this.item = item; }
    public static ClientCreativeSlot164 read(ByteBuf buf, LegacyDialect dialect) {
        final int slot = PacketTypes164.readShort(buf);
        return new ClientCreativeSlot164(slot, ItemStack164.read(buf, dialect.itemStackNbtMode(), dialect));
    }
}

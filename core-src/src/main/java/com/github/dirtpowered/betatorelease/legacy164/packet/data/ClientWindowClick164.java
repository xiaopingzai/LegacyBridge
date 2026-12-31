package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.ItemStack164;
import com.github.dirtpowered.betatorelease.legacy164.codec.LegacyDialect;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import io.netty.buffer.ByteBuf;
import lombok.Getter;

/** 1.6.4 上行 CONTAINER_CLICK（0x66）：窗口、槽位、按钮、事务 id、模式、点击物品。 */
@Getter
public class ClientWindowClick164 {
    private final int windowId;
    private final int slot;
    private final int button;
    private final int actionId;
    private final int mode;
    private final ItemStack164 clickedItem;

    public ClientWindowClick164(int windowId, int slot, int button, int actionId, int mode, ItemStack164 clickedItem) {
        this.windowId = windowId;
        this.slot = slot;
        this.button = button;
        this.actionId = actionId;
        this.mode = mode;
        this.clickedItem = clickedItem;
    }

    public static ClientWindowClick164 read(ByteBuf buf, LegacyDialect dialect) {
        final int windowId = PacketTypes164.readUnsignedByte(buf);
        final int slot = PacketTypes164.readShort(buf);
        final int button = PacketTypes164.readUnsignedByte(buf);
        final int actionId = PacketTypes164.readShort(buf);
        final int mode = PacketTypes164.readUnsignedByte(buf);
        final ItemStack164 item = ItemStack164.read(buf, dialect.itemStackNbtMode(), dialect);
        return new ClientWindowClick164(windowId, slot, button, actionId, mode, item);
    }
}

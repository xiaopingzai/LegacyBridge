package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.ItemStack164;
import com.github.dirtpowered.betatorelease.legacy164.codec.LegacyDialect;
import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/**
 * 1.6.4 下行 CONTAINER_SET_CONTENT（0x68）：整窗物品。
 * 线格式：byte windowId，short 槽位数，随后逐槽 {@link ItemStack164}。
 */
public class WindowItems164 implements Legacy164OutboundPacket {

    private final byte windowId;
    private final ItemStack164[] items;
    private final LegacyDialect dialect;

    public WindowItems164(int windowId, ItemStack164[] items) {
        this(windowId, items, (LegacyDialect) null);
    }

    public WindowItems164(int windowId, ItemStack164[] items, LegacyDialect dialect) {
        this.dialect = dialect;
        this.windowId = (byte) windowId;
        this.items = items;
    }

    @Override
    public void write(ByteBuf buf) {
        PacketTypes164.writeByte(buf, this.windowId);
        PacketTypes164.writeShort(buf, (short) items.length);
        for (ItemStack164 item : items) {
            item.write(buf, this.dialect == null ? 2 : this.dialect.itemStackNbtMode(), this.dialect);
        }
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.CONTAINER_SET_CONTENT.getId();
    }
}

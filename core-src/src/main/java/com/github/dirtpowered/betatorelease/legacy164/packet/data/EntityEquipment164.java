package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.ItemStack164;
import com.github.dirtpowered.betatorelease.legacy164.codec.LegacyDialect;
import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/**
 * 1.6.4 下行 SET_EQUIPPED_ITEM（0x05）：实体装备槽物品。
 * 线格式：int entityId，short slot，{@link ItemStack164}。
 */
public class EntityEquipment164 implements Legacy164OutboundPacket {

    private final int entityId;
    private final short slot;
    private final ItemStack164 item;
    private final LegacyDialect dialect;

    public EntityEquipment164(int entityId, int slot, ItemStack164 item) {
        this(entityId, slot, item, (LegacyDialect) null);
    }

    public EntityEquipment164(int entityId, int slot, ItemStack164 item, LegacyDialect dialect) {
        this.dialect = dialect;
        this.entityId = entityId;
        this.slot = (short) slot;
        this.item = item;
    }

    @Override
    public void write(ByteBuf buf) {
        PacketTypes164.writeInt(buf, this.entityId);
        PacketTypes164.writeShort(buf, this.slot);
        if (this.dialect != null && this.dialect.equipmentKind() == 1) {
            // b1.8–1.2.x：只有 itemId + damage 两个 short，没有数量与 NBT 段。
            if (this.item == null || this.item.isEmpty()) {
                PacketTypes164.writeShort(buf, (short) -1);
                PacketTypes164.writeShort(buf, (short) 0);
            } else {
                PacketTypes164.writeShort(buf, (short) this.item.getId());
                PacketTypes164.writeShort(buf, (short) this.item.getDamage());
            }
            return;
        }
        this.item.write(buf, this.dialect == null ? 2 : this.dialect.itemStackNbtMode(), this.dialect);
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.SET_EQUIPPED_ITEM.getId();
    }
}

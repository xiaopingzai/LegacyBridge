package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.ItemStack164;
import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/**
 * 1.0–1.4.5 下行 SPAWN_ITEM（0x15）：掉落物独立包。
 * <p>
 * 1.0–1.3.2：int entityId + short itemId + byte count + short damage + int x/y/z + byte yaw/pitch/roll（24 字节）。
 * 1.4.2–1.4.5：int entityId + 1.3.1 物品栈（short id + byte count + short damage + short NBT 长度）
 * + int x/y/z + byte yaw/pitch/roll（26 字节）。
 * 1.0–1.2.5 的线上物品 id 带 +256 偏移（石头=257），1.3+ 起恢复为裸 id。
 */
public class SpawnItem164 implements Legacy164OutboundPacket {

    private final int entityId;
    private final int itemId;
    private final int count;
    private final int damage;
    private final int x;
    private final int y;
    private final int z;
    private final byte yaw;
    private final byte pitch;
    private final byte roll;
    private final boolean idOffset;
    private final boolean itemStackLayout;

    public SpawnItem164(int entityId, int itemId, int count, int damage,
                        int x, int y, int z, byte yaw, byte pitch, byte roll, boolean idOffset) {
        this(entityId, itemId, count, damage, x, y, z, yaw, pitch, roll, idOffset, false);
    }

    public SpawnItem164(int entityId, int itemId, int count, int damage,
                        int x, int y, int z, byte yaw, byte pitch, byte roll,
                        boolean idOffset, boolean itemStackLayout) {
        this.entityId = entityId;
        this.itemId = itemId & 0xFFFF;
        this.count = count;
        this.damage = damage;
        this.x = x;
        this.y = y;
        this.z = z;
        this.yaw = yaw;
        this.pitch = pitch;
        this.roll = roll;
        this.idOffset = idOffset;
        this.itemStackLayout = itemStackLayout;
    }

    @Override
    public void write(ByteBuf buf) {
        PacketTypes164.writeInt(buf, this.entityId);
        final short wireId = (short) (this.itemId + (this.idOffset && this.itemId > 0 && this.itemId < 256 ? 256 : 0));
        if (this.itemStackLayout) {
            // 1.4.2–1.4.5：物品栈自带 short NBT 长度（-1 表示无 NBT）。
            new ItemStack164(wireId, (byte) Math.max(1, Math.min(64, this.count)),
                    (short) this.damage, null).write(buf, 2, null);
        } else {
            PacketTypes164.writeShort(buf, wireId);
            PacketTypes164.writeByte(buf, (byte) this.count);
            PacketTypes164.writeShort(buf, (short) this.damage);
        }
        PacketTypes164.writeInt(buf, this.x);
        PacketTypes164.writeInt(buf, this.y);
        PacketTypes164.writeInt(buf, this.z);
        PacketTypes164.writeByte(buf, this.yaw);
        PacketTypes164.writeByte(buf, this.pitch);
        PacketTypes164.writeByte(buf, this.roll);
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.SPAWN_ITEM.getId();
    }
}

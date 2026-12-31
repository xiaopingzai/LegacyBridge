package com.github.dirtpowered.betatorelease.legacy164.codec;

import io.netty.buffer.ByteBuf;

/**
 * PreNetty（b1.8 – 1.6.4）物品栈。
 * <p>
 * 通用段：short id（&lt;0 空栈）、byte 数量、short 耐久。NBT 段按世代三分：
 * <ul>
 *   <li>b1.8：完全没有 NBT 段；</li>
 *   <li>1.0–1.2.x：仅"工具类"物品（{@link LegacyDialect#legacyNbtItem(int)}）带 NBT，
 *       其余物品没有；</li>
 *   <li>1.3.1+：所有非空栈恒有 NBT 段，格式为 short 长度 + gzip 压缩的 NBT 字节
 *       （空 NBT 即长度 0；1.7.2 起才改为裸 NBT 标签）。</li>
 * </ul>
 */
public class ItemStack164 {

    private short id;
    private byte count;
    private short damage;
    private byte[] nbt;

    public ItemStack164() {
        this.id = -1;
    }

    public ItemStack164(short id, byte count, short damage, byte[] nbt) {
        this.id = id;
        this.count = count;
        this.damage = damage;
        this.nbt = nbt;
    }

    /**
     * @param nbtMode {@link LegacyDialect#itemStackNbtMode()}：0 无 / 1 条件 / 2 恒有
     * @param dialect 提供 1.0–1.2 的必带 NBT 物品表
     */
    public static ItemStack164 read(ByteBuf buf, int nbtMode, LegacyDialect dialect) {
        final short id = buf.readShort();
        if (id < 0) {
            return new ItemStack164(id, (byte) 0, (short) 0, null);
        }
        final byte count = buf.readByte();
        final short damage = buf.readShort();
        final boolean hasNbt = nbtMode == 2 || (nbtMode == 1 && dialect != null && dialect.legacyNbtItem(id));
        if (!hasNbt) {
            return new ItemStack164(id, count, damage, null);
        }
        final int nbtLength = buf.readShort();
        if (nbtLength < 0) {
            return new ItemStack164(id, count, damage, null);
        }
        buf.skipBytes(nbtLength);
        return new ItemStack164(id, count, damage, new byte[0]);
    }

    /** 兼容旧调用：默认 1.3+ 恒有 NBT。 */
    public static ItemStack164 read(ByteBuf buf) {
        return read(buf, 2, null);
    }

    public void write(ByteBuf buf, int nbtMode, LegacyDialect dialect) {
        buf.writeShort(this.id);
        if (this.id < 0) {
            return;
        }
        buf.writeByte(this.count);
        buf.writeShort(this.damage);
        final boolean hasNbt = nbtMode == 2 || (nbtMode == 1 && dialect != null && dialect.legacyNbtItem(this.id));
        if (hasNbt) {
            // 1.3.1–1.6.4 的物品 NBT 是 short 长度 + gzip 字节。
            // 没有可下发 NBT 时必须写 -1；写 0 会让客户端拿空数组去 GZIP 解压并抛 EOFException。
            if (this.nbt != null && this.nbt.length > 0 && this.nbt.length <= 32767) {
                buf.writeShort(this.nbt.length);
                buf.writeBytes(this.nbt);
            } else {
                buf.writeShort(-1);
            }
        }
    }

    /** 兼容旧调用：默认 1.3+ 恒有 NBT。 */
    public void write(ByteBuf buf) {
        write(buf, 2, null);
    }

    public boolean isEmpty() {
        return this.id < 0;
    }

    public short getId() {
        return id;
    }

    public byte getCount() {
        return count;
    }

    public short getDamage() {
        return damage;
    }

    public byte[] getNbt() {
        return nbt;
    }

    public void setId(short id) {
        this.id = id;
    }

    public void setCount(byte count) {
        this.count = count;
    }

    public void setDamage(short damage) {
        this.damage = damage;
    }

    public void setNbt(byte[] nbt) {
        this.nbt = nbt;
    }
}

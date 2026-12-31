package com.github.dirtpowered.betatorelease.legacy164.codec;

import com.github.steveice10.mc.protocol.data.game.entity.metadata.ItemStack;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/**
 * 1.12.2 服务端 "MC|TrList" 自定义负载 → 1.3.1–1.6.4 村民交易列表。
 * <p>
 * 两端负载布局几乎一致（都从 {@code DataOutputStream.writeInt(windowId)} 开始），区别在物品栈：
 * <ul>
 *   <li>1.12.2：{@code short id; if(id>=0){ byte count; short damage; NBT } }</li>
 *   <li>1.6.4：{@code short id; if(id>=0){ byte count; short damage; short nbtLength; byte[] gzipNbt } }</li>
 * </ul>
 * 交易本身 1.12.2 为 {@code buy1, sell, bool hasBuy2, [buy2], bool disabled, int uses, int maxUses}，
 * 1.6.4 只要 {@code buy1, sell, bool hasBuy2, [buy2], bool disabled}（uses/maxUses 客户端只用来算 disabled）。
 * 1.6.4 交易列表里物品 NBT 不参与显示，这里统一写 -1（无 NBT），避免把现代 NBT 直接灌给老客户端。
 */
public final class TraderList164 {

    private TraderList164() {
    }

    public static byte[] from112(byte[] modern, int protocolVersion) throws IOException {
        final DataInputStream in = new DataInputStream(new ByteArrayInputStream(modern));
        final int windowId = in.readInt();
        final int count = in.readUnsignedByte();
        final ByteArrayOutputStream bytes = new ByteArrayOutputStream(modern.length + 64);
        final DataOutputStream out = new DataOutputStream(bytes);
        out.writeInt(windowId);
        out.writeByte(count);
        for (int i = 0; i < count; i++) {
            final ItemStack buy1 = read112Stack(in);
            final ItemStack sell = read112Stack(in);
            final boolean hasBuy2 = in.readBoolean();
            final ItemStack buy2 = hasBuy2 ? read112Stack(in) : null;
            final boolean disabled = in.readBoolean();
            final int uses = in.readInt(); // uses
            final int maxUses = in.readInt(); // maxUses
            if (com.github.dirtpowered.betatorelease.Main.LOGGER.isDebugEnabled()) {
                com.github.dirtpowered.betatorelease.Main.LOGGER.debug("[1.6.4] MC|TrList #{} buy1={} sell={} buy2={} uses={} max={}",
                        i, describe(buy1), describe(sell), describe(buy2), uses, maxUses);
            }
            write164Stack(out, buy1, protocolVersion);
            write164Stack(out, sell, protocolVersion);
            out.writeBoolean(buy2 != null);
            if (buy2 != null) {
                write164Stack(out, buy2, protocolVersion);
            }
            out.writeBoolean(disabled);
        }
        out.flush();
        return bytes.toByteArray();
    }

    private static String describe(ItemStack s) {
        return s == null ? "none" : (s.getId() + "x" + s.getAmount() + "/" + s.getData());
    }

    private static ItemStack read112Stack(DataInputStream in) throws IOException {
        final short id = in.readShort();
        if (id < 0) {
            return null;
        }
        final int count = in.readUnsignedByte();
        final short damage = in.readShort();
        // 1.12.2 物品栈尾部的网络 NBT 是标准命名根 tag：类型字节后先跟 2 字节根名长度和根名
        // （通常空名 00 00），再跟负载。经 ViaVersion 转来的物品常带空 compound（0a 00 00 00），
        // 旧实现漏跳根名会让第一个带 NBT 的交易之后整段错位、页 2 图标变成石头。
        // 老交易列表不显示 NBT，这里只需要正确跳过。
        final int nbtType = in.readUnsignedByte();
        if (nbtType != 0) {
            final int nameLen = in.readUnsignedShort();
            skipFully(in, nameLen);
            skipNbtPayload(in, nbtType);
        }
        return new ItemStack(id & 0xFFFF, count, damage & 0xFFFF, null);
    }

    private static void skipNbtPayload(DataInputStream in, int type) throws IOException {
        switch (type) {
            case 1 -> in.skipBytes(1);
            case 2 -> in.skipBytes(2);
            case 3 -> in.skipBytes(4);
            case 4 -> in.skipBytes(8);
            case 5 -> in.skipBytes(4);
            case 6 -> in.skipBytes(8);
            case 7 -> {
                final int len = in.readInt();
                skipFully(in, len);
            }
            case 8 -> {
                final int len = in.readUnsignedShort();
                skipFully(in, len);
            }
            case 9 -> {
                final int elementType = in.readUnsignedByte();
                final int len = in.readInt();
                if (elementType != 0) {
                    for (int i = 0; i < len; i++) {
                        skipNbtPayload(in, elementType);
                    }
                }
            }
            case 10 -> {
                while (true) {
                    final int childType = in.readUnsignedByte();
                    if (childType == 0) {
                        break;
                    }
                    final int nameLen = in.readUnsignedShort();
                    skipFully(in, nameLen);
                    skipNbtPayload(in, childType);
                }
            }
            case 11 -> {
                final int len = in.readInt();
                skipFully(in, len * 4L);
            }
            case 12 -> {
                final int len = in.readInt();
                skipFully(in, len * 8L);
            }
            default -> throw new IOException("未知 NBT 类型 " + type);
        }
    }

    private static void skipFully(DataInputStream in, long bytes) throws IOException {
        long remaining = bytes;
        while (remaining > 0) {
            final long skipped = in.skip(remaining);
            if (skipped <= 0) {
                if (in.read() < 0) {
                    throw new IOException("NBT 提前结束");
                }
                remaining--;
            } else {
                remaining -= skipped;
            }
        }
    }

    private static void write164Stack(DataOutputStream out, ItemStack modern, int protocolVersion) throws IOException {
        if (modern == null || modern.getAmount() <= 0) {
            out.writeShort(-1);
            return;
        }
        final ItemStack164 converted = ItemStackConverter164.to164(modern, protocolVersion);
        if (converted.getId() < 0 || converted.getCount() <= 0) {
            out.writeShort(-1);
            return;
        }
        out.writeShort(converted.getId());
        out.writeByte(converted.getCount());
        out.writeShort(converted.getDamage());
        out.writeShort(-1); // 1.3.1+ 物品栈恒带 short NBT 长度；-1 表示无 NBT
    }
}

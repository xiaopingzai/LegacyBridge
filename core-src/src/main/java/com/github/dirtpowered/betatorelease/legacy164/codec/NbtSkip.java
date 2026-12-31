package com.github.dirtpowered.betatorelease.legacy164.codec;

import io.netty.buffer.ByteBuf;

/**
 * PreNetty（≤1.6.4）NBT 标签跳过器。
 * <p>
 * 1.3.1 起物品栈尾部的 NBT 是"单字节标签类型 + 标签体"（与 1.7.2+ 的 short 长度前缀不同）。
 * 老客户端点击背包时会携带完整的工具耐久 NBT，若只读类型字节而不消费标签体，后续字段
 * 会整体错位。这里按 NBT 规范递归跳过标签体，保证 readerIndex 精确前进。
 */
public final class NbtSkip {

    private static final int MAX_DEPTH = 64;

    private NbtSkip() {
    }

    /** 读取一个完整标签（类型字节 + 名称 + 负载）并丢弃。TAG_End(0) 直接返回。 */
    public static void skip(ByteBuf buf) {
        final int type = buf.readUnsignedByte();
        if (type == 0) {
            return;
        }
        skipTagPayload(buf, type, 0);
    }

    private static void skipName(ByteBuf buf) {
        final int len = buf.readUnsignedShort();
        buf.skipBytes(len * 2);
    }

    private static void skipTagPayload(ByteBuf buf, int type, int depth) {
        if (depth > MAX_DEPTH) {
            throw new IllegalStateException("NBT 嵌套过深");
        }
        switch (type) {
            case 0 -> {
                // TAG_End：无负载
            }
            case 1 -> buf.skipBytes(1);           // Byte
            case 2 -> buf.skipBytes(2);           // Short
            case 3 -> buf.skipBytes(4);           // Int
            case 4 -> buf.skipBytes(8);           // Long
            case 5 -> buf.skipBytes(4);           // Float
            case 6 -> buf.skipBytes(8);           // Double
            case 7 -> {                            // ByteArray
                final int len = buf.readInt();
                buf.skipBytes(len);
            }
            case 8 -> {                            // String
                final int len = buf.readUnsignedShort();
                buf.skipBytes(len * 2);
            }
            case 9 -> {                            // List
                final int elemType = buf.readUnsignedByte();
                final int len = buf.readInt();
                for (int i = 0; i < len; i++) {
                    skipTagPayload(buf, elemType, depth + 1);
                }
            }
            case 10 -> {                           // Compound
                while (true) {
                    final int childType = buf.readUnsignedByte();
                    if (childType == 0) {
                        break;
                    }
                    skipName(buf);
                    skipTagPayload(buf, childType, depth + 1);
                }
            }
            case 11 -> {                           // IntArray
                final int len = buf.readInt();
                buf.skipBytes(len * 4);
            }
            default -> throw new IllegalStateException("未知 NBT 标签类型 " + type);
        }
    }
}

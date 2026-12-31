package com.github.dirtpowered.betatorelease.legacy164.codec;

import io.netty.buffer.ByteBuf;

import java.nio.charset.StandardCharsets;

/**
 * 1.6.4（PreNetty 时代）基础类型读写约定。
 * <p>
 * 与 b1.7.3 同属 Netty 重写之前的裸包格式：单字节包 id 在前，字段按大端序排列，
 * 字符串为 2 字节大端长度（字符数）+ UTF-16BE 字符序列。本类不依赖预编译的
 * BetaProtocollib，供 1.6.4 前端 codec 平行使用。
 */
public final class PacketTypes164 {

    private PacketTypes164() {
    }

    public static byte readByte(ByteBuf buf) {
        return buf.readByte();
    }

    public static void writeByte(ByteBuf buf, byte value) {
        buf.writeByte(value);
    }

    public static int readUnsignedByte(ByteBuf buf) {
        return buf.readUnsignedByte();
    }

    public static void writeUnsignedByte(ByteBuf buf, int value) {
        buf.writeByte(value);
    }

    public static short readShort(ByteBuf buf) {
        return buf.readShort();
    }

    public static void writeShort(ByteBuf buf, short value) {
        buf.writeShort(value);
    }

    public static int readUnsignedShort(ByteBuf buf) {
        return buf.readUnsignedShort();
    }

    public static void writeUnsignedShort(ByteBuf buf, int value) {
        buf.writeShort(value);
    }

    public static int readInt(ByteBuf buf) {
        return buf.readInt();
    }

    public static void writeInt(ByteBuf buf, int value) {
        buf.writeInt(value);
    }

    public static long readLong(ByteBuf buf) {
        return buf.readLong();
    }

    public static void writeLong(ByteBuf buf, long value) {
        buf.writeLong(value);
    }

    public static float readFloat(ByteBuf buf) {
        return buf.readFloat();
    }

    public static void writeFloat(ByteBuf buf, float value) {
        buf.writeFloat(value);
    }

    public static double readDouble(ByteBuf buf) {
        return buf.readDouble();
    }

    public static void writeDouble(ByteBuf buf, double value) {
        buf.writeDouble(value);
    }

    /**
     * 读 PreNetty 字符串：short 字符数 + UTF-16BE 字符。
     */
    public static String readString(ByteBuf buf) {
        final int length = buf.readUnsignedShort();
        final StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append((char) buf.readShort());
        }
        return sb.toString();
    }

    /**
     * 写 PreNetty 字符串：short 字符数 + UTF-16BE 字符。
     */
    public static void writeString(ByteBuf buf, String value) {
        if (value == null) {
            value = "";
        }
        // 1.6.4 及以前客户端用 readString(max) 读取，short 长度必须非负且不超过 32767。
        if (value.length() > Short.MAX_VALUE) {
            value = value.substring(0, Short.MAX_VALUE);
        }
        buf.writeShort(value.length());
        for (int i = 0; i < value.length(); i++) {
            buf.writeShort(value.charAt(i));
        }
    }

    /**
     * 写有长度上限的 PreNetty 字符串：旧客户端用 readString(limit) 读取，超限会直接抛异常断连。
     * 这里按字符数截断（不要截断代理内部构造的 JSON 文本，调用方应保证 JSON 完整）。
     */
    public static void writeString(ByteBuf buf, String value, int maxChars) {
        if (value == null) {
            value = "";
        }
        final int limit = maxChars > 0 ? Math.min(maxChars, Short.MAX_VALUE) : Short.MAX_VALUE;
        if (value.length() > limit) {
            value = value.substring(0, limit);
        }
        writeString(buf, value);
    }

    /**
     * 读短长度前缀字节数组：short 长度 + 原始字节。
     */
    public static byte[] readByteArray(ByteBuf buf) {
        final short length = buf.readShort();
        final byte[] data = new byte[length];
        buf.readBytes(data);
        return data;
    }

    public static void writeByteArray(ByteBuf buf, byte[] data) {
        if (data == null) {
            buf.writeShort(0);
            return;
        }
        final int len = Math.min(data.length, Short.MAX_VALUE);
        buf.writeShort(len);
        buf.writeBytes(data, 0, len);
    }

    /**
     * 1.6.4 客户端字符串在极少数渠道以 ISO-8859-1 传入；保留字节编码工具以备需要。
     */
    public static String readLatin1(ByteBuf buf) {
        final short length = buf.readShort();
        final byte[] raw = new byte[length];
        buf.readBytes(raw);
        return new String(raw, StandardCharsets.ISO_8859_1);
    }
}

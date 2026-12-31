package com.github.dirtpowered.betatorelease.legacy164.codec;

import com.github.steveice10.opennbt.tag.builtin.ByteArrayTag;
import com.github.steveice10.opennbt.tag.builtin.ByteTag;
import com.github.steveice10.opennbt.tag.builtin.CompoundTag;
import com.github.steveice10.opennbt.tag.builtin.DoubleTag;
import com.github.steveice10.opennbt.tag.builtin.FloatTag;
import com.github.steveice10.opennbt.tag.builtin.IntArrayTag;
import com.github.steveice10.opennbt.tag.builtin.IntTag;
import com.github.steveice10.opennbt.tag.builtin.ListTag;
import com.github.steveice10.opennbt.tag.builtin.LongTag;
import com.github.steveice10.opennbt.tag.builtin.ShortTag;
import com.github.steveice10.opennbt.tag.builtin.StringTag;
import com.github.steveice10.opennbt.tag.builtin.Tag;
import io.netty.buffer.ByteBuf;

import java.nio.charset.StandardCharsets;

/**
 * 1.6.4 网络 NBT 写出器（现代 openNBT -> 老客户端 NBT）。
 * <p>
 * 老协议没有根 compound 长度的前缀，就是「类型 1 字节 + 名称(short 长度 + UTF-8) + 载荷」，
 * compound 以 0 结尾；数组是 int 长度 + 元素。1.6.4 只认到 TAG_Int_Array(11)，
 * 后续版本才有的 short/long array 直接按空 list 丢掉，避免写出版本不认识的类型 id。
 */
public final class NbtWriter164 {

    private NbtWriter164() {
    }

    public static void writeRoot(ByteBuf buf, CompoundTag tag) {
        if (tag == null) {
            tag = new CompoundTag("");
        }
        writeNamed(buf, tag);
    }

    public static void writeNamed(ByteBuf buf, Tag tag) {
        final int type = typeId(tag);
        if (type < 0) {
            // 不认识的类型按空 compound 写，保证包结构完整
            buf.writeByte(10);
            writeName(buf, tag == null ? "" : tag.getName());
            buf.writeByte(0);
            return;
        }
        buf.writeByte(type);
        writeName(buf, tag.getName() == null ? "" : tag.getName());
        writePayload(buf, tag, type);
    }

    private static void writeName(ByteBuf buf, String name) {
        final byte[] bytes = name.getBytes(StandardCharsets.UTF_8);
        buf.writeShort(bytes.length);
        buf.writeBytes(bytes);
    }

    private static int typeId(Tag tag) {
        if (tag instanceof ByteTag) {
            return 1;
        }
        if (tag instanceof ShortTag) {
            return 2;
        }
        if (tag instanceof IntTag) {
            return 3;
        }
        if (tag instanceof LongTag) {
            return 4;
        }
        if (tag instanceof FloatTag) {
            return 5;
        }
        if (tag instanceof DoubleTag) {
            return 6;
        }
        if (tag instanceof ByteArrayTag) {
            return 7;
        }
        if (tag instanceof StringTag) {
            return 8;
        }
        if (tag instanceof ListTag) {
            return 9;
        }
        if (tag instanceof CompoundTag) {
            return 10;
        }
        if (tag instanceof IntArrayTag) {
            return 11;
        }
        return -1;
    }

    @SuppressWarnings("unchecked")
    private static void writePayload(ByteBuf buf, Tag tag, int type) {
        switch (type) {
            case 1:
                buf.writeByte(((ByteTag) tag).getValue());
                break;
            case 2:
                buf.writeShort(((ShortTag) tag).getValue());
                break;
            case 3:
                buf.writeInt(((IntTag) tag).getValue());
                break;
            case 4:
                buf.writeLong(((LongTag) tag).getValue());
                break;
            case 5:
                buf.writeFloat(((FloatTag) tag).getValue());
                break;
            case 6:
                buf.writeDouble(((DoubleTag) tag).getValue());
                break;
            case 7: {
                final byte[] value = ((ByteArrayTag) tag).getValue();
                buf.writeInt(value.length);
                buf.writeBytes(value);
                break;
            }
            case 8: {
                final String value = ((StringTag) tag).getValue();
                final byte[] bytes = (value == null ? "" : value).getBytes(StandardCharsets.UTF_8);
                buf.writeShort(bytes.length);
                buf.writeBytes(bytes);
                break;
            }
            case 9: {
                final ListTag list = (ListTag) tag;
                final java.util.List<Tag> values = list.getValue();
                int elementType = 0;
                if (!values.isEmpty()) {
                    elementType = Math.max(0, typeId(values.get(0)));
                }
                buf.writeByte(elementType);
                buf.writeInt(values.size());
                for (Tag element : values) {
                    writePayload(buf, element, elementType);
                }
                break;
            }
            case 10: {
                final CompoundTag compound = (CompoundTag) tag;
                for (Tag child : compound) {
                    writeNamed(buf, child);
                }
                buf.writeByte(0);
                break;
            }
            case 11: {
                final int[] value = ((IntArrayTag) tag).getValue();
                buf.writeInt(value.length);
                for (int v : value) {
                    buf.writeInt(v);
                }
                break;
            }
            default:
                break;
        }
    }
}

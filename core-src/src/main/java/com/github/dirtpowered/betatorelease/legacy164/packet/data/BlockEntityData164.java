package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.NbtWriter164;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import com.github.steveice10.opennbt.tag.builtin.CompoundTag;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;

import java.io.ByteArrayOutputStream;
import java.util.zip.GZIPOutputStream;

/**
 * 1.3+ 下行 BLOCK_ENTITY_DATA（0x84）：int x、short y、int z、byte action、short 长度 + GZIP 压缩 NBT。
 * 真实 1.3.2/1.4.x/1.5.2/1.6.4 客户端都是 short 长度 + GZIP（不是裸 NBT）；
 * 现代表里的方块实体（箱子/熔炉/刷怪笼/信标/头颅等）都走这里；告示牌另有 0x82 专用包。
 */
public class BlockEntityData164 implements Legacy164OutboundPacket {

    private final int x;
    private final short y;
    private final int z;
    private final byte action;
    private final CompoundTag nbt;
    private final boolean gzip;

    public BlockEntityData164(int x, int y, int z, int action, CompoundTag nbt) {
        this(x, y, z, action, nbt, true);
    }

    public BlockEntityData164(int x, int y, int z, int action, CompoundTag nbt, boolean gzip) {
        this.x = x;
        this.y = (short) y;
        this.z = z;
        this.action = (byte) action;
        this.nbt = nbt;
        this.gzip = gzip;
    }

    @Override
    public void write(ByteBuf buf) {
        PacketTypes164.writeInt(buf, this.x);
        PacketTypes164.writeShort(buf, this.y);
        PacketTypes164.writeInt(buf, this.z);
        buf.writeByte(this.action);
        if (!this.gzip) {
            try {
                NbtWriter164.writeRoot(buf, this.nbt != null ? this.nbt : new CompoundTag(""));
            } catch (Exception e) {
                NbtWriter164.writeRoot(buf, new CompoundTag(""));
            }
            return;
        }
        byte[] packed = packGzip(this.nbt);
        if (packed == null || packed.length > Short.MAX_VALUE) {
            // 1.6.4 客户端把 short 长度当 GZIP 流读；-1 会得到 null，刷怪笼/信标等直接 NPE。
            // 失败或超长时回退为合法的空 CompoundTag。
            packed = packGzip(new CompoundTag(""));
        }
        if (packed == null || packed.length > Short.MAX_VALUE) {
            // 理论上不会发生：空 NBT 的 GZIP 只有二十几字节。仍异常则写空 compound 的裸数据避免负长度。
            final ByteBuf raw = Unpooled.buffer();
            try {
                NbtWriter164.writeRoot(raw, new CompoundTag(""));
                final byte[] plain = new byte[raw.readableBytes()];
                raw.readBytes(plain);
                final int len = Math.min(plain.length, Short.MAX_VALUE);
                buf.writeShort(len);
                buf.writeBytes(plain, 0, len);
            } catch (Exception ignored) {
                buf.writeShort(0);
            } finally {
                raw.release();
            }
            return;
        }
        buf.writeShort(packed.length);
        buf.writeBytes(packed);
    }

    private static byte[] packGzip(CompoundTag tag) {
        final ByteBuf raw = Unpooled.buffer();
        try {
            NbtWriter164.writeRoot(raw, tag != null ? tag : new CompoundTag(""));
            final byte[] plain = new byte[raw.readableBytes()];
            raw.readBytes(plain);
            final ByteArrayOutputStream out = new ByteArrayOutputStream();
            try (GZIPOutputStream gz = new GZIPOutputStream(out)) {
                gz.write(plain);
            }
            final byte[] packed = out.toByteArray();
            return packed.length > Short.MAX_VALUE ? null : packed;
        } catch (Exception e) {
            return null;
        } finally {
            raw.release();
        }
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.BLOCK_ENTITY_DATA.getId();
    }
}

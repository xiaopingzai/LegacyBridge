package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

import java.util.List;

/**
 * 下行 CHUNK_BLOCKS_UPDATE（0x34）：同区块批量方块更新。
 * <p>
 * 真实客户端线格式分两代：
 * <ul>
 *   <li>b1.8–1.1：{@code int chunkX, int chunkZ, short count, short[count] packed, byte[count] blockId, byte[count] meta}，
 *       没有 payloadLength；</li>
 *   <li>1.2.1+（协议 28+）：{@code int chunkX, int chunkZ, short count, int payloadLength(=4*count)}，
 *       payload 每条 4 字节 {@code short packed(x<<12|z<<8|y), short (blockId<<4|meta)}。</li>
 * </ul>
 */
public class MultiBlockChange164 implements Legacy164OutboundPacket {

    /** 单条批量方块记录（绝对坐标由会话侧换算后存入局部分量）。 */
    public static final class Record {
        public final int localX;
        public final int localY;
        public final int localZ;
        public final int blockId;
        public final int blockData;

        public Record(int localX, int localY, int localZ, int blockId, int blockData) {
            this.localX = localX & 0xF;
            this.localY = localY & 0xFF;
            this.localZ = localZ & 0xF;
            this.blockId = blockId;
            this.blockData = blockData & 0xF;
        }
    }

    private final int chunkX;
    private final int chunkZ;
    private final List<Record> records;
    private final boolean payloadLengthFormat;

    public MultiBlockChange164(int chunkX, int chunkZ, List<Record> records) {
        this(chunkX, chunkZ, records, true);
    }

    public MultiBlockChange164(int chunkX, int chunkZ, List<Record> records, boolean payloadLengthFormat) {
        this.chunkX = chunkX;
        this.chunkZ = chunkZ;
        this.records = records;
        this.payloadLengthFormat = payloadLengthFormat;
    }

    @Override
    public void write(ByteBuf buf) {
        PacketTypes164.writeInt(buf, this.chunkX);
        PacketTypes164.writeInt(buf, this.chunkZ);
        PacketTypes164.writeShort(buf, (short) this.records.size());
        if (this.payloadLengthFormat) {
            // 1.2.1+：count 后先写 int payloadLength，随后每条 4 字节。
            PacketTypes164.writeInt(buf, this.records.size() * 4);
            for (Record r : this.records) {
                final int packed = (r.localX << 12) | (r.localZ << 8) | r.localY;
                PacketTypes164.writeShort(buf, (short) packed);
                PacketTypes164.writeShort(buf, (short) (((r.blockId & 0xFFF) << 4) | (r.blockData & 0xF)));
            }
            return;
        }
        // b1.8–1.1：没有 payloadLength，packed 数组、blockId 数组、meta 数组分三段。
        for (Record r : this.records) {
            final int packed = (r.localX << 12) | (r.localZ << 8) | r.localY;
            PacketTypes164.writeShort(buf, (short) packed);
        }
        for (Record r : this.records) {
            PacketTypes164.writeUnsignedByte(buf, r.blockId & 0xFF);
        }
        for (Record r : this.records) {
            PacketTypes164.writeUnsignedByte(buf, r.blockData & 0xF);
        }
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.CHUNK_BLOCKS_UPDATE.getId();
    }
}

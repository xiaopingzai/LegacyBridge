package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.ChunkSerializer164;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import io.netty.buffer.ByteBuf;

import java.util.List;

/**
 * 1.6.4 下行 MAP_BULK_CHUNK（0x38）批量区块包。
 * <p>
 * 线格式（参照 ViaLegacy r1_7_6 BulkChunkType / ClientboundPackets1_6_4.MAP_BULK_CHUNK）：
 * short 区块数、int 压缩体长度、boolean 天空光、zlib 压缩体（多区块解压体连续拼接），
 * 压缩体之后逐区块写 int X、int Z、short primaryBitMask、short addBitMask。
 * 当前后端逐包到达单区块，先以 chunkCount=1 封包，复用 0x33 相同的解压体布局。
 */
public class MapBulkChunk164 implements Legacy164OutboundPacket {

    private final List<ChunkSerializer164.SerializedChunk> chunks;
    private final boolean skylightField;

    public MapBulkChunk164(List<ChunkSerializer164.SerializedChunk> chunks) {
        this(chunks, true);
    }

    /**
     * @param skylightField 1.4.6 起 bulk 头部有 skyLightSent 字节；1.3–1.4.5 没有。
     */
    public MapBulkChunk164(List<ChunkSerializer164.SerializedChunk> chunks, boolean skylightField) {
        this.chunks = chunks;
        this.skylightField = skylightField;
    }

    @Override
    public void write(ByteBuf buf) {
        PacketTypes164.writeShort(buf, (short) chunks.size());

        // bulk 的压缩数据必须是**单个** zlib 流：客户端对整个 data 段做一次 InflaterInputStream。
        // 多区块时必须先拼接各自未压缩数据再整体压缩，不能拼接多段独立 zlib 流。
        final byte[] compressed;
        if (chunks.size() == 1) {
            compressed = chunks.get(0).compressedData();
        } else {
            final java.io.ByteArrayOutputStream all = new java.io.ByteArrayOutputStream();
            for (ChunkSerializer164.SerializedChunk chunk : chunks) {
                all.write(chunk.rawData(), 0, chunk.rawData().length);
            }
            compressed = ChunkSerializer164.deflate(all.toByteArray());
        }
        PacketTypes164.writeInt(buf, compressed.length);

        if (this.skylightField) {
            final boolean skylight = chunks.stream().anyMatch(ChunkSerializer164.SerializedChunk::skylight);
            PacketTypes164.writeByte(buf, (byte) (skylight ? 1 : 0));
        }

        buf.writeBytes(compressed);
        for (ChunkSerializer164.SerializedChunk chunk : chunks) {
            PacketTypes164.writeInt(buf, chunk.chunkX());
            PacketTypes164.writeInt(buf, chunk.chunkZ());
            PacketTypes164.writeShort(buf, chunk.primaryBitMask());
            PacketTypes164.writeShort(buf, chunk.addBitMask());
        }
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.MAP_BULK_CHUNK.getId();
    }
}

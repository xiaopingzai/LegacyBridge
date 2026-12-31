package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.ChunkSerializer164;
import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/**
 * b1.8 – 1.2.5 下行 LEVEL_CHUNK（0x33）单区块包。
 * <p>
 * 头部：int chunkX、int chunkZ、byte groundUpContinuous、short primaryBitMask、
 * short addBitMask、int 压缩体长度、[int 未压缩长度（仅 1.2.4/1.2.5，协议号 29）]、
 * zlib 压缩区块体。
 * <p>
 * 1.2.4 起在压缩长度后多一个 4 字节"未压缩长度"，1.2.1–1.2.3 没有；
 * 1.0/1.1/b1.8 也没有。错一个字段客户端就整包错位。
 */
public class LevelChunkPacket164 implements Legacy164OutboundPacket {

    private final int chunkX;
    private final int chunkZ;
    private final boolean fullChunk;
    private final short primaryBitMask;
    private final short addBitMask;
    private final byte[] compressedData;
    private final int uncompressedLength;
    private final boolean writeUncompressedLength;

    public LevelChunkPacket164(ChunkSerializer164.SerializedChunk chunk) {
        this(chunk, false);
    }

    /**
     * @param writeUncompressedLength 1.2.4/1.2.5 传 true（压缩长度后再写 int 未压缩长度）
     */
    public LevelChunkPacket164(ChunkSerializer164.SerializedChunk chunk, boolean writeUncompressedLength) {
        this.chunkX = chunk.chunkX();
        this.chunkZ = chunk.chunkZ();
        this.fullChunk = chunk.fullChunk();
        this.primaryBitMask = chunk.primaryBitMask();
        this.addBitMask = chunk.addBitMask();
        this.compressedData = chunk.compressedData();
        this.uncompressedLength = chunk.rawData().length;
        this.writeUncompressedLength = writeUncompressedLength;
    }

    @Override
    public void write(ByteBuf buf) {
        PacketTypes164.writeInt(buf, chunkX);
        PacketTypes164.writeInt(buf, chunkZ);
        PacketTypes164.writeByte(buf, (byte) (fullChunk ? 1 : 0));
        PacketTypes164.writeShort(buf, primaryBitMask);
        PacketTypes164.writeShort(buf, addBitMask);
        PacketTypes164.writeInt(buf, compressedData.length);
        if (this.writeUncompressedLength) {
            PacketTypes164.writeInt(buf, this.uncompressedLength);
        }
        buf.writeBytes(compressedData);
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.LEVEL_CHUNK.getId();
    }
}

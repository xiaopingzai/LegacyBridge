package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.ChunkSerializer164;
import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/**
 * 1.3 – 1.5.2 的单区块 CHUNK_DATA（0x33）。
 * <p>
 * 线格式（反编译 1.4.7 客户端 {@code dr.a(DataInputStream)}）：
 * int X、int Z、<b>boolean fullChunk</b>、short 主 bitmask、short add-bitmask、int 压缩长度、
 * <b>1.3.x 额外 int 0</b>（1.4+ 无）、zlib 数据。
 * 解压体按区段分数组排列：方块 → 元数据 → 方块光 → 天空光 →（可选 add）→ biome。
 */
public class LevelChunk13Packet implements Legacy164OutboundPacket {

    private final ChunkSerializer164.SerializedChunk chunk;
    private final boolean unusedInt;

    public LevelChunk13Packet(ChunkSerializer164.SerializedChunk chunk, boolean unusedInt) {
        this.chunk = chunk;
        this.unusedInt = unusedInt;
    }

    @Override
    public void write(ByteBuf buf) {
        PacketTypes164.writeInt(buf, this.chunk.chunkX());
        PacketTypes164.writeInt(buf, this.chunk.chunkZ());
        PacketTypes164.writeByte(buf, (byte) (this.chunk.fullChunk() ? 1 : 0));
        PacketTypes164.writeShort(buf, this.chunk.primaryBitMask());
        PacketTypes164.writeShort(buf, this.chunk.addBitMask());
        PacketTypes164.writeInt(buf, this.chunk.compressedData().length);
        if (this.unusedInt) {
            PacketTypes164.writeInt(buf, 0);
        }
        buf.writeBytes(this.chunk.compressedData());
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.LEVEL_CHUNK.getId();
    }
}

package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.ChunkSerializer164;
import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/**
 * 1.3 起的单区块 CHUNK_DATA（0x33）。
 * <p>
 * 线格式：int X、int Z、short 主 bitmask、short add-bitmask、int 压缩长度、zlib 数据。
 * 1.3 之后区块改为 16×16×16 分段，不再带尺寸字节；批量包（0x38）只是可选项，
 * 逐区块 0x33 同样被所有 1.3–1.6.4 客户端接受，省掉 bulk 头字段随版本漂移的坑。
 */
public class LevelChunkSection164 implements Legacy164OutboundPacket {

    private final ChunkSerializer164.SerializedChunk chunk;

    public LevelChunkSection164(ChunkSerializer164.SerializedChunk chunk) {
        this.chunk = chunk;
    }

    @Override
    public void write(ByteBuf buf) {
        PacketTypes164.writeInt(buf, this.chunk.chunkX());
        PacketTypes164.writeInt(buf, this.chunk.chunkZ());
        PacketTypes164.writeShort(buf, (short) this.chunk.primaryBitMask());
        PacketTypes164.writeShort(buf, (short) 0);
        PacketTypes164.writeInt(buf, this.chunk.compressedData().length);
        buf.writeBytes(this.chunk.compressedData());
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.LEVEL_CHUNK.getId();
    }
}

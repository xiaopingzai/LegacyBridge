package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/**
 * 1.0 – 1.6.4 下行 PRE_CHUNK（0x32）。
 * <p>
 * 线格式：int chunkX、int chunkZ、boolean load。
 * 这些版本的客户端只会在收到 load=true 的 PreChunk 后把区块登记进 ChunkProvider，
 * 之后 0x33 的区块体才会被接受；卸载时发 load=false。缺这一步，客户端会"进图但全空"。
 */
public class PreChunkPacket164 implements Legacy164OutboundPacket {

    private final int chunkX;
    private final int chunkZ;
    private final boolean load;

    public PreChunkPacket164(int chunkX, int chunkZ, boolean load) {
        this.chunkX = chunkX;
        this.chunkZ = chunkZ;
        this.load = load;
    }

    @Override
    public void write(ByteBuf buf) {
        PacketTypes164.writeInt(buf, this.chunkX);
        PacketTypes164.writeInt(buf, this.chunkZ);
        PacketTypes164.writeByte(buf, (byte) (this.load ? 1 : 0));
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.PRE_CHUNK.getId();
    }
}

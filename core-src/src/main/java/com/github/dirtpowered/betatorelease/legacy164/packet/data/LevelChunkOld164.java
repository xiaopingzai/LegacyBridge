package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.ChunkSerializer164;
import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/**
 * b1.8 – 1.1 的下行 LEVEL_CHUNK（0x33）旧版整块格式。
 * <p>
 * 头部（17 字节）：int chunkX、short chunkY(=0)、int chunkZ、byte sizeX-1、byte sizeY-1、
 * byte sizeZ-1、int 压缩体长度，随后 zlib 数据。反编译 1.1 客户端 {@code vd.a} 与
 * {@code abm.a(vd)} 确认（第三字段直接当 z 坐标使用，没有 bitMask）。
 */
public class LevelChunkOld164 implements Legacy164OutboundPacket {

    private final int chunkX;
    private final int chunkZ;
    private final byte[] compressedData;

    public LevelChunkOld164(ChunkSerializer164.OldChunk chunk) {
        this.chunkX = chunk.chunkX();
        this.chunkZ = chunk.chunkZ();
        this.compressedData = chunk.compressedData();
    }

    @Override
    public void write(ByteBuf buf) {
        PacketTypes164.writeInt(buf, this.chunkX << 4);
        // 三个坐标都是方块坐标（chunkX<<4 等），客户端在 world.a 里再 >>4 定位区块；
        // 直接写区块坐标会把所有区块都堆到 (0,0) 附近。
        PacketTypes164.writeShort(buf, (short) 0);
        PacketTypes164.writeInt(buf, this.chunkZ << 4);
        PacketTypes164.writeByte(buf, (byte) 15);
        PacketTypes164.writeByte(buf, (byte) 127);
        PacketTypes164.writeByte(buf, (byte) 15);
        PacketTypes164.writeInt(buf, this.compressedData.length);
        buf.writeBytes(this.compressedData);
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.LEVEL_CHUNK.getId();
    }
}

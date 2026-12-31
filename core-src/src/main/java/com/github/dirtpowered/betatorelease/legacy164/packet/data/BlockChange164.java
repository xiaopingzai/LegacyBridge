package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/**
 * 1.6.4 下行 BLOCK_UPDATE（0x35）：单方块更新。
 * 1.2.x 线格式：int x、unsigned byte y、int z、byte blockId、byte metadata；
 * 1.3+ 改为 short blockId（1.2.5 的 vf 类与 1.3.2 的 ee 类已反编译核对）。
 */
public class BlockChange164 implements Legacy164OutboundPacket {

    private final int x;
    private final int y;
    private final int z;
    private final int blockId;
    private final int blockData;
    private final boolean shortBlockId;

    public BlockChange164(int x, int y, int z, int blockId, int blockData) {
        this(x, y, z, blockId, blockData, true);
    }

    public BlockChange164(int x, int y, int z, int blockId, int blockData, boolean shortBlockId) {
        this.x = x;
        this.y = Math.max(0, Math.min(255, y));
        this.z = z;
        this.blockId = blockId;
        this.blockData = blockData & 0xF;
        this.shortBlockId = shortBlockId;
    }

    @Override
    public void write(ByteBuf buf) {
        PacketTypes164.writeInt(buf, this.x);
        PacketTypes164.writeUnsignedByte(buf, this.y);
        PacketTypes164.writeInt(buf, this.z);
        if (this.shortBlockId) {
            PacketTypes164.writeShort(buf, (short) this.blockId);
        } else {
            PacketTypes164.writeUnsignedByte(buf, this.blockId & 0xFF);
        }
        PacketTypes164.writeUnsignedByte(buf, this.blockData);
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.BLOCK_UPDATE.getId();
    }
}

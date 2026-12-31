package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/**
 * 多世代 BlockChange（0x35）编码器。
 * <ul>
 *   <li>packed=true（b1.8 – 1.2.x）：int x + byte y + int z + short (id&lt;&lt;4 | meta)，共 11 字节；</li>
 *   <li>packed=false（1.3+）：int x + byte y + int z + short id + byte meta，共 12 字节。</li>
 * </ul>
 */
public class BlockChangeLegacy implements Legacy164OutboundPacket {

    private final boolean packed;
    private final int x;
    private final int y;
    private final int z;
    private final int blockId;
    private final int blockData;

    public BlockChangeLegacy(boolean packed, int x, int y, int z, int blockId, int blockData) {
        this.packed = packed;
        this.x = x;
        this.y = y;
        this.z = z;
        this.blockId = blockId;
        this.blockData = blockData;
    }

    @Override
    public void write(ByteBuf buf) {
        PacketTypes164.writeInt(buf, this.x);
        PacketTypes164.writeByte(buf, (byte) this.y);
        PacketTypes164.writeInt(buf, this.z);
        if (this.packed) {
            final int combined = ((this.blockId & 0xFF) << 4) | (this.blockData & 0xF);
            PacketTypes164.writeShort(buf, (short) combined);
        } else {
            PacketTypes164.writeShort(buf, (short) this.blockId);
            PacketTypes164.writeByte(buf, (byte) this.blockData);
        }
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.BLOCK_UPDATE.getId();
    }
}

package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/** 1.6.4 下行 BLOCK_EVENT（0x36）：箱子开合、音符盒等方块动作。 */
public class BlockAction164 implements Legacy164OutboundPacket {

    private final int x;
    private final int y;
    private final int z;
    private final int action;
    private final int param;
    private final int blockId;
    private final boolean shortY;
    private final boolean hasBlockId;

    public BlockAction164(int x, int y, int z, int action, int param, int blockId,
                          boolean shortY, boolean hasBlockId) {
        this.shortY = shortY;
        this.hasBlockId = hasBlockId;
        this.x = x;
        this.y = Math.max(0, Math.min(65535, y));
        this.z = z;
        this.action = action & 0xFF;
        this.param = param & 0xFF;
        this.blockId = blockId;
    }

    @Override
    public void write(ByteBuf buf) {
        PacketTypes164.writeInt(buf, this.x);
        if (this.shortY) {
            PacketTypes164.writeShort(buf, (short) this.y);
        } else {
            PacketTypes164.writeInt(buf, this.y);
        }
        PacketTypes164.writeInt(buf, this.z);
        PacketTypes164.writeUnsignedByte(buf, this.action);
        PacketTypes164.writeUnsignedByte(buf, this.param);
        if (this.hasBlockId) {
            PacketTypes164.writeShort(buf, (short) this.blockId);
        }
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.BLOCK_EVENT.getId();
    }
}

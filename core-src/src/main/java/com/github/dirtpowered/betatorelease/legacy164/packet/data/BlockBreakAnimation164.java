package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/** 1.6.4 下行 BLOCK_DESTRUCTION（0x37）：挖掘裂纹动画。 */
public class BlockBreakAnimation164 implements Legacy164OutboundPacket {

    private final int entityId;
    private final int x;
    private final int y;
    private final int z;
    private final int stage;

    public BlockBreakAnimation164(int entityId, int x, int y, int z, int stage) {
        this.entityId = entityId;
        this.x = x;
        this.y = y;
        this.z = z;
        this.stage = stage & 0xFF;
    }

    @Override
    public void write(ByteBuf buf) {
        PacketTypes164.writeInt(buf, this.entityId);
        PacketTypes164.writeInt(buf, this.x);
        PacketTypes164.writeInt(buf, this.y);
        PacketTypes164.writeInt(buf, this.z);
        PacketTypes164.writeUnsignedByte(buf, this.stage);
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.BLOCK_DESTRUCTION.getId();
    }
}

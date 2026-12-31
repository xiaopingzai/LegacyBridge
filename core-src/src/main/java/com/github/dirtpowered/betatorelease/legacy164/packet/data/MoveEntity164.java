package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/** 1.0–1.6.4 下行 MOVE_ENTITY（0x1E）：实体不动只刷新（4 字节实体 id）。 */
public class MoveEntity164 implements Legacy164OutboundPacket {
    private final int entityId;

    public MoveEntity164(int entityId) {
        this.entityId = entityId;
    }

    @Override
    public void write(ByteBuf buf) {
        PacketTypes164.writeInt(buf, this.entityId);
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.MOVE_ENTITY.getId();
    }
}
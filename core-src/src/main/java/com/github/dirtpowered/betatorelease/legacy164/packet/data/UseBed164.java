package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/** 1.6.4 下行 PLAYER_SLEEP（0x11）：实体 id + 床坐标。 */
public class UseBed164 implements Legacy164OutboundPacket {

    private final int entityId;
    private final int x;
    private final byte y;
    private final int z;

    public UseBed164(int entityId, int x, int y, int z) {
        this.entityId = entityId;
        this.x = x;
        this.y = (byte) y;
        this.z = z;
    }

    @Override
    public void write(ByteBuf buf) {
        PacketTypes164.writeInt(buf, this.entityId);
        buf.writeByte(0); // 1.0–1.6.4 都有这个保留字节（14 字节布局）
        PacketTypes164.writeInt(buf, this.x);
        PacketTypes164.writeByte(buf, this.y);
        PacketTypes164.writeInt(buf, this.z);
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.PLAYER_SLEEP.getId();
    }
}

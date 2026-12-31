package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/**
 * 1.6.4 下行 SET_DEFAULT_SPAWN_POSITION（0x06）：出生点整数坐标。
 */
public class SpawnPositionPacket164 implements Legacy164OutboundPacket {

    private final int x;
    private final int y;
    private final int z;

    public SpawnPositionPacket164(int x, int y, int z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public void write(ByteBuf buf) {
        PacketTypes164.writeInt(buf, this.x);
        PacketTypes164.writeInt(buf, this.y);
        PacketTypes164.writeInt(buf, this.z);
    }

    public int getPacketId() {
        return ClientboundPackets164.SET_DEFAULT_SPAWN_POSITION.getId();
    }
}

package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/** 1.6.4 下行 ADD_PAINTING（0x19）：实体 id + 画名 + 坐标 + 朝向。 */
public class SpawnPainting164 implements Legacy164OutboundPacket {

    private final int entityId;
    private final String title;
    private final int x;
    private final int y;
    private final int z;
    private final int direction;

    public SpawnPainting164(int entityId, String title, int x, int y, int z, int direction) {
        this.entityId = entityId;
        this.title = title;
        this.x = x;
        this.y = y;
        this.z = z;
        this.direction = direction;
    }

    @Override
    public void write(ByteBuf buf) {
        PacketTypes164.writeInt(buf, this.entityId);
        PacketTypes164.writeString(buf, this.title, 13);
        PacketTypes164.writeInt(buf, this.x);
        PacketTypes164.writeInt(buf, this.y);
        PacketTypes164.writeInt(buf, this.z);
        PacketTypes164.writeInt(buf, this.direction);
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.ADD_PAINTING.getId();
    }
}

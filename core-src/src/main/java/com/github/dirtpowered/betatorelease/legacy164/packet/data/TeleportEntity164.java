package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/**
 * 1.6.4 下行 TELEPORT_ENTITY（0x22）：实体绝对传送。
 * 线格式：int entityId，int x/y/z(×32)，byte yaw，byte pitch。
 */
public class TeleportEntity164 implements Legacy164OutboundPacket {

    private final int entityId;
    private final int x;
    private final int y;
    private final int z;
    private final byte yaw;
    private final byte pitch;

    public TeleportEntity164(int entityId, int x, int y, int z, byte yaw, byte pitch) {
        this.entityId = entityId;
        this.x = x;
        this.y = y;
        this.z = z;
        this.yaw = yaw;
        this.pitch = pitch;
    }

    @Override
    public void write(ByteBuf buf) {
        PacketTypes164.writeInt(buf, this.entityId);
        PacketTypes164.writeInt(buf, this.x);
        PacketTypes164.writeInt(buf, this.y);
        PacketTypes164.writeInt(buf, this.z);
        PacketTypes164.writeByte(buf, this.yaw);
        PacketTypes164.writeByte(buf, this.pitch);
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.TELEPORT_ENTITY.getId();
    }
}

package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/** 1.6.4 下行 ADD_EXPERIENCE_ORB（0x1A）：实体 id + 定点坐标 + 经验值 short。 */
public class SpawnExpOrb164 implements Legacy164OutboundPacket {

    private final int entityId;
    private final int x;
    private final int y;
    private final int z;
    private final short exp;

    public SpawnExpOrb164(int entityId, double x, double y, double z, int exp) {
        this.entityId = entityId;
        this.x = (int) Math.floor(x * 32.0D);
        this.y = (int) Math.floor(y * 32.0D);
        this.z = (int) Math.floor(z * 32.0D);
        this.exp = (short) Math.max(0, Math.min(Short.MAX_VALUE, exp));
    }

    @Override
    public void write(ByteBuf buf) {
        PacketTypes164.writeInt(buf, this.entityId);
        PacketTypes164.writeInt(buf, this.x);
        PacketTypes164.writeInt(buf, this.y);
        PacketTypes164.writeInt(buf, this.z);
        PacketTypes164.writeShort(buf, this.exp);
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.ADD_EXPERIENCE_ORB.getId();
    }
}

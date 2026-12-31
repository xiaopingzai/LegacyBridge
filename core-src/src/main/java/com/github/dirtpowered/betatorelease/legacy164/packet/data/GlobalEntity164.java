package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/** 1.6.4 下行 ADD_GLOBAL_ENTITY（0x47）：闪电等全局实体，坐标定点 x32。 */
public class GlobalEntity164 implements Legacy164OutboundPacket {

    private final int entityId;
    private final byte type;
    private final int x;
    private final int y;
    private final int z;

    public GlobalEntity164(int entityId, int type, double x, double y, double z) {
        this.entityId = entityId;
        this.type = (byte) type;
        this.x = (int) Math.floor(x * 32.0D);
        this.y = (int) Math.floor(y * 32.0D);
        this.z = (int) Math.floor(z * 32.0D);
    }

    @Override
    public void write(ByteBuf buf) {
        PacketTypes164.writeInt(buf, this.entityId);
        PacketTypes164.writeByte(buf, this.type);
        PacketTypes164.writeInt(buf, this.x);
        PacketTypes164.writeInt(buf, this.y);
        PacketTypes164.writeInt(buf, this.z);
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.ADD_GLOBAL_ENTITY.getId();
    }
}

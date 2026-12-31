package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/** 1.6.4 下行 ANIMATE（0x12）：实体动画（挥手/受伤/离开床/进食/暴击）。 */
public class Animate164 implements Legacy164OutboundPacket {

    private final int entityId;
    private final int animation;

    public Animate164(int entityId, int animation) {
        this.entityId = entityId;
        this.animation = animation;
    }

    @Override
    public void write(ByteBuf buf) {
        PacketTypes164.writeInt(buf, this.entityId);
        PacketTypes164.writeUnsignedByte(buf, this.animation);
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.ANIMATE.getId();
    }
}

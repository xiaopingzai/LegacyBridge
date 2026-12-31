package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/**
 * 1.6.4 下行 ENTITY_EVENT（0x26，1.7.2 起改称 Entity Status）：实体状态字节。
 * <p>1.6.4 里该包就是 "Entity Event" 0x26，语义字节：1 受伤闪红、2 死亡动画、3 绵羊吃草等；
 * 1.2–1.6.x 世代通用。
 */
public class EntityStatus164 implements Legacy164OutboundPacket {

    private final int entityId;
    private final byte status;

    public EntityStatus164(int entityId, byte status) {
        this.entityId = entityId;
        this.status = status;
    }

    @Override
    public void write(ByteBuf buf) {
        PacketTypes164.writeInt(buf, this.entityId);
        PacketTypes164.writeByte(buf, this.status);
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.ENTITY_EVENT.getId();
    }
}

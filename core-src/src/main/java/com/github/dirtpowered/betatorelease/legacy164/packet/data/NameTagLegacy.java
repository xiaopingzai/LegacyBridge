package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/**
 * 多世代生物头顶名称（SET_ENTITY_DATA 0x28）。
 * <p>1.6+ 的名称索引是 10/11；1.5.x 的名称索引是 5/6（5 名称、6 可见）。
 * 1.4.7 及更早没有名称字段，这两条会被客户端忽略，不会影响其它 metadata。</p>
 */
public class NameTagLegacy implements Legacy164OutboundPacket {

    private final int entityId;
    private final String name;
    private final int protocolVersion;

    public NameTagLegacy(int entityId, String name, int protocolVersion) {
        this.entityId = entityId;
        this.name = name == null ? "" : name;
        this.protocolVersion = protocolVersion;
    }

    public int getEntityId() {
        return this.entityId;
    }

    public String getName() {
        return this.name;
    }

    @Override
    public void write(ByteBuf buf) {
        final int nameIndex = this.protocolVersion >= 73 ? 10 : 5;
        PacketTypes164.writeInt(buf, this.entityId);
        PacketTypes164.writeByte(buf, (byte) ((4 << 5) | (nameIndex & 31)));
        PacketTypes164.writeString(buf, this.name, 64);
        if (this.protocolVersion >= 73) {
            PacketTypes164.writeByte(buf, (byte) ((0 << 5) | 11));
            PacketTypes164.writeByte(buf, (byte) 1);
        } else {
            PacketTypes164.writeByte(buf, (byte) ((0 << 5) | 6));
            PacketTypes164.writeByte(buf, (byte) 1);
        }
        PacketTypes164.writeByte(buf, (byte) 127);
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.SET_ENTITY_DATA.getId();
    }
}

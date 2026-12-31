package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import com.github.steveice10.mc.protocol.data.game.entity.metadata.EntityMetadata;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;

/**
 * 多世代 SpawnPlayer（0x14）编码器。
 * 1.0–1.2 的字段头为 int + string + 16 字节，且<strong>没有</strong> metadata 列表；
 * 1.3.1 起才在尾部追加 metadata（空列表 0x7F）。
 */
public class AddPlayerLegacy implements Legacy164OutboundPacket {

    private final boolean hasMetadata;
    private final int entityId;
    private final String username;
    private final int x;
    private final int y;
    private final int z;
    private final byte yaw;
    private final byte pitch;
    private final short heldItem;
    private final EntityMetadata[] metadata;

    public AddPlayerLegacy(boolean metadata, int entityId, String username, int x, int y, int z,
                           byte yaw, byte pitch, short heldItem) {
        this(metadata, entityId, username, x, y, z, yaw, pitch, heldItem, null);
    }

    public AddPlayerLegacy(boolean metadata, int entityId, String username, int x, int y, int z,
                           byte yaw, byte pitch, short heldItem, EntityMetadata[] metadataList) {
        this.hasMetadata = metadata;
        this.entityId = entityId;
        this.username = username;
        this.x = x;
        this.y = y;
        this.z = z;
        this.yaw = yaw;
        this.pitch = pitch;
        this.heldItem = heldItem;
        this.metadata = metadataList == null ? new EntityMetadata[0] : metadataList;
    }

    @Override
    public void write(ByteBuf buf) {
        PacketTypes164.writeInt(buf, this.entityId);
        PacketTypes164.writeString(buf, this.username == null ? "" : this.username, 16);
        PacketTypes164.writeInt(buf, this.x);
        PacketTypes164.writeInt(buf, this.y);
        PacketTypes164.writeInt(buf, this.z);
        PacketTypes164.writeByte(buf, this.yaw);
        PacketTypes164.writeByte(buf, this.pitch);
        PacketTypes164.writeShort(buf, this.heldItem);
        if (this.hasMetadata) {
            // 空 metadata 列表会让 1.6.x 客户端 DataWatcher 返回 null 后 NPE，
            // 至少写一条 index 0 的 byte 标志位。
            final ByteBuf metadataBuf = Unpooled.buffer();
            try {
                EntityMetadata164.writeMetadata(metadataBuf, this.metadata);
                if (metadataBuf.readableBytes() <= 1) {
                    PacketTypes164.writeByte(buf, (byte) 0x00);
                    PacketTypes164.writeByte(buf, (byte) 0x00);
                    PacketTypes164.writeByte(buf, (byte) 127);
                } else {
                    buf.writeBytes(metadataBuf);
                }
            } finally {
                metadataBuf.release();
            }
        }
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.ADD_PLAYER.getId();
    }
}

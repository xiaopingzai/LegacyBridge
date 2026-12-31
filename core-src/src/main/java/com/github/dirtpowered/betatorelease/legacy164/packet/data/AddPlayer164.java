package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/**
 * 1.6.4 下行 ADD_PLAYER（0x14）：其他玩家生成。
 * 线格式（ViaLegacy r1_6_4 核对）：int entityId，string 用户名，
 * int x/y/z(×32)，byte yaw，byte pitch，short 手持物品，metadata 列表（空写 0x7F）。
 */
public class AddPlayer164 implements Legacy164OutboundPacket {

    private final int entityId;
    private final String username;
    private final int x;
    private final int y;
    private final int z;
    private final byte yaw;
    private final byte pitch;
    private final short heldItem;

    public AddPlayer164(int entityId, String username, int x, int y, int z,
                        byte yaw, byte pitch, short heldItem) {
        this.entityId = entityId;
        this.username = username;
        this.x = x;
        this.y = y;
        this.z = z;
        this.yaw = yaw;
        this.pitch = pitch;
        this.heldItem = heldItem;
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
        PacketTypes164.writeByte(buf, (byte) 127); // 空 metadata 列表终止
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.ADD_PLAYER.getId();
    }
}

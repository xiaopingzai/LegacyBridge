package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/**
 * 1.6.4 下行 PLAYER_INFO（0xC9）：玩家列表条目（名称/在线状态/延迟）。
 * 线格式（ViaLegacy r1_6_4 核对）：string 用户名，byte 在线(1/0)，short ping。
 */
public class PlayerInfo164 implements Legacy164OutboundPacket {

    private final String username;
    private final boolean online;
    private final short ping;

    public PlayerInfo164(String username, boolean online, int ping) {
        this.username = username;
        this.online = online;
        this.ping = (short) Math.max(-32768, Math.min(32767, ping));
    }

    @Override
    public void write(ByteBuf buf) {
        PacketTypes164.writeString(buf, this.username == null ? "" : this.username, 16);
        PacketTypes164.writeUnsignedByte(buf, this.online ? 1 : 0);
        PacketTypes164.writeShort(buf, this.ping);
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.PLAYER_INFO.getId();
    }
}

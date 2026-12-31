package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/** 1.6.4 下行 SET_PLAYER_TEAM（0xD1）：队伍名 + 模式 + 按模式附带显示名/前缀/后缀/友伤/成员。 */
public class Team164 implements Legacy164OutboundPacket {

    private final String name;
    private final int mode;
    private final String displayName;
    private final String prefix;
    private final String suffix;
    private final boolean friendlyFire;
    private final String[] players;

    public Team164(String name, int mode, String displayName, String prefix, String suffix,
                   boolean friendlyFire, String[] players) {
        this.name = name;
        this.mode = mode;
        this.displayName = displayName == null ? "" : displayName;
        this.prefix = prefix == null ? "" : prefix;
        this.suffix = suffix == null ? "" : suffix;
        this.friendlyFire = friendlyFire;
        this.players = players == null ? new String[0] : players;
    }

    @Override
    public void write(ByteBuf buf) {
        PacketTypes164.writeString(buf, this.name, 16);
        PacketTypes164.writeByte(buf, (byte) this.mode);
        if (this.mode == 0 || this.mode == 2) {
            PacketTypes164.writeString(buf, this.displayName, 32);
            PacketTypes164.writeString(buf, this.prefix, 16);
            PacketTypes164.writeString(buf, this.suffix, 16);
            PacketTypes164.writeByte(buf, (byte) (this.friendlyFire ? 1 : 0));
        }
        if (this.mode == 0 || this.mode == 3 || this.mode == 4) {
            PacketTypes164.writeShort(buf, (short) this.players.length);
            for (String player : this.players) {
                PacketTypes164.writeString(buf, player, 16);
            }
        }
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.SET_PLAYER_TEAM.getId();
    }
}

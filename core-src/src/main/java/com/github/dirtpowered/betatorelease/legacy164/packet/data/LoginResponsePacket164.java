package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/**
 * 1.6.4 下行 LOGIN（0x01，登录响应）。
 * <p>
 * 字段：实体 id、世界类型、游戏模式、维度、难度、世界高度、最大玩家数。
 * 由后端现代 JoinGame 包翻译得到；世界高度在 1.6.4 固定为 128。
 */
public class LoginResponsePacket164 implements Legacy164OutboundPacket {

    private int entityId;
    private String levelType;
    private byte gameMode;
    private byte dimension;
    private byte difficulty;
    private byte worldHeight;
    private byte maxPlayers;

    public LoginResponsePacket164() {
    }

    public LoginResponsePacket164(int entityId, String levelType, byte gameMode, byte dimension,
                                  byte difficulty, byte worldHeight, byte maxPlayers) {
        this.entityId = entityId;
        this.levelType = levelType;
        this.gameMode = gameMode;
        this.dimension = dimension;
        this.difficulty = difficulty;
        this.worldHeight = worldHeight;
        this.maxPlayers = maxPlayers;
    }

    public static LoginResponsePacket164 read(ByteBuf buf) {
        final LoginResponsePacket164 packet = new LoginResponsePacket164();
        packet.entityId = PacketTypes164.readInt(buf);
        packet.levelType = PacketTypes164.readString(buf);
        packet.gameMode = PacketTypes164.readByte(buf);
        packet.dimension = PacketTypes164.readByte(buf);
        packet.difficulty = PacketTypes164.readByte(buf);
        packet.worldHeight = PacketTypes164.readByte(buf);
        packet.maxPlayers = PacketTypes164.readByte(buf);
        return packet;
    }

    public void write(ByteBuf buf) {
        PacketTypes164.writeInt(buf, this.entityId);
        PacketTypes164.writeString(buf, this.levelType);
        PacketTypes164.writeByte(buf, this.gameMode);
        PacketTypes164.writeByte(buf, this.dimension);
        PacketTypes164.writeByte(buf, this.difficulty);
        PacketTypes164.writeByte(buf, this.worldHeight);
        PacketTypes164.writeByte(buf, this.maxPlayers);
    }

    public int getPacketId() {
        return ClientboundPackets164.LOGIN.getId();
    }

    public int getEntityId() {
        return entityId;
    }

    public String getLevelType() {
        return levelType;
    }

    public byte getGameMode() {
        return gameMode;
    }

    public byte getDimension() {
        return dimension;
    }

    public byte getDifficulty() {
        return difficulty;
    }

    public byte getWorldHeight() {
        return worldHeight;
    }

    public byte getMaxPlayers() {
        return maxPlayers;
    }
}

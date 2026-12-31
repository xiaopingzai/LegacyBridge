package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/**
 * 多世代 Login（0x01，登录响应）编码器。
 * <p>
 * 按 {@code LegacyDialect#loginKind()} 分四种：
 * <ul>
 *   <li>0（1.3+）：int id + string levelType + byte 游戏模式/维度/难度/世界高度/最大玩家</li>
 *   <li>1（1.2.x）：int id + string username + string levelType + int 游戏模式 + int 维度 + 3 byte</li>
 *   <li>2（1.1）：int id + string + 8 字节 + string + 8 字节</li>
 *   <li>3（1.0.x）：int id + string + 16 字节</li>
 * </ul>
 * 后两者的 8/16 字节段含义在现有资料里只给出长度（ViaLegacy 亦按长度跳过），
 * 这里按长度补零，保证客户端解析不错位。
 */
public class LoginLegacy implements Legacy164OutboundPacket {

    private final int kind;
    private final int entityId;
    private final String username;
    private final String levelType;
    private final byte gameMode;
    private final byte dimension;
    private final byte difficulty;
    private final byte worldHeight;
    private final byte maxPlayers;

    public LoginLegacy(int kind, int entityId, String username, String levelType,
                       byte gameMode, byte dimension, byte difficulty, byte worldHeight, byte maxPlayers) {
        this.kind = kind;
        this.entityId = entityId;
        this.username = username == null ? "" : username;
        this.levelType = levelType == null ? "default" : levelType;
        this.gameMode = gameMode;
        this.dimension = dimension;
        this.difficulty = difficulty;
        this.worldHeight = worldHeight;
        this.maxPlayers = maxPlayers;
    }

    @Override
    public void write(ByteBuf buf) {
        PacketTypes164.writeInt(buf, this.entityId);
        switch (this.kind) {
            case 0 -> {
                PacketTypes164.writeString(buf, this.levelType);
                PacketTypes164.writeByte(buf, this.gameMode);
                PacketTypes164.writeByte(buf, this.dimension);
                PacketTypes164.writeByte(buf, this.difficulty);
                PacketTypes164.writeByte(buf, this.worldHeight);
                PacketTypes164.writeByte(buf, this.maxPlayers);
            }
            case 1 -> {
                PacketTypes164.writeString(buf, this.username);
                PacketTypes164.writeString(buf, this.levelType);
                PacketTypes164.writeInt(buf, this.gameMode);
                PacketTypes164.writeInt(buf, this.dimension);
                PacketTypes164.writeByte(buf, this.difficulty);
                PacketTypes164.writeByte(buf, this.worldHeight);
                PacketTypes164.writeByte(buf, this.maxPlayers);
            }
            case 2 -> {
                PacketTypes164.writeString(buf, this.username);
                for (int i = 0; i < 8; i++) {
                    PacketTypes164.writeByte(buf, (byte) 0);
                }
                PacketTypes164.writeString(buf, this.levelType);
                for (int i = 0; i < 8; i++) {
                    PacketTypes164.writeByte(buf, (byte) 0);
                }
            }
            default -> {
                PacketTypes164.writeString(buf, this.levelType);
                for (int i = 0; i < 16; i++) {
                    PacketTypes164.writeByte(buf, (byte) 0);
                }
            }
        }
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.LOGIN.getId();
    }
}

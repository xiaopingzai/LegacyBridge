package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import io.netty.buffer.ByteBuf;
import lombok.Getter;

/**
 * 1.6.4 上行 RESPAWN（0x09）：客户端从死亡界面请求重生。
 * 1.6.4 也常用 CLIENT_COMMAND(0xCD, action=0)，两条路径都接。
 */
@Getter
public class ClientRespawn164 {

    private final int dimension;
    private final int difficulty;
    private final int gameMode;
    private final int worldHeight;
    private final String levelType;

    public ClientRespawn164(int dimension, int difficulty, int gameMode, int worldHeight, String levelType) {
        this.dimension = dimension;
        this.difficulty = difficulty;
        this.gameMode = gameMode;
        this.worldHeight = worldHeight;
        this.levelType = levelType;
    }

    public static ClientRespawn164 read(ByteBuf buf, int protocolVersion) {
        if (protocolVersion <= 22) {
            // b1.8 / 1.0：13 字节定长，没有 levelType 字符串。
            final int dimension = PacketTypes164.readByte(buf);
            final int difficulty = PacketTypes164.readUnsignedByte(buf);
            final int gameMode = PacketTypes164.readUnsignedByte(buf);
            final int worldHeight = PacketTypes164.readShort(buf);
            PacketTypes164.readLong(buf); // mapSeed
            return new ClientRespawn164(dimension, difficulty, gameMode, worldHeight, "");
        }
        if (protocolVersion == 23) {
            // 1.1：仍是 13 字节定长字段（byte/int 混合），但末尾追加了 levelType 字符串。
            final int dimension = PacketTypes164.readByte(buf);
            final int difficulty = PacketTypes164.readUnsignedByte(buf);
            final int gameMode = PacketTypes164.readUnsignedByte(buf);
            final int worldHeight = PacketTypes164.readShort(buf);
            PacketTypes164.readLong(buf); // mapSeed
            final String levelType = PacketTypes164.readString(buf);
            return new ClientRespawn164(dimension, difficulty, gameMode, worldHeight, levelType);
        }
        // 1.2 起：8 字节 + UTF-16 levelType 字符串。
        final int dimension = PacketTypes164.readInt(buf);
        final int difficulty = PacketTypes164.readUnsignedByte(buf);
        final int gameMode = PacketTypes164.readUnsignedByte(buf);
        final int worldHeight = PacketTypes164.readShort(buf);
        final String levelType = PacketTypes164.readString(buf);
        return new ClientRespawn164(dimension, difficulty, gameMode, worldHeight, levelType);
    }

    public static ClientRespawn164 read(ByteBuf buf) {
        return read(buf, 78);
    }
}

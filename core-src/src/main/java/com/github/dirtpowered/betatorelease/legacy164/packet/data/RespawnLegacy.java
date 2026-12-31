package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/**
 * 多世代 Respawn（0x09）编码器。
 * <ul>
 *   <li>kind 0（1.0.x）：13 字节，无 levelType</li>
 *   <li>kind 1（1.1）：13 字节 + string</li>
 *   <li>kind 2（1.2+）：int 维度 + byte 难度 + byte 模式 + short 世界高度 + string</li>
 * </ul>
 */
public class RespawnLegacy implements Legacy164OutboundPacket {

    private final int kind;
    private final byte dimension;
    private final byte difficulty;
    private final byte gameMode;
    private final short worldHeight;
    private final String levelType;

    public RespawnLegacy(int kind, byte dimension, byte difficulty, byte gameMode,
                         short worldHeight, String levelType) {
        this.kind = kind;
        this.dimension = dimension;
        this.difficulty = difficulty;
        this.gameMode = gameMode;
        this.worldHeight = worldHeight;
        this.levelType = levelType == null ? "default" : levelType;
    }

    @Override
    public void write(ByteBuf buf) {
        if (this.kind == 2) {
            PacketTypes164.writeInt(buf, this.dimension);
            PacketTypes164.writeByte(buf, this.difficulty);
            PacketTypes164.writeByte(buf, this.gameMode);
            PacketTypes164.writeShort(buf, this.worldHeight);
            PacketTypes164.writeString(buf, this.levelType);
            return;
        }
        // 1.0/1.1：13 字节段（维度 + 难度 + 模式 + 世界高度 + 5 字节保留）
        PacketTypes164.writeInt(buf, this.dimension);
        PacketTypes164.writeByte(buf, this.difficulty);
        PacketTypes164.writeByte(buf, this.gameMode);
        PacketTypes164.writeShort(buf, this.worldHeight);
        for (int i = 0; i < 5; i++) {
            PacketTypes164.writeByte(buf, (byte) 0);
        }
        if (this.kind == 1) {
            PacketTypes164.writeString(buf, this.levelType);
        }
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.RESPAWN.getId();
    }
}

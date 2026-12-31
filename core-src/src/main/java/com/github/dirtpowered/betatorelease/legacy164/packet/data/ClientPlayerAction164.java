package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import io.netty.buffer.ByteBuf;
import lombok.Getter;

/**
 * 1.3+ 上行 PLAYER_ACTION（0x0E）：状态、方块坐标、面。
 * 1.0–1.2 没有 face 字段。
 */
@Getter
public class ClientPlayerAction164 {

    private final int status;
    private final int x;
    private final int y;
    private final int z;
    private final int face;
    private final boolean hasFace;

    public ClientPlayerAction164(int status, int x, int y, int z, int face, boolean hasFace) {
        this.status = status;
        this.x = x;
        this.y = y;
        this.z = z;
        this.face = face;
        this.hasFace = hasFace;
    }

    public static ClientPlayerAction164 read(ByteBuf buf, boolean hasFace) {
        final int status = PacketTypes164.readUnsignedByte(buf);
        final int x = PacketTypes164.readInt(buf);
        final int y = PacketTypes164.readUnsignedByte(buf);
        final int z = PacketTypes164.readInt(buf);
        final int face = hasFace ? PacketTypes164.readUnsignedByte(buf) : -1;
        return new ClientPlayerAction164(status, x, y, z, face, hasFace);
    }
}

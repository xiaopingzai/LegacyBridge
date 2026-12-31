package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import io.netty.buffer.ByteBuf;
import lombok.Getter;

/** 1.6.4 上行 SIGN_UPDATE（0x82）：int x、short y、int z、4 行文本。 */
@Getter
public class ClientSignUpdate164 {
    private final int x;
    private final int y;
    private final int z;
    private final String[] lines;
    public ClientSignUpdate164(int x, int y, int z, String[] lines) {
        this.x = x; this.y = y; this.z = z; this.lines = lines;
    }
    public static ClientSignUpdate164 read(ByteBuf buf) {
        final int x = PacketTypes164.readInt(buf);
        final int y = PacketTypes164.readShort(buf);
        final int z = PacketTypes164.readInt(buf);
        final String[] lines = new String[4];
        for (int i = 0; i < 4; i++) lines[i] = PacketTypes164.readString(buf);
        return new ClientSignUpdate164(x, y, z, lines);
    }
}

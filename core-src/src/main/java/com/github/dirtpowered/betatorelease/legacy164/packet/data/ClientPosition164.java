package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import io.netty.buffer.ByteBuf;
import lombok.Getter;

/**
 * 1.6.4 上行 MOVE_PLAYER_POS（0x0B）：x/y/stance/z、onGround。
 * stance 为眼睛相对脚底偏移，转发后端时忽略，仅取脚底 y。
 */
@Getter
public class ClientPosition164 {

    private final double x;
    private final double y;
    private final double z;
    private final boolean onGround;

    public ClientPosition164(double x, double y, double z, boolean onGround) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.onGround = onGround;
    }

    public static ClientPosition164 read(ByteBuf buf) {
        final double x = PacketTypes164.readDouble(buf);
        final double y = PacketTypes164.readDouble(buf);
        PacketTypes164.readDouble(buf); // stance，忽略
        final double z = PacketTypes164.readDouble(buf);
        final boolean onGround = PacketTypes164.readByte(buf) != 0;
        return new ClientPosition164(x, y, z, onGround);
    }
}

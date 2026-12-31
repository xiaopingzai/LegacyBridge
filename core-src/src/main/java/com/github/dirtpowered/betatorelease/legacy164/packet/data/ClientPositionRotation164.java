package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import io.netty.buffer.ByteBuf;
import lombok.Getter;

/**
 * 1.6.4 上行 MOVE_PLAYER_POS_ROT（0x0D）：x/y/stance/z、yaw/pitch、onGround。
 * stance 转发后端时忽略。
 */
@Getter
public class ClientPositionRotation164 {

    private final double x;
    private final double y;
    private final double z;
    private final float yaw;
    private final float pitch;
    private final boolean onGround;

    public ClientPositionRotation164(double x, double y, double z,
                                     float yaw, float pitch, boolean onGround) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.yaw = yaw;
        this.pitch = pitch;
        this.onGround = onGround;
    }

    public static ClientPositionRotation164 read(ByteBuf buf) {
        final double x = PacketTypes164.readDouble(buf);
        final double y = PacketTypes164.readDouble(buf);
        PacketTypes164.readDouble(buf); // stance，忽略
        final double z = PacketTypes164.readDouble(buf);
        final float yaw = PacketTypes164.readFloat(buf);
        final float pitch = PacketTypes164.readFloat(buf);
        final boolean onGround = PacketTypes164.readByte(buf) != 0;
        return new ClientPositionRotation164(x, y, z, yaw, pitch, onGround);
    }
}

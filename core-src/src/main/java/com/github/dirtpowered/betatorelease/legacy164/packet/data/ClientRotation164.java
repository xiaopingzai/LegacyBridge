package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import io.netty.buffer.ByteBuf;
import lombok.Getter;

/**
 * 1.6.4 上行 MOVE_PLAYER_ROT（0x0C）：yaw/pitch、onGround。
 */
@Getter
public class ClientRotation164 {

    private final float yaw;
    private final float pitch;
    private final boolean onGround;

    public ClientRotation164(float yaw, float pitch, boolean onGround) {
        this.yaw = yaw;
        this.pitch = pitch;
        this.onGround = onGround;
    }

    public static ClientRotation164 read(ByteBuf buf) {
        final float yaw = PacketTypes164.readFloat(buf);
        final float pitch = PacketTypes164.readFloat(buf);
        final boolean onGround = PacketTypes164.readByte(buf) != 0;
        return new ClientRotation164(yaw, pitch, onGround);
    }
}

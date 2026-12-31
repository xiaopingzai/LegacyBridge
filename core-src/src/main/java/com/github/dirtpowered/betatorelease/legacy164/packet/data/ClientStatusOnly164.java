package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import io.netty.buffer.ByteBuf;
import lombok.Getter;

/**
 * 1.6.4 上行 MOVE_PLAYER_STATUS_ONLY（0x0A）：仅 onGround 标志。
 */
@Getter
public class ClientStatusOnly164 {

    private final boolean onGround;

    public ClientStatusOnly164(boolean onGround) {
        this.onGround = onGround;
    }

    public static ClientStatusOnly164 read(ByteBuf buf) {
        return new ClientStatusOnly164(PacketTypes164.readByte(buf) != 0);
    }
}

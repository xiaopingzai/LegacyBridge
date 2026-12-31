package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import io.netty.buffer.ByteBuf;
import lombok.Getter;

/**
 * 1.6.4 上行 PLAYER_INPUT（0x1B）：骑乘/载具控制。
 * 对应现代 ClientSteerVehiclePacket，字段顺序完全一致。
 */
@Getter
public class ClientPlayerInput164 {

    private final float sideways;
    private final float forward;
    private final boolean jumping;
    private final boolean unmount;

    public ClientPlayerInput164(float sideways, float forward, boolean jumping, boolean unmount) {
        this.sideways = sideways;
        this.forward = forward;
        this.jumping = jumping;
        this.unmount = unmount;
    }

    public static ClientPlayerInput164 read(ByteBuf buf) {
        return new ClientPlayerInput164(PacketTypes164.readFloat(buf), PacketTypes164.readFloat(buf),
                buf.readBoolean(), buf.readBoolean());
    }
}

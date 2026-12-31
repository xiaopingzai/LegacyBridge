package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import io.netty.buffer.ByteBuf;
import lombok.Getter;

/**
 * 1.6.4 上行 SET_CARRIED_ITEM（0x10）：切换手持物品槽位（short）。
 */
@Getter
public class ClientHeldItem164 {

    private final int slot;

    public ClientHeldItem164(int slot) {
        this.slot = slot;
    }

    public static ClientHeldItem164 read(ByteBuf buf) {
        return new ClientHeldItem164(PacketTypes164.readShort(buf));
    }
}

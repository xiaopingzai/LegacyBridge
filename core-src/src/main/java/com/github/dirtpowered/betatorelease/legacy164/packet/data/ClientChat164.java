package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import io.netty.buffer.ByteBuf;
import lombok.Getter;

/**
 * 1.6.4 上行 CHAT（0x03）：聊天字符串。
 */
@Getter
public class ClientChat164 {

    private final String message;

    public ClientChat164(String message) {
        this.message = message;
    }

    public static ClientChat164 read(ByteBuf buf) {
        return new ClientChat164(PacketTypes164.readString(buf));
    }
}

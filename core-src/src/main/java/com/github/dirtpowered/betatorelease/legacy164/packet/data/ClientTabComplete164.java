package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import io.netty.buffer.ByteBuf;

/**
 * 1.6.4 上行 COMMAND_SUGGESTION（0xCB）：只有 1 个 UTF-16BE 字符串，
 * 没有 1.7+ 才出现的 assumeCommand 布尔。
 */
public class ClientTabComplete164 {

    private final String text;

    private ClientTabComplete164(String text) {
        this.text = text;
    }

    public static ClientTabComplete164 read(ByteBuf buf) {
        return new ClientTabComplete164(PacketTypes164.readString(buf));
    }

    public String getText() {
        return this.text;
    }
}

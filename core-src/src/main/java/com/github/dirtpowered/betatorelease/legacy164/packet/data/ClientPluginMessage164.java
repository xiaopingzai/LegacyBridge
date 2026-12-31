package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import io.netty.buffer.ByteBuf;
import lombok.Getter;

/** 1.6.4 上行 CUSTOM_PAYLOAD（0xFA）：channel 字符串、short 长度、字节数组。 */
@Getter
public class ClientPluginMessage164 {
    private final String channel;
    private final byte[] data;
    public ClientPluginMessage164(String channel, byte[] data) { this.channel = channel; this.data = data; }
    public static ClientPluginMessage164 read(ByteBuf buf) {
        final String channel = PacketTypes164.readString(buf);
        final int len = PacketTypes164.readShort(buf);
        final byte[] data = new byte[Math.max(0, len)];
        buf.readBytes(data);
        return new ClientPluginMessage164(channel, data);
    }
}

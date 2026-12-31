package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/** 1.6.4 下行 CUSTOM_PAYLOAD（0xFA）：频道 + short 长度 + 数据。 */
public class PluginMessage164 implements Legacy164OutboundPacket {

    private final String channel;
    private final byte[] data;

    public PluginMessage164(String channel, byte[] data) {
        this.channel = channel;
        this.data = data == null ? new byte[0] : data;
    }

    @Override
    public void write(ByteBuf buf) {
        PacketTypes164.writeString(buf, this.channel, 20);
        // 1.6.4 客户端用 short 读长度并直接 new byte[len]；负长度会抛 NegativeArraySizeException 崩端。
        final int length = Math.min(this.data.length, Short.MAX_VALUE);
        PacketTypes164.writeShort(buf, (short) length);
        buf.writeBytes(this.data, 0, length);
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.CUSTOM_PAYLOAD.getId();
    }
}

package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/**
 * 1.5.0 – 1.5.2 下行 CHAT（0x03）：纯文本 PreNetty 字符串。
 * <p>
 * 1.5.x 客户端聊天是纯文本 + § 颜色码，没有 JSON 文本组件解析；
 * 与 1.6.4 的差异仅在载荷：1.6.4 必须包成 {@code {"text":"..."}}，
 * 1.5.x 直接发原始字符串（否则客户端会把整段 JSON 当正文显示）。
 */
public class ServerChat152 implements Legacy164OutboundPacket {

    private final String message;

    public ServerChat152(String message) {
        this.message = message;
    }

    @Override
    public void write(ByteBuf buf) {
        PacketTypes164.writeString(buf, this.message, 119);
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.CHAT.getId();
    }
}

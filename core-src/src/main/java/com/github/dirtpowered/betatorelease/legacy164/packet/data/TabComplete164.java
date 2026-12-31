package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/**
 * 1.6.4 下行 COMMAND_SUGGESTIONS（0xCB）：1.6 用单字符串、选项间以 \u0000 分隔。
 * <p>
 * 对照 ProtocolSupport v_4_5_6/TabComplete：当请求原文只有 1 个字符（通常是 "/"）时，
 * 每个候选都要补 "/" 前缀，否则客户端把候选插到 "/" 后面会变成 "help" 而不是 "/help"。
 */
public class TabComplete164 implements Legacy164OutboundPacket {

    private final String joined;

    public TabComplete164(String[] matches, boolean prefixSlash) {
        final StringBuilder sb = new StringBuilder();
        if (matches != null) {
            for (String match : matches) {
                if (match == null) {
                    continue;
                }
                if (sb.length() > 0) {
                    sb.append('\u0000');
                }
                if (prefixSlash) {
                    sb.append('/');
                }
                sb.append(match);
            }
        }
        this.joined = sb.toString();
    }

    @Override
    public void write(ByteBuf buf) {
        PacketTypes164.writeString(buf, this.joined);
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.COMMAND_SUGGESTIONS.getId();
    }
}

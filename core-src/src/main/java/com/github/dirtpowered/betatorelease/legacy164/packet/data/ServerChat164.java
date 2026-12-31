package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/**
 * 1.6.4 下行 CHAT（0x03）：单条 PreNetty 字符串（UTF-16BE 短长度前缀）。
 * 超长文本由代理侧按聊天窗口宽度拆成多条下发。
 * <p>
 * 1.6.4 客户端 ChatSerializer 无条件把消息根元素按 JsonObject 反序列化，
 * 裸纯文本/§ 码字符串会被 Gson 解析成 JsonPrimitive 后 cast JsonObject 崩溃；
 * 因此每条文本必须包装成 JSON 文本组件 {@code {"text":"..."}}，§ 颜色码保留在 text 值内。
 */
public class ServerChat164 implements Legacy164OutboundPacket {

    private final String message;

    public ServerChat164(String message) {
        this.message = message;
    }

    /** 前缀 {"text":" 共 9 字符，后缀 "} 共 2 字符，整个 JSON 字符串必须 ≤ 32767。 */
    private static final int JSON_OVERHEAD = 11;
    private static final int BODY_BUDGET = Short.MAX_VALUE - JSON_OVERHEAD;

    private static String escapeJsonBudget(String s, int budget) {
        final StringBuilder sb = new StringBuilder(Math.min(budget, s.length() + 8));
        for (int i = 0; i < s.length(); i++) {
            final char c = s.charAt(i);
            final String escaped;
            switch (c) {
                case '\\' -> escaped = "\\\\";
                case '"' -> escaped = "\\\"";
                case '\n' -> escaped = "\\n";
                case '\r' -> escaped = "\\r";
                case '\t' -> escaped = "\\t";
                default -> escaped = c < 0x20 ? String.format("\\u%04x", (int) c) : null;
            }
            final int cost = escaped != null ? escaped.length() : 1;
            if (sb.length() + cost > budget) {
                break;
            }
            if (escaped != null) {
                sb.append(escaped);
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    @Override
    public void write(ByteBuf buf) {
        final String message = this.message == null ? "" : this.message;
        final String json = "{\"text\":\"" + escapeJsonBudget(message, BODY_BUDGET) + "\"}";
        PacketTypes164.writeString(buf, json);
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.CHAT.getId();
    }
}

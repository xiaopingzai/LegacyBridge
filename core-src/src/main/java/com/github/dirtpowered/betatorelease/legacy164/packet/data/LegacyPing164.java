package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import io.netty.buffer.ByteBuf;

/**
 * 旧版服务器列表探测（0xFE）。
 * <p>
 * 1.4–1.6 的探测是 FE 01 FA &lt;MC|PingHost&gt; ...，包里带协议号；
 * b1.7.3 及更早只有单个 FE，没有负载。这里把负载原样留给会话层判断。
 */
public class LegacyPing164 {

    private final byte[] payload;

    public LegacyPing164(byte[] payload) {
        this.payload = payload;
    }

    public static LegacyPing164 read(ByteBuf buf) {
        final byte[] data = new byte[buf.readableBytes()];
        buf.readBytes(data);
        return new LegacyPing164(data);
    }

    public byte[] getPayload() {
        return this.payload;
    }

    /** 是否 1.4+ 的 FE 01 形态（1.6.4 服务器列表只发 FE 01，也属于现代形态）。 */
    public boolean isModernPing() {
        return this.payload.length >= 1 && this.payload[0] == 0x01;
    }

    /** 从 MC|PingHost 负载里取协议号；取不到返回 -1。 */
    public int protocolVersion() {
        final byte[] needle = {0x00, 0x4D, 0x00, 0x43, 0x00, 0x7C}; // UTF-16BE "MC|"
        for (int i = 0; i + needle.length <= this.payload.length; i++) {
            boolean match = true;
            for (int j = 0; j < needle.length; j++) {
                if (this.payload[i + j] != needle[j]) {
                    match = false;
                    break;
                }
            }
            if (!match) {
                continue;
            }
            // "MC|PingHost" 共 11 个字符 = 22 字节，之后是 short 剩余长度，再 1 字节协议号。
            final int protoIndex = i + 22 + 2;
            if (protoIndex < this.payload.length) {
                return this.payload[protoIndex] & 0xFF;
            }
            return -1;
        }
        return -1;
    }
}

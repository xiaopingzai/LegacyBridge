package com.github.dirtpowered.betatorelease.legacy164.codec;

import io.netty.buffer.ByteBuf;

/**
 * 1.6.4 下行包统一契约：提供包 id 与字段序列化，供 {@link Legacy164Encoder} 统一编码。
 */
public interface Legacy164OutboundPacket {

    /** 包 id（单字节）。 */
    int getPacketId();

    /** 序列化字段体到缓冲区（不含包 id）。 */
    void write(ByteBuf buf);
}

package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import io.netty.buffer.ByteBuf;
import lombok.Getter;

/**
 * 1.6.4 上行 KEEP_ALIVE（0x00）：客户端回显服务端心跳 id。
 */
@Getter
public class ClientKeepAlivePacket164 {

    private final int id;

    public ClientKeepAlivePacket164(int id) {
        this.id = id;
    }

    public static ClientKeepAlivePacket164 read(ByteBuf buf) {
        return new ClientKeepAlivePacket164(PacketTypes164.readInt(buf));
    }
}

package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import io.netty.buffer.ByteBuf;
import lombok.Getter;

/** 1.6.4 上行 CONTAINER_CLOSE（0x65）：byte windowId。 */
@Getter
public class ClientContainerClose164 {
    private final int windowId;
    public ClientContainerClose164(int windowId) { this.windowId = windowId; }
    public static ClientContainerClose164 read(ByteBuf buf) {
        return new ClientContainerClose164(PacketTypes164.readUnsignedByte(buf));
    }
}

package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import io.netty.buffer.ByteBuf;
import lombok.Getter;

/** 1.6.4 上行 CONTAINER_ACK（0x6A）：byte windowId、short actionId、boolean accepted。 */
@Getter
public class ClientConfirmTransaction164 {
    private final int windowId;
    private final int actionId;
    private final boolean accepted;
    public ClientConfirmTransaction164(int windowId, int actionId, boolean accepted) {
        this.windowId = windowId; this.actionId = actionId; this.accepted = accepted;
    }
    public static ClientConfirmTransaction164 read(ByteBuf buf) {
        return new ClientConfirmTransaction164(PacketTypes164.readUnsignedByte(buf),
                PacketTypes164.readShort(buf), PacketTypes164.readByte(buf) != 0);
    }
}

package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import io.netty.buffer.ByteBuf;
import lombok.Getter;

/**
 * 1.6.4 上行 SWING/ANIMATION（0x12）：实体 id（int）、动作（byte）。
 * action=1 为主手挥动；其余动作本轮暂不上译。
 */
@Getter
public class ClientSwing164 {

    private final int entityId;
    private final int action;

    public ClientSwing164(int entityId, int action) {
        this.entityId = entityId;
        this.action = action;
    }

    public static ClientSwing164 read(ByteBuf buf) {
        final int entityId = PacketTypes164.readInt(buf);
        final int action = PacketTypes164.readUnsignedByte(buf);
        return new ClientSwing164(entityId, action);
    }
}

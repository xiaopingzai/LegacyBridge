package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/** 1.6.4 下行 SET_SCORE（0xCF）：条目 + 动作；非删除时附带目标名与分值。 */
public class Score164 implements Legacy164OutboundPacket {

    private final String entry;
    private final int action;
    private final String objective;
    private final int value;

    public Score164(String entry, int action, String objective, int value) {
        this.entry = entry;
        this.action = action;
        this.objective = objective == null ? "" : objective;
        this.value = value;
    }

    @Override
    public void write(ByteBuf buf) {
        PacketTypes164.writeString(buf, this.entry, 16);
        PacketTypes164.writeByte(buf, (byte) this.action);
        if (this.action != 1) {
            PacketTypes164.writeString(buf, this.objective, 16);
            PacketTypes164.writeInt(buf, this.value);
        }
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.SET_SCORE.getId();
    }
}

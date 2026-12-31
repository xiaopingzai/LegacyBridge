package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/** 1.6.4 下行 SET_OBJECTIVE（0xCE）：名字 + 动作；创建/更新时附带显示名（无 1.7 的统计类型字段）。 */
public class Objective164 implements Legacy164OutboundPacket {

    private final String name;
    private final int action;
    private final String displayName;

    public Objective164(String name, int action, String displayName) {
        this.name = name;
        this.action = action;
        this.displayName = displayName == null ? "" : displayName;
    }

    @Override
    public void write(ByteBuf buf) {
        PacketTypes164.writeString(buf, this.name, 16);
        PacketTypes164.writeString(buf, this.action == 1 ? "" : this.displayName, 32);
        PacketTypes164.writeByte(buf, (byte) this.action);
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.SET_OBJECTIVE.getId();
    }
}

package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/**
 * b1.8 下行 SET_EXPERIENCE（0x2B）。
 * <p>
 * b1.8 是唯一使用 byte 经验条的世代：byte 当前经验进度（0–255）、byte 等级、short 总经验。
 * 1.0 起改为 float + short + short（见 {@link SetExperience164}）。
 */
public class SetExperienceByte implements Legacy164OutboundPacket {

    private final int progress;
    private final int level;
    private final short total;

    public SetExperienceByte(int progress, int level, int total) {
        this.progress = Math.max(0, Math.min(255, progress));
        this.level = Math.max(0, Math.min(255, level));
        this.total = (short) Math.max(0, Math.min(Short.MAX_VALUE, total));
    }

    @Override
    public void write(ByteBuf buf) {
        PacketTypes164.writeUnsignedByte(buf, this.progress);
        PacketTypes164.writeUnsignedByte(buf, this.level);
        PacketTypes164.writeShort(buf, this.total);
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.SET_EXPERIENCE.getId();
    }
}

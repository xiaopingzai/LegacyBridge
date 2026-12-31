package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/**
 * 1.6.4 下行 SET_EXPERIENCE（0x2B）：玩家经验条。
 * 线格式：float 经验进度(0..1)，short 等级，short 总经验。
 */
public class SetExperience164 implements Legacy164OutboundPacket {

    private final float experienceBar;
    private final short level;
    private final short totalExperience;

    public SetExperience164(float experienceBar, int level, int totalExperience) {
        this.experienceBar = experienceBar;
        this.level = (short) Math.max(0, Math.min(32767, level));
        this.totalExperience = (short) Math.max(0, Math.min(32767, totalExperience));
    }

    @Override
    public void write(ByteBuf buf) {
        PacketTypes164.writeFloat(buf, this.experienceBar);
        PacketTypes164.writeShort(buf, this.level);
        PacketTypes164.writeShort(buf, this.totalExperience);
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.SET_EXPERIENCE.getId();
    }
}

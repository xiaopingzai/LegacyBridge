package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/**
 * 1.6.4 下行 AWARD_STATS（0xC8）：int 统计项数字 id + int 数值。
 * <p>
 * 1.6.4 的统计是「增量式」的（1.7 才改成整表字符串列表），所以现代 ServerStatisticsPacket
 * 里每一项都要单独发一个 0xC8。1.6.4 客户端只认识自己的数字 id 表（见 legacyId 映射），
 * 1.7+ 才有的统计项直接跳过，客户端统计界面里对应条目保持 0。
 */
public class AwardStats164 implements Legacy164OutboundPacket {

    private final int statId;
    private final int value;
    private final boolean byteValue;

    public AwardStats164(int statId, int value, boolean byteValue) {
        this.statId = statId;
        this.value = value;
        this.byteValue = byteValue;
    }

    /** 枚举名（mc-protocol 1.12 的 GenericStatistic）-> 1.6.4 数字统计 id；未知返回 -1。 */
    public static int legacyId(String constantName) {
        if (constantName == null) {
            return -1;
        }
        switch (constantName) {
            case "TIMES_LEFT_GAME":
                return 1004;
            case "TICKS_PLAYED":
                return 1100;
            case "CENTIMETERS_WALKED":
                return 2000;
            case "CENTIMETERS_SWAM":
                return 2001;
            case "CENTIMETERS_FALLEN":
                return 2002;
            case "CENTIMETERS_CLIMBED":
                return 2003;
            case "CENTIMETERS_FLOWN":
                return 2004;
            case "CENTIMETERS_DOVE":
                return 2005;
            case "CENTIMETERS_TRAVELLED_IN_MINECART":
                return 2006;
            case "CENTIMETERS_TRAVELLED_IN_BOAT":
                return 2007;
            case "CENTIMETERS_RODE_ON_PIG":
                return 2008;
            case "TIMES_JUMPED":
                return 2010;
            case "TIMES_DROPPED_ITEMS":
                return 2011;
            case "DAMAGE_DEALT":
                return 2020;
            case "DAMAGE_TAKEN":
                return 2021;
            case "DEATHS":
                return 2022;
            case "MOB_KILLS":
                return 2023;
            case "PLAYERS_KILLED":
                return 2024;
            case "FISH_CAUGHT":
                return 2025;
            default:
                return -1;
        }
    }

    @Override
    public void write(ByteBuf buf) {
        PacketTypes164.writeInt(buf, this.statId);
        if (this.byteValue) {
            PacketTypes164.writeByte(buf, (byte) Math.max(0, Math.min(127, this.value)));
        } else {
            PacketTypes164.writeInt(buf, this.value);
        }
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.AWARD_STATS.getId();
    }
}

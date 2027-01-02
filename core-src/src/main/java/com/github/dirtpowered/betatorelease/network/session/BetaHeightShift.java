package com.github.dirtpowered.betatorelease.network.session;

import com.github.dirtpowered.betaprotocollib.model.Packet;
import com.github.dirtpowered.betaprotocollib.packet.Version_B1_7.data.*;

/**
 * b1.7.3 / Alpha 1.2.6 老 Beta 协议链的 128 格高度垂直分窗。
 * <p>
 * 1.18+ 核心经 ViaBackwards 负层补丁后，raw 坐标 = 服务端 y + 64（rawshift=64）；
 * b1.7.3 客户端只有 0–127 层，因此每个会话维护一个窗口底边 base（raw 坐标，32 的倍数）：
 * 客户端显示 y = rawY - base。base=0 可显示服务端 -64..63（含 0 层以下），
 * base 上滚可显示更高层。主世界/下界末地共用方案，1.17 及以下 rawshift=0 时 base 默认 0。
 */
public final class BetaHeightShift {
    /** 1.18+ 主世界 raw 偏移（1.17 及以下为 0）。 */
    public static final int RAW_SHIFT = Integer.getInteger("legacybridge.rawshift", 0);
    /** 默认窗口底边（raw 坐标）；1.18+ 时 base=64 对应显示服务端 0 层。 */
    public static final int DEFAULT_BASE = RAW_SHIFT;
    public static final int WINDOW_STEP = 32;
    public static final int LOW_MARGIN = 24;
    public static final int HIGH_MARGIN = 88;
    public static final int MAX_BASE = 128; // 源 Column 固定 16 区段(raw 0..255)，窗口底边最高 128

    private BetaHeightShift() {
    }

    /** 根据玩家 rawY 计算窗口底边（raw 坐标，32 的倍数）。 */
    public static int desiredBase(int currentBase, double rawY) {
        // 基准窗口：raw 坐标 [RAW_SHIFT, RAW_SHIFT+127] 精确保留原版显示坐标
        // （1.18+ 即服务端 y 0..127 原样显示；1.17 及以下为 raw 0..127）。
        if (rawY < RAW_SHIFT) return 0; // 进入 0 层以下/负 raw 区，降到地面窗口显示负层
        if (rawY <= RAW_SHIFT + 127) return RAW_SHIFT;
        // 超出基准窗口顶部后按 32 格步长上滚分窗。
        int span = (int) Math.ceil((rawY - (RAW_SHIFT + 127)) / (double) WINDOW_STEP);
        int base = RAW_SHIFT + span * WINDOW_STEP;
        return Math.min(MAX_BASE, base);
    }

    /**
     * 老客户端的世界只有 y 0..127。显示坐标落在这个范围外的生物 / 载具 / 玩家别下发：
     * Alpha 1.2.6 会把负的 y 绕到天上画出来（实测服务端 y=−40 的僵尸显示成“天上的僵尸”）。
     */
    private static boolean inWindow(int fixedY) {
        return fixedY >= 0 && fixedY <= 127 * 32;
    }

    /** 下行：raw 坐标 → 老 Beta 客户端显示坐标（y - base）。 */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static Packet<?> toClient(Packet<?> packet, int base) {
        final int fixed = base;
        // 实体包在这条协议链里有两种坐标（都是 1/32 格定点数，×32）：
        //  · 被 1.17→1.16.4 补丁平移过的（ADD_ENTITY → VehicleSpawn / Thunderbolt，ADD_PLAYER → NamedEntitySpawn）：
        //    raw = 服务端 y + RAW_SHIFT，显示 = raw − base（和区块 / 玩家位置同一套）。
        //  · 没被平移的（ADD_MOB → MobSpawn，TELEPORT_ENTITY → EntityTeleport）：raw = 服务端 y，
        //    显示 = raw − (base − RAW_SHIFT)。
        final int shiftedDelta = fixed * 32;
        final int unshiftedDelta = (fixed - RAW_SHIFT) * 32;
        if (shiftedDelta == 0 && unshiftedDelta == 0) return packet;
        if (packet instanceof V1_7_3PlayerLookMovePacketData p) {
            p.setY(p.getY() - base);
            p.setStance(p.getStance() - base);
        } else if (packet instanceof V1_7_3PlayerPositionPacketData p) {
            p.setY(p.getY() - base);
            p.setStance(p.getStance() - base);
        } else if (packet instanceof V1_7_3NamedEntitySpawnPacketData p) {
            p.setY(p.getY() - shiftedDelta);
            return inWindow(p.getY()) ? packet : null;
        } else if (packet instanceof V1_7_3MobSpawnPacketData p) {
            p.setY(p.getY() - unshiftedDelta);
            return inWindow(p.getY()) ? packet : null;
        } else if (packet instanceof V1_7_3VehicleSpawnPacketData p) {
            p.setY(p.getY() - shiftedDelta);
            return inWindow(p.getY()) ? packet : null;
        } else if (packet instanceof V1_7_3EntityTeleportPacketData p) {
            // 实体传送也被 1.17→1.16.4 补丁 +64 平移过（实测：船的 EntityTeleport c=4021=125.66 → 服务端 y 61.66+64），
            // 之前按“未平移”算导致客户端把船一路传送到 125 格天上。现在按平移类减 base×32。
            p.setY(p.getY() - shiftedDelta);
            return inWindow(p.getY()) ? packet : null;
        } else if (packet instanceof V1_7_3ThunderboltPacketData p) {
            p.setY(p.getY() - shiftedDelta);
        } else if (packet instanceof V1_7_3PaintingPacketData p) {
            p.setY(p.getY() - base);
        } else if (packet instanceof V1_7_3BlockChangePacketData p) {
            p.setYPosition(p.getYPosition() - base);
        } else if (packet instanceof V1_7_3UpdateSignPacketData p) {
            p.setY(p.getY() - base);
        } else if (packet instanceof V1_7_3SoundEffectPacketData p) {
            p.setY(p.getY() - base);
        } else if (packet instanceof V1_7_3PlayNoteblockPacketData p) {
            p.setY(p.getY() - base);
        } else if (packet instanceof V1_7_3ExplosionPacketData p) {
            p.setY(p.getY() - base);
        } else if (packet instanceof V1_7_3SpawnPositionPacketData p) {
            p.setY(p.getY() - base);
        } else if (packet instanceof V1_7_3SleepPacketData p) {
            p.setY(p.getY() - base);
        }
        return packet;
    }

    /** 上行：老 Beta 客户端显示坐标 → raw 坐标（y + base）。 */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static Packet<?> toServer(Packet<?> packet, int base) {
        if (base == 0) return packet;
        if (packet instanceof V1_7_3PlayerLookMovePacketData p) {
            p.setY(p.getY() + base);
            p.setStance(p.getStance() + base);
        } else if (packet instanceof V1_7_3PlayerPositionPacketData p) {
            p.setY(p.getY() + base);
            p.setStance(p.getStance() + base);
        }
        return packet;
    }
}

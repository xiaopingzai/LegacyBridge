package com.github.dirtpowered.betatorelease.legacy164;

/**
 * 老客户端（b1.7.3–1.6.4）世界高度固定 0–127，而 1.18+ 核心的世界是 -64–319。
 * <p>
 * ViaProxy 把新区块压进 0–255 的老坐标空间时，整列已经上移 64 格（y_server + 64）。
 * 之前我们只搬方块、不搬坐标：玩家实际站在 y=-59，客户端显示 -59（世界之外）→ 什么都画不出来。
 * 这里统一给所有「带 y 的包」加同一个偏移，让玩家/实体/方块在同一套坐标里对齐。
 * <p>
 * 偏移量由启动参数 -Dlegacybridge.yoffset=N 传入（插件按核心版本自动算：1.18+ → 64，其余 0）。
 */
public final class WorldShift {

    /** 主世界偏移（1.18+ 自动 64）。下界/末地世界高度仍是 256，偏移为 0。 */
    public static final int Y = Integer.getInteger("legacybridge.yoffset", 0);

    private WorldShift() {
    }

    /** 服务端 y（方块/实体双精度）→ 下发给老客户端的 y。 */
    public static double y(double serverY) {
        return serverY + Y;
    }

    /** 服务端 y（方块整数）→ 下发给老客户端的 y。 */
    public static int y(int serverY) {
        return serverY + Y;
    }

    /** 已换算成 1/32 定点数的服务端 y → 客户端定点数。 */
    public static int fixed(int serverAbsY) {
        return serverAbsY + Y * 32;
    }

    /** 老客户端上报的 y → 服务端 y。 */
    public static double in(double clientY) {
        return clientY - Y;
    }
}
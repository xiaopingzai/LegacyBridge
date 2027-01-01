package com.github.dirtpowered.betatorelease.legacy164;

/**
 * 把 1.7.2 之后（64 基色）的现代地图颜色字节换算成 1.6.4 客户端认识的颜色字节。
 *
 * <p>1.6.4 客户端的调色板只有 14 个基色（0 = 透明，1..13 有颜色），颜色字节 = 基色 &lt;&lt; 2 | 明暗（0..3）。
 * 现代服务端发来的字节里基色可能是 14..61，1.6.4 客户端按 by2 / 4 去查只有 16 格的调色板数组，
 * 基色 14、15 是 null（空指针崩溃），16 以上直接数组越界。
 * 这里把 14..61 按色相/明度归到 1..13 的基色，明暗位原样保留；不存在的 62、63 归为透明。
 */
public final class MapColorRemap {

    /** 现代基色 0..63 -> 1.6.4 基色 0..13（0 = 透明）。 */
    private static final byte[] BASE = {
            0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13,
            8,  // 14 QUARTZ 石英白 -> 雪白
            10, // 15 ORANGE -> 泥土橙
            5,  // 16 MAGENTA -> 冰蓝淡紫
            5,  // 17 LIGHT_BLUE -> 冰蓝
            2,  // 18 YELLOW -> 沙黄
            1,  // 19 LIGHT_GREEN -> 草绿
            5,  // 20 PINK -> 冰蓝淡粉
            11, // 21 GRAY -> 深灰
            3,  // 22 LIGHT_GRAY -> 灰
            9,  // 23 CYAN -> 陶瓦蓝灰
            5,  // 24 PURPLE -> 冰蓝淡紫
            12, // 25 BLUE -> 水蓝
            13, // 26 BROWN -> 木头棕
            7,  // 27 GREEN -> 植物深绿
            4,  // 28 RED -> 火红
            11, // 29 BLACK -> 深灰
            2,  // 30 GOLD -> 沙黄
            9,  // 31 DIAMOND -> 陶瓦蓝灰
            12, // 32 LAPIS -> 水蓝
            1,  // 33 EMERALD -> 草绿
            13, // 34 PODZOL -> 木头棕
            4,  // 35 NETHER -> 火红
            2,  // 36 TERRACOTTA_WHITE -> 沙黄
            10, // 37 TERRACOTTA_ORANGE -> 泥土橙
            5,  // 38 TERRACOTTA_MAGENTA -> 冰蓝淡紫
            3,  // 39 TERRACOTTA_LIGHT_BLUE -> 灰
            10, // 40 TERRACOTTA_YELLOW -> 泥土橙
            7,  // 41 TERRACOTTA_LIGHT_GREEN -> 植物深绿
            4,  // 42 TERRACOTTA_PINK -> 火红
            11, // 43 TERRACOTTA_GRAY -> 深灰
            3,  // 44 TERRACOTTA_LIGHT_GRAY -> 灰
            11, // 45 TERRACOTTA_CYAN -> 深灰
            5,  // 46 TERRACOTTA_PURPLE -> 冰蓝淡紫
            11, // 47 TERRACOTTA_BLUE -> 深灰
            13, // 48 TERRACOTTA_BROWN -> 木头棕
            2,  // 49 TERRACOTTA_GREEN -> 沙黄
            4,  // 50 TERRACOTTA_RED -> 火红
            11, // 51 TERRACOTTA_BLACK -> 深灰
            4,  // 52 CRIMSON_NYLIUM -> 火红
            5,  // 53 CRIMSON_STEM -> 冰蓝淡紫
            4,  // 54 CRIMSON_HYPHAE -> 火红
            9,  // 55 WARPED_NYLIUM -> 陶瓦蓝灰
            9,  // 56 WARPED_STEM -> 陶瓦蓝灰
            5,  // 57 WARPED_HYPHAE -> 冰蓝淡紫
            7,  // 58 WARPED_WART_BLOCK -> 植物深绿
            11, // 59 DEEPSLATE -> 深灰
            10, // 60 RAW_IRON -> 泥土橙
            3,  // 61 GLOW_LICHEN -> 灰
            0, 0
    };

    private MapColorRemap() {
    }

    public static byte remap(byte modern) {
        return remap(modern & 0xFF);
    }

    /** @param modern 现代地图颜色字节（0..255，基色 = 值 &gt;&gt; 2，明暗 = 值 &amp; 3） */
    public static byte remap(int modern) {
        int color = modern & 0xFF;
        int legacyBase = BASE[color >> 2];
        if (legacyBase == 0) {
            return 0;
        }
        return (byte) ((legacyBase << 2) | (color & 3));
    }
}

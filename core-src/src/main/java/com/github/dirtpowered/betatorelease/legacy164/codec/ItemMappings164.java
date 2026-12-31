package com.github.dirtpowered.betatorelease.legacy164.codec;

import com.github.dirtpowered.betatorelease.Main;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * 现代（1.12 协议）物品 id → PreNetty release 物品 id。
 * <p>
 * 1.8/1.12 与 1.6.4 的物品数字 id 在常见物品上是一致的（两者都沿用 1.6 的编号），
 * 差异来自 1.9 之后新增的物品：它们在 1.12 里占用 1.6.4 不存在的 id，直落会让老客户端
 * 显示成完全不同的物品。因此这里以"1.6.4 是否存在该 id"为白名单：
 * 存在的直接透传，不存在的回退到安全占位。
 */
public final class ItemMappings164 {

    private static final Map<Integer, Integer> MODERN_TO_LEGACY = new HashMap<>();

    /** 1.6.4 不认识的现代物品回退：方块类回退石头，物品类回退纸（不影响战斗数值）。 */
    private static final int FALLBACK_BLOCK = 1;
    private static final int FALLBACK_ITEM = 339;

    static {
        try (InputStream in = ItemMappings164.class.getResourceAsStream("/itemmap164.json")) {
            if (in == null) {
                Main.LOGGER.warn("[1.6.4] itemmap164.json 未找到，物品将按现代 id 直落");
            } else {
                final com.google.gson.Gson gson = new com.google.gson.Gson();
                final com.google.gson.JsonObject obj = gson.fromJson(
                        new InputStreamReader(in, StandardCharsets.UTF_8), com.google.gson.JsonObject.class);
                for (Map.Entry<String, com.google.gson.JsonElement> e : obj.entrySet()) {
                    MODERN_TO_LEGACY.put(Integer.parseInt(e.getKey()), e.getValue().getAsInt());
                }
                applyBlockOverrides();
                Main.LOGGER.debug("[1.6.4] 已加载物品映射 {} 条", MODERN_TO_LEGACY.size());
            }
        } catch (Exception e) {
            Main.LOGGER.error("[1.6.4] 物品映射加载失败", e);
        }
    }

    private ItemMappings164() {
    }

    /**
     * @return 1.6.4 可用 id；现代 id 在 1.6.4 不存在时返回回退占位
     */
    public static int map(int modernId) {
        final Integer mapped = MODERN_TO_LEGACY.get(modernId);
        if (mapped != null && isLegacyItemId(mapped)) {
            return mapped;
        }
        return modernId > 0 && modernId < 256 ? FALLBACK_BLOCK : FALLBACK_ITEM;
    }

    /**
     * 1.6.4 客户端 itemsList / blocksList 里真实存在的 id（从 1.6.4 客户端 dump 得到）：
     * 方块 1–159、170–173；物品 1–159、170–173、256–408、417–421、2256–2267。
     * 160–169（染色玻璃板、1.7 原木）、174–197（1.7/1.8 方块）、409–416、422 以上
     * 在 1.6.4 里对应下标是 null，渲染掉落物时客户端会直接 NPE 崩端，必须回退。
     */
    public static boolean isLegacyItemId(int legacyId) {
        if (legacyId >= 1 && legacyId <= 159) {
            return true;
        }
        if (legacyId >= 170 && legacyId <= 173) {
            return true;
        }
        if (legacyId >= 256 && legacyId <= 408) {
            return true;
        }
        if (legacyId >= 417 && legacyId <= 421) {
            return true;
        }
        return legacyId >= 2256 && legacyId <= 2267;
    }

    /** 1.7/1.8/1.9–1.12 新增方块与物品在 1.6.4 的近似替身，与 itemmap164.json 保持一致。 */
    private static void applyBlockOverrides() {
        put(160, 102); // 染色玻璃板 → 玻璃板
        put(161, 18);  // 金合欢/深色橡木树叶 → 橡木/云杉树叶
        put(162, 17);  // 金合欢/深色橡木原木 → 橡木/云杉原木
        put(163, 53);  // 金合欢楼梯 → 木楼梯
        put(164, 53);  // 深色橡木楼梯 → 木楼梯
        put(165, 95);  // 粘液块 → 黄绿色染色玻璃
        put(166, 339); // 屏障 → 纸（物品形态不可见）
        put(167, 96);  // 铁活板门 → 木活板门
        put(168, 98);  // 海晶石 → 石砖
        put(169, 89);  // 海晶灯 → 萤石
        put(174, 79);  // 浮冰 → 冰
        put(175, 31);  // 大型花 → 草丛（meta 由 mapData 规范化）
        put(176, 339); // 旗帜方块物品 → 纸
        put(177, 339);
        put(178, 151);
        put(179, 24);
        put(180, 128);
        put(181, 43);
        put(182, 44);
        put(183, 107); put(184, 107); put(185, 107); put(186, 107); put(187, 107);
        put(188, 85); put(189, 85); put(190, 85); put(191, 85); put(192, 85);
        put(193, 64); put(194, 64); put(195, 64); put(196, 64); put(197, 64);
        put(198, 50);  // 末地烛 → 火把
        put(199, 121); put(200, 121); put(201, 155); put(202, 155); put(203, 156);
        put(204, 43); put(205, 44); put(206, 121); put(207, 59); put(208, 2);
        put(209, 339); // 末地折跃门 → 纸
        put(210, 137); put(211, 137); put(212, 79); put(213, 87); put(214, 88);
        put(215, 112); put(216, 155); put(217, 339); put(218, 23);
        for (int id = 219; id <= 234; id++) put(id, 54); // 潜影盒 → 箱子（低版本按箱子界面打开，详见 OpenWindowLegacy）
        for (int id = 235; id <= 250; id++) put(id, 159); // 带釉陶瓦 → 染色粘土
        put(251, 159); // 混凝土 → 染色粘土
        put(252, 35);  // 混凝土粉末 → 羊毛
        put(255, 137); // 结构方块 → 命令方块
        // 1.9–1.12 新增物品（409 起为 VERSION_1_8 后新增的真实 item id）
        put(409, 339); // 海晶碎片 → 纸
        put(410, 348); // 海晶砂粒 → 萤石粉
        put(411, 365); // 生兔肉 → 生鸡肉
        put(412, 366); // 熟兔肉 → 熟鸡肉
        put(413, 282); // 兔肉煲 → 蘑菇煲
        put(414, 339); // 兔脚 → 纸
        put(415, 334); // 兔皮 → 皮革
        put(416, 339); // 盔甲架 → 纸
        put(422, 328); // 命令方块矿车 → 矿车
        put(423, 363); // 生羊肉 → 生牛肉
        put(424, 364); // 熟羊肉 → 熟牛肉
        put(425, 171); // 旗帜 → 地毯（mapData 保留颜色 meta）
        put(426, 399); // 末影水晶 → 下界之星
        put(427, 324); put(428, 324); put(429, 324); put(430, 324); put(431, 324); // 各木门物品 → 木门
        put(432, 322); // 紫颂果 → 金苹果
        put(433, 393); // 爆裂紫颂果 → 烤马铃薯
        put(434, 391); // 甜菜根 → 胡萝卜
        put(435, 295); // 甜菜种子 → 小麦种子
        put(436, 282); // 甜菜汤 → 蘑菇煲
        put(437, 339); // 龙息 → 纸
        put(438, 373); // 喷溅药水 → 药水（丢失喷溅形态）
        put(439, 262); // 光灵箭 → 箭
        put(440, 262); // 药水箭 → 箭
        put(441, 373); // 滞留药水 → 药水
        put(442, 339); // 盾牌 → 纸
        put(443, 339); // 鞘翅 → 纸
        put(444, 333); put(445, 333); put(446, 333); put(447, 333); put(448, 333); // 各木船 → 船
        put(449, 322); // 不死图腾 → 金苹果
        put(450, 368); // 潜影壳 → 末影珍珠
        put(452, 371); // 铁粒 → 金粒
        put(453, 387); // 知识之书 → 成书
    }

    private static void put(int modern, int legacy) {
        MODERN_TO_LEGACY.put(modern, legacy);
    }

    public static boolean known(int modernId) {
        return MODERN_TO_LEGACY.containsKey(modernId);
    }

    /** 1.6.4 生成蛋合法 meta 白名单；高版本新增生物生成蛋回退为猪。 */
    private static int normalizeSpawnEgg164(int meta) {
        switch (meta) {
            case 50: case 51: case 52: case 54: case 55: case 56: case 57: case 58:
            case 59: case 60: case 61: case 62: case 65: case 66:
            case 90: case 91: case 92: case 93: case 94: case 95: case 96: case 97:
            case 98: case 99: case 100: case 120:
                return meta;
            default:
                return 90; // 猪生成蛋
        }
    }

    /**
     * 映射后的物品 meta（damage）。高版本方块被替换成 1.6.4 替身方块时，原来的 meta 不能原样保留：
     * 例如 double_plant(175:3) → 草丛(31)，若 meta 仍为 3 会超出 ItemTallGrass 的图标范围；
     * 这里复用方块映射的结果，在目标 id 一致时采用其规范化 meta，否则归零。
     */
    public static int mapData(int modernId, int mappedId, int modernData) {
        // 这几项是 <256 的旧编号物品，必须排在方块映射之前，否则 spawn egg 的高位 meta 会被 &0xF 截断。
        if (modernId == 383) {
            return normalizeSpawnEgg164(modernData);
        }
        if (modernId == 397) {
            // 1.6.4 只有骷髅/凋灵/僵尸/玩家/苦力怕 5 种头颅，1.12 的龙首 meta=5 降成苦力怕
            return modernData >= 0 && modernData <= 4 ? modernData : 4;
        }
        if (modernId == 175) {
            // 大型花物品没有 1.6.4 对应物品，统一显示为草丛图标（meta 1），避免变成枯灌木
            return 1;
        }
        if (modernId < 0 || modernId >= 256) {
            // 高版本物品 id 超过 256，不能走方块映射，只对形态发生变化或存在越界风险的物品做安全规范化。
            if (modernId == 425) {
                return modernData & 0xF; // 旗帜 16 色 → 地毯 16 色
            }
            if (modernId == 438 || modernId == 441) {
                return modernData & 0x3FFF; // 喷溅/滞留药水 → 1.6.4 药水 meta 范围
            }
            return modernData;
        }
        if (mappedId >= 256) {
            return 0;
        }
        final com.github.dirtpowered.betatorelease.data.remap.BlockMappings.RemappedBlock block =
                com.github.dirtpowered.betatorelease.data.remap.BlockMappings.getRemappedBlock164(modernId, modernData);
        if (block.blockId() == mappedId) {
            return block.blockData();
        }
        return mappedId == modernId ? (modernData & 0xF) : 0;
    }
}

package com.github.dirtpowered.betatorelease.data.utils;

import com.github.steveice10.mc.protocol.data.game.entity.type.MobType;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * 旧客户端头顶显示的生物名称。
 *
 * <p>1.6.4 的实体 metadata 只有“自定义名称”字符串，没有现代版本的翻译键。
 * 因此这里按客户端上报的 locale，把 MobType 转成对应语言的纯文本名称，
 * 再由 NameTagLegacy 写入旧版 DataWatcher：1.6.x 用 index 10/11，
 * 1.0–1.5 用 index 5/6。</p>
 */
public final class MobNames {

    private static final Map<String, String> ZH_CN = new HashMap<>();
    private static final Map<String, String> EN_US = new HashMap<>();
    private static final Map<String, String> EN_GB = new HashMap<>();

    static {
        // 中文使用现代版本官方译名（僵尸猪灵、潜影贝、流浪者等）。
        put(ZH_CN, "CREEPER", "苦力怕");
        put(ZH_CN, "SKELETON", "骷髅");
        put(ZH_CN, "STRAY", "流浪者");
        put(ZH_CN, "WITHER_SKELETON", "凋灵骷髅");
        put(ZH_CN, "SPIDER", "蜘蛛");
        put(ZH_CN, "GIANT_ZOMBIE", "巨人");
        put(ZH_CN, "ZOMBIE", "僵尸");
        put(ZH_CN, "HUSK", "尸壳");
        put(ZH_CN, "ZOMBIE_VILLAGER", "僵尸村民");
        put(ZH_CN, "SLIME", "史莱姆");
        put(ZH_CN, "SHULKER", "潜影贝");
        put(ZH_CN, "GHAST", "恶魂");
        put(ZH_CN, "ZOMBIE_PIGMAN", "僵尸猪灵");
        put(ZH_CN, "ENDERMAN", "末影人");
        put(ZH_CN, "CAVE_SPIDER", "洞穴蜘蛛");
        put(ZH_CN, "SILVERFISH", "蠹虫");
        put(ZH_CN, "ENDERMITE", "末影螨");
        put(ZH_CN, "BLAZE", "烈焰人");
        put(ZH_CN, "MAGMA_CUBE", "岩浆怪");
        put(ZH_CN, "ENDER_DRAGON", "末影龙");
        put(ZH_CN, "WITHER", "凋灵");
        put(ZH_CN, "BAT", "蝙蝠");
        put(ZH_CN, "WITCH", "女巫");
        put(ZH_CN, "PIG", "猪");
        put(ZH_CN, "SHEEP", "羊");
        put(ZH_CN, "COW", "牛");
        put(ZH_CN, "POLAR_BEAR", "北极熊");
        put(ZH_CN, "CHICKEN", "鸡");
        put(ZH_CN, "RABBIT", "兔子");
        put(ZH_CN, "PARROT", "鹦鹉");
        put(ZH_CN, "SQUID", "鱿鱼");
        put(ZH_CN, "GUARDIAN", "守卫者");
        put(ZH_CN, "ELDER_GUARDIAN", "远古守卫者");
        put(ZH_CN, "WOLF", "狼");
        put(ZH_CN, "MOOSHROOM", "哞菇");
        put(ZH_CN, "SNOWMAN", "雪傀儡");
        put(ZH_CN, "OCELOT", "豹猫");
        put(ZH_CN, "IRON_GOLEM", "铁傀儡");
        put(ZH_CN, "ARMOR_STAND", "盔甲架");
        put(ZH_CN, "HORSE", "马");
        put(ZH_CN, "DONKEY", "驴");
        put(ZH_CN, "MULE", "骡");
        put(ZH_CN, "SKELETON_HORSE", "骷髅马");
        put(ZH_CN, "ZOMBIE_HORSE", "僵尸马");
        put(ZH_CN, "LLAMA", "羊驼");
        put(ZH_CN, "VILLAGER", "村民");
        put(ZH_CN, "EVOCATION_ILLAGER", "唤魔者");
        put(ZH_CN, "VINDICATION_ILLAGER", "卫道士");
        put(ZH_CN, "ILLUSION_ILLAGER", "幻术师");
        put(ZH_CN, "VEX", "恼鬼");

        put(EN_US, "CREEPER", "Creeper");
        put(EN_US, "SKELETON", "Skeleton");
        put(EN_US, "STRAY", "Stray");
        put(EN_US, "WITHER_SKELETON", "Wither Skeleton");
        put(EN_US, "SPIDER", "Spider");
        put(EN_US, "GIANT_ZOMBIE", "Giant");
        put(EN_US, "ZOMBIE", "Zombie");
        put(EN_US, "HUSK", "Husk");
        put(EN_US, "ZOMBIE_VILLAGER", "Zombie Villager");
        put(EN_US, "SLIME", "Slime");
        put(EN_US, "SHULKER", "Shulker");
        put(EN_US, "GHAST", "Ghast");
        put(EN_US, "ZOMBIE_PIGMAN", "Zombified Piglin");
        put(EN_US, "ENDERMAN", "Enderman");
        put(EN_US, "CAVE_SPIDER", "Cave Spider");
        put(EN_US, "SILVERFISH", "Silverfish");
        put(EN_US, "ENDERMITE", "Endermite");
        put(EN_US, "BLAZE", "Blaze");
        put(EN_US, "MAGMA_CUBE", "Magma Cube");
        put(EN_US, "ENDER_DRAGON", "Ender Dragon");
        put(EN_US, "WITHER", "Wither");
        put(EN_US, "BAT", "Bat");
        put(EN_US, "WITCH", "Witch");
        put(EN_US, "PIG", "Pig");
        put(EN_US, "SHEEP", "Sheep");
        put(EN_US, "COW", "Cow");
        put(EN_US, "POLAR_BEAR", "Polar Bear");
        put(EN_US, "CHICKEN", "Chicken");
        put(EN_US, "RABBIT", "Rabbit");
        put(EN_US, "PARROT", "Parrot");
        put(EN_US, "SQUID", "Squid");
        put(EN_US, "GUARDIAN", "Guardian");
        put(EN_US, "ELDER_GUARDIAN", "Elder Guardian");
        put(EN_US, "WOLF", "Wolf");
        put(EN_US, "MOOSHROOM", "Mooshroom");
        put(EN_US, "SNOWMAN", "Snow Golem");
        put(EN_US, "OCELOT", "Ocelot");
        put(EN_US, "IRON_GOLEM", "Iron Golem");
        put(EN_US, "ARMOR_STAND", "Armor Stand");
        put(EN_US, "HORSE", "Horse");
        put(EN_US, "DONKEY", "Donkey");
        put(EN_US, "MULE", "Mule");
        put(EN_US, "SKELETON_HORSE", "Skeleton Horse");
        put(EN_US, "ZOMBIE_HORSE", "Zombie Horse");
        put(EN_US, "LLAMA", "Llama");
        put(EN_US, "VILLAGER", "Villager");
        put(EN_US, "EVOCATION_ILLAGER", "Evoker");
        put(EN_US, "VINDICATION_ILLAGER", "Vindicator");
        put(EN_US, "ILLUSION_ILLAGER", "Illusioner");
        put(EN_US, "VEX", "Vex");

        // 英式英文只覆盖有拼写差异的名称，其余回退 en_US。
        EN_GB.putAll(EN_US);
        put(EN_GB, "ARMOR_STAND", "Armour Stand");
    }

    private MobNames() {
    }

    private static void put(Map<String, String> map, String key, String value) {
        map.put(key, value);
    }

    /** 统一把 zh_CN / zh-CN / en_GB / en_gb 归一化。 */
    public static String normalizeLocale(String locale) {
        if (locale == null || locale.trim().isEmpty()) {
            return "zh_CN";
        }
        final String value = locale.trim().toLowerCase(Locale.ROOT).replace('-', '_');
        if (value.startsWith("zh")) {
            return "zh_CN";
        }
        if (value.equals("en_gb") || value.startsWith("en_gb_")) {
            return "en_GB";
        }
        return "en_US";
    }

    /**
     * 只有客户端版本本身没有的生物才需要头顶名称。
     * 原生生物不显示名称，避免猪、僵尸、末影人这些老版本生物也顶着名字。
     */
    public static boolean needsLabel(MobType type, int protocolVersion) {
        if (type == null) {
            return false;
        }
        return protocolVersion < introducedAt(type);
    }

    /** 生物首次出现的客户端协议号；1.8 以后统一用 999 表示老客户端都没有。 */
    private static int introducedAt(MobType type) {
        return switch (type) {
            case SNOWMAN, VILLAGER, ENDER_DRAGON, MOOSHROOM -> 22;
            case OCELOT, IRON_GOLEM -> 25;
            case WITHER, BAT, WITCH, WITHER_SKELETON, ZOMBIE_VILLAGER -> 47;
            case HORSE, DONKEY, MULE, SKELETON_HORSE, ZOMBIE_HORSE -> 73;
            case ENDERMITE, GUARDIAN, ELDER_GUARDIAN, RABBIT, ARMOR_STAND,
                    SHULKER, POLAR_BEAR, STRAY, HUSK, LLAMA, VEX,
                    EVOCATION_ILLAGER, VINDICATION_ILLAGER, ILLUSION_ILLAGER, PARROT -> 999;
            default -> 0;
        };
    }

    /**
     * 取生物在当前客户端语言下的名称。未知类型回退成可读的英文名，
     * 保证任何新生物都不会显示成空字符串。
     */
    public static String displayName(MobType type, String locale) {
        if (type == null) {
            return "";
        }
        final String key = type.name();
        final String lang = normalizeLocale(locale);
        final Map<String, String> selected = "zh_CN".equals(lang) ? ZH_CN
                : "en_GB".equals(lang) ? EN_GB : EN_US;
        String name = selected.get(key);
        if (name == null) {
            name = EN_US.get(key);
        }
        if (name == null) {
            name = pretty(key);
        }
        return name;
    }

    private static String pretty(String enumName) {
        final StringBuilder out = new StringBuilder();
        for (String part : enumName.toLowerCase(Locale.ROOT).split("_")) {
            if (part.isEmpty()) {
                continue;
            }
            if (out.length() > 0) {
                out.append(' ');
            }
            out.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
        }
        return out.toString();
    }
}

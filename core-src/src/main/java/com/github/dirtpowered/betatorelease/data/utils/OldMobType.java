package com.github.dirtpowered.betatorelease.data.utils;

import com.github.steveice10.mc.protocol.data.game.entity.type.MobType;

/**
 * 1.12.2 生物类型 → 1.6.4 生物类型。
 *
 * <p>旧客户端的实体类型表只到 1.6.4。现代核心新增的生物不能直接透传 id，
 * 否则 1.6.4 会把它解析成完全不同的实体（例如末影人变成僵尸、末影龙变成猪）。
 * 这里优先映射到旧版存在的同模型/同类别生物；确实不存在的新生物才回退到可见占位。</p>
 */
public final class OldMobType {

    private OldMobType() {
    }

    /** 1.6.4 的实体类型 id。 */
    public static byte fromMobType(MobType value) {
        if (value == null) {
            return 90; // 可见占位：猪
        }
        switch (value) {
            case CREEPER:
                return 50;
            case SKELETON:
            case STRAY:
            case WITHER_SKELETON:
                return 51;
            case SPIDER:
                return 52;
            case GIANT_ZOMBIE:
                return 53;
            case ZOMBIE:
            case HUSK:
            case ZOMBIE_VILLAGER:
                return 54;
            case SLIME:
            case SHULKER:
                return 55;
            case GHAST:
                return 56;
            case ZOMBIE_PIGMAN:
                return 57;
            case ENDERMAN:
                return 58;
            case CAVE_SPIDER:
                return 59;
            case SILVERFISH:
            case ENDERMITE:
                return 60;
            case BLAZE:
                return 61;
            case MAGMA_CUBE:
                return 62;
            case ENDER_DRAGON:
                return 63;
            case WITHER:
                return 64;
            case BAT:
                return 65;
            case WITCH:
                return 66;
            case PIG:
                return 90;
            case SHEEP:
                return 91;
            case COW:
            case POLAR_BEAR:
                return 92;
            case CHICKEN:
            case RABBIT:
            case PARROT:
                return 93;
            case SQUID:
            case GUARDIAN:
            case ELDER_GUARDIAN:
                return 94;
            case WOLF:
                return 95;
            case MOOSHROOM:
                return 96;
            case SNOWMAN:
                return 97;
            case OCELOT:
                return 98;
            case IRON_GOLEM:
            case ARMOR_STAND:
                return 99;
            case HORSE:
            case DONKEY:
            case MULE:
            case SKELETON_HORSE:
            case ZOMBIE_HORSE:
            case LLAMA:
                return 100;
            case VILLAGER:
                return 120;
            case EVOCATION_ILLAGER:
            case VINDICATION_ILLAGER:
            case ILLUSION_ILLAGER:
            case VEX:
                return 54; // 旧版没有灾厄村民，用僵尸类人模型占位
            default:
                return 90;
        }
    }

    /**
     * 把 1.6.4 类型收敛到指定旧协议真实存在的类型域。
     * 1.0/1.1 没有豹猫；1.3 没有凋灵/蝙蝠/女巫；1.4/1.5 没有马；1.6.1+ 才全部支持。
     */
    public static byte normalizeForProtocol(byte type, int protocolVersion) {
        final int id = type & 0xFF;
        if (protocolVersion >= 73) {
            return type;
        }
        if (protocolVersion >= 47) {
            // 1.4.2–1.5.2：有凋灵、蝙蝠、女巫，没有马。
            if (id >= 64 && id <= 66) return type;
            if (id == 100) return 90;
            return normalizeBase(id, protocolVersion);
        }
        // 1.3.x 及以下：没有凋灵/蝙蝠/女巫/马。
        if (id >= 64 && id <= 66) return 54;
        if (id == 100) return 90;
        return normalizeBase(id, protocolVersion);
    }

    private static byte normalizeBase(int id, int protocolVersion) {
        if (id == 98 && protocolVersion < 25) {
            return 95; // 1.0/1.1 没有豹猫，用狼占位
        }
        if ((id >= 50 && id <= 63) || (id >= 90 && id <= 99) || id == 120) {
            return (byte) id;
        }
        return 54; // 未知敌对生物回退僵尸
    }

    /** b1.7.3 的类型表：只有 50–57 与 90–95，其他一律收敛到僵尸。 */
    public static byte normalizeForBeta(byte type) {
        final int id = type & 0xFF;
        if ((id >= 50 && id <= 57) || (id >= 90 && id <= 95)) {
            return type;
        }
        return 54;
    }
}

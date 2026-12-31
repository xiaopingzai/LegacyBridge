package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.steveice10.mc.protocol.data.game.entity.type.MobType;

/**
 * 1.12.2 实体专属 metadata → 1.6.4 DataWatcher 索引、线类型与值换算。
 * <p>
 * 1.6.4 客户端 {@code oo.a(List)} 严格检查已注册字段的包装类型，类型不符会在读取
 * getter 时抛 ClassCastException。因此这里按真实 1.6.4 客户端的 DataWatcher 注册表
 * 逐项映射；基础字段（flags/air/health/potion/arrows/silent）仍由
 * {@link EntityMetadata164} 自己处理。
 */
public final class LegacyEntityMetadata {

    private LegacyEntityMetadata() {
    }

    /** 1.6.4 里 12 号是 int 年龄（EntityAgeable）的生物。 */
    private static boolean isAgeable(MobType mob) {
        return switch (mob) {
            case SHEEP, COW, MOOSHROOM, PIG, CHICKEN, WOLF, OCELOT, VILLAGER, HORSE,
                    RABBIT, POLAR_BEAR, PARROT, LLAMA,
                    DONKEY, MULE, SKELETON_HORSE, ZOMBIE_HORSE -> true;
            default -> false;
        };
    }

    private static boolean isZombieLike(MobType mob) {
        return mob == MobType.ZOMBIE || mob == MobType.HUSK
                || mob == MobType.ZOMBIE_PIGMAN || mob == MobType.ZOMBIE_VILLAGER;
    }

    private static boolean isSkeletonLike(MobType mob) {
        return mob == MobType.SKELETON || mob == MobType.WITHER_SKELETON || mob == MobType.STRAY;
    }

    /**
     * 1.0–1.3.2 的 DataWatcher 也使用 16 号羊颜色/史莱姆大小、17 号爬行者充能。
     * 只放行这三个已能由 1.0 客户端直接验证的字段，其余实体专属字段继续等实测。
     */
    public static boolean supportedBefore47(MobType mob, int modernIndex) {
        if (mob == null) {
            return false;
        }
        return modernIndex == 13 && (mob == MobType.SHEEP || mob == MobType.CREEPER)
                || modernIndex == 12 && (mob == MobType.SLIME || mob == MobType.MAGMA_CUBE);
    }

    /**
     * @return 1.6.4 索引；-1 表示不映射。
     */
    public static int index(MobType mob, int modernIndex, Object value) {
        if (mob == null || value == null) {
            return -1;
        }
        // 可繁殖生物的 1.12 年龄字段是 12 号 Boolean（true=幼年），1.6.4 是 12 号 Integer（-1 幼年，0 成年）。
        if (modernIndex == 12 && value instanceof Boolean && isAgeable(mob)) {
            return 12;
        }
        // 僵尸类：1.12 12 Boolean(isBaby) / 13 Integer(zombieType) / 14 Boolean(converting)
        // 1.6.4 僵尸：12 Byte(isChild) / 13 Byte(isVillager) / 14 Byte(converting)
        if (isZombieLike(mob)) {
            if (modernIndex == 12 && value instanceof Boolean) {
                return 12;
            }
            if (modernIndex == 14 && value instanceof Boolean) {
                // 1.6.4 僵尸猪人和僵尸村民同样继承 Zombie 的 14 号字节
                return 14;
            }
            if (modernIndex == 13 && value instanceof Number) {
                if (mob == MobType.ZOMBIE) {
                    return 13; // zombieType==1 表示僵尸村民，其余（含 husk=2）按普通僵尸
                }
                if (mob == MobType.HUSK) {
                    return 13; // 强制 0，husk 没有独立 1.6.4 模型
                }
                return -1; // ZOMBIE_PIGMAN 不走 13；ZOMBIE_VILLAGER 由 writeMetadata 预写 13=1
            }
            return -1;
        }
        // 骷髅类：1.12 12 Integer(skeletonType 0 normal/1 wither/2 stray) → 1.6.4 13 Byte(0/1)
        if (isSkeletonLike(mob)) {
            return modernIndex == 12 && value instanceof Number ? 13 : -1;
        }
        switch (mob) {
            case PIG:
                // 1.12 13 Boolean saddled → 1.6.4 16 Byte
                return modernIndex == 13 && value instanceof Boolean ? 16 : -1;
            case SHEEP:
                // 1.12 13 Byte wool → 1.6.4 16 Byte
                return modernIndex == 13 && value instanceof Number ? 16 : -1;
            case SLIME:
            case MAGMA_CUBE:
                // 1.12 12 Integer size → 1.6.4 16 Byte（1.12 的 11 号是 AI flags，绝不能当大小）
                return modernIndex == 12 && value instanceof Number ? 16 : -1;
            case CREEPER:
                // 12 Integer swell → 16 Byte；13 Boolean powered → 17 Byte；14 ignited 丢弃
                if (modernIndex == 12 && value instanceof Number) return 16;
                if (modernIndex == 13 && value instanceof Boolean) return 17;
                return -1;
            case VILLAGER:
                // 13 Integer profession → 16 Integer
                return modernIndex == 13 && value instanceof Number ? 16 : -1;
            case WOLF:
                // 13 Byte tame flags → 16 Byte；14 Optional owner 丢弃
                // 15 Float health → 18 Float；16 Boolean angry → 19 Byte；17 Integer collar → 20 Byte
                if (modernIndex == 13 && value instanceof Number) return 16;
                if (modernIndex == 15 && value instanceof Number) return 18;
                if (modernIndex == 16 && value instanceof Boolean) return 19;
                if (modernIndex == 17 && value instanceof Number) return 20;
                return -1;
            case OCELOT:
                // 13 Byte tame flags → 16 Byte；15 Integer catType → 18 Byte
                if (modernIndex == 13 && value instanceof Number) return 16;
                if (modernIndex == 15 && value instanceof Number) return 18;
                return -1;
            case ENDERMAN:
                // 13 Boolean screaming → 18 Byte；12 Optional 携带方块先忽略
                return modernIndex == 13 && value instanceof Boolean ? 18 : -1;
            case WITCH:
                return modernIndex == 12 && value instanceof Boolean ? 21 : -1;
            case BAT:
            case BLAZE:
            case SPIDER:
            case CAVE_SPIDER:
            case IRON_GOLEM:
            case GHAST:
            case SNOWMAN:
                // 这些 1.6.4 都是 16 号 Byte；值可能是 Boolean(1/0) 或数值 Byte
                return modernIndex == 12 && (value instanceof Boolean || value instanceof Number) ? 16 : -1;
            default:
                return -1;
        }
    }

    /**
     * 1.6.4 该索引的线类型：0 byte / 1 short / 2 int / 3 float / 4 string / 5 item。
     */
    public static int wireType(MobType mob, int modernIndex, int legacyIndex) {
        if (legacyIndex == 12) {
            // 僵尸类 12 号是 byte isChild；可繁殖生物 12 号是 int 年龄
            return isZombieLike(mob) ? 0 : 2;
        }
        if (legacyIndex == 13 || legacyIndex == 14) {
            return 0;
        }
        if (legacyIndex == 16) {
            return mob == MobType.VILLAGER ? 2 : 0;
        }
        if (legacyIndex == 18) {
            // 1.6.4 狼：18 Float 生命；豹猫：18 Byte 猫类型
            return mob == MobType.WOLF ? 3 : 0;
        }
        return 0;
    }

    /**
     * 值转换：布尔→byte，数字→目标类型；年龄 Boolean true→-1（幼年），false→0（成年）。
     */
    public static Object value(MobType mob, int modernIndex, int legacyIndex, Object value) {
        if (legacyIndex == 12) {
            if (isZombieLike(mob)) {
                return value instanceof Boolean bool ? (bool ? 1 : 0)
                        : (value instanceof Number number ? (number.intValue() != 0 ? 1 : 0) : 0);
            }
            if (value instanceof Boolean bool) {
                return bool ? -1 : 0;
            }
            return value instanceof Number number ? (number.intValue() < 0 ? -1 : 0) : 0;
        }
        final int type = wireType(mob, modernIndex, legacyIndex);
        if (type == 3) {
            return value instanceof Number number ? number.floatValue() : 0F;
        }
        if (type == 2) {
            return value instanceof Number number ? number.intValue() : 0;
        }
        // 以下均为 Byte 线类型，做必要的值域裁剪，避免客户端数组越界。
        if (legacyIndex == 13 && isSkeletonLike(mob)) {
            // 1.12 skeletonType: 0 skeleton, 1 wither, 2 stray
            final int t = value instanceof Number number ? number.intValue() : 0;
            return (byte) (t == 1 ? 1 : 0);
        }
        if (legacyIndex == 13 && mob == MobType.ZOMBIE) {
            final int t = value instanceof Number number ? number.intValue() : 0;
            return (byte) (t == 1 ? 1 : 0);
        }
        if (legacyIndex == 13 && mob == MobType.HUSK) {
            return (byte) 0;
        }
        if (legacyIndex == 16) {
            if (mob == MobType.VILLAGER) {
                final int p = value instanceof Number number ? number.intValue() : 0;
                return Math.max(0, Math.min(4, p));
            }
            if (mob == MobType.CREEPER) {
                // fuse: -1 idle, 0..127
                final int f = value instanceof Number number ? number.intValue() : -1;
                return (byte) Math.max(-1, Math.min(127, f));
            }
            if (mob == MobType.SLIME || mob == MobType.MAGMA_CUBE) {
                final int size = value instanceof Number number ? number.intValue() : 1;
                return (byte) Math.max(0, Math.min(127, size));
            }
        }
        if (legacyIndex == 20 && mob == MobType.WOLF) {
            final int c = value instanceof Number number ? number.intValue() : 0;
            return (byte) Math.max(0, Math.min(15, c));
        }
        if (legacyIndex == 18 && mob == MobType.OCELOT) {
            final int c = value instanceof Number number ? number.intValue() : 0;
            return (byte) Math.max(0, Math.min(3, c));
        }
        if (value instanceof Boolean bool) {
            return (byte) (bool ? 1 : 0);
        }
        return value instanceof Number number ? number.byteValue() : 0;
    }
}

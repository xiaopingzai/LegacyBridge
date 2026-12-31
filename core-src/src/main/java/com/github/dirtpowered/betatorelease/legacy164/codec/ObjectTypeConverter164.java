package com.github.dirtpowered.betatorelease.legacy164.codec;

import com.github.steveice10.mc.protocol.data.game.entity.type.object.ObjectType;

import java.util.Objects;

/**
 * 现代（1.12.2）对象实体类型 → 1.6.4 老版对象实体 id 映射。
 * 1.6.4 客户端 {@code bcw.a(dd)} 实际对象 id 表：1 船、2 物品、10 矿车、50 点燃 TNT、
 * 51 末影水晶、60 箭、61 雪球、62 鸡蛋、63 恶魂火球、64 烈焰火球、65 末影珍珠、
 * 66 凋灵头颅、70 掉落方块、71 物品展示框、72 末影之眼、73 药水、75 经验瓶、
 * 76 烟花、77 拴绳结、90 钓鱼钩。
 */
public final class ObjectTypeConverter164 {

    private ObjectTypeConverter164() {
    }

    public static byte fromObjectType(ObjectType type) {
        Objects.requireNonNull(type);
        return switch (type) {
            case BOAT -> 1;
            case ITEM -> 2;
            case MINECART -> 10;
            case PRIMED_TNT -> 50;
            case ENDER_CRYSTAL -> 51;
            case TIPPED_ARROW, SPECTRAL_ARROW -> 60;
            case SNOWBALL -> 61;
            case EGG -> 62;
            case GHAST_FIREBALL, DRAGON_FIREBALL -> 63;
            case BLAZE_FIREBALL -> 64;
            case ENDER_PEARL -> 65;
            case WITHER_HEAD_PROJECTILE -> 66;
            case FALLING_BLOCK -> 70;
            case ITEM_FRAME -> 71;
            case EYE_OF_ENDER -> 72;
            case POTION -> 73;
            case EXP_BOTTLE -> 75;
            case FIREWORK_ROCKET -> 76;
            case LEASH_KNOT -> 77;
            case FISH_HOOK -> 90;
            default -> -1;
        };
    }
}

package com.github.dirtpowered.betatorelease.legacy164.codec;

import com.github.steveice10.mc.protocol.data.game.entity.metadata.ItemStack;

/**
 * 现代（1.12.2 packetlib）物品栈 → 1.6.4 PreNetty 物品栈转换。
 * <p>
 * 老版本物品栈仅保留 id / 数量 / 耐久值；现代 NBT 不向下透传（1.6.4 客户端不解析现代 NBT），
 * 映射不到的物品按 {@link BlockMappings} 回退默认占位。
 */
public final class ItemStackConverter164 {

    private ItemStackConverter164() {
    }

    public static ItemStack164 to164(ItemStack modern) {
        return to164(modern, 78);
    }

    /**
     * @param protocolVersion 1.0–1.2.5 的背包物品 id 是"裸 id"（地图=102），
     *                        和 1.6.4 的 358 不是同一套；这里按世代减掉 +256 偏移。
     */
    public static ItemStack164 to164(ItemStack modern, int protocolVersion) {
        if (modern == null || modern.getAmount() <= 0 || modern.getId() <= 0) {
            return new ItemStack164();
        }
        // 1.12 与 1.6.4 在常见物品上 id 一致，差异集中在 1.9+ 新增物品；
        // 由 ItemMappings164 做存在性白名单，不存在的老客户端 id 回退占位。
        int mapped = ItemMappings164.map(modern.getId());
        int data = ItemMappings164.mapData(modern.getId(), mapped, modern.getData());
        if (protocolVersion <= 51) {
            // 1.4.6/1.4.7 客户端有效方块 0–145、物品 1–145、256–403、2256–2267；
            // 1.5 新增的 146–158 与物品 404–408 在该客户端注册表为 null。
            switch (mapped) {
                case 146 -> { mapped = 54; data &= 7; }
                case 147 -> { mapped = 72; data = 0; }
                case 148 -> { mapped = 70; data = 0; }
                case 149 -> { mapped = 69; data = 0; }
                case 150 -> { mapped = 76; data = 0; }
                case 151 -> { mapped = 102; data = 0; }
                case 152 -> { mapped = 57; data = 0; }
                case 153 -> { mapped = 56; data = 0; }
                case 154 -> { mapped = 54; data = 0; }
                case 155 -> { mapped = 24; data = 0; }
                case 156 -> { mapped = 128; data &= 3; }
                case 157 -> { mapped = 66; data = 0; }
                case 158 -> { mapped = 23; data = 0; }
                case 404 -> { mapped = 331; data = 0; } // 比较器 → 红石粉
                case 405 -> { mapped = 1; data = 0; }   // 下界砖 → 石头
                case 406 -> { mapped = 337; data = 0; } // 下界石英 → 粘土球
                case 407, 408 -> { mapped = 328; data = 0; } // TNT/漏斗矿车 → 矿车
                default -> { }
            }
            if (protocolVersion <= 49) {
                // 1.4.4/1.4.5 注册表还缺 1.4.6 新增的 401–403。
                switch (mapped) {
                    case 401 -> { mapped = 339; data = 0; } // 烟花火箭 → 纸
                    case 402 -> { mapped = 289; data = 0; } // 烟花之星 → 火药
                    case 403 -> { mapped = 340; data = 0; } // 附魔书 → 书
                    default -> { }
                }
            }
        }
        if (protocolVersion < 73) {
            // 1.5.2/1.5.1 客户端有效方块 0–158、物品 256–408+2256–2267；
            // 1.6 新增的 159/170–173 与 417–421 在该客户端注册表为 null，渲染会 NPE 崩溃。
            switch (mapped) {
                case 159 -> { mapped = 35; data &= 0xF; }          // 染色硬化粘土 → 羊毛
                case 170 -> { mapped = 35; data = 4; }             // 干草块 → 黄色羊毛
                case 171 -> { mapped = 35; data &= 0xF; }          // 地毯 → 羊毛
                case 172 -> { mapped = 82; data = 0; }             // 硬化粘土 → 粘土块
                case 173 -> { mapped = 16; data = 0; }             // 煤炭块 → 煤矿石
                case 417 -> { mapped = 308; data = 0; }            // 铁马铠 → 铁胸甲
                case 418 -> { mapped = 316; data = 0; }            // 金马铠 → 金胸甲
                case 419 -> { mapped = 312; data = 0; }            // 钻石马铠 → 钻石胸甲
                case 420, 421 -> { mapped = 339; data = 0; }       // 拴绳/命名牌 → 纸
                default -> { }
            }
        }
        // 1.4.2（协议 47）缺 401–403 与最后一张唱片 2267。
        if (protocolVersion <= 47 && mapped == 2267) {
            mapped = 2256; data = 0;
        }
        // 1.3.2（协议 39）缺方块物品 137–145、物品 389–400，以及 401–403（上面已降级）、2267。
        if (protocolVersion <= 39) {
            switch (mapped) {
                case 137 -> { mapped = 23; data = 0; }
                case 138 -> { mapped = 89; data = 0; }
                case 139 -> { mapped = 4; data = 0; }
                case 140 -> { mapped = 102; data = 0; }
                case 141, 142 -> { mapped = 59; data = 0; }
                case 143 -> { mapped = 69; data = 0; }
                case 144 -> { mapped = 332; data = 0; }
                case 145 -> { mapped = 42; data = 0; }
                case 389, 390, 391, 392, 393, 394, 395, 396, 397, 398, 399, 400 -> { mapped = 339; data = 0; }
                default -> { }
            }
        }
        // 1.2.1–1.2.5（协议 28/29）缺方块物品 125–145、物品 386–388、389–403。
        if (protocolVersion <= 29) {
            switch (mapped) {
                case 125 -> { mapped = 5; data &= 3; }
                case 126 -> { mapped = 44; data &= 7; }
                case 127 -> { mapped = 81; data = 0; }
                case 128 -> { mapped = 53; data &= 3; }
                case 129 -> { mapped = 56; data = 0; }
                case 130 -> { mapped = 54; data = 0; }
                case 131 -> { mapped = 69; data = 0; }
                case 132 -> { mapped = 50; data = 0; }
                case 133 -> { mapped = 57; data = 0; }
                case 134, 135, 136 -> { mapped = 53; data &= 3; }
                case 386, 387 -> { mapped = 340; data = 0; }
                case 388 -> { mapped = 264; data = 0; }
                case 389, 390, 391, 392, 393, 394, 395, 396, 397, 398, 399, 400 -> { mapped = 339; data = 0; }
                default -> { }
            }
        }
        // 1.1（协议 23）缺 123–124、384–385；1.0（协议 22）还缺 383。
        if (protocolVersion <= 23) {
            switch (mapped) {
                case 123 -> { mapped = 49; data = 0; }
                case 124 -> { mapped = 89; data = 0; }
                case 384 -> { mapped = 340; data = 0; }
                case 385 -> { mapped = 289; data = 0; }
                default -> { }
            }
        }
        if (protocolVersion <= 22 && mapped == 383) {
            mapped = 339; data = 0;
        }
        // 最终白名单兜底：确保结果落在当前客户端 itemsList / blocksList 真实非空范围。
        final int maxBlock = protocolVersion < 73 ? 158 : 173;
        final int maxItem = protocolVersion <= 17 ? 359 // b1.8 兼容
                : protocolVersion <= 22 ? 382 // 1.0
                : protocolVersion <= 23 ? 383 // 1.1
                : protocolVersion <= 29 ? 385 // 1.2.x
                : protocolVersion <= 39 ? 388 // 1.3.2
                : protocolVersion <= 47 ? 400 // 1.4.2
                : protocolVersion <= 49 ? 403 // 1.4.4/1.4.5
                : protocolVersion <= 51 ? 408 // 1.4.6/1.4.7
                : protocolVersion < 73 ? 421 // 1.5.x
                : 452; // 1.6.x
        final int maxRecord = protocolVersion <= 47 ? 2266 : 2267;
        final boolean blockOk = mapped > 0 && mapped <= maxBlock && (mapped <= 159 || mapped >= 170);
        final boolean itemOk = mapped >= 256 && mapped <= maxItem;
        final boolean recordOk = mapped >= 2256 && mapped <= maxRecord;
        if (!(blockOk || itemOk || recordOk)) {
            mapped = 1;
            data = 0;
        }
        final short id = (short) mapped;
        final byte count = (byte) Math.max(0, Math.min(127, modern.getAmount()));
        final short damage = (short) data;
        byte[] legacyNbt = null;
        if (protocolVersion >= 51) {
            // 1.4.6+ 支持铁砧改名与 display.Name；1.6.4 客户端解析的是 GZIP NBT。
            // 只保留展示名，其余现代 NBT 仍然剥离，避免把 1.7+ 结构塞进老客户端。
            String displayName = legacyDisplayName(modern, mapped);
            if (displayName != null && !displayName.isEmpty()) {
                legacyNbt = LegacyItemNbt164.displayName(displayName);
            }
        }
        return new ItemStack164(id, count, damage, legacyNbt);
    }

    private static String legacyDisplayName(ItemStack modern, int mappedId) {
        String custom = null;
        if (modern.getNBT() != null) {
            final Object displayObj = modern.getNBT().get("display");
            if (displayObj instanceof com.github.steveice10.opennbt.tag.builtin.CompoundTag display) {
                final Object nameObj = display.get("Name");
                if (nameObj instanceof com.github.steveice10.opennbt.tag.builtin.StringTag nameTag) {
                    custom = LegacyItemNbt164.plainText(nameTag.getValue());
                }
            }
        }
        if (custom != null && !custom.isEmpty()) {
            return custom;
        }
        // 潜影盒在老版本借箱子外观显示，给个明确名字，避免被当成普通箱子/染色粘土。
        if (isShulkerId(modern.getId()) || (mappedId == 54 && isShulkerId(modern.getId()))) {
            return "Shulker Box";
        }
        return null;
    }

    private static boolean isShulkerId(int modernId) {
        return modernId >= 219 && modernId <= 234;
    }
}

package com.github.dirtpowered.betatorelease.data.remap;

import com.github.dirtpowered.betaprotocollib.utils.ItemUtil;
import com.github.dirtpowered.betatorelease.Main;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import lombok.Getter;
import lombok.Setter;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class BlockMappings {
    private final static int MAX_SUPPORTED_BLOCK_ID = 97;
    private final static int DEFAULT_BLOCK_ID = 1;
    private final static int DEFAULT_ITEM_ID = 1;
    private final static Map<Integer, RemappedBlock> blockCache = new ConcurrentHashMap<>();
    private final static Map<Long, RemappedBlock> block164Cache = new ConcurrentHashMap<>();
    private final static Map<Integer, RemappedItem> itemCache = new ConcurrentHashMap<>();

    private static Map<String, String> blockMappings = new HashMap<>();
    private static Map<String, String> itemMappings = new HashMap<>();

    private static void copyDefaultConfigFile(File configFile) {
        try {
            InputStream defaultConfigStream = BlockMappings.class.getResourceAsStream("/mappings.json");
            if (defaultConfigStream == null)
                throw new IllegalStateException("Default mappings.json not found");

            Files.copy(defaultConfigStream, configFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            Main.LOGGER.error("Failed to copy default mappings.json", e);
        }
    }

    private static int packBlockKey(int blockId, int blockData) {
        return (blockId << 4) | blockData & 0xF;
    }

    public static RemappedBlock getRemappedBlock(int blockId, int blockData) {
        if (blockData < 0 || blockData > 15)
            throw new IllegalArgumentException("block data must be between 0 and 15");

        int key = packBlockKey(blockId, blockData);
        RemappedBlock cachedBlock = blockCache.get(key);
        if (cachedBlock != null)
            return cachedBlock;

        String keyStr = blockId + ":" + blockData;
        String remapped = blockMappings.get(keyStr);
        if (remapped == null) {
            if (blockId >= MAX_SUPPORTED_BLOCK_ID)
                Main.LOGGER.debug("Missing block mapping for block {}:{}", blockId, blockData);

            remapped = blockId + ":" + blockData;
        }
        String[] parts = remapped.split(":");

        int id = Integer.parseInt(parts[0]);
        int data = Integer.parseInt(parts[1]);

        RemappedBlock remappedBlock = (id >= MAX_SUPPORTED_BLOCK_ID)
                ? new RemappedBlock(DEFAULT_BLOCK_ID)
                : new RemappedBlock(id, data);

        blockCache.put(key, remappedBlock);
        return remappedBlock;
    }

    public static RemappedItem getRemappedItem(int itemId, int itemData) {
        // skip remapping for damageable items, we need to preserve item data (durability)
        if (ItemUtil.isDamageable(itemId))
            return new RemappedItem(itemId, itemData, false);

        int key = packBlockKey(itemId, itemData);

        RemappedItem cachedItem = itemCache.get(key);
        if (cachedItem != null)
            return cachedItem;

        String keyStr = itemId + ":" + itemData;
        String remapped = itemMappings.get(keyStr);
        if (remapped == null) {
            // handle items with durability by trying to find the base item
            String itemDataRemapped = itemMappings.get(itemId + ":0"); // find base item

            if (itemDataRemapped != null)
                return new RemappedItem(Integer.parseInt(itemDataRemapped.split(":")[0]), itemData, false);

            // if item data is not found, use default
            Main.LOGGER.debug("Missing item mapping for item {}:{}", itemId, itemData);
            RemappedItem fallback = new RemappedItem(DEFAULT_ITEM_ID, 0, true);
            itemCache.put(key, fallback);
            return fallback;
        }
        String[] parts = remapped.split(":");

        RemappedItem remappedItem = new RemappedItem(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]), false);
        itemCache.put(key, remappedItem);
        return remappedItem;
    }

    public static RemappedBlock getRemappedBlock(int blockId) {
        return getRemappedBlock(blockId, 0);
    }

    /**
     * 1.12.2 → 1.6.4 方块映射。
     * 1.6.4 的方块 id 空间是 0–175，和 1.12 的前 176 个 id 基本一一对应；
     * 1.8 以后新增的 id 在这里降级到 1.6.4 已有的方块，避免整片区块变成石头。
     */
    public static RemappedBlock getRemappedBlock164(int blockId, int blockData) {
        return getRemappedBlock164(blockId, blockData, 78);
    }

    /**
     * 按客户端世代映射到该客户端 blocksList 真实存在的方块 id。
     * 1.6.x (protocol>=73) 支持 0、1–159、170–173；1.5.x 只支持 0、1–158，
     * 因此 1.5.x 必须把 159/170/171/172/173 再降级，否则客户端渲染 aqz/apa.r[id] 为 null 会 NPE 崩端。
     */
    public static RemappedBlock getRemappedBlock164(int blockId, int blockData, int protocolVersion) {
        final int data = blockData & 0xF;
        // 区块序列化会对每个方块调用一次（每区块最多 8*4096 次）。缓存后不再为每个方块
        // new RemappedBlock 对象，低配电脑加载区块时的内存分配和 GC 压力大幅下降。
        final long cacheKey = ((long) protocolVersion << 32)
                | ((long) (blockId & 0xFFFFF) << 4) | (long) data;
        final RemappedBlock cached = block164Cache.get(cacheKey);
        if (cached != null) {
            return cached;
        }
        final RemappedBlock computed = resolveRemappedBlock164(blockId, data, protocolVersion);
        final RemappedBlock previous = block164Cache.putIfAbsent(cacheKey, computed);
        return previous != null ? previous : computed;
    }

    private static RemappedBlock resolveRemappedBlock164(int blockId, int data, int protocolVersion) {
        final RemappedBlock mapped = mapTo164(blockId, data);
        final RemappedBlock valid = isLegacyBlock164(mapped.blockId()) ? mapped : new RemappedBlock(1, 0);
        if (protocolVersion >= 73) {
            return valid;
        }
        if (protocolVersion <= 51) {
            switch (valid.blockId()) {
                case 146: return new RemappedBlock(54, valid.blockData() & 7); // 陷阱箱 → 箱子
                case 147: return new RemappedBlock(72, 0); // 测重压力板(轻) → 木质压力板
                case 148: return new RemappedBlock(70, 0); // 测重压力板(重) → 石质压力板
                case 149: return new RemappedBlock(69, 0); // 红石比较器 → 拉杆
                case 150: return new RemappedBlock(76, 0); // 激活比较器 → 红石火把
                case 151: return new RemappedBlock(102, 0); // 阳光探测器 → 玻璃板
                case 152: return new RemappedBlock(57, 0); // 红石块 → 钻石块
                case 153: return new RemappedBlock(56, 0); // 下界石英矿 → 钻石矿
                case 154: return new RemappedBlock(54, 0); // 漏斗 → 箱子
                case 155: return new RemappedBlock(24, 0); // 石英块 → 砂岩
                case 156: return new RemappedBlock(128, valid.blockData() & 3); // 石英楼梯 → 砂岩楼梯
                case 157: return new RemappedBlock(66, 0); // 激活铁轨 → 铁轨
                case 158: return new RemappedBlock(23, 0); // 投掷器 → 发射器
                default: break;
            }
        }
        // 1.3.2（协议 39）注册表只到 136；137–145 为 1.4.2 新增方块。
        if (protocolVersion <= 39) {
            switch (valid.blockId()) {
                case 137: return new RemappedBlock(23, 0); // 命令方块 → 发射器
                case 138: return new RemappedBlock(89, 0); // 信标 → 萤石
                case 139: return new RemappedBlock(4, 0);  // 圆石墙 → 圆石
                case 140: return new RemappedBlock(102, 0); // 花盆 → 玻璃板
                case 141: return new RemappedBlock(59, valid.blockData() & 7); // 胡萝卜 → 小麦作物
                case 142: return new RemappedBlock(59, valid.blockData() & 7); // 马铃薯 → 小麦作物
                case 143: return new RemappedBlock(69, 0); // 木按钮 → 拉杆
                case 144: return new RemappedBlock(0, 0);  // 骷髅头 → 空气
                case 145: return new RemappedBlock(42, 0); // 铁砧 → 铁块
                default: break;
            }
        }
        // 1.2.x（协议 28/29）注册表只到 124；125–136 为 1.3.x 新增方块。
        if (protocolVersion <= 29) {
            switch (valid.blockId()) {
                case 125: return new RemappedBlock(5, valid.blockData() & 3); // 双木台阶 → 木板
                case 126: return new RemappedBlock(44, valid.blockData() & 7); // 木台阶 → 石台阶
                case 127: return new RemappedBlock(81, 0); // 可可 → 仙人掌
                case 128: return new RemappedBlock(53, valid.blockData() & 3); // 砂岩楼梯 → 木楼梯
                case 129: return new RemappedBlock(56, 0); // 绿宝石矿 → 钻石矿
                case 130: return new RemappedBlock(54, 0); // 末影箱 → 箱子
                case 131: return new RemappedBlock(69, 0); // 绊线钩 → 拉杆
                case 132: return new RemappedBlock(50, 0); // 绊线 → 火把
                case 133: return new RemappedBlock(57, 0); // 绿宝石块 → 钻石块
                case 134: return new RemappedBlock(53, valid.blockData() & 3); // 云杉楼梯 → 木楼梯
                case 135: return new RemappedBlock(53, valid.blockData() & 3); // 白桦楼梯 → 木楼梯
                case 136: return new RemappedBlock(53, valid.blockData() & 3); // 丛林楼梯 → 木楼梯
                default: break;
            }
        }
        // 1.0/1.1（协议 22/23）注册表只到 122；123–124 红石灯为 1.2 新增方块。
        if (protocolVersion <= 23) {
            switch (valid.blockId()) {
                case 123: return new RemappedBlock(49, 0); // 红石灯(灭) → 黑曜石
                case 124: return new RemappedBlock(89, 0); // 红石灯(亮) → 萤石
                default: break;
            }
        }
        switch (valid.blockId()) {
            case 159: // 1.6 染色硬化粘土 → 1.5 羊毛（保留 16 色 meta）
                return new RemappedBlock(35, valid.blockData() & 0xF);
            case 170: // 1.6 干草块 → 黄色羊毛
                return new RemappedBlock(35, 4);
            case 171: // 1.6 地毯 → 羊毛（保留颜色）
                return new RemappedBlock(35, valid.blockData() & 0xF);
            case 172: // 1.6 硬化粘土 → 1.5 粘土块
                return new RemappedBlock(82, 0);
            case 173: // 1.6 煤炭块 → 1.5 煤矿石
                return new RemappedBlock(16, 0);
            default:
                return valid;
        }
    }

    /** 1.5.x 及更早（预 1.6）客户端 blocksList 最大合法 id 为 158。 */
    public static boolean isLegacyBlock152(int id) {
        return id == 0 || (id >= 1 && id <= 158);
    }

    /** 1.6.4 客户端 blocksList 中真正非空的方块 id。 */
    public static boolean isLegacyBlock164(int id) {
        return id == 0 || (id >= 1 && id <= 159) || (id >= 170 && id <= 173);
    }

    private static RemappedBlock mapTo164(int blockId, int data) {
        if (blockId >= 0 && blockId <= 159) {
            return new RemappedBlock(blockId, data);
        }
        if (blockId >= 170 && blockId <= 173) {
            return new RemappedBlock(blockId, data);
        }
        switch (blockId) {
            case 160: // 1.7 染色玻璃板 → 玻璃板
                return new RemappedBlock(102, 0);
            case 161: // 金合欢/深色橡木树叶 → 橡木/云杉树叶
                return new RemappedBlock(18, (data & 3) == 1 ? 1 : 0);
            case 162: // 金合欢/深色橡木原木 → 橡木/云杉原木
                return new RemappedBlock(17, (data & 3) == 1 ? 1 : 0);
            case 163: // 金合欢楼梯 → 木楼梯
            case 164: // 深色橡木楼梯 → 木楼梯
                return new RemappedBlock(53, data);
            case 165: // 粘液块 → 黄绿色染色玻璃
                return new RemappedBlock(95, 5);
            case 166: // 屏障（1.6.4 没有，显示空气避免挡视线）
                return new RemappedBlock(0, 0);
            case 167: // 铁活板门 → 木活板门
                return new RemappedBlock(96, data);
            case 168: // 海晶石 → 石砖
                return new RemappedBlock(98, 0);
            case 169: // 海晶灯 → 萤石
                return new RemappedBlock(89, 0);
            case 174: // 浮冰 → 冰
                return new RemappedBlock(79, 0);
            case 175: { // 大型花/草丛/蕨（海带等 1.13 方块会被 ViaBackwards 降到 175:3）
                final int variant = data & 7;
                if (variant == 2 || variant == 3) {
                    return new RemappedBlock(31, 1); // 草/蕨采用草丛的合法 meta 1
                }
                if (variant == 0) {
                    return new RemappedBlock(37, 0); // 向日葵 → 蒲公英
                }
                if (variant == 1 || variant == 5) {
                    return new RemappedBlock(38, 7); // 丁香/牡丹 → 粉红色郁金香
                }
                if (variant == 4) {
                    return new RemappedBlock(38, 0); // 玫瑰丛 → 虞美人
                }
                return new RemappedBlock(31, 1);
            }
            case 176: // 站立旗帜
            case 177: // 墙上旗帜
                return new RemappedBlock(0, 0);
            default:
                break;
        }
        switch (blockId) {
            case 178: // 反向阳光探测器
                return new RemappedBlock(151, 0);
            case 179: // 红砂岩
                return new RemappedBlock(24, Math.min(data, 2));
            case 180: // 红砂岩楼梯
                return new RemappedBlock(128, data);
            case 181: // 红砂岩双台阶
                return new RemappedBlock(43, 1);
            case 182: // 红砂岩台阶
                return new RemappedBlock(44, 1 | (data & 8));
            case 183: case 184: case 185: case 186: case 187: // 云杉/白桦/丛林木/深色橡木/金合欢栅栏门
                return new RemappedBlock(107, data & 7);
            case 188: case 189: case 190: case 191: case 192: // 云杉/白桦/丛林木/深色橡木/金合欢栅栏
                return new RemappedBlock(85, 0);
            case 193: case 194: case 195: case 196: case 197: // 云杉/白桦/丛林木/金合欢/深色橡木门
                return new RemappedBlock(64, data);
            case 198: // 末地烛 → 火把
                return new RemappedBlock(50, 0);
            case 199: // 紫颂植物
            case 200: // 紫颂花
                return new RemappedBlock(121, 0);
            case 201: // 紫珀块
                return new RemappedBlock(155, 0);
            case 202: // 紫珀柱
                return new RemappedBlock(155, 2);
            case 203: // 紫珀楼梯
                return new RemappedBlock(156, data);
            case 204: // 紫珀双台阶
                return new RemappedBlock(43, 7);
            case 205: // 紫珀台阶
                return new RemappedBlock(44, 7 | (data & 8));
            case 206: // 末地石砖
                return new RemappedBlock(121, 0);
            case 207: // 甜菜根
                return new RemappedBlock(59, 7);
            case 208: // 草径
                return new RemappedBlock(2, 0);
            case 209: // 末地折跃门
                return new RemappedBlock(0, 0);
            case 210: // 循环命令方块
            case 211: // 连锁命令方块
                return new RemappedBlock(137, 0);
            case 212: // 霜冰
                return new RemappedBlock(79, 0);
            case 213: // 岩浆块
                return new RemappedBlock(87, 0);
            case 214: // 下界疣块
                return new RemappedBlock(88, 0);
            case 215: // 红色下界砖
                return new RemappedBlock(112, 0);
            case 216: // 骨块
                return new RemappedBlock(155, 0);
            case 217: // 结构空位
                return new RemappedBlock(0, 0);
            case 218: // 侦测器 → 发射器（可见的灰色机器方块）
                return new RemappedBlock(23, 0);
            case 251: // 混凝土
                return new RemappedBlock(159, data);
            case 252: // 混凝土粉末
                return new RemappedBlock(35, data);
            case 255: // 结构方块 → 命令方块
                return new RemappedBlock(137, 0);
            default:
                break;
        }
        if (blockId >= 219 && blockId <= 234) { // 潜影盒 16 色 → 箱子外观，右键仍由服务端按潜影盒打开
            return new RemappedBlock(54, 0);
        }
        if (blockId >= 235 && blockId <= 250) { // 带釉陶瓦 16 色 → 染色硬化粘土
            return new RemappedBlock(159, blockId - 235);
        }
        return new RemappedBlock(1, 0);
    }

    public static void init() {
        File configFile = new File("mappings.json");

        if (!configFile.exists())
            copyDefaultConfigFile(configFile);

        try (FileReader reader = new FileReader(configFile)) {
            Type mappingsType = new TypeToken<Mappings>() {
                // empty
            }.getType();

            Mappings mappings = new Gson().fromJson(reader, mappingsType);

            blockMappings = mappings.getMappings().getBlocks();
            itemMappings = mappings.getMappings().getItems();
        } catch (IOException e) {
            Main.LOGGER.error("Failed to load mappings.json", e);
        }
    }

    @Setter
    @Getter
    public static class Mappings {
        private NestedMappings mappings;
    }

    @Setter
    @Getter
    public static class NestedMappings {
        private Map<String, String> blocks;
        private Map<String, String> items;
    }

    public record RemappedBlock(int blockId, int blockData) {
        public RemappedBlock(int blockId) {
            this(blockId, 0);
        }
    }

    public record RemappedItem(int itemId, int itemData, boolean fallback) {
        public RemappedItem(int itemId, int itemData) {
            this(itemId, itemData, false);
        }
    }
}
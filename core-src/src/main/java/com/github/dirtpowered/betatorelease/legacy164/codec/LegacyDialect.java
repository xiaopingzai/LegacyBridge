package com.github.dirtpowered.betatorelease.legacy164.codec;

import java.util.HashSet;
import java.util.Set;

/**
 * PreNetty release 协议世代的降级方言表（b1.8 – 1.6.4）。
 * <p>
 * 每个世代在包 id 集合、包字段宽度、以及"是否存在某个包"上都不同。
 * 由于 PreNetty 线格式没有长度前缀，向低版本发送它不认识的包 id 或宽一字节的
 * 字段都会让客户端直接错位断连，所以发送侧必须按世代白名单过滤并改写字段。
 * <p>
 * 字段口径逐项取自 ViaLegacy 各世代 {@code ClientboundPacketsXxx}/{@code ServerboundPacketsXxx}
 * 的读取桩（{@code skipBytes} 与 {@code PreNettyTypes}），并注明对应版本。
 */
public final class LegacyDialect {

    public enum Kind {
        /** 1.6.1 / 1.6.2 / 1.6.3-pre / 1.6.4 */
        V1_6_X,
        /** 1.5.0 / 1.5.1 / 1.5.2 */
        V1_5_X,
        /** 1.4.6 / 1.4.7 */
        V1_4_6_X,
        /** 1.4.4 / 1.4.5 */
        V1_4_4_X,
        /** 1.4.2 / 1.4.3-pre */
        V1_4_2_X,
        /** 1.3.1 / 1.3.2 */
        V1_3_X,
        /** 1.2.4 – 1.2.5（协议 29，有 PLAYER_ABILITIES） */
        V1_2_4_5,
        /** 1.2.1 – 1.2.3（协议 28，没有 PLAYER_ABILITIES） */
        V1_2_1_3,
        /** 1.1 / 1.1.2 */
        V1_1_X,
        /** 1.0.0 / 1.0.1 */
        V1_0_X,
        /** Beta 1.8 / 1.8.1 */
        B1_8_X
    }

    /**
     * 1.0–1.2 中"必带 NBT"的物品 id（ViaLegacy NbtItemList1_2_4 中值为 true 的 49 项：
     * 全部工具 256–317、钓鱼竿 346、剪刀 359）。这些物品的栈在 1.0–1.2 客户端里
     * 一定会读写一段 NBT，发送/读取时必须补 TAG_End，否则字节流错位。
     */
    private static final int[] LEGACY_NBT_ITEMS = {
            256, 257, 258, 259, 261, 267, 268, 269, 270, 271, 272, 273, 274, 275, 276, 277,
            278, 279, 283, 284, 285, 286, 290, 291, 292, 293, 294, 298, 299, 300, 301, 302,
            303, 304, 305, 306, 307, 308, 309, 310, 311, 312, 313, 314, 315, 316, 317, 346, 359
    };

    /**
     * b1.8 – 1.1 的基础白名单。这些 id 在 b1.8/1.0/1.1 上确有定义，且字段宽度与我们发送的一致。
     * 0x10（持握物品）、0x23（头部朝向）在 1.0/1.1 协议表里<b>不存在</b>，0xCA 也不存在；
     * 只有 1.2 起才有 0x23/0xCA/0xFA，1.3 起才有 0x10/0x38。
     */
    private static final Set<Integer> BASE_OLD = new HashSet<>();

    static {
        BASE_OLD.add(0x00); // KeepAlive
        BASE_OLD.add(0x01); // Login
        BASE_OLD.add(0x03); // Chat
        BASE_OLD.add(0x04); // SetTime
        BASE_OLD.add(0x05); // EntityEquipment
        BASE_OLD.add(0x06); // SpawnPosition
        BASE_OLD.add(0x08); // Health
        BASE_OLD.add(0x09); // Respawn
        BASE_OLD.add(0x0A); // Player (onGround only)
        BASE_OLD.add(0x0B); // Player Position
        BASE_OLD.add(0x0C); // Player Look
        BASE_OLD.add(0x0D); // Player Position + Look
        BASE_OLD.add(0x12); // Animate
        BASE_OLD.add(0x14); // SpawnPlayer
        BASE_OLD.add(0x16); // CollectItem
        BASE_OLD.add(0x17); // SpawnObject
        BASE_OLD.add(0x18); // SpawnMob
        BASE_OLD.add(0x19); // SpawnPainting
        BASE_OLD.add(0x1A); // SpawnExpOrb
        BASE_OLD.add(0x1C); // EntityVelocity
        BASE_OLD.add(0x1D); // DestroyEntity
        BASE_OLD.add(0x1E); // Entity
        BASE_OLD.add(0x1F); // Entity Rel Move
        BASE_OLD.add(0x20); // Entity Look
        BASE_OLD.add(0x21); // Entity Look + Rel Move
        BASE_OLD.add(0x22); // Entity Teleport
        BASE_OLD.add(0x26); // EntityEvent
        BASE_OLD.add(0x27); // AttachEntity
        BASE_OLD.add(0x28); // EntityMetadata
        BASE_OLD.add(0x29); // EntityEffect
        BASE_OLD.add(0x2A); // RemoveEntityEffect
        BASE_OLD.add(0x2B); // SetExperience（b1.8 载荷 4 字节，按世代另写）
        BASE_OLD.add(0x33); // ChunkData(LevelChunk)
        BASE_OLD.add(0x34); // MultiBlockChange
        BASE_OLD.add(0x35); // BlockChange
        BASE_OLD.add(0x64); // OpenWindow
        BASE_OLD.add(0x65); // CloseWindow
        BASE_OLD.add(0x67); // SetSlot
        BASE_OLD.add(0x68); // WindowItems
        BASE_OLD.add(0x69); // UpdateWindowProperty
        BASE_OLD.add(0x6A); // ConfirmTransaction
        BASE_OLD.add(0x6B); // SetCreativeSlot
        BASE_OLD.add(0xC9); // PlayerInfo
        BASE_OLD.add(0xFF); // Disconnect
    }

    private final Kind kind;
    private final Set<Integer> allowed;
    private final int protocolVersion;

    private LegacyDialect(Kind kind, int protocolVersion) {
        this.kind = kind;
        this.protocolVersion = protocolVersion;
        final Set<Integer> ids = new HashSet<>(BASE_OLD);
        // 1.0 起就存在、但各世代字段宽度不同的包（对照 ViaLegacy 各世代读取桩）：
        ids.add(0x11); // UseBed：int eid + byte(0) + int x + byte y + int z（14 字节）
        ids.add(0x36); // BlockAction：1.0–1.2.5 为 short y、无尾部 blockId；1.3+ 为 int y + short blockId
        ids.add(0x3C); // Explosion：坐标一直是 double
        ids.add(0x3D); // WorldEvent：1.0–1.3 无尾部布尔，1.4.2+ 才有
        ids.add(0x46); // ChangeGameState（byte reason + byte value）
        ids.add(0x47); // SpawnGlobalEntity
        if (protocolVersion < 51) {
            ids.add(0x15); // SpawnItem（1.0–1.4.5 有独立掉落物包）
        }
        ids.add(0x82); // UpdateSign
        ids.add(0x83); // MapData：1.0–1.4.5 长度为 1 字节，1.4.6+ 为 short
        if (atLeast(Kind.V1_1_X)) {
            ids.add(0xFA); // CustomPayload（1.1 起才有）
        }
        if (atLeast(Kind.V1_2_1_3)) {
            ids.add(0x23); // RotateHead（1.2.1 起才有）
        }
        if (atLeast(Kind.V1_2_4_5)) {
            ids.add(0xCA); // PlayerAbilities（1.2.1–1.2.3 没有，1.2.4 才加入）
        }
        if (atLeast(Kind.V1_2_1_3)) {
            ids.add(0x84); // BlockEntityData：1.2 是 23 字节旧格式（刷怪笼），1.3+ 是坐标+NBT
        }
        if (atLeast(Kind.V1_3_X)) {
            ids.add(0x38); // MapBulkChunk（1.3 起有）
            ids.add(0x37); // BlockDestruction（1.3 起才有）
            ids.add(0x3E); // CustomSound（1.3 起才有，和 1.4+ 同一线格式）
            ids.add(0xCB); // TabComplete（1.3 起才有）
        } else {
            ids.add(0x32); // PreChunk（仅 b1.8–1.2.x：1.3 起该包被移除）
        }
        if (protocolVersion >= 51) {
            ids.add(0x10); // SetCarriedItem 的 S→C 形态 1.4.6 才加入（1.4.2–1.4.5 没有）
        }
        if (atLeast(Kind.V1_5_X)) {
            ids.add(0x3F); // WorldParticles
            ids.add(0xCE); // ScoreboardObjective（1.5 起）
            ids.add(0xCF); // ScoreboardScore
            ids.add(0xD0); // ScoreboardDisplaySlot
            ids.add(0xD1); // ScoreboardTeam
        }
        if (protocolVersion >= 73) {
            ids.add(0x2C); // EntityProperties：1.6.1 就有（ViaLegacy 1.6.1 表 0x2C）
        }
        if (protocolVersion >= 74) {
            ids.add(0x85); // SignEditorOpen：1.6.2 起才有，1.6.1 收到会 Bad packet id
        }
        if (protocolVersion >= 17) {
            // AwardStats：1.0–1.5 为 int 统计 id + byte 数值（5 字节），1.6+ 为 int+int。
            // ViaLegacy 1.0 的 ClientboundPackets1_0_0.AWARD_STATS 就是 id 200。
            ids.add(0xC8);
        }
        if (protocolVersion <= 29) {
            ids.add(0x02); // Handshake（1.0–1.2 的登录校验应答；1.3+ 客户端下行包表已移除）
        } else {
            ids.add(0xFC); // SharedKey（1.3+ 加密握手）
            ids.add(0xFD); // ServerAuthData（1.3+ 加密握手）
        }
        this.allowed = ids;
    }

    public static LegacyDialect of(int protocolVersion) {
        // 快照协议号先归一到相邻正式版，再按正式版协议号选择字段布局。
        int canonical = LegacyProtocol.canonical(protocolVersion);
        return new LegacyDialect(kindOf(canonical), canonical);
    }

    public static Kind kindOf(int protocolVersion) {
        if (protocolVersion >= 73) {
            return Kind.V1_6_X;
        }
        if (protocolVersion >= 60) {
            return Kind.V1_5_X;
        }
        if (protocolVersion >= 51) {
            return Kind.V1_4_6_X;
        }
        if (protocolVersion >= 49) {
            return Kind.V1_4_4_X;
        }
        if (protocolVersion >= 47) {
            return Kind.V1_4_2_X;
        }
        if (protocolVersion >= 39) {
            return Kind.V1_3_X;
        }
        if (protocolVersion >= 29) {
            return Kind.V1_2_4_5;
        }
        if (protocolVersion >= 28) {
            return Kind.V1_2_1_3;
        }
        if (protocolVersion >= 23) {
            return Kind.V1_1_X;
        }
        if (protocolVersion >= 22) {
            return Kind.V1_0_X;
        }
        // Beta 1.8 系列（15/16 归一为 17）：无 NBT 物品栈，SetExperience 为 4 字节。
        return Kind.B1_8_X;
    }

    private boolean atLeast(Kind other) {
        return this.kind.ordinal() <= other.ordinal();
    }

    public Kind kind() {
        return kind;
    }

    /** 客户端原始协议号（17/22/23/28/29/39/47/49/51/60/61/73/74/77/78）。 */
    public int protocolVersion() {
        return protocolVersion;
    }

    /** 该世代是否接受 0x2C EntityProperties（1.6 独有）。 */
    public boolean supportsUpdateAttributes() {
        return atLeast(Kind.V1_6_X);
    }

    /** 聊天是否为 JSON 文本（1.6 起）。 */
    public boolean jsonChat() {
        return atLeast(Kind.V1_6_X);
    }

    /** BLOCK_EVENT(0x36) 的 y：1.0–1.6.4 全部版本均为 short（含 1.3+）。 */
    public boolean blockActionShortY() {
        return true;
    }

    /** BLOCK_EVENT(0x36) 尾部 blockId：1.3+ 才有。 */
    public boolean blockActionHasBlockId() {
        return this.protocolVersion >= 39;
    }

    /** LEVEL_EVENT(0x3D) 尾部 disableRelative 布尔：1.4.2+ 才有。 */
    public boolean worldEventTrailingBoolean() {
        return this.protocolVersion >= 47;
    }

    /** MAP_ITEM_DATA(0x83) 长度字段：1.0–1.4.2 为 1 字节，1.4.4+ 为 short。 */
    public boolean mapLengthShort() {
        return this.protocolVersion >= 49;
    }

    /** SPAWN_ITEM(0x15)：1.0–1.4.5 存在，1.4.6 起并入 AddEntity。 */
    public boolean hasSpawnItem() {
        return this.protocolVersion < 51;
    }

    /** 1.0–1.2.5 线上物品 id 带 +256 偏移。 */
    public boolean spawnItemIdOffset() {
        // 1.0 客户端的物品注册表 d[1]=石头、d[278]=钻石镐，和 1.6.4 同一套裸 id；
        // 早年误以为方块要 +256，实际 +256 会变成石镐，已废弃。
        return false;
    }

    /** 1.4.2–1.4.5 的 SPAWN_ITEM 把物品写成完整 1.3.1 物品栈（带 NBT 长度），1.0–1.3 是短 id。 */
    public boolean spawnItemItemStack() {
        return this.protocolVersion >= 47 && this.protocolVersion < 51;
    }

    /** BLOCK_ENTITY_DATA(0x84)：1.3+ 与 1.6.4 同布局（坐标 + NBT）。 */
    public boolean supportsBlockEntityData() {
        return this.protocolVersion >= 39;
    }

    /** 1.2.x 的 0x84 旧布局：坐标 + action + 3 个 int（目前只用于刷怪笼）。 */
    public boolean supportsLegacyTileEntityData() {
        return this.protocolVersion >= 25 && this.protocolVersion < 39;
    }

    /** SET_HEALTH 形态：0 = short 血量 + short 饱食度（8 字节，b1.8–1.5.2）；1 = float + short + float（10 字节，1.6+）。 */
    public int healthKind() {
        return atLeast(Kind.V1_6_X) ? 1 : 0;
    }

    /** SET_EXPERIENCE 形态：0 = byte + byte + short（4 字节，b1.8）；1 = float + short + short（8 字节，1.0+）。 */
    public int experienceKind() {
        return this.kind == Kind.B1_8_X ? 0 : 1;
    }

    /**
     * PLAYER_ABILITIES 形态：
     * <ul>
     *   <li>-1：无该包（b1.8–1.1；1.0/1.1 协议表里没有 0xCA）</li>
     *   <li>0：四个 boolean（1.2.4–1.2.5）</li>
     *   <li>1：byte 标志 + byte 飞行速度 + byte 行走速度（1.3–1.5）</li>
     *   <li>2：byte 标志 + float + float（1.6+）</li>
     * </ul>
     */
    public int abilitiesKind() {
        if (this.kind == Kind.B1_8_X || this.kind == Kind.V1_0_X || this.kind == Kind.V1_1_X) {
            return -1;
        }
        if (this.kind == Kind.V1_2_1_3) {
            return -1;
        }
        if (this.kind == Kind.V1_2_4_5) {
            return 0;
        }
        return atLeast(Kind.V1_6_X) ? 2 : 1;
    }

    /** SET_TIME 是否含世界年龄（两个 long）；1.3.x 只有当前时刻一个 long。 */
    public boolean timeHasWorldAge() {
        return atLeast(Kind.V1_4_2_X);
    }

    /** SpawnObject 是否带 pitch/yaw（1.4.6 起；1.4.2/1.4.4 没有这两个字节）。 */
    public boolean addEntityRotation() {
        return this.protocolVersion >= 51;
    }

    /** MapBulkChunk 是否有 skyLightSent 字节（1.4.6 起）。 */
    public boolean bulkChunkSkylight() {
        return atLeast(Kind.V1_4_6_X);
    }

    /**
     * MultiBlockChange 记录形态：1.2.1+（协议 28+）带 int payloadLength，每条 4 字节
     * （short packed + short(id&lt;&lt;4|meta)）；b1.8–1.1 没有 payloadLength，按 short[] + byte[] + byte[] 分三段。
     */
    public boolean mergedMultiBlockMeta() {
        return this.protocolVersion >= 28;
    }

    public boolean bulkChunkSupported() {
        return atLeast(Kind.V1_3_X);
    }

    /**
     * 区块下发形态：
     * <ul>
     *   <li>0：LevelChunk 13 字节头 + int 压缩长度 + 数据（b1.8 / 1.0 / 1.1）</li>
     *   <li>1：LevelChunk 13 字节头 + int 压缩长度 + int 未压缩长度 + 数据（1.2.x）</li>
     *   <li>2：MapBulkChunk（1.3+）</li>
     * </ul>
     */
    public int chunkKind() {
        if (this.protocolVersion == 73) {
            // 1.6.1 仍是 1.5.2 的旧区块包 0x33（13 字节头 + int 长度），
            // 0x21 新格式是 1.6.2 才引入的。按 1.6.4 发会让客户端整条流错位。
            return 5;
        }
        if (atLeast(Kind.V1_6_X)) {
            return 2;
        }
        if (atLeast(Kind.V1_3_X)) {
            // 1.3 – 1.5.2：逐区块 0x33，头里带 boolean fullChunk，
            // 每区段 12288 字节（含 add 数组），不用 0x38 批量包。
            return 5;
        }
        if (!atLeast(Kind.V1_2_1_3)) {
            // b1.8 / 1.0 / 1.1：17 字节头的整块格式（int x + short z + int bitMask + 3 个尺寸字节 + int 长度）。
            return 3;
        }
        // 1.2.1–1.2.5（协议 28/29）全部是 14 字节头（多一个 add-bitmap short 和一个未压缩长度 int）。
        // 反编译 1.2.3 客户端 sv.a 与 1.2.5 sz.a 完全一致。
        return atLeast(Kind.V1_2_1_3) ? 1 : 0;
    }

    /** SET_CARRIED_ITEM 槽位是否 short（1.4.6 起有该包且为 short；1.4.4 及更早没有该包）。 */
    public boolean heldItemWide() {
        return this.protocolVersion >= 51;
    }

    /** 客户端是否认识 S→C 的 SET_CARRIED_ITEM（0x10）：1.4.6 起；1.4.2/1.4.4 没有该包。 */
    public boolean hasCarriedItem() {
        return this.protocolVersion >= 51;
    }

    /** 1.3 起上行 USE_ITEM_ON 才带 cursorX/Y/Z 三分量。 */
    public boolean hasPlaceCursor() {
        return atLeast(Kind.V1_3_X);
    }

    /** PLAYER_ACTION 是否带 face 字段（1.0 起就有；1.0 反编译 sm.a 明确读 status+x+y+z+face）。 */
    public boolean hasDigFace() {
        return this.protocolVersion >= 22;
    }

    /** 物品栈 NBT 形态：0 = 无 NBT（b1.8）；1 = 仅工具类带 NBT（1.0–1.2）；2 = 恒有 NBT 标签段（1.3+）。 */
    public int itemStackNbtMode() {
        if (this.kind == Kind.B1_8_X) {
            return 0;
        }
        return atLeast(Kind.V1_3_X) ? 2 : 1;
    }

    /** 1.0–1.2 中该物品 id 是否必带 NBT 段。 */
    public boolean legacyNbtItem(int itemId) {
        for (int id : LEGACY_NBT_ITEMS) {
            if (id == itemId) {
                return true;
            }
        }
        return false;
    }

    /** SpawnPlayer 是否带 metadata 列表（1.3.1 起）。 */
    /**
     * REMOVE_ENTITIES（0x1D）形态：
     * <ul>
     *   <li>0 = byte 计数 + int 数组（1.3+，1.6.4 同）</li>
     *   <li>1 = 单个 int entityId，每个实体一条包（b1.8–1.2.x；反编译 1.2.5 {@code agx.a} 只读一个 int）</li>
     * </ul>
     */
    public int removeEntitiesKind() {
        return atLeast(Kind.V1_3_X) ? 0 : 1;
    }

    /** 兼容旧调用：是否使用 int 计数（已废弃，1.0–1.2 实为单 int 单包）。 */
    public boolean removeEntitiesIntCount() {
        return false;
    }

    /**
     * SET_EQUIPPED_ITEM（0x05）形态：
     * <ul>
     *   <li>0 = int entityId + short slot + 完整 ItemStack + NBT（1.3+）</li>
     *   <li>1 = int entityId + short slot + short itemId + short damage，无数量/NBT（b1.8–1.2.x；
     *       反编译 1.2.5 {@code ta.a} 共 8 字节）</li>
     * </ul>
     */
    public int equipmentKind() {
        return atLeast(Kind.V1_3_X) ? 0 : 1;
    }

    public boolean spawnPlayerMetadata() {
        return atLeast(Kind.V1_3_X);
    }

    /**
     * SpawnMob 头部类型。
     * <ul>
     *   <li>0 = 26B：int + byte type + xyz + yaw + pitch + headYaw + 三速度（1.6.x）</li>
     *   <li>1 = 26B：同上（1.3–1.5，仅 metadata 类型体系不同）</li>
     *   <li>2 = 20B：int + short type + xyz + yaw + pitch（1.2.x）</li>
     *   <li>3 = 19B：int + byte type + xyz + yaw + pitch（b1.8 / 1.0 / 1.1）</li>
     * </ul>
     */
    public int addMobKind() {
        if (atLeast(Kind.V1_3_X)) {
            return atLeast(Kind.V1_6_X) ? 0 : 1;
        }
        if (atLeast(Kind.V1_2_1_3)) {
            // 1.2.x：int + byte type + xyz + yaw + pitch + headYaw（20 字节），不是 short type。
            return 4;
        }
        return 3;
    }

    /**
     * Login 结构类型。
     * <ul>
     *   <li>0 = int + string(levelType) + 5 byte（1.3.1 起）</li>
     *   <li>1 = int + string(username) + string(levelType) + int gameMode + int dimension + 3 byte（1.2.x）</li>
     *   <li>2 = int + string + 8 + string + 8（1.1）</li>
     *   <li>3 = int + string + 16 byte（b1.8 / 1.0.x）</li>
     * </ul>
     */
    public int loginKind() {
        if (atLeast(Kind.V1_3_X)) {
            return 0;
        }
        if (atLeast(Kind.V1_2_1_3)) {
            return 1;
        }
        if (this.kind == Kind.V1_1_X) {
            return 2;
        }
        return 3;
    }

    /**
     * Respawn 结构类型。
     * <ul>
     *   <li>0 = 13 byte，无 levelType（b1.8 / 1.0.x）</li>
     *   <li>1 = 13 byte + string（1.1）</li>
     *   <li>2 = 8 byte + string（1.2 起）</li>
     * </ul>
     */
    public int respawnKind() {
        if (atLeast(Kind.V1_2_1_3)) {
            return 2;
        }
        if (this.kind == Kind.V1_1_X) {
            return 1;
        }
        return 0;
    }

    /** OpenWindow 尾部是否有 useProvidedTitle 字节（1.5.0 起有，1.4.6 及更早没有）。 */
    public boolean openWindowProvidedTitle() {
        return atLeast(Kind.V1_5_X);
    }

    /**
     * BlockChange 形态：
     * 0 = int x + byte y + int z + short (id&lt;&lt;4|meta)，共 11 字节（b1.8–1.2.x）；
     * 1 = int x + byte y + int z + short id + byte meta，共 12 字节（1.3+）。
     */
    public int blockChangeKind() {
        return atLeast(Kind.V1_3_X) ? 1 : 0;
    }

    /** 是否使用 1.3+ 的 MultiBlockChange 格式（1.2.x 用逐块 0x35 降级）。 */
    public boolean modernMultiBlock() {
        return atLeast(Kind.V1_3_X);
    }

    /** 该世代在下发区块前是否需要 PreChunk（0x32，1.0–1.6.4 全部需要）。 */
    public boolean preChunkRequired() {
        // 1.3 起 PreChunk 包被移除，客户端收到 ChunkData 直接建区块；再发 0x32 会被当成别的包解析。
        return !bulkChunkSupported();
    }

    /**
     * 下行包 id 归一化。
     * <p>1.0–1.6.4 的 SpawnPlayer 一直是 0x14（0x0C 是玩家朝向包，绝不能互相改写）；
     * 1.2.4–1.2.5 起才有 PlayerAbilities(0xCA)，更早版本不存在该包。
     *
     * @return 可发送的 id；-1 表示该版本不存在此包，直接丢弃
     */
    public int remapOutbound(int id) {
        if (atLeast(Kind.V1_3_X)) {
            return id;
        }
        if (id == 0xCA && this.kind != Kind.V1_2_4_5) {
            return -1;
        }
        return id;
    }

    public boolean allows(int packetId) {
        return allowed.contains(packetId & 0xFF);
    }

    public Set<Integer> allowedIds() {
        return allowed;
    }
}

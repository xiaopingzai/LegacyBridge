package com.github.dirtpowered.betatorelease.network.session;

import com.github.dirtpowered.betaprotocollib.model.Packet;
import com.github.dirtpowered.betaprotocollib.packet.Version_B1_7.data.V1_7_3KickDisconnectPacketData;
import com.github.dirtpowered.betatorelease.Main;
import com.github.dirtpowered.betatorelease.Server;
import com.github.dirtpowered.betatorelease.data.chunk.BlockStorage;
import com.github.dirtpowered.betatorelease.data.entity.cache.EntityCache;
import com.github.dirtpowered.betatorelease.model.ProtocolState;
import com.github.dirtpowered.betatorelease.network.registry.SessionRegistry;
import com.github.dirtpowered.betatorelease.proxy.ModernClient;
import com.github.dirtpowered.betatorelease.proxy.translator.BetaToModernHandler;
import com.github.dirtpowered.betatorelease.proxy.translator.registry.BetaToModernRegistry;
import io.netty.channel.Channel;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import lombok.Getter;
import lombok.Setter;

import java.net.SocketAddress;

public class Session extends SimpleChannelInboundHandler<Packet<?>> {

    @Getter
    private final Channel channel;

    private final SessionRegistry sessionRegistry;
    private final BetaToModernRegistry messageHandlerRegistry;

    @Getter
    private final Server server;

    /** 当前 128 格窗口底边（raw 坐标，32 的倍数）；clientY = rawY - windowBaseRaw。 */
    @Getter
    private int windowBaseRaw = BetaHeightShift.DEFAULT_BASE;
    /** 原始 Column 缓存，用于窗口滚动后重发区块。 */
    private final java.util.Map<Long, com.github.steveice10.mc.protocol.data.game.chunk.Column> windowChunks =
            new java.util.concurrent.ConcurrentHashMap<>();

    public void cacheWindowChunk(com.github.steveice10.mc.protocol.data.game.chunk.Column column) {
        if (column == null) return;
        final long key = ((long) column.getX() << 32) ^ (column.getZ() & 0xffffffffL);
        this.windowChunks.put(key, column);
    }

    public java.util.Collection<com.github.steveice10.mc.protocol.data.game.chunk.Column> getWindowChunks() {
        return this.windowChunks.values();
    }

    /** 同步单方块变更到窗口区块缓存，避免切换高度窗口重发时回退成旧方块。 */
    public void updateCachedBlock(int x, int rawY, int z, com.github.steveice10.mc.protocol.data.game.world.block.BlockState state) {
        if (state == null || rawY < 0) return;
        final long key = ((long) (x >> 4) << 32) ^ ((z >> 4) & 0xffffffffL);
        com.github.steveice10.mc.protocol.data.game.chunk.Column column = this.windowChunks.get(key);
        if (column == null) return;
        com.github.steveice10.mc.protocol.data.game.chunk.Chunk[] chunks = column.getChunks();
        final int ci = rawY >> 4;
        if (ci < 0 || ci >= chunks.length) return;
        com.github.steveice10.mc.protocol.data.game.chunk.Chunk chunk = chunks[ci];
        if (chunk == null) {
            chunk = new com.github.steveice10.mc.protocol.data.game.chunk.Chunk(column.hasSkylight());
            chunks[ci] = chunk;
        }
        chunk.getBlocks().set(x & 15, rawY & 15, z & 15, state);
    }

    /** 玩家 rawY 触达窗口边缘时滚动 32 格，并在已有区块时重发当前窗口切片，再把玩家按新坐标重定位。 */
    public void updateWindowForRawY(double rawY) {
        if (windowChunks == null) return;
        final int nb = BetaHeightShift.desiredBase(this.windowBaseRaw, rawY);
        if (nb == this.windowBaseRaw) return;
        setWindowBaseRaw(nb);
        resendWindowChunks();
        // 窗口平移后客户端坐标系整体变了（display = raw − base）：按新坐标把玩家位置重发一次（同传送包做法）。
        final com.github.dirtpowered.betaprotocollib.utils.Location loc = this.betaPlayer.getLocation();
        final double stance = rawY + 1.62D;
        sendPacket(new com.github.dirtpowered.betaprotocollib.packet.Version_B1_7.data.V1_7_3PlayerLookMovePacketData(
                loc.getX(), rawY, stance, loc.getZ(), loc.getYaw(), loc.getPitch(), this.betaPlayer.isOnGround()));
    }

    /** 仅切换窗口底边（不发区块），由位置翻译器在发送传送包与临时支撑方块之后再重发。 */
    public void setWindowBaseRaw(int nb) {
        if (nb == this.windowBaseRaw) return;
        this.windowBaseRaw = nb;
        Main.LOGGER.info("[Beta][高度窗口] 切换 baseRaw={} 缓存区块={}", nb, this.windowChunks == null ? -1 : this.windowChunks.size());
    }

    /** 按当前窗口重发所有已缓存区块切片。 */
    public void resendWindowChunks() {
        if (this.windowChunks != null && !this.windowChunks.isEmpty()) {
            com.github.dirtpowered.betatorelease.proxy.translator.clientbound.ServerChunkDataTranslator
                    .resendAll(this);
        }
    }

    /** 直接按客户端显示坐标发包，不做高度窗口平移（用于切换窗口瞬间的临时支撑方块）。 */
    public void sendPacketRaw(Packet<?> packet) {
        if (Boolean.TRUE.equals(this.channel.attr(com.github.dirtpowered.betatorelease.legacy164.codec.LegacyFlags.ALPHA_CLIENT).get())) {
            return;
        }
        this.channel.writeAndFlush(packet);
    }

    @Getter
    private final EntityCache entityCache;

    @Getter
    private final BlockStorage blockStorage;

    @Getter
    @Setter
    private ProtocolState protocolState;

    @Getter
    private final ModernClient modernClient;

    @Setter
    @Getter
    private String playerName;

    @Getter
    private final BetaPlayer betaPlayer;

    @Setter
    @Getter
    private boolean loggedIn;

    /** 已发送过回退标注的现代物品 key（id:data），避免聊天刷屏。 */
    @Getter
    private final java.util.Set<String> notifiedItems = java.util.concurrent.ConcurrentHashMap.newKeySet();

    public Session(Server server, Channel channel, final SessionRegistry sessionRegistry, BetaToModernRegistry betaToModernRegistry) {
        this.server = server;
        this.channel = channel;
        this.sessionRegistry = sessionRegistry;
        this.messageHandlerRegistry = betaToModernRegistry;
        this.protocolState = ProtocolState.HANDSHAKE;
        this.modernClient = new ModernClient(this);
        this.betaPlayer = new BetaPlayer(this);
        this.entityCache = new EntityCache();
        this.blockStorage = new BlockStorage();
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private void processPacket(Packet<?> packet) {
        BetaHeightShift.toServer(packet, this.windowBaseRaw);
        final BetaToModernHandler handler = messageHandlerRegistry.getMessageHandler(packet);
        if (handler != null) {
            try {
                handler.handlePacket(this, packet);
            } catch (Exception e) {
                Main.LOGGER.error("error while handling packet: {}", e.getMessage(), e);
            }
        } else {
            Main.LOGGER.error("missing 'BetaToModern' translator for {}", packet.getClass().getSimpleName());
        }
    }

    /**
     * Alpha 1.2.6 与 b1.7.3 包 id 相同但 Alpha 客户端不认识的包，直接丢弃，避免 Bad packet id 断连。
     */
    private static final Set<String> ALPHA_DROP = new HashSet<>(Arrays.asList(
            "UpdateProgressPacket", "EntityMetadataPacket", "UpdateSignPacket", "PlayNoteblockPacket",
            "SoundEffectPacket", "StatisticsPacket", "ExplosionPacket", "ThunderboltPacket",
            "MapDataPacket", "TransactionPacket", "WindowClickPacket", "UpdateProgress",
            "BedAndWeatherPacket", "SleepPacket", "PaintingPacket",
            // Alpha 的 0x05 是“持有物/装备数组”（只认实体 id -1/-2/-3），与 Beta 的 (实体,槽位,物品,耐久) 布局不同。
            "EntityEquipmentPacket",
            // Alpha 握手应答我们已经在接入层自己回了，beta 编码器再发一条会多出字节。
            "HandshakePacket",
            // Alpha 1.2.6 的包 id 表只到 60，窗口/背包类包（100+）一律没有。
            "OpenWindowPacket", "CloseWindowPacket", "SetSlotPacket", "WindowItemsPacket"));

    /** Alpha 客户端世界里“其他玩家”实体的 id 集合（NamedEntitySpawn 来的）：只有这些实体能收 Alpha 0x10 手持物品包——
     *  Alpha 的 0x10 处理里会把实体强转成 eb（玩家），对骷髅/僵尸等怪物发这个包会 ClassCastException 直接把客户端弄崩。 */
    private final Set<Integer> alphaPlayerIds = java.util.concurrent.ConcurrentHashMap.newKeySet();

    /** Alpha 1.2.6 背包快照：现代服务端 window 0 的 45 个槽位（0 合成结果、1–4 合成格、5–8 护甲、9–35 背包、36–44 快捷栏）。 */
    private final com.github.dirtpowered.betaprotocollib.data.BetaItemStack[] alphaWindow =
            new com.github.dirtpowered.betaprotocollib.data.BetaItemStack[45];

    public void sendPacket(Packet<?> packet) {
        final boolean alpha = Boolean.TRUE.equals(
                this.channel.attr(com.github.dirtpowered.betatorelease.legacy164.codec.LegacyFlags.ALPHA_CLIENT).get());
        if (BetaHeightShift.toClient(packet, this.windowBaseRaw) == null) {
            return;
        }
        if (alpha && sendToAlpha(packet)) {
            return;
        }
        this.channel.writeAndFlush(packet);
    }

    /**
     * Alpha 1.2.6 下行。返回 true 表示已按 Alpha 线格式发出（或已按规则丢弃），false 表示该包与 b1.7.3 布局一致，
     * 交给 Beta 协议编码器。Alpha 1.2.6 与 b1.7.3 的差异（由 client.jar 反编译核对）：
     * 字符串统一是 Java writeUTF（modified UTF-8，2 字节字节长度）而非 UTF-16BE；
     * 掉落物(0x15)无 damage 字段；生物(0x18)无 DataWatcher 尾巴；载具/抛射物(0x17)只有 实体id+类型+xyz；
     * 生命值(0x08)是 byte；重生(0x09)无负载；0x05/0x11/0x19 语义与 Beta 不同（丢弃）。
     */
    private boolean sendToAlpha(Packet<?> packet) {
        final String name = packet.getPacketClass().getSimpleName();
        // 背包窗口（window 0）：Alpha 1.2.6 的包表里没有 SetSlot / WindowItems（id 100+ 都没有），
        // 它接收背包的方式是 0x05 “背包数组”包（实体 id -1 主背包 37 格、-2/-3 各 4 格），所以把
        // window 0 的槽位快照换算成 Alpha 的三段数组整包推送。其它窗口（箱子 / 工作台）Alpha 不支持，丢弃。
        if (packet instanceof com.github.dirtpowered.betaprotocollib.packet.Version_B1_7.data.V1_7_3WindowItemsPacketData wi) {
            if (wi.getWindowId() == 0) {
                alphaApplyWindowItems(wi.getItemStacks());
            }
            return true;
        }
        if (packet instanceof com.github.dirtpowered.betaprotocollib.packet.Version_B1_7.data.V1_7_3SetSlotPacketData ss) {
            if (ss.getWindowId() == 0) {
                alphaApplySetSlot(ss.getItemSlot(), ss.getItemStack());
            }
            return true;
        }
        // 其他玩家手持物品：Beta 0x05 EntityEquipment（槽位 0 = 主手）→ Alpha 0x10（int 实体 id + short 物品 id）。
        // Alpha 的 0x10 处理 ib.a(eq) 会把该实体当前格子里的物品换成给定 id（0 = 空手）；
        // 之前整条 EntityEquipment 被丢弃，所以 Alpha 里别的玩家永远空着手（连 1.6.4 玩家拿剑也看不到）。
        if (packet instanceof com.github.dirtpowered.betaprotocollib.packet.Version_B1_7.data.V1_7_3EntityEquipmentPacketData eq) {
            if (eq.getSlot() == 0 && alphaPlayerIds.contains(eq.getEntityId())) {
                final int item = eq.getItemId();
                io.netty.buffer.ByteBuf out = alphaBuffer(0x10);
                out.writeInt(eq.getEntityId());
                out.writeShort(item > 0 && alphaItemIdValid(item) ? item : 0);
                alphaFlush(out);
            }
            return true;
        }
        if (packet instanceof com.github.dirtpowered.betaprotocollib.packet.Version_B1_7.data.V1_7_3EntityDestroyPacketData destroyed) {
            this.alphaPlayerIds.remove(destroyed.getEntityId());
        }
        if (ALPHA_DROP.contains(name)) {
            return true;
        }
        // 登录应答：int + UTF + UTF + long + byte，beta 编码器写不出这个结构，按 Alpha 手写。
        if (packet instanceof com.github.dirtpowered.betaprotocollib.packet.Version_B1_7.data.V1_7_3LoginPacketData login) {
            io.netty.buffer.ByteBuf out = alphaBuffer(0x01);
            out.writeInt(login.getEntityId());
            writeUtf(out, "");
            writeUtf(out, "");
            out.writeLong(login.getSeed());
            out.writeByte(0);
            alphaFlush(out);
            return true;
        }
        if (packet instanceof com.github.dirtpowered.betaprotocollib.packet.Version_B1_7.data.V1_7_3ChatPacketData chat) {
            alphaStringPacket(0x03, chat.getMessage());
            return true;
        }
        if (packet instanceof V1_7_3KickDisconnectPacketData kick) {
            alphaStringPacket(0xFF, kick.getDisconnectReason());
            return true;
        }
        if (packet instanceof com.github.dirtpowered.betaprotocollib.packet.Version_B1_7.data.V1_7_3NamedEntitySpawnPacketData p) {
            this.alphaPlayerIds.add(p.getEntityId());
            io.netty.buffer.ByteBuf out = alphaBuffer(0x14);
            out.writeInt(p.getEntityId());
            writeUtf(out, p.getName() == null ? "" : p.getName());
            out.writeInt(p.getX());
            out.writeInt(p.getY());
            out.writeInt(p.getZ());
            out.writeByte(p.getRotation());
            out.writeByte(p.getPitch());
            out.writeShort(p.getCurrentItem() & 0xFFFF);
            alphaFlush(out);
            return true;
        }
        if (packet instanceof com.github.dirtpowered.betaprotocollib.packet.Version_B1_7.data.V1_7_3PickupSpawnPacketData p) {
            com.github.dirtpowered.betaprotocollib.data.BetaItemStack stack = p.getItemStack();
            if (stack == null || !alphaItemIdValid(stack.getBlockId())) {
                // Alpha 1.2.6 没有这个物品 id（b1.7.3 之后才加的，如骨头 352、染料 351）：客户端 dx.c[id] 为空，
                // 渲染掉落物时 fp.b() 会空指针崩溃 —— 整条不发。
                Main.LOGGER.debug("[Alpha] 掉落物 item={} 在 Alpha 1.2.6 不存在，跳过", stack == null ? -1 : stack.getBlockId());
                return true;
            }
            io.netty.buffer.ByteBuf out = alphaBuffer(0x15);
            out.writeInt(p.getEntityId());
            out.writeShort(stack == null ? 0 : stack.getBlockId());
            out.writeByte(stack == null ? 0 : stack.getAmount());
            out.writeInt(p.getX());
            out.writeInt(p.getY());
            out.writeInt(p.getZ());
            out.writeByte(0); // 初始速度，随后的 0x1C 实体速度包会给出真实值
            out.writeByte(0);
            out.writeByte(0);
            alphaFlush(out);
            return true;
        }
        if (packet instanceof com.github.dirtpowered.betaprotocollib.packet.Version_B1_7.data.V1_7_3MobSpawnPacketData p) {
            final int mapped = alphaMobType(p.getType() & 0xFF);
            if (mapped < 0) {
                return true; // Alpha 没有对应的生物类型，丢弃（否则客户端 fq.a 返回 null 空指针）
            }
            io.netty.buffer.ByteBuf out = alphaBuffer(0x18);
            out.writeInt(p.getEntityId());
            out.writeByte(mapped);
            out.writeInt(p.getX());
            out.writeInt(p.getY());
            out.writeInt(p.getZ());
            out.writeByte(p.getYaw());
            out.writeByte(p.getPitch());
            alphaFlush(out);
            return true;
        }
        if (packet instanceof com.github.dirtpowered.betaprotocollib.packet.Version_B1_7.data.V1_7_3VehicleSpawnPacketData p) {
            final int mapped = alphaVehicleType(p.getType());
            if (mapped < 0) {
                return true;
            }
            io.netty.buffer.ByteBuf out = alphaBuffer(0x17);
            out.writeInt(p.getEntityId());
            out.writeByte(mapped);
            out.writeInt(p.getX());
            out.writeInt(p.getY());
            out.writeInt(p.getZ());
            alphaFlush(out);
            return true;
        }
        if (packet instanceof com.github.dirtpowered.betaprotocollib.packet.Version_B1_7.data.V1_7_3UpdateHealthPacketData p) {
            io.netty.buffer.ByteBuf out = alphaBuffer(0x08);
            out.writeByte(Math.max(0, Math.min(255, p.getHealth())));
            alphaFlush(out);
            return true;
        }
        if (packet instanceof com.github.dirtpowered.betaprotocollib.packet.Version_B1_7.data.V1_7_3RespawnPacketData) {
            // Alpha 0x09 无负载，客户端收到后只是保存一次 level.dat（不会清世界）。
            alphaFlush(alphaBuffer(0x09));
            return true;
        }
        return false;
    }

    private void alphaApplyWindowItems(com.github.dirtpowered.betaprotocollib.data.BetaItemStack[] items) {
        java.util.Arrays.fill(this.alphaWindow, null);
        if (items != null) {
            System.arraycopy(items, 0, this.alphaWindow, 0, Math.min(items.length, this.alphaWindow.length));
        }
        alphaPushInventory();
    }

    private void alphaApplySetSlot(int slot, com.github.dirtpowered.betaprotocollib.data.BetaItemStack stack) {
        if (slot < 0 || slot >= this.alphaWindow.length) {
            return;
        }
        this.alphaWindow[slot] = stack;
        alphaPushInventory();
    }

    /** 把 window 0 快照按 Alpha 的三段式背包（-1 主背包 37 格、-2/-3 各 4 格护甲）用 0x05 整包发给客户端。 */
    private void alphaPushInventory() {
        final com.github.dirtpowered.betaprotocollib.data.BetaItemStack[] main =
                new com.github.dirtpowered.betaprotocollib.data.BetaItemStack[37];
        // 快捷栏 36–44 → 0–8；主背包 9–35 → 9–35；37 号格 Alpha 不用，保持空。
        for (int i = 0; i < 9; i++) {
            main[i] = this.alphaWindow[36 + i];
        }
        System.arraycopy(this.alphaWindow, 9, main, 9, 27);
        final com.github.dirtpowered.betaprotocollib.data.BetaItemStack[] armor =
                new com.github.dirtpowered.betaprotocollib.data.BetaItemStack[4];
        System.arraycopy(this.alphaWindow, 5, armor, 0, 4);
        alphaSendInventoryArray(-1, main);
        alphaSendInventoryArray(-2, armor);
        alphaSendInventoryArray(-3, armor);
    }

    /** 0x05：int 实体id、short 格数，每格 short 物品id（-1 为空）+ byte 数量 + short 耐久。 */
    private void alphaSendInventoryArray(int entityId, com.github.dirtpowered.betaprotocollib.data.BetaItemStack[] slots) {
        io.netty.buffer.ByteBuf out = alphaBuffer(0x05);
        out.writeInt(entityId);
        out.writeShort(slots.length);
        for (com.github.dirtpowered.betaprotocollib.data.BetaItemStack stack : slots) {
            if (stack == null || stack.getBlockId() <= 0 || stack.getAmount() <= 0
                    || !alphaItemIdValid(stack.getBlockId())) {
                // 背包里不认识的物品 id 也当空格：Alpha 客户端渲染物品图标时 dx.c[id] 为空会空指针崩溃。
                out.writeShort(-1);
                continue;
            }
            out.writeShort(stack.getBlockId() & 0xFFFF);
            out.writeByte(Math.min(127, stack.getAmount()));
            out.writeShort(stack.getData() & 0xFFFF);
        }
        alphaFlush(out);
    }

    /**
     * Alpha 1.2.6 客户端切换手持物品时只发“手持物品 id”（没有槽位号）：在快捷栏 36–44 槽里找到同 id 的物品槽，
     * 再按现代协议通知服务端“切换快捷栏槽位”。
     */
    public void alphaHeldItemChanged(int itemId) {
        if (itemId <= 0) {
            return;
        }
        for (int i = 0; i < 9; i++) {
            com.github.dirtpowered.betaprotocollib.data.BetaItemStack stack = this.alphaWindow[36 + i];
            if (stack != null && stack.getBlockId() == itemId) {
                getModernClient().sendModernPacket(
                        new com.github.steveice10.mc.protocol.packet.ingame.client.player.ClientPlayerChangeHeldItemPacket(i));
                return;
            }
        }
    }

    /**
     * Alpha 1.2.6 的物品 id 只有：0–255（方块物品）+ 256–350（dx 注册表 94 个）+ 2256 / 2257（两张唱片）。
     * 其它 id 在客户端 dx.c[id] 是 null，渲染时 fp.b() 空指针崩溃。
     */
    public static boolean alphaItemIdValid(int id) {
        return (id >= 0 && id <= 350) || id == 2256 || id == 2257;
    }

    /** 当前会话是否来自 Alpha 1.2.6 客户端。 */
    public boolean isAlphaClient() {
        return Boolean.TRUE.equals(
                this.channel.attr(com.github.dirtpowered.betatorelease.legacy164.codec.LegacyFlags.ALPHA_CLIENT).get());
    }

    /**
     * Alpha 1.2.6 只注册了方块 id 1–20、35、37–91（用客户端 nq.m 注册表逐项核对）。
     * b1.7.3 才加入的方块（青金石块 22、音符盒 25、高草丛 31、活塞 33/34/36、蛋糕 92、中继器 93/94、
     * 上锁箱子 95、活板门 96）发给 Alpha 会让客户端在 nq.m[id] 上空指针崩溃，这里替换成 Alpha 认识的方块。
     */
    public com.github.dirtpowered.betatorelease.data.remap.BlockMappings.RemappedBlock alphaBlock(
            com.github.dirtpowered.betatorelease.data.remap.BlockMappings.RemappedBlock r) {
        if (r == null || !isAlphaClient()) {
            return r;
        }
        final int id = r.blockId();
        switch (id) {
            case 22:
                return new com.github.dirtpowered.betatorelease.data.remap.BlockMappings.RemappedBlock(35, 11); // 青金石块 -> 蓝色羊毛
            case 25:
                return new com.github.dirtpowered.betatorelease.data.remap.BlockMappings.RemappedBlock(84, 0); // 音符盒 -> 唱片机
            case 92:
                return new com.github.dirtpowered.betatorelease.data.remap.BlockMappings.RemappedBlock(0, 0); // 蛋糕 -> 空气
            case 93:
                return new com.github.dirtpowered.betatorelease.data.remap.BlockMappings.RemappedBlock(75, 0); // 中继器(关) -> 红石火把(灭)
            case 94:
                return new com.github.dirtpowered.betatorelease.data.remap.BlockMappings.RemappedBlock(76, 0); // 中继器(开) -> 红石火把(亮)
            case 95:
                return new com.github.dirtpowered.betatorelease.data.remap.BlockMappings.RemappedBlock(54, 0); // 上锁箱子 -> 箱子
            case 96:
                return new com.github.dirtpowered.betatorelease.data.remap.BlockMappings.RemappedBlock(64, 0); // 活板门 -> 木门
            default:
                break;
        }
        if ((id >= 21 && id <= 34) || id == 36) {
            return new com.github.dirtpowered.betatorelease.data.remap.BlockMappings.RemappedBlock(0, 0); // 高草丛/活塞等 Alpha 没有 -> 空气
        }
        return r;
    }

    private io.netty.buffer.ByteBuf alphaBuffer(int packetId) {
        return this.channel.alloc().buffer().writeByte(packetId);
    }

    private void alphaFlush(io.netty.buffer.ByteBuf out) {
        this.channel.writeAndFlush(out);
    }

    private void alphaStringPacket(int packetId, String value) {
        io.netty.buffer.ByteBuf out = alphaBuffer(packetId);
        writeUtf(out, value == null ? "" : value);
        alphaFlush(out);
    }

    /** b1.7.3 生物类型 → Alpha 1.2.6 类型码（fq 注册表）；Alpha 没有的返回 -1。 */
    private static int alphaMobType(int betaType) {
        switch (betaType) {
            case 50: case 51: case 52: case 53: case 54: case 55: case 56: case 57:
            case 90: case 91: case 92: case 93:
                return betaType;
            default:
                return -1; // 94 鱿鱼 / 95 狼等 Alpha 没有
        }
    }

    /** b1.7.3 对象/载具类型 → Alpha 1.2.6 0x17 类型码；Alpha 没有的返回 -1。 */
    private static int alphaVehicleType(int betaType) {
        switch (betaType) {
            case 1:   // 船
            case 10: case 11: case 12: // 矿车（普通/箱子/动力）
            case 50:  // 点燃的 TNT
            case 60:  // 箭
            case 61:  // 雪球
                return betaType;
            default:
                return -1; // 62 鸡蛋/药水、63 火球、70/71 下落方块、90 鱼钩 Alpha 都没有
        }
    }

    /** Alpha 的 writeUTF：2 字节字节长度 + Java modified UTF-8（与 DataInputStream.readUTF 对应）。 */
    private static void writeUtf(io.netty.buffer.ByteBuf out, String value) {
        java.io.ByteArrayOutputStream bytes = new java.io.ByteArrayOutputStream(value.length() + 16);
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c >= 0x0001 && c <= 0x007F) {
                bytes.write(c);
            } else if (c > 0x07FF) {
                bytes.write(0xE0 | ((c >> 12) & 0x0F));
                bytes.write(0x80 | ((c >> 6) & 0x3F));
                bytes.write(0x80 | (c & 0x3F));
            } else {
                bytes.write(0xC0 | ((c >> 6) & 0x1F));
                bytes.write(0x80 | (c & 0x3F));
            }
        }
        byte[] raw = bytes.toByteArray();
        out.writeShort(raw.length);
        out.writeBytes(raw);
    }

    @Override
    public void channelActive(final ChannelHandlerContext context) {
        this.sessionRegistry.addSession(this);

        Main.LOGGER.info("new connection from ip {}", getAddress());
        Main.LOGGER.info("session count: {}", sessionRegistry.getSessions().size());
    }

    @Override
    public void channelInactive(final ChannelHandlerContext context) {
        Main.LOGGER.info("disconnected {}", getAddress());
        this.sessionRegistry.removeSession(this);
        // disconnect from remote server too
        this.modernClient.disconnect("disconnected from remote server");
        context.close();
    }

    public SocketAddress getAddress() {
        return channel.remoteAddress();
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext context, Throwable cause) {
        Main.LOGGER.warn("closed connection: {} [{}]", cause.getLocalizedMessage(), getAddress(), cause);
        this.sessionRegistry.removeSession(this);
        context.close();
    }

    @Override
    protected void channelRead0(ChannelHandlerContext channelHandlerContext, Packet packet) {
        /* Server -> Client */
        processPacket(packet);
    }

    public void disconnect(String reason) {
        sendPacket(new V1_7_3KickDisconnectPacketData(reason));
    }
}
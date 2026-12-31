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

    /** 玩家 rawY 触达窗口边缘时滚动 32 格，并在已有区块时重发当前窗口切片。 */
    public void updateWindowForRawY(double rawY) {
        if (windowChunks == null) return;
        final int nb = BetaHeightShift.desiredBase(this.windowBaseRaw, rawY);
        if (nb == this.windowBaseRaw) return;
        setWindowBaseRaw(nb);
        resendWindowChunks();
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

    /** Alpha 1.2.6 客户端不认识的 beta 包：直接丢弃，避免 Bad packet id 断连。 */
    private static final Set<String> ALPHA_DROP = new HashSet<>(Arrays.asList(
            "UpdateProgressPacket", "EntityMetadataPacket", "UpdateSignPacket", "PlayNoteblockPacket",
            "SoundEffectPacket", "StatisticsPacket", "ExplosionPacket", "ThunderboltPacket",
            "MapDataPacket", "TransactionPacket", "WindowClickPacket", "UpdateProgress",
            "BedAndWeatherPacket",
            // Alpha 握手应答我们已经在接入层自己回了（writeUTF），beta 编码器再发一条会多出字节。
            "HandshakePacket",
            // Alpha 1.2.6 的包 id 表只到 60，窗口/背包类包（100+）一律没有。
            "OpenWindowPacket", "CloseWindowPacket", "SetSlotPacket", "WindowItemsPacket"));

    public void sendPacket(Packet<?> packet) {
        if (Boolean.TRUE.equals(this.channel.attr(com.github.dirtpowered.betatorelease.legacy164.codec.LegacyFlags.ALPHA_CLIENT).get())) {
            String name = packet.getPacketClass().getSimpleName();
            if (ALPHA_DROP.contains(name)) {
                return;
            }
            // Alpha 1.2.6 的登录应答是 int + UTF + UTF + long + byte，beta 的编码器写不出这个结构，
            // 直接按 Alpha 线格式手写一条，否则客户端从登录包开始整条流错位。
            if (packet instanceof com.github.dirtpowered.betaprotocollib.packet.Version_B1_7.data.V1_7_3LoginPacketData login) {
                io.netty.buffer.ByteBuf out = this.channel.alloc().buffer();
                out.writeByte(0x01);
                out.writeInt(login.getEntityId());
                writeUtf(out, "");
                writeUtf(out, "");
                out.writeLong(login.getSeed());
                out.writeByte(0);
                this.channel.writeAndFlush(out);
                return;
            }
        }
        BetaHeightShift.toClient(packet, this.windowBaseRaw);
        this.channel.writeAndFlush(packet);
    }

    /** Alpha 的 writeUTF：短长度 + UTF-8。 */
    private static void writeUtf(io.netty.buffer.ByteBuf out, String value) {
        byte[] raw = value.getBytes(java.nio.charset.StandardCharsets.UTF_8);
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
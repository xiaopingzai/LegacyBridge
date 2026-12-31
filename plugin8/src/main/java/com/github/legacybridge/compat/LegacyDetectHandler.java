package com.github.legacybridge.compat;

import io.netty.bootstrap.Bootstrap;
import io.netty.buffer.ByteBuf;
import io.netty.channel.Channel;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.channel.ChannelInitializer;
import io.netty.util.ReferenceCountUtil;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.logging.Logger;

/**
 * 主端口首包分流：现代客户端原样交给服务端；b1.7.3–1.6.4 客户端
 * 在同一个监听端口上被隧道到本机翻译代理，因此面板只开一个端口也能进。
 */
final class LegacyDetectHandler extends ChannelInboundHandlerAdapter {

    private final Logger logger;
    private final String proxyHost;
    private final int proxyPort;
    private final int viaPort;
    private boolean decided;
    private ByteBuf pending;

    /**
     * 服务端自身是否 1.18+（协议 757+）。
     * 只有 1.18+ 核心才需要把 1.17/1.17.1 客户端经 ViaProxy 降级；
     * 若服务端本身就是 1.17.x，再转给 ViaProxy 会形成「主端口 → ViaProxy → 主端口」回环，
     * 所以 1.17.x 服务端上的 755/756 必须直通给原服务端管线。
     */
    private static Boolean NEEDS_117_DOWNGRADE;

    static boolean needs117Downgrade() {
        if (NEEDS_117_DOWNGRADE == null) {
            boolean need = false;
            try {
                final String v = org.bukkit.Bukkit.getBukkitVersion();
                final String core = v == null ? "" : v.split("-")[0];
                final String[] parts = core.split("\\.");
                final int major = parts.length > 0 ? Integer.parseInt(parts[0].replaceAll("[^0-9]", "")) : 0;
                final int minor = parts.length > 1 ? Integer.parseInt(parts[1].replaceAll("[^0-9]", "")) : 0;
                final int patch = parts.length > 2 ? Integer.parseInt(parts[2].replaceAll("[^0-9]", "")) : 0;
                if (major > 1) {
                    need = true;
                } else if (major == 1) {
                    need = minor > 17 || (minor == 17 && patch >= 2);
                }
            } catch (Throwable ignored) {
                need = false;
            }
            NEEDS_117_DOWNGRADE = need;
        }
        return NEEDS_117_DOWNGRADE;
    }

    LegacyDetectHandler(Logger logger, String proxyHost, int proxyPort) {
        this(logger, proxyHost, proxyPort, -1);
    }

    LegacyDetectHandler(Logger logger, String proxyHost, int proxyPort, int viaPort) {
        this.logger = logger;
        this.proxyHost = proxyHost;
        this.proxyPort = proxyPort;
        this.viaPort = viaPort;
    }

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) {
        if (this.decided || !(msg instanceof ByteBuf)) {
            ctx.fireChannelRead(msg);
            return;
        }
        final ByteBuf buf = (ByteBuf) msg;
        if (buf.readableBytes() < 1) {
            ctx.fireChannelRead(buf);
            return;
        }
        if (this.pending == null) {
            // 分流器扣下首包自己持有；现代连接决定直通后再交还给管线释放。
            this.pending = buf;
        } else {
            final ByteBuf merged = ctx.alloc().buffer(this.pending.readableBytes() + buf.readableBytes());
            merged.writeBytes(this.pending).writeBytes(buf);
            this.pending.release();
            buf.release();
            this.pending = merged;
        }
        if (this.pending.readableBytes() < 1) return;

        final Channel channel = ctx.channel();
        final ByteBuf head = this.pending;
        final int first = head.getUnsignedByte(head.readerIndex());
        final int second = head.readableBytes() > 1 ? head.getUnsignedByte(head.readerIndex() + 1) : -1;

        if (first == 0xFE) {
            this.decided = true;
            this.pending = null;
            this.replyLegacyPing(ctx, head);
            return;
        }

        LegacyProtocol8.Flavor flavor = null;
        if (first == 0x01 && head.readableBytes() >= 5) {
            final int protocol = head.getInt(head.readerIndex() + 1);
            flavor = LegacyProtocol8.classifyLogin(protocol);
            if (flavor == null) flavor = LegacyProtocol8.Flavor.B1_8_COMPAT;
        } else if (first == 0x02) {
            flavor = LegacyProtocol8.classify(first, second);
        } else if (first != 0x01 && first != 0x02) {
            // 现代握手包：长度 VarInt + 包 ID 0x00 + 协议号 VarInt。
            // 1.17/1.17.1（协议 755/756）在 1.18+ 服务端上需要经 ViaProxy 降级，
            // 从主端口直接隧道过去，面板依然只需要开服务端主端口。
            final int protocol = parseModernProtocol(head);
            if (protocol == -1) {
                return;
            }
            if (this.viaPort > 0 && protocol > 0 && needsModernVia(protocol)) {
                this.decided = true;
                this.pending = null;
                this.logger.info("[LegacyBridge] 现代旧版客户端(协议 " + protocol + "，服务端协议 " + serverProtocol()
                        + ")经主端口转发到 ViaProxy 127.0.0.1:" + this.viaPort);
                this.tunnelToProxy(channel, head, this.viaPort);
                return;
            }
        }

        if (flavor == null || flavor == LegacyProtocol8.Flavor.MODERN
                || flavor == LegacyProtocol8.Flavor.V1_7_PASSTHROUGH) {
            // 现代客户端，或已有 ViaVersion/ViaRewind 处理的 1.7.x：交还首包后立即退出管线，
            // 避免分流器长期占用现代连接的首位处理器。
            this.decided = true;
            this.pending = null;
            ctx.pipeline().remove(this);
            ctx.fireChannelRead(head);
            return;
        }

        this.decided = true;
        this.pending = null;
        this.tunnelToProxy(channel, head, this.proxyPort);
    }

    /**
     * 现代握手的旧版客户端（1.7.x–1.16.5、1.17.x 等，协议号低于服务端）在 1.18+ / 较新服务端上
     * 需要经 ViaProxy 降级，从主端口直接隧道过去，面板依然只需要开服务端主端口。
     */
    static boolean needsModernVia(int protocol) {
        final int server = serverProtocol();
        if (server > 0) {
            return protocol < server;
        }
        // 取不到服务端协议号时的兜底：1.18+ 核心上，协议低于 1.18 的客户端都需要降级。
        return needs117Downgrade() && protocol < 757;
    }

    private static Integer SERVER_PROTOCOL;

    /** 服务端自身的协议号；取不到返回 -1。 */
    static int serverProtocol() {
        if (SERVER_PROTOCOL != null) return SERVER_PROTOCOL;
        int p = -1;
        try {
            final Object unsafe = org.bukkit.Bukkit.class.getMethod("getUnsafe").invoke(null);
            final Class<?> uv = Class.forName("org.bukkit.UnsafeValues");
            p = ((Number) uv.getMethod("getProtocolVersion").invoke(unsafe)).intValue();
        } catch (Throwable ignored) {
        }
        if (p <= 0) {
            try {
                final Class<?> sc = Class.forName("net.minecraft.SharedConstants");
                try {
                    p = ((Number) sc.getMethod("getProtocolVersion").invoke(null)).intValue();
                } catch (Throwable t) {
                    final Object cv = sc.getMethod("getCurrentVersion").invoke(null);
                    p = ((Number) cv.getClass().getMethod("getProtocolVersion").invoke(cv)).intValue();
                }
            } catch (Throwable ignored) {
            }
        }
        if (p <= 0) {
            p = protocolFromBukkitVersion();
        }
        SERVER_PROTOCOL = p;
        return p;
    }

    private static int protocolFromBukkitVersion() {
        try {
            final String v = org.bukkit.Bukkit.getBukkitVersion();
            if (v == null) return -1;
            final String core = v.split("-")[0];
            switch (core) {
                case "1.18":
                case "1.18.1": return 757;
                case "1.18.2": return 758;
                case "1.19": return 759;
                case "1.19.1":
                case "1.19.2": return 760;
                case "1.19.3": return 761;
                case "1.19.4": return 762;
                case "1.20":
                case "1.20.1": return 763;
                case "1.20.2": return 764;
                case "1.20.3":
                case "1.20.4": return 765;
                case "1.20.5":
                case "1.20.6": return 766;
                case "1.21":
                case "1.21.1": return 767;
                case "1.21.2":
                case "1.21.3": return 768;
                case "1.21.4": return 769;
                case "1.21.5": return 770;
                case "1.21.6": return 771;
                case "1.21.7":
                case "1.21.8": return 772;
                case "1.21.9":
                case "1.21.10": return 773;
                case "1.21.11": return 774;
                case "26.1":
                case "26.1.1":
                case "26.1.2": return 775;
                case "26.2": return 776;
                case "26.3": return 777;
                case "26.4": return 778;
                case "26.4.1": return 779;
                default: {
                    // 26.x 之后的未知小版本（如 26.5）：按主版本号递增兜底，避免退回 -1 导致老客户端不再走 ViaProxy。
                    if (core.startsWith("26.")) {
                        try {
                            final String[] parts = core.split("\\.");
                            final int minor = Integer.parseInt(parts[1]);
                            if (minor == 1) return 775;
                            if (minor == 2) return 776;
                            if (minor == 3) return 777;
                            if (minor == 4) return parts.length > 2 && !"0".equals(parts[2]) ? 779 : 778;
                            if (minor > 4) return 779 + (minor - 4);
                        } catch (Throwable ignored) {
                        }
                    }
                    return -1;
                }
            }
        } catch (Throwable t) {
            return -1;
        }
    }

    /** 返回协议号；数据还没到齐返回 -1；不是现代握手包返回 -2。 */
    private static int parseModernProtocol(ByteBuf buf) {
        final int start = buf.readerIndex();
        final int[] len = readVarInt(buf, start);
        if (len == null) {
            return buf.readableBytes() > 600 ? -2 : -1;
        }
        final int body = len[1];
        if (len[0] <= 0 || len[0] > 16384) return -2;
        if (body + len[0] > buf.writerIndex()) {
            return buf.readableBytes() > 600 ? -2 : -1;
        }
        final int[] packetId = readVarInt(buf, body);
        if (packetId == null) return -1;
        if (packetId[0] != 0) return -2;
        final int[] protocol = readVarInt(buf, packetId[1]);
        return protocol == null ? -1 : protocol[0];
    }

    private static int[] readVarInt(ByteBuf buf, int idx) {
        int value = 0;
        for (int i = 0; i < 5; i++) {
            if (idx >= buf.writerIndex()) return null;
            final int b = buf.getUnsignedByte(idx++);
            value |= (b & 0x7F) << (i * 7);
            if ((b & 0x80) == 0) return new int[]{value, idx};
        }
        return null;
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) throws Exception {
        if (this.pending != null) {
            this.pending.release();
            this.pending = null;
        }
        super.channelInactive(ctx);
    }

    private void tunnelToProxy(final Channel client, final ByteBuf first, final int targetPort) {
        final Bootstrap bootstrap = new Bootstrap();
        bootstrap.group(client.eventLoop());
        bootstrap.channel(client.getClass());
        bootstrap.handler(new ChannelInitializer<Channel>() {
            @Override
            protected void initChannel(Channel remote) {
                remote.pipeline().addLast(new RelayHandler(client));
            }
        });
        // 隧道建立期间暂停客户端读事件：否则握手后的后续包（如 LoginStart）
        // 可能在管线清空、RelayHandler 尚未装上的瞬间被读到并被丢弃，导致部分客户端直接 Disconnected。
        client.config().setAutoRead(false);
        final ChannelFuture future = bootstrap.connect(this.proxyHost, targetPort);
        future.addListener(new ChannelFutureListener() {
            @Override
            public void operationComplete(ChannelFuture f) {
                if (!f.isSuccess()) {
                    logger.warning("[LegacyBridge] " + Messages.t("老客户端隧道连接 ", "Legacy client tunnel connection to ") + proxyHost + ":" + targetPort
                            + " 失败: " + f.cause());
                    ReferenceCountUtil.release(first);
                    client.close();
                    return;
                }
                final Channel remote = f.channel();
                while (client.pipeline().first() != null) {
                    client.pipeline().removeFirst();
                }
                client.pipeline().addLast(new RelayHandler(remote));
                remote.writeAndFlush(first);
                client.config().setAutoRead(true);
            }
        });
    }

    private void replyLegacyPing(ChannelHandlerContext ctx, ByteBuf buf) {
        int protocol = 78;
        boolean extended = buf.readableBytes() >= 2
                && buf.getUnsignedByte(buf.readerIndex() + 1) == 0x01;
        boolean fullPing = false;
        try {
            if (buf.readableBytes() >= 3 && extended
                    && buf.getUnsignedByte(buf.readerIndex() + 2) == 0xFA) {
                fullPing = true;
                int idx = buf.readerIndex() + 3;
                if (buf.readableBytes() >= 5) {
                    final int len = buf.getUnsignedShort(idx);
                    idx += 2;
                    if (len > 0 && len <= 64 && buf.readableBytes() >= (idx - buf.readerIndex()) + len * 2 + 3) {
                        // MC|PingHost 字符串之后先是一个 short 剩余长度，再才是 1 字节协议号；
                        // 之前漏跳这 2 字节，导致所有 1.4–1.5.x 客户端探测都读到 0 并回落成 1.6.4(78)，
                        // 列表里显示红叉/1.6.4，Join Server 被禁用。
                        idx += len * 2 + 2;
                        protocol = buf.getUnsignedByte(idx);
                    }
                }
                if (protocol <= 0) protocol = 78;
            }
        } catch (RuntimeException ignored) {
            fullPing = true;
        }
        if (extended && !fullPing) {
            // 1.4.x–1.5.2 的列表探测只有 FE 01（不带 MC|PingHost 负载），单看探测包分不出小版本。
            // 回 1.5.2(61)：1.5.2 客户端会按协议号 61 判断兼容，不再显示红叉/1.6.4、Join Server 可用。
            protocol = 61;
        }

        // 1.4–1.6.4 的服务器列表只要带了 0x01，就期望 §1 五段式；
        // 只有 b1.7.3 及更早的裸 FE 才回三段式。
        final boolean modernPing = extended;
        final int replyProtocol = modernPing ? protocol : 78;
        String motd = "LegacyBridge";
        try {
            final String serverMotd = org.bukkit.Bukkit.getMotd();
            if (serverMotd != null && !serverMotd.isEmpty()) motd = serverMotd;
        } catch (Throwable ignored) {
        }
        motd = motd.replace('\n', ' ').replace('\r', ' ');
        final int online;
        final int max;
        try {
            online = org.bukkit.Bukkit.getOnlinePlayers().size();
            max = org.bukkit.Bukkit.getMaxPlayers();
        } catch (Throwable t) {
            return;
        }

        final String body = modernPing
                ? "\u00a71\u0000" + replyProtocol + "\u0000" + LegacyProtocol8.versionName(replyProtocol)
                  + "\u0000" + motd + "\u0000" + online + "\u0000" + max
                : motd + "\u00a7" + online + "\u00a7" + max;
        final ByteBuf out = ctx.alloc().buffer();
        out.writeByte(0xFF);
        out.writeShort(body.length());
        out.writeBytes(body.getBytes(StandardCharsets.UTF_16BE));
        // 必须从分流器自己的 context 往 head 写，绕过服务端的 VarInt 分帧器；
        // 否则 1.6.4 服务器列表会收到带长度前缀的 0xFF，显示“无法连接”。
        ctx.writeAndFlush(out).addListener(ChannelFutureListener.CLOSE);
        ReferenceCountUtil.release(buf);
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
        ctx.close();
    }
}

package com.github.dirtpowered.betatorelease.legacy164.codec;

import com.github.dirtpowered.betatorelease.Main;
import com.github.dirtpowered.betatorelease.Server;
import com.github.dirtpowered.betatorelease.network.codec.PipelineFactory;
import com.github.dirtpowered.betatorelease.network.registry.SessionRegistry;
import com.github.dirtpowered.betatorelease.network.session.Session;
import com.github.dirtpowered.betatorelease.legacy164.session.Legacy164Session;
import com.github.dirtpowered.betatorelease.proxy.translator.registry.BetaToModernRegistry;
import io.netty.buffer.ByteBuf;
import io.netty.channel.Channel;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;

import java.nio.charset.StandardCharsets;

/**
 * 服务端接入层版本嗅探。
 * <p>
 * 在协议库 decoder 之前读到首包原始字节，按 {@link LegacyProtocol} 分类：
 * 1.6.4(78)、1.6.1–1.6.3(73–77)、1.5.x、1.4.x、1.3.x、1.2.x、1.1、1.0、b1.8
 * 分别挂载对应的方言链；b1.7.3 走现有 beta 协议库链。
 * <p>
 * 注意：协议版本字段宽度（1 字节 / int）与首包 TCP 拆包边界需真机核对，见规划文档待核对清单。
 */
public class VersionSniffer164 extends ChannelInboundHandlerAdapter {

    private final Server server;
    private final Channel channel;
    private final SessionRegistry sessionRegistry;
    private final BetaToModernRegistry betaToModernRegistry;
    private boolean decided;
    private ByteBuf pending;
    private boolean earlyAckSent;

    public VersionSniffer164(Server server, Channel channel, SessionRegistry sessionRegistry,
                             BetaToModernRegistry betaToModernRegistry) {
        this.server = server;
        this.channel = channel;
        this.sessionRegistry = sessionRegistry;
        this.betaToModernRegistry = betaToModernRegistry;
    }

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) {
        if (decided || !(msg instanceof ByteBuf buf)) {
            ctx.fireChannelRead(msg);
            return;
        }
        if (pending != null) {
            pending.writeBytes(buf);
            buf.release();
            buf = pending;
            pending = null;
        }

        final int ri = buf.readerIndex();
        final int first = buf.getByte(ri) & 0xFF;
        Main.LOGGER.debug("[1.6.4][sniffer] 收到 first=0x{} readable={}", Integer.toHexString(first), buf.readableBytes());
        if (first == 0xFE) {
            // 服务器列表探测：在 sniffer 层直接回应，不能落到 beta/1.6.4 会话，
            // 否则 1.6.4 的 FE 01 会被 beta 链按老格式回，客户端显示“无法连接”。
            replyLegacyPing(ctx, buf);
            buf.release();
            return;
        }
        if (first == 0x01 && buf.readableBytes() >= 5) {
            // 1.0–1.2 的直连登录：协议号是包内 4 字节 int，首字节固定 0x01。
            final int protocol = buf.getInt(ri + 1);
            if (protocol == LegacyProtocol.ALPHA_1_2_6) {
                // Alpha 1.2.6：包 id 表与 b1.7.3 一致，但握手/登录是 writeUTF（UTF-8）。
                decided = true;
                String name = readUtf8(buf, ri + 5);
                Main.LOGGER.debug("[1.6.4] Alpha 1.2.6 登录: name={} -> 合成 b1.7.3 登录", name);
                buf.release();
                ctx.channel().attr(LegacyFlags.ALPHA_CLIENT).set(Boolean.TRUE);
                attachBeta(ctx);
                ctx.fireChannelRead(synthBetaLogin(ctx, name));
                return;
            }
            decided = true;
            final LegacyProtocol.Flavor flavor = LegacyProtocol.classifyLogin(protocol);
            if (flavor == null) {
                Main.LOGGER.warn("[1.6.4] 未知 0x01 首包协议号 {}，断开", protocol);
                ctx.close();
                return;
            }
            Main.LOGGER.debug("[1.6.4] 0x01 直连登录判定 protocol={} flavor={}", protocol, flavor);
            attachLegacy164(ctx, protocol);
            ctx.fireChannelRead(buf);
            return;
        }
        // 1.0–1.2 的握手包只有 "用户名;地址:端口" 字符串，没有协议号字节。
        // 包结构：0x02 + short 字符数 + UTF-16BE 字符串（注意长度字段在偏移 1，不在偏移 2）。
        // b1.7.3 / Alpha 的握手同样以 0x02 开头但只有用户名，靠分号区分。
        if (first == 0x02 && buf.readableBytes() >= 3) {
            // 1.2.2 起的 release 握手是 0x02 + 单字节协议号 + short 字符串长度，
            // 和 beta/alpha 的 "0x02 + short 长度" 完全不同。先按单字节协议号识别，
            // 否则会把 0x4E（1.6.4 的 78）当成 19968 字符的长度一直等下去（10 秒读超时踢线）。
            int protoByte = buf.getByte(ri + 1) & 0xFF;
            if (protoByte != 0) {
                LegacyProtocol.Flavor direct = LegacyProtocol.classify(0x02, protoByte);
                switch (direct) {
                    case R1_6_4, R1_6_COMPAT, R1_5_COMPAT, R1_4_COMPAT,
                         R1_3_COMPAT, R1_2_COMPAT, R1_1_COMPAT, R1_0_COMPAT, B1_8_COMPAT -> {
                        decided = true;
                        Main.LOGGER.debug("[1.6.4] release 握手 protocol={} flavor={}", protoByte, direct);
                        attachLegacy164(ctx, protoByte);
                        ctx.fireChannelRead(buf);
                        return;
                    }
                    default -> {
                        // 交给后面的字符串握手逻辑（beta / alpha / 1.0 / 1.1）。
                    }
                }
            }
            int len = buf.getUnsignedShort(ri + 1);
            // Alpha 1.2.6：握手是 writeUTF（短长度 + UTF-8 用户名），不是 UTF-16。
            if (len > 0 && len < 64 && buf.readableBytes() >= 3 + len) {
                int probe = buf.getByte(ri + 3) & 0xFF;
                if (probe >= 0x20 && probe < 0x7F) {
                    String name = buf.toString(ri + 3, len, StandardCharsets.UTF_8);
                    int loginAt = ri + 3 + len;
                    if (buf.readableBytes() >= 3 + len + 5 && (buf.getByte(loginAt) & 0xFF) == 0x01) {
                        decided = true;
                        Main.LOGGER.debug("[1.6.4] Alpha 1.2.6 握手+登录: name={} -> 合成 b1.7.3 登录", name);
                        buf.release();
                        ctx.channel().attr(LegacyFlags.ALPHA_CLIENT).set(Boolean.TRUE);
                        attachBeta(ctx);
                        ctx.fireChannelRead(synthBetaLogin(ctx, name));
                        return;
                    }
                    Main.LOGGER.debug("[1.6.4] Alpha 握手: {}，等待登录包", name);
                    if (!earlyAckSent) {
                        earlyAckSent = true;
                        ByteBuf ack = ctx.alloc().buffer(4);
                        ack.writeByte(0x02);
                        ack.writeShort(1);
                        ack.writeByte('-');
                        ctx.writeAndFlush(ack);
                    }
                    if (pending == null) pending = ctx.alloc().buffer();
                    pending.writeBytes(buf);
                    buf.release();
                    return;
                }
            }
            if (len > 0 && buf.readableBytes() < 3 + len * 2) {
                // 握手被 TCP 拆包，先攒齐整包再判定。
                if (pending == null) {
                    pending = ctx.alloc().buffer();
                }
                pending.writeBytes(buf);
                buf.release();
                return;
            }
            if (len > 0 && len < 256 && buf.readableBytes() >= 3 + len * 2) {
                String handshake = buf.toString(ri + 3, len * 2, StandardCharsets.UTF_16BE);
                if (handshake.indexOf(';') < 0) {
                    // 用户名-only 握手：既有 1.0/1.1（协议号在随后的 0x01 登录包里），
                    // 也有 b1.7.3（随后 0x01 带 14）。此时先回握手应答，等 0x01 再定链。
                    if (!earlyAckSent) {
                        earlyAckSent = true;
                        ByteBuf earlyAck = ctx.alloc().buffer(5);
                        earlyAck.writeByte(0x02);
                        earlyAck.writeShort(1);
                        earlyAck.writeChar('-');
                        ctx.writeAndFlush(earlyAck);
                    }
                    int loginOff = 3 + len * 2;
                    if (buf.readableBytes() >= loginOff + 5
                            && (buf.getByte(ri + loginOff) & 0xFF) == 0x01) {
                        decided = true;
                        int protocol = buf.getInt(ri + loginOff + 1);
                        if (protocol == LegacyProtocol.B1_7_3) {
                            // b1.7.3：整条（握手 + 登录）交给原生 beta 协议库。
                            Main.LOGGER.debug("[1.6.4] 用户名握手 + 登录协议号 {} -> 原生 beta 链", protocol);
                            attachBeta(ctx);
                            ctx.fireChannelRead(buf);
                            return;
                        }
                        Main.LOGGER.debug("[1.6.4] 用户名握手 + 登录协议号 {}", protocol);
                        if (LegacyProtocol.classifyLogin(protocol) == null) {
                            Main.LOGGER.warn("[1.6.4] 未知 0x01 登录协议号 {}，断开", protocol);
                            ctx.close();
                            return;
                        }
                        buf.skipBytes(loginOff);
                        attachLegacy164(ctx, protocol);
                        ctx.fireChannelRead(buf);
                        return;
                    }
                    // 0x01 还没到：整包（含握手）攒着，下一轮继续判定。
                    if (pending == null) {
                        pending = ctx.alloc().buffer();
                    }
                    pending.writeBytes(buf);
                    buf.release();
                    return;
                }
                if (handshake.indexOf(';') >= 0) {
                    buf.skipBytes(3 + len * 2);
                    pending = null;
                    Main.LOGGER.debug("[1.6.4] Pre1.3 握手: {}，等待登录协议号", handshake);
                    // 1.0–1.2 客户端发完握手会等服务器的握手应答（0x02 + 字符串 "-"）后才发登录包。
                    ByteBuf ack = ctx.alloc().buffer(5);
                    ack.writeByte(0x02);
                    ack.writeShort(1);
                    ack.writeChar('-');
                    ctx.writeAndFlush(ack);
                    // 登录包若同一 TCP 段内已到达，直接判定协议号。
                    if (buf.readableBytes() >= 5 && (buf.getByte(buf.readerIndex()) & 0xFF) == 0x01) {
                        int protocol = buf.getInt(buf.readerIndex() + 1);
                        Main.LOGGER.debug("[1.6.4] Pre1.3 登录协议号 {}", protocol);
                        attachLegacy164(ctx, protocol);
                        ctx.fireChannelRead(buf);
                    }
                    return;
                }
            }
        }

        final int second = buf.readableBytes() > 1 ? buf.getByte(1) & 0xFF : -1;
        final LegacyProtocol.Flavor flavor = LegacyProtocol.classify(first, second);
        decided = true;

        switch (flavor) {
            case R1_6_4, R1_6_COMPAT, R1_5_COMPAT, R1_4_COMPAT,
                 R1_3_COMPAT, R1_2_COMPAT, R1_1_COMPAT, R1_0_COMPAT, B1_8_COMPAT -> {
                attachLegacy164(ctx, second);
                ctx.fireChannelRead(buf);
            }
            case BETA_CHANNEL -> {
                attachBeta(ctx);
                ctx.fireChannelRead(buf);
            }
            case ALPHA_UNSUPPORTED, OLD_RELEASE_UNSUPPORTED -> rejectUnsupported(ctx, second);
            default -> {
                // MODERN：放行 Paper 原生链路（core 兜底，正常由插件接入层先判定）。
                ctx.fireChannelRead(buf);
            }
        }
    }

    /** 回应服务器列表探测：1.4+ 用 §1 格式，b1.7.3/1.2- 用 MOTD§在线§上限。 */
    private void replyLegacyPing(ChannelHandlerContext ctx, ByteBuf buf) {
        final int ri = buf.readerIndex();
        final int len = buf.readableBytes();
        final String motd = "\u00a7a\u00a7lLegacyBridge \u00a77| \u00a7f1.7.3-1.6.4";
        // 1.4–1.6 的列表探测：FE 01（1.4–1.5.2，不带负载）或 FE 01 FA MC|PingHost（1.6.x，带协议号）。
        boolean modern = len >= 2 && (buf.getByte(ri + 1) & 0xFF) == 0x01;
        boolean fullPing = modern && len > 2 && (buf.getByte(ri + 2) & 0xFF) == 0xFA;
        int protocol = 61; // 裸 FE 01 按 1.5.2 回，1.5.2 客户端列表里才不会显示不兼容
        if (fullPing) {
            protocol = 78;
            if (len >= 5) {
                final int chars = buf.getUnsignedShort(ri + 3);
                final int protoAt = ri + 5 + chars * 2 + 2; // 字符串后先有 short 剩余长度
                if (chars > 0 && chars <= 64 && len > protoAt - ri) {
                    protocol = buf.getByte(protoAt) & 0xFF;
                }
            }
        }
        final String response;
        if (modern) {
            response = "\u00a71\u0000" + protocol + "\u0000" + versionName(protocol)
                    + "\u0000" + motd + "\u0000" + 0 + "\u0000" + 20;
        } else {
            response = motd + "\u00a7" + 0 + "\u00a7" + 20;
        }
        final ByteBuf out = ctx.alloc().buffer();
        out.writeByte(0xFF);
        final byte[] payload = response.getBytes(StandardCharsets.UTF_16BE);
        out.writeShort(payload.length / 2);
        out.writeBytes(payload);
        ctx.writeAndFlush(out).addListener(ChannelFutureListener.CLOSE);
        Main.LOGGER.debug("[1.6.4] 服务器列表探测回应 modern={} 协议={}", modern, protocol);
    }

    private static String versionName(int protocol) {
        return LegacyProtocol.versionName(protocol);
    }

    /** 挂载 1.6.4 / 1.6.x / 1.5.x 编解码链与会话（同一套包 id，按协议号分支差异字段）。 */
    private void attachLegacy164(ChannelHandlerContext ctx, int protocolVersion) {
        // 1.6.4 客户端在下载地形/静止时长时间不发包，10 秒读写空闲超时会把正常会话掐断；
        // 该链路由后端心跳驱动，移除全局超时 handler。
        if (ctx.pipeline().get("timeout") != null) ctx.pipeline().remove("timeout");
        if (ctx.pipeline().get("idle_check") != null) ctx.pipeline().remove("idle_check");
        ctx.pipeline().addLast("mc_decoder", new Legacy164Decoder(protocolVersion));
        ctx.pipeline().addLast("mc_encoder", new Legacy164Encoder(protocolVersion));
        ctx.pipeline().addLast("user_session",
                new Legacy164Session(server, channel, protocolVersion));
        ctx.pipeline().remove(this);
    }

    /** 挂载现有 b1.7.3 协议库链与会话，行为与改造前一致。 */
    private void attachBeta(ChannelHandlerContext ctx) {
        ctx.pipeline().addLast("mc_pipeline", new PipelineFactory());
        ctx.pipeline().addLast("user_session",
                new Session(server, channel, sessionRegistry, betaToModernRegistry));
        ctx.pipeline().remove(this);
    }

    /** 未实现的 PreNetty 版本：回 0xFF 断开包并关闭连接。 */
    private void rejectUnsupported(ChannelHandlerContext ctx, int protocol) {
        String reason = "LegacyBridge: " + LegacyProtocol.versionName(protocol)
                + " client is not supported yet. Supported: b1.7.3 - 1.6.4.";
        ByteBuf out = ctx.alloc().buffer();
        out.writeByte(0xFF);
        byte[] payload = reason.getBytes(StandardCharsets.UTF_16BE);
        out.writeShort(payload.length / 2);
        out.writeBytes(payload);
        ctx.writeAndFlush(out).addListener(ChannelFutureListener.CLOSE);
        ctx.pipeline().remove(this);
    }

    /** 读 writeUTF（短长度 + UTF-8）字符串。 */
    private static String readUtf8(ByteBuf buf, int off) {
        int len = buf.getUnsignedShort(off);
        return buf.toString(off + 2, len, StandardCharsets.UTF_8);
    }

    /** 把 Alpha 会话伪装成 b1.7.3：合成 beta 握手 + 登录包，交给原生 beta 协议库。 */
    private static ByteBuf synthBetaLogin(ChannelHandlerContext ctx, String name) {
        ByteBuf out = ctx.alloc().buffer();
        out.writeByte(0x02);
        out.writeShort(name.length());
        out.writeBytes(name.getBytes(StandardCharsets.UTF_16BE));
        out.writeByte(0x01);
        out.writeInt(LegacyProtocol.B1_7_3);
        out.writeShort(name.length());
        out.writeBytes(name.getBytes(StandardCharsets.UTF_16BE));
        out.writeLong(0L);
        out.writeInt(0);
        return out;
    }
}

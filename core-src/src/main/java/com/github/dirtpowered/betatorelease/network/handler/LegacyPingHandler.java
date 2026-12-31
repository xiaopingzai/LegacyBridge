package com.github.dirtpowered.betatorelease.network.handler;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.util.ReferenceCountUtil;

import java.nio.charset.StandardCharsets;

/**
 * 独立代理模式下的老版本服务器列表应答。
 *
 * <p>1.4–1.6.4 客户端刷新列表时先发 {@code FE 01 FA + MC|PingHost}，1.3 及更早只发单字节 {@code FE}。
 * 代理本身不懂现代状态包，这里直接按请求里的协议号回 legacy 0xFF 应答，避免列表显示红叉。</p>
 */
public class LegacyPingHandler extends ChannelInboundHandlerAdapter {

    private ByteBuf pending;
    private boolean answered;
    private boolean scheduled;

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) {
        if (answered || !(msg instanceof ByteBuf)) {
            ctx.fireChannelRead(msg);
            return;
        }
        ByteBuf buf = (ByteBuf) msg;
        if (buf.readableBytes() == 0) {
            ReferenceCountUtil.release(buf);
            return;
        }
        int first = buf.getUnsignedByte(0);
        if (first != 0xFE) {
            ctx.pipeline().remove(this);
            ctx.fireChannelRead(buf);
            return;
        }
        if (pending == null) {
            pending = ctx.alloc().buffer();
        }
        pending.writeBytes(buf);
        ReferenceCountUtil.release(buf);

        if (!scheduled && pending.readableBytes() < 3) {
            scheduled = true;
            ctx.channel().eventLoop().schedule(() -> finish(ctx), 150, java.util.concurrent.TimeUnit.MILLISECONDS);
            return;
        }
        if (pending.readableBytes() >= 3) {
            finish(ctx);
        }
    }

    private void finish(ChannelHandlerContext ctx) {
        if (answered) {
            return;
        }
        answered = true;
        ByteBuf data = pending;
        pending = null;
        if (data == null) {
            return;
        }
        int protocol = parseProtocol(data);
        int bytes = data.readableBytes();
        data.release();
        com.github.dirtpowered.betatorelease.Main.LOGGER.info("[ping] finish bytes={} protocol={}", bytes, protocol);

        boolean fivePart = protocol >= 47; // 1.4.2 起为 §1 + 协议号 + 版本名 + MOTD + 在线 + 上限
        String motd = "LegacyBridge";
        String body = fivePart
                ? "\u00a71\u0000" + protocol + "\u0000" + versionName(protocol) + "\u0000" + motd + "\u00000\u000020"
                : motd + "\u00a70\u00a720";
        ByteBuf out = ctx.alloc().buffer();
        out.writeByte(0xFF);
        out.writeShort(body.length());
        out.writeCharSequence(body, StandardCharsets.UTF_16BE);
        ctx.writeAndFlush(out).addListener(f -> ctx.close());
    }

    private static int parseProtocol(ByteBuf buf) {
        try {
            // FE 01 FA <short 字符数> <UTF-16BE "MC|PingHost"> <short 剩余长度> <byte 协议号>
            int idx = 3;
            if (idx + 2 > buf.writerIndex()) {
                return 0;
            }
            int len = buf.getUnsignedShort(idx);
            idx += 2;
            if (len <= 0 || len > 64 || idx + len * 2 > buf.writerIndex()) {
                return 0;
            }
            String channel = buf.toString(idx, len * 2, StandardCharsets.UTF_16BE);
            if (!"MC|PingHost".equals(channel)) {
                return 0;
            }
            idx += len * 2;
            idx += 2; // 跳过剩余长度 short
            if (idx >= buf.writerIndex()) {
                return 0;
            }
            return buf.getUnsignedByte(idx);
        } catch (Throwable t) {
            return 0;
        }
    }

    private static String versionName(int protocol) {
        return com.github.dirtpowered.betatorelease.legacy164.codec.LegacyProtocol.versionName(protocol);
    }
}

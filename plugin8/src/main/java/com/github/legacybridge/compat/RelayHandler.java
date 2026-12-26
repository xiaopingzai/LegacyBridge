package com.github.legacybridge.compat;

import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.util.ReferenceCountUtil;

/** 主端口分流后的双向字节中继；不打印逐连接日志。 */
final class RelayHandler extends ChannelInboundHandlerAdapter {
    private final Channel other;

    RelayHandler(Channel other) {
        this.other = other;
    }

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) {
        if (this.other.isActive()) {
            // 先 write 不 flush，在 channelReadComplete 里统一 flush：
            // 一次事件循环读到的多个 TCP 片段/包合并成一次写出，减少系统调用，
            // 低配电脑上进服下载大量区块时明显更顺畅。
            this.other.write(msg);
        } else {
            ReferenceCountUtil.release(msg);
            ctx.close();
        }
    }

    @Override
    public void channelReadComplete(ChannelHandlerContext ctx) {
        if (this.other.isActive()) {
            this.other.flush();
        }
        ctx.fireChannelReadComplete();
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) {
        if (this.other.isActive()) this.other.close();
        ctx.fireChannelInactive();
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
        if (this.other.isActive()) this.other.close();
        ctx.close();
    }
}

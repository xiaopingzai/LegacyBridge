package com.github.dirtpowered.betatorelease.network.handler;

import com.github.dirtpowered.betatorelease.Main;
import io.netty.channel.ChannelDuplexHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelPromise;

/**
 * 调试用：记录通道关闭的发起方与调用栈，仅 -Dlegacybridge.traceClose=true 时挂载。
 */
public class CloseTraceHandler extends ChannelDuplexHandler {

    private final String label;

    public CloseTraceHandler(String label) {
        this.label = label;
    }

    @Override
    public void close(ChannelHandlerContext ctx, ChannelPromise promise) throws Exception {
        Main.LOGGER.warn("[关闭追踪] {} close() 被调用，调用栈：", label, new Throwable("close"));
        super.close(ctx, promise);
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) throws Exception {
        Main.LOGGER.warn("[关闭追踪] {} channelInactive active={}", label, ctx.channel().isActive());
        ctx.fireChannelInactive();
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
        Main.LOGGER.warn("[关闭追踪] {} 异常 {}", label, cause.toString());
        ctx.fireExceptionCaught(cause);
    }
}

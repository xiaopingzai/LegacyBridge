package com.github.dirtpowered.betatorelease.legacy164.codec;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToMessageEncoder;

import java.util.List;

/**
 * 1.6.4 下行编码器（代理 → 客户端）。
 * <p>
 * 实现 {@link Legacy164OutboundPacket} 的数据对象统一序列化为裸包：单字节包 id + 字段体。
 */
public class Legacy164Encoder extends MessageToMessageEncoder<Object> {

    private final LegacyDialect dialect;

    public Legacy164Encoder() {
        this(LegacyProtocol.V1_6_4);
    }

    public Legacy164Encoder(int protocolVersion) {
        this.dialect = LegacyDialect.of(protocolVersion);
    }

    /** 下行字节 dump 默认关闭，仅 -Dlegacybridge.dump=true 且 debug 级日志时输出，避免刷日志拖垮事件循环。 */
    private static final boolean DUMP = Boolean.getBoolean("legacybridge.dump");
    /** 调试用：-Dlegacybridge.outDrop=0x18,0x28 丢弃指定下行包，用于定位触发客户端断线的包。 */
    private static final java.util.Set<Integer> DROP = parseDrop(System.getProperty("legacybridge.outDrop"));
    /** 调试用：-Dlegacybridge.dropFile=/tmp/lbdrop.txt 时按文件内容热更新丢弃列表，便于不重启服务端做二分。 */
    private static final String DROP_FILE = System.getProperty("legacybridge.dropFile");
    private static final boolean HEX_DUMP = Boolean.getBoolean("legacybridge.hexDump");
    private static final boolean TRACE_OUT = Boolean.getBoolean("legacybridge.traceOut");
    private static long dropFileStamp = -1L;

    private static boolean dropped(int id) {
        if (DROP_FILE != null && !DROP_FILE.isEmpty()) {
            java.io.File f = new java.io.File(DROP_FILE);
            long stamp = f.lastModified();
            if (stamp != dropFileStamp) {
                dropFileStamp = stamp;
                String content = "";
                try {
                    content = new String(java.nio.file.Files.readAllBytes(f.toPath()), java.nio.charset.StandardCharsets.UTF_8).trim();
                } catch (Exception ignored) {
                }
                DROP.clear();
                DROP.addAll(parseDrop(content));
            }
        }
        return DROP.contains(id);
    }


    private static java.util.Set<Integer> parseDrop(String spec) {
        java.util.Set<Integer> set = new java.util.HashSet<>();
        if (spec == null || spec.isEmpty()) {
            return set;
        }
        for (String part : spec.split(",")) {
            String s = part.trim();
            if (s.isEmpty()) {
                continue;
            }
            try {
                set.add(Integer.decode(s.startsWith("0x") || s.startsWith("0X") ? s : "0x" + s));
            } catch (NumberFormatException ignored) {
            }
        }
        return set;
    }


    /**
     * 只接管下行数据包对象；原始的 ByteBuf（如 sendPacketsAtomic 合并后的批量缓冲）
     * 直接放行，不能被 MessageToMessageEncoder 的 finally release 再释放一次，
     * 否则会出现「写入已释放缓冲」的 srcIndex: 0 / refCnt: 0 告警。
     */
    @Override
    public boolean acceptOutboundMessage(Object msg) {
        return msg instanceof Legacy164OutboundPacket;
    }

    @Override
    protected void encode(ChannelHandlerContext ctx, Object message, List<Object> out) {
        if (message instanceof Legacy164OutboundPacket packet) {
            final int rawId = packet.getPacketId();
            final int id = this.dialect.remapOutbound(rawId);
            if (id < 0 || dropped(rawId) || !this.dialect.allows(id)) {
                // 该世代客户端协议表里不存在此包（或 remap 丢弃）：静默不发，避免旧客户端 Bad packet id 断线。
                return;
            }
            // 优化：包 id 直接写进同一个 ByteBuf，不再为每个包创建 body + packetId + 复合缓冲 3 个对象。
            final ByteBuf buf = ctx.alloc().buffer(64);
            buf.writeByte(id);
            packet.write(buf);
            final int len = buf.readableBytes() - 1;
            final int bodyStart = buf.readerIndex() + 1;
            if (HEX_DUMP) {
                final byte[] all = new byte[Math.min(len, 160)];
                buf.getBytes(bodyStart, all);
                final StringBuilder hx = new StringBuilder();
                for (byte b : all) hx.append(String.format("%02x", b));
                com.github.dirtpowered.betatorelease.Main.LOGGER.debug("[HEX] id=0x{} len={} {}", String.format("%02X", id), len, hx);
            }
            if (id == 0x14 && this.dialect.protocolVersion() < 39
                    && com.github.dirtpowered.betatorelease.Main.LOGGER.isDebugEnabled()) {
                final byte[] dbg = new byte[Math.min(len, 64)];
                buf.getBytes(bodyStart, dbg);
                final StringBuilder h = new StringBuilder();
                for (byte b : dbg) h.append(String.format("%02x ", b));
                com.github.dirtpowered.betatorelease.Main.LOGGER.debug("[1.6.4][0x14诊断] len={} hex={}", len, h.toString().trim());
            }
            if (TRACE_OUT) {
                com.github.dirtpowered.betatorelease.Main.LOGGER.debug("[1.6.4][下行] 0x{} len={}", String.format("%02X", id), len);
            }
            if (DUMP && com.github.dirtpowered.betatorelease.Main.LOGGER.isDebugEnabled()) {
                final byte[] copy = new byte[Math.min(len, 256)];
                buf.getBytes(bodyStart, copy);
                final StringBuilder hex = new StringBuilder();
                for (byte b : copy) {
                    hex.append(String.format("%02x ", b));
                }
                com.github.dirtpowered.betatorelease.Main.LOGGER.debug(
                        "[1.6.4][字节诊断] id=0x{} len={} hex={}",
                        Integer.toHexString(id), len, hex.toString().trim());
            }
            out.add(buf);
            return;
        }
        out.add(message);
    }

}

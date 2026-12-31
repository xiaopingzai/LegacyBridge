package com.github.dirtpowered.betatorelease.legacy164.proxy;

import java.io.File;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * ViaProxy 抛出未处理协议异常（“An unhandled error occurred …”）时，把排查需要的全部信息
 * 一次性写到翻译核心自己的工作目录（plugins/LegacyBridge/proxy/）：
 * <ul>
 *   <li>ViaProxy 发回来的踢出原因原文（含 ViaVersion 的 “Source N: 处理器类” 列表）；</li>
 *   <li>本端看到的异常链（如果有）；</li>
 *   <li>ViaProxy 自己日志里最近一次 {@code Caught unhandled netty exception} 及其堆栈。</li>
 * </ul>
 * 这样玩家只需要把这一个 txt 文件发给作者即可定位到具体出错的处理器。
 */
public final class ViaErrorDump {
    private ViaErrorDump() {
    }

    /** 写出诊断文件，返回文件名；失败返回 null（不影响正常踢出流程）。 */
    public static String write(String raw, String player, Throwable cause) {
        try {
            final File dir = new File(System.getProperty("user.dir", "."));
            final String name = "翻译错误-" + new SimpleDateFormat("yyyyMMdd-HHmmss").format(new Date()) + ".txt";
            final StringBuilder sb = new StringBuilder();
            sb.append("时间: ").append(new Date()).append("\r\n");
            sb.append("玩家: ").append(player == null ? "?" : player).append("\r\n");
            sb.append("\r\n===== ViaProxy 踢出原因原文 =====\r\n").append(raw == null ? "(null)" : raw).append("\r\n");
            if (cause != null) {
                final StringWriter sw = new StringWriter();
                cause.printStackTrace(new PrintWriter(sw));
                sb.append("\r\n===== 本端异常链 =====\r\n").append(sw).append("\r\n");
            }
            final String stack = readViaProxyStack(dir);
            if (stack != null) {
                sb.append("\r\n===== viaproxy.log 中的堆栈 =====\r\n").append(stack);
            } else {
                sb.append("\r\n（viaproxy.log 里暂未找到 Caught unhandled netty exception，堆栈可能还在缓冲，稍后可从 viaproxy.log 查看）\r\n");
            }
            final File out = new File(dir, name);
            Files.write(out.toPath(), sb.toString().getBytes(StandardCharsets.UTF_8));
            return name;
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** 从 ViaProxy 的日志里取最近一次未处理 netty 异常及后续堆栈（去掉 ANSI 颜色码）。 */
    private static String readViaProxyStack(File proxyDir) {
        final File parent = proxyDir.getParentFile();
        if (parent == null) {
            return null;
        }
        final File vp = new File(parent, "viaproxy");
        final File[] candidates = {
                new File(vp, "viaproxy.log"),
                new File(vp, "logs/latest.log"),
                new File(vp, "logs/debug.log")
        };
        for (File f : candidates) {
            if (!f.isFile()) {
                continue;
            }
            try {
                final List<String> lines = Files.readAllLines(f.toPath(), StandardCharsets.UTF_8);
                int idx = -1;
                for (int i = lines.size() - 1; i >= 0; i--) {
                    final String l = lines.get(i);
                    if (l.contains("unhandled netty exception") || l.contains("An unhandled error occurred")) {
                        idx = i;
                        break;
                    }
                }
                if (idx < 0) {
                    continue;
                }
                final StringBuilder out = new StringBuilder();
                final int end = Math.min(lines.size(), idx + 160);
                for (int i = Math.max(0, idx - 2); i < end; i++) {
                    out.append(stripAnsi(lines.get(i))).append("\r\n");
                }
                return out.toString();
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    private static String stripAnsi(String s) {
        return s == null ? "" : s.replaceAll("\u001B\\[[0-9;]*[A-Za-z]", "");
    }
}

package com.github.dirtpowered.betatorelease.legacy164.proxy;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * ViaProxy 遇到未处理的协议异常时，会把 ViaVersion 的 InformativeException 原文（开头是一句
 * “Please report the full error (...) on the Via support Discord ...”）作为踢出原因发给客户端。
 * 1.6.4 的踢出文本最多 256 个字符，真正有用的 “Source 0: 出错的处理器类” 排在 256 字符之后，
 * 玩家屏幕上只剩一段莫名其妙的英文（以及客户端二次解码时冒出来的 unknown packet id 255）。
 * <p>
 * 这里把那段原文压缩成：出错环节 + 诊断文件 + 底层异常，并保证不超过 256 字符；
 * 未压缩的完整原文仍会写进 proxy.log 的“后端断开”WARN 行，并另存为同目录的“翻译错误-时间.txt”。
 */
public final class ViaKickReason {
    /** 1.6.4 Disconnect 包（0xFF）字符串写入上限。 */
    public static final int LEGACY_MAX = 256;

    private static final Pattern SOURCE = Pattern.compile("Source \\d+: ([\\w.$]+)");
    private static final Pattern CAUSE = Pattern.compile("Caused by\\s*\\n?\\s*([\\w.$]+)(?::\\s*([^\\n]{0,80}))?");

    private ViaKickReason() {
    }

    /** 是否是 ViaProxy 的未处理异常踢出（ExceptionUtil.handleNettyException 生成的那段文字）。 */
    public static boolean isViaProxyUnhandledError(String raw) {
        return raw != null && raw.contains("An unhandled error occurred");
    }

    /** 普通踢出原因原样返回；ViaProxy 未处理异常则改写成能在 1.6.4 屏幕里看懂的说明。 */
    public static String format(String raw) {
        return format(raw, null);
    }

    /**
     * 同 {@link #format(String)}，并带上自动保存的诊断文件名（plugins/LegacyBridge/proxy/ 下）。
     * 顺序按重要性排：出错环节 → 诊断文件 → 底层异常，放不下时先截断底层异常。
     */
    public static String format(String raw, String dumpFileName) {
        if (!isViaProxyUnhandledError(raw)) {
            return raw;
        }
        String plain = raw.replaceAll("§.", "");
        List<String> sources = new ArrayList<>();
        Matcher sm = SOURCE.matcher(plain);
        while (sm.find() && sources.size() < 3) {
            sources.add(shortName(sm.group(1)));
        }
        String cause = null;
        Matcher cm = CAUSE.matcher(plain);
        while (cm.find()) {
            String msg = cm.group(2) == null ? "" : cm.group(2).trim();
            if (msg.length() > 70) {
                msg = msg.substring(0, 70) + "…";
            }
            cause = shortName(cm.group(1)) + (msg.isEmpty() ? "" : ": " + msg);
        }

        StringBuilder sb = new StringBuilder("§c服务端协议翻译出错，连接已断开");
        if (!sources.isEmpty()) {
            sb.append("\n§7出错环节: §f").append(String.join(" → ", sources));
        }
        if (dumpFileName != null) {
            sb.append("\n§7详细记录: §f").append(dumpFileName).append("（请发给作者）");
        } else {
            sb.append("\n§7完整堆栈见服务端 viaproxy.log 的 Caught unhandled netty exception");
        }
        if (cause != null) {
            final String line = "§7底层异常: §f" + cause;
            final int room = LEGACY_MAX - sb.length() - 1;
            if (room > 12) {
                sb.append("\n").append(line.length() > room ? line.substring(0, room - 1) + "…" : line);
            }
        }
        return clamp(sb.toString(), LEGACY_MAX);
    }

    private static String shortName(String fqcn) {
        int i = fqcn.lastIndexOf('.');
        return i >= 0 ? fqcn.substring(i + 1) : fqcn;
    }

    /** 1.6.4 踢出文本按字符数截断到 max（与 DisconnectPacket164 写出上限一致）。 */
    public static String clamp(String s, int max) {
        if (s == null || s.length() <= max) {
            return s;
        }
        return s.substring(0, max);
    }
}
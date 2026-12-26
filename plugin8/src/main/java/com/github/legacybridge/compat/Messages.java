package com.github.legacybridge.compat;

import java.util.Locale;

/**
 * 插件控制台日志的多语言支持：中文、美式英文、英式英文，另可切到中英双语。
 *
 * <p>只负责插件自身的启动/端口/代理日志；翻译核心的逐包调试日志不在这里，
 * 那些日志默认是 DEBUG，不会刷控制台。</p>
 */
public final class Messages {

    private static volatile String language = "zh_CN";

    private Messages() {
    }

    public static void init(String configured) {
        String value = configured == null ? "" : configured.trim().toLowerCase(Locale.ROOT).replace('-', '_');
        if (value.isEmpty() || "auto".equals(value)) {
            final Locale locale = Locale.getDefault();
            value = locale == null ? "zh_cn" : locale.toString().toLowerCase(Locale.ROOT);
        }
        if (value.startsWith("zh")) {
            language = "zh_CN";
        } else if (value.equals("en_gb") || value.startsWith("en_gb_")) {
            language = "en_GB";
        } else if (value.equals("bilingual") || value.equals("both")) {
            language = "bilingual";
        } else {
            language = "en_US";
        }
    }

    public static String t(String zh, String enUS, String enGB) {
        switch (language) {
            case "en_US":
                return enUS;
            case "en_GB":
                return enGB == null || enGB.isEmpty() ? enUS : enGB;
            case "bilingual":
                return zh + " / " + enUS;
            case "zh_CN":
            default:
                return zh;
        }
    }

    public static String t(String zh, String enUS) {
        return t(zh, enUS, enUS);
    }

    public static String language() {
        return language;
    }
}

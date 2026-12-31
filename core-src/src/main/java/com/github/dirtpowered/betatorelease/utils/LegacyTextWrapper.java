package com.github.dirtpowered.betatorelease.utils;

public class LegacyTextWrapper {
    private static final int CHAT_WINDOW_WIDTH = 320;
    private static final int CHAT_STRING_LENGTH = 119;
    public static final char COLOR_CHAR = '§';
    public static final char UNKNOWN_CHAR_PLACEHOLDER = '?';

    private static final int[] CHARACTER_WIDTHS = new int[]{
            1, 9, 9, 8, 8, 8, 8, 7, 9, 8, 9, 9, 8, 9, 9, 9,
            8, 8, 8, 8, 9, 9, 8, 9, 8, 8, 8, 8, 8, 9, 9, 9,
            4, 2, 5, 6, 6, 6, 6, 3, 5, 5, 5, 6, 2, 6, 2, 6,
            6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 2, 2, 5, 6, 5, 6,
            7, 6, 6, 6, 6, 6, 6, 6, 6, 4, 6, 6, 6, 6, 6, 6,
            6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 4, 6, 4, 6, 6,
            3, 6, 6, 6, 6, 6, 5, 6, 6, 2, 6, 5, 3, 6, 6, 6,
            6, 6, 6, 6, 4, 6, 6, 6, 6, 6, 6, 5, 2, 5, 7, 6,
            6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 4, 6, 3, 6, 6,
            6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 4, 6,
            6, 3, 6, 6, 6, 6, 6, 6, 6, 7, 6, 6, 6, 2, 6, 6,
            8, 9, 9, 6, 6, 6, 8, 8, 6, 8, 8, 8, 8, 8, 6, 6,
            9, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9,
            9, 9, 9, 9, 9, 9, 9, 9, 9, 6, 9, 9, 9, 5, 9, 9,
            8, 7, 7, 8, 7, 8, 8, 8, 7, 8, 8, 7, 9, 9, 6, 7,
            7, 7, 7, 7, 9, 6, 7, 8, 7, 6, 6, 9, 7, 6, 7, 1
    };

    public static String[] wrapText(String text) {
        StringBuilder out = new StringBuilder();
        char defaultColor = 'f';
        int lineWidth = 0, lineLength = 0;

        for (int i = 0; i < text.length(); i++) {
            char charAt = text.charAt(i);

            if (charAt == COLOR_CHAR && i < text.length() - 1) {
                if (lineLength + 2 > CHAT_STRING_LENGTH) {
                    out.append('\n').append(COLOR_CHAR).append(defaultColor);
                    lineLength = 2;
                }
                defaultColor = text.charAt(++i);
                out.append(COLOR_CHAR).append(defaultColor);
                lineLength += 2;
                continue;
            }

            int width;
            if (charAt < CHARACTER_WIDTHS.length) {
                width = CHARACTER_WIDTHS[charAt];
            } else if (Character.isSurrogate(charAt)) {
                // 1.6.x 的 unicode_page_XX 字体只覆盖 BMP，代理对（emoji 等）按未知字符处理。
                width = CHARACTER_WIDTHS[UNKNOWN_CHAR_PLACEHOLDER];
                charAt = UNKNOWN_CHAR_PLACEHOLDER;
            } else {
                // 1.6.4 自带 unicode_page 字体与 glyph_sizes.bin，中文/全角字符可直接渲染。
                // 不能把 >=256 的字符替换成 '?'，否则中文聊天、中文生物名全部变成问号。
                width = unicodeWidth(charAt);
            }

            if (lineLength + 1 > CHAT_STRING_LENGTH || lineWidth + width >= CHAT_WINDOW_WIDTH) {
                out.append('\n').append(defaultColor != 'f' ? COLOR_CHAR + "" + defaultColor : "");
                lineLength = defaultColor != 'f' ? 2 : 0;
                lineWidth = 0;
            }
            out.append(charAt);
            lineLength++;
            lineWidth += width;
        }
        return out.toString().split("\n");
    }

    /** 近似 1.6.4 unicode 字体宽度：CJK/全角为 9，其它 BMP 字符合成宽度 6。 */
    private static int unicodeWidth(char c) {
        if ((c >= 0x1100 && c <= 0x115F)        // 韩文字母
                || (c >= 0x2E80 && c <= 0xA4CF)  // CJK 部首、假名、汉字、彝文
                || (c >= 0xAC00 && c <= 0xD7A3)  // 韩文音节
                || (c >= 0xF900 && c <= 0xFAFF)  // CJK 兼容汉字
                || (c >= 0xFE30 && c <= 0xFE6F)  // CJK 兼容标点
                || (c >= 0xFF00 && c <= 0xFF60)  // 全角 ASCII
                || (c >= 0xFFE0 && c <= 0xFFE6)) {
            return 9;
        }
        return 6;
    }

    public static String translateAlternateColorCodes(char c, String message) {
        return message.replace(c, COLOR_CHAR);
    }

    public static boolean isCharSupported(char c) {
        return c < CHARACTER_WIDTHS.length;
    }
}
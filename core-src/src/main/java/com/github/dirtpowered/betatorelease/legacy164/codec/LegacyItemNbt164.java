package com.github.dirtpowered.betatorelease.legacy164.codec;

import com.github.steveice10.opennbt.tag.builtin.CompoundTag;
import com.github.steveice10.opennbt.tag.builtin.StringTag;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.zip.GZIPOutputStream;

/**
 * 1.3.1–1.6.4 物品 NBT 编码工具。
 * <p>
 * 老客户端物品栈里的 NBT 是“short 长度 + GZIP 压缩后的完整 NBT 根标签”。
 * 1.6.4 及更早版本的 display.Name 是纯文本（不是 1.7+ 的 JSON 聊天组件），
 * 这里只保留展示名，不把现代服的其他 NBT 原样透传给老客户端。
 */
public final class LegacyItemNbt164 {

    private LegacyItemNbt164() {
    }

    public static byte[] displayName(String plainText) {
        if (plainText == null || plainText.isEmpty()) {
            return null;
        }
        String name = plainText.replace('\u0000', ' ');
        if (name.length() > 64) {
            name = name.substring(0, 64);
        }
        try {
            final CompoundTag root = new CompoundTag("");
            final CompoundTag display = new CompoundTag("display");
            display.put(new StringTag("Name", name));
            root.put(display);
            final ByteBuf raw = Unpooled.buffer();
            try {
                NbtWriter164.writeRoot(raw, root);
                final byte[] bytes = new byte[raw.readableBytes()];
                raw.readBytes(bytes);
                final ByteArrayOutputStream out = new ByteArrayOutputStream();
                try (GZIPOutputStream gz = new GZIPOutputStream(out)) {
                    gz.write(bytes);
                }
                final byte[] gzBytes = out.toByteArray();
                if (gzBytes.length > 32767) {
                    return null;
                }
                return gzBytes;
            } finally {
                raw.release();
            }
        } catch (IOException | RuntimeException e) {
            return null;
        }
    }

    /** 从 1.12.2 的 display.Name（可能是 JSON 或纯文本）提取老客户端可显示的纯文本。 */
    public static String plainText(String raw) {
        if (raw == null) {
            return null;
        }
        String s = raw.trim();
        if (s.isEmpty()) {
            return null;
        }
        if (s.startsWith("{") || s.startsWith("\"")) {
            final StringBuilder sb = new StringBuilder();
            collectText(s, sb);
            final String extracted = sb.toString().trim();
            if (!extracted.isEmpty()) {
                s = extracted;
            }
        }
        return s.isEmpty() ? null : s;
    }

    private static void collectText(String json, StringBuilder out) {
        int i = 0;
        final int n = json.length();
        while (i < n) {
            final int key = json.indexOf("\"text\"", i);
            if (key < 0) {
                break;
            }
            int colon = json.indexOf(':', key + 6);
            if (colon < 0) {
                break;
            }
            int p = colon + 1;
            while (p < n && Character.isWhitespace(json.charAt(p))) {
                p++;
            }
            if (p >= n || json.charAt(p) != '"') {
                i = colon + 1;
                continue;
            }
            p++;
            final StringBuilder value = new StringBuilder();
            while (p < n) {
                char c = json.charAt(p++);
                if (c == '"') {
                    break;
                }
                if (c == '\\' && p < n) {
                    char e = json.charAt(p++);
                    switch (e) {
                        case 'n' -> value.append('\n');
                        case 'r' -> value.append('\r');
                        case 't' -> value.append('\t');
                        case '"' -> value.append('"');
                        case '\\' -> value.append('\\');
                        case '/' -> value.append('/');
                        case 'u' -> {
                            if (p + 4 <= n) {
                                try {
                                    value.append((char) Integer.parseInt(json.substring(p, p + 4), 16));
                                    p += 4;
                                } catch (NumberFormatException ignored) {
                                }
                            }
                        }
                        default -> value.append(e);
                    }
                } else {
                    value.append(c);
                }
            }
            out.append(value);
            i = p;
        }
        if (out.length() == 0 && json.length() >= 2 && json.charAt(0) == '"' && json.endsWith("\"")) {
            out.append(json, 1, json.length() - 1);
        }
    }
}

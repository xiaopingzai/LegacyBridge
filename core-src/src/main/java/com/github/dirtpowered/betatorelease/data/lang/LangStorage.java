package com.github.dirtpowered.betatorelease.data.lang;

import com.github.dirtpowered.betatorelease.Main;
import com.github.dirtpowered.betatorelease.Server;
import com.github.dirtpowered.betatorelease.utils.Utils;
import net.lenni0451.mcstructs.text.ATextComponent;
import net.lenni0451.mcstructs.text.serializer.TextComponentSerializer;
import net.lenni0451.mcstructs.text.utils.TextUtils;
import org.apache.commons.lang3.StringUtils;

import java.io.*;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Collections;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.ConcurrentHashMap;

public class LangStorage {
    private static final Map<String, Map<String, String>> BY_LOCALE = new ConcurrentHashMap<>();
    private static volatile Map<String, String> TRANSLATIONS = new ConcurrentHashMap<>();
    private static final String SOURCE_URL = "https://raw.githubusercontent.com/DirtPowered/minecraft-assets/1.12.2/assets/minecraft/lang/%s.lang";
    private static final String LANG_DIR = "lang";

    public static void init(Server server) {
        final String code = server.getConfiguration().getLocale().getCode();
        TRANSLATIONS = loadLocale(code);
    }

    /** 规范化语言代码：zh_CN -> zh_cn，en_GB -> en_gb。 */
    private static String normalize(String locale) {
        if (locale == null || locale.trim().isEmpty()) {
            return "en_us";
        }
        return locale.trim().replace('-', '_').toLowerCase(Locale.ROOT);
    }

    /** 客户端语言对应的翻译表；打包在代理 jar 内，离线也能加载。 */
    public static Map<String, String> translationsFor(String locale) {
        String code = normalize(locale);
        Map<String, String> map = BY_LOCALE.get(code);
        if (map != null) {
            return map;
        }
        if ("zh_tw".equals(code) || "zh_hk".equals(code)) {
            code = "zh_cn"; // 繁体暂无单独 1.12.2 语言文件时回退简体
        } else if ("en_gb".equals(code)) {
            // en_gb 有内置英语（英式）文件
        } else if (code.startsWith("en_") || !"zh_cn".equals(code)) {
            // 其它英语变体（en_au 等）与未内置语言统一回退 en_us，绝不落到 9 键兜底
            code = "en_us";
        }
        final String selected = code;
        final Map<String, String> loaded = loadLocale(selected);
        BY_LOCALE.putIfAbsent(selected, loaded);
        return loaded;
    }

    private static Map<String, String> loadLocale(String rawCode) {
        final String code = normalize(rawCode);
        final String name = code + ".lang";
        final Map<String, String> result = new ConcurrentHashMap<>();
        final Path path = Paths.get(LANG_DIR, name);
        try {
            Files.createDirectories(path.getParent());
            // 1) 优先使用代理 jar 内置语言文件；若磁盘上是旧版/空文件则用新版覆盖。
            boolean bundledAvailable = false;
            try (InputStream bundled = LangStorage.class.getResourceAsStream("/lang/" + name)) {
                if (bundled != null) {
                    bundledAvailable = true;
                    byte[] bytes = bundled.readAllBytes();
                    boolean refresh = !Files.exists(path) || Files.size(path) != bytes.length;
                    if (refresh) {
                        Files.write(path, bytes);
                    }
                    Main.LOGGER.info("Loaded bundled language file {} from jar ({} bytes)", name, bytes.length);
                }
            }
            // 2) 只有 jar 内确实没有该语言文件时才尝试联网下载。
            if (!bundledAvailable && (!Files.exists(path) || Files.size(path) == 0L)) {
                Main.LOGGER.info("Downloading {} language file...", code);
                try (InputStream in = new URL(String.format(SOURCE_URL, code)).openStream()) {
                    Files.copy(in, path, StandardCopyOption.REPLACE_EXISTING);
                    Main.LOGGER.info("Downloaded successfully");
                }
            }
            if (Files.exists(path)) {
                try (InputStream input = new FileInputStream(path.toFile());
                     Reader reader = new InputStreamReader(input, StandardCharsets.UTF_8)) {
                    Properties properties = new Properties();
                    properties.load(reader);
                    for (String key : properties.stringPropertyNames()) {
                        result.put(key, properties.getProperty(key));
                    }
                }
            }
        } catch (Exception e) {
            Main.LOGGER.error("Failed to load language file: {}", name, e);
        }
        if (result.isEmpty()) {
            result.putAll(fallback(code));
        }
        Main.LOGGER.info("Loaded {} translations for {}", result.size(), name);
        BY_LOCALE.put(code, result);
        return result;
    }

    /** 极端情况（jar 资源丢失 + 磁盘不可写）下的关键键兜底。 */
    private static Map<String, String> fallback(String code) {
        final Map<String, String> map = new ConcurrentHashMap<>();
        final boolean zh = code.startsWith("zh");
        map.put("multiplayer.player.joined", zh ? "%s加入了游戏" : "%s joined the game");
        map.put("multiplayer.player.joined.renamed", zh ? "%s（之前被称为%s）加入了游戏" : "%s (formerly known as %s) joined the game");
        map.put("multiplayer.player.left", zh ? "%s退出了游戏" : "%s left the game");
        map.put("multiplayer.disconnect.kicked", zh ? "被管理员踢出游戏" : "Kicked by an operator");
        map.put("multiplayer.disconnect.banned", zh ? "你已被此服务器封禁。" : "You are banned from this server.");
        map.put("multiplayer.disconnect.not_whitelisted", zh ? "你不在服务器的白名单中。" : "You are not white-listed on this server!");
        map.put("multiplayer.disconnect.server_full", zh ? "服务器已满！" : "The server is full!");
        map.put("multiplayer.disconnect.outdated_client", zh ? "客户端版本不兼容！" : "Outdated client! Please use latest version");
        map.put("multiplayer.disconnect.outdated_server", zh ? "服务器版本不兼容！" : "Outdated server!");
        return map;
    }

    private static final java.util.regex.Pattern DUPLICATE_COLOR =
            java.util.regex.Pattern.compile("(§[0-9a-fk-or])\\1+", java.util.regex.Pattern.CASE_INSENSITIVE);

    private static String transformText(ATextComponent deserialized) {
        String legacy = deserialized.asLegacyFormatString();
        legacy = Utils.stripUnsupportedColors(legacy);
        // mcstructs 会把父组件颜色与子组件颜色各输出一次（§e§e...），相邻重复颜色合并成一个。
        legacy = DUPLICATE_COLOR.matcher(legacy).replaceAll("$1");
        legacy = StringUtils.stripAccents(legacy); // remove accents, as beta doesn't support them anyway
        return legacy;
    }

    public static String translateKeyWithParams(String key, Object... params) {
        String text = TRANSLATIONS.get(key);
        if (text == null) return key;

        return String.format(text, params);
    }

    public static String translate(String text, boolean forceTranslatable) {
        return translate(text, forceTranslatable, null);
    }

    /**
     * @param locale 客户端语言（可取 1.6.4 ClientSettings 的 locale），为空用服务端 config 默认语言
     */
    public static String translate(String text, boolean forceTranslatable, String locale) {
        if (text == null) {
            return null;
        }
        final Map<String, String> table = locale == null || locale.trim().isEmpty()
                ? TRANSLATIONS : translationsFor(locale);
        final String trimmed = text.trim();
        final String direct = table.get(trimmed);
        // ViaProxy / 旧服务端有时把翻译键当纯文本发送（不带 JSON translate 结构），直接查表。
        if (direct != null && !trimmed.startsWith("{") && !trimmed.startsWith("[") && !trimmed.startsWith("\"")) {
            return cleanNoArgs(direct);
        }
        try {
            final ATextComponent deserialized = TextComponentSerializer.V1_12.deserializeReader(text);
            if (forceTranslatable) {
                final String legacy = transformText(deserialized);
                final String translated = table.getOrDefault(legacy, legacy);
                return cleanNoArgs(translated);
            }
            TextUtils.setTranslator(deserialized, table::get);
            String translated = transformText(deserialized);
            // mcstructs 在某些版本遇到缺失翻译时会原样输出 key；若表里有就直接替换。
            if (direct != null && (translated == null || translated.isEmpty() || translated.equals(trimmed))) {
                translated = direct;
            }
            return cleanNoArgs(translated);
        } catch (Exception e) {
            if (direct != null) {
                return cleanNoArgs(direct);
            }
            return text;
        }
    }

    /** 纯翻译键没有可代入的参数时去掉 %s 占位符，避免聊天栏出现 %s加入了游戏。 */
    private static String cleanNoArgs(String text) {
        if (text == null) return "";
        return text.replace("%1$s", "").replace("%s", "");
    }
}

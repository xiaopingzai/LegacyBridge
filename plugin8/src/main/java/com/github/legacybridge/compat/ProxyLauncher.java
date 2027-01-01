package com.github.legacybridge.compat;

import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.HttpURLConnection;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.URL;
import java.security.MessageDigest;

/**
 * 释放并拉起独立翻译代理（Java 17 进程）。
 */
public class ProxyLauncher {
    /** 3.0.38 起组件自动下载：翻译核心 / ViaProxy 的豆包 CDN 镜像 ID 及 MD5；3.0.45 起 ViaProxy 组件升到 3.5.1（支持 26.4.1）。 */
    private static final String CDN_PROXY_ID = "SM8s6DdgVB";
    private static final String CDN_VIAPROXY_ID = "BAqspyDSVi";
    private static final String MD5_PROXY = "8579049b23971b8d6cac39fbcb73e457";
    private static final String MD5_VIAPROXY = "95227c759681befdcf93aaa3aef45bd5";
    private static final String RELEASE_BASE = "https://github.com/xiaopingzai/LegacyBridge/releases/download/v";
    private static final String PROXY_PREFIX = "https://gh-proxy.com/";


    private final JavaPlugin plugin;
    private final String javaPath;
    private final int proxyPort;
    private final int serverPort;
    private Process process;
    private Process viaProcess;
    private int viaPort = -1;

    public ProxyLauncher(JavaPlugin plugin, String javaPath, int proxyPort, int serverPort) {
        this.plugin = plugin;
        this.javaPath = javaPath == null ? "" : javaPath.trim();
        this.proxyPort = proxyPort;
        this.serverPort = serverPort;
    }

    public void start() throws Exception {
        final String mcVersion = detectMinecraftVersion();
        final boolean needVia = needsViaProxy(mcVersion);
        final int viaPort = needVia
                ? PortAllocator.choose("ViaProxy", proxyPort + 1, serverPort, plugin.getLogger(), proxyPort)
                : -1;
        final int backendPort = needVia ? viaPort : serverPort;
        this.viaPort = needVia ? viaPort : -1;
        if (needVia) {
            startViaProxy(mcVersion, viaPort);
        }
        if (portOpen("127.0.0.1", proxyPort)) {
            plugin.getLogger().info(Messages.t("检测到 ", "Detected existing proxy on ") + proxyPort + Messages.t(" 已有代理在监听，直接复用", ", reusing it"));
            return;
        }
        File dir = new File(plugin.getDataFolder(), "proxy");
        if (!dir.exists() && !dir.mkdirs()) {
            throw new IllegalStateException(Messages.t("无法创建目录 ", "Unable to create directory ") + dir);
        }
        File jar = new File(dir, "LegacyBridge-Proxy.jar");
        locateOrExtract("LegacyBridge-Proxy.jar", jar, "Proxy");
        writeConfig(new File(dir, "config.toml"), backendPort);

        String java = resolveJava();
        plugin.getLogger().info(Messages.t("使用 Java: ", "Using Java: ") + java);
        final int yOffset = resolveYOffset(mcVersion);
        final int rawShift = resolveRawOverworldShift(mcVersion);
        plugin.getLogger().info(Messages.t("负层坐标平移：", "Negative-layer Y shift: ")
                + Messages.t("由 ViaBackwards 窗口补丁在协议层统一处理（主世界 ±64，翻译核心不再二次偏移）",
                             "handled once in the protocol layer by the ViaBackwards window patch (overworld ±64; no second shift in the translation core)"));
        ProcessBuilder pb = new ProcessBuilder(java,
                "-Xms64M", "-Xmx" + heapMb(false) + "M", "-XX:+UseSerialGC",
                "-Dlegacybridge.yoffset=" + yOffset, "-Dlegacybridge.rawshift=" + rawShift,
                "-jar", jar.getAbsolutePath());
        pb.directory(dir);
        pb.redirectErrorStream(true);
        File log = new File(dir, "proxy.log");
        pb.redirectOutput(ProcessBuilder.Redirect.appendTo(log));
        this.process = pb.start();

        long deadline = System.currentTimeMillis() + 60000L;
        while (System.currentTimeMillis() < deadline) {
            if (portOpen("127.0.0.1", proxyPort)) {
                plugin.getLogger().info(Messages.t("翻译代理已就绪，监听 127.0.0.1:", "Translation proxy ready on 127.0.0.1:") + proxyPort);
                return;
            }
            if (!process.isAlive()) {
                throw new IllegalStateException(Messages.t("代理进程已退出，详见 ", "Proxy process exited; see ") + log.getAbsolutePath());
            }
            Thread.sleep(500L);
        }
        throw new IllegalStateException(Messages.t("等待代理端口超时", "Timed out waiting for the proxy port"));
    }

    public int getViaPort() {
        return viaPort;
    }

    public boolean isRunning() {
        return process != null && process.isAlive();
    }

    public void stop() {
        if (process != null && process.isAlive()) {
            process.destroy();
        }
        if (viaProcess != null && viaProcess.isAlive()) {
            viaProcess.destroy();
        }
    }

    /**
     * 老客户端世界只有 0–127；1.18+ 核心世界是 -64–319，ViaProxy 搬区块时整列已经上移 64，
     * 所以坐标也必须 +64，否则玩家永远停在世界外面（看到的是虚空）。
     * config.yml 里 y-offset 显式写数字可覆盖；不写或 -1 = 按核心版本自动。
     */
    private int resolveYOffset(String mcVersion) {
        final int configured = plugin.getConfig().getInt("y-offset", -1);
        if (configured >= 0) {
            return configured;
        }
        // 2.10.0：1.17 及以下客户端的负层坐标已在 ViaBackwards 的 1.17→1.16.4 层统一平移，
        // 翻译核心（1.6.4）收到的流已经是窗口坐标，不能再加一次偏移。
        return 0;
    }

    /**
     * 1.18+ 主世界 minY=-64，ViaBackwards 补丁会把所有世界坐标统一 +64 后交给翻译核心；
     * 1.17 及以下 minY=0，没有这层偏移。核心的 ADD_MOB 等原版未补偏移的出生包要按此补偿。
     */
    private static int resolveRawOverworldShift(String mcVersion) {
        if (mcVersion == null || mcVersion.isEmpty()) {
            return 0;
        }
        String[] parts = mcVersion.split("\\.");
        try {
            int major = Integer.parseInt(parts[0]);
            int minor = parts.length > 1 ? Integer.parseInt(parts[1]) : 0;
            return (major > 1 || (major == 1 && minor >= 18)) ? 64 : 0;
        } catch (Exception e) {
            return 0;
        }
    }

    /** 从 Bukkit 版本串里取 “MC: 1.8.8” 这样的核心版本。 */
    private String detectMinecraftVersion() {
        String v = plugin.getServer().getVersion();
        int i = v.indexOf("MC: ");
        if (i >= 0) {
            String rest = v.substring(i + 4).trim();
            int end = 0;
            while (end < rest.length() && (Character.isDigit(rest.charAt(end)) || rest.charAt(end) == '.')) {
                end++;
            }
            if (end > 0) {
                return rest.substring(0, end);
            }
        }
        return "";
    }

    /**
     * 只有 1.12.2 能直接接翻译核心的 1.12.2 协议。
     * 1.8.8-1.12.1 需要 ViaProxy 降级；1.13-1.21.x、26.x 需要 ViaProxy 升级，
     * 否则服务端会把 1.12.2 握手当成不兼容客户端直接拒绝。
     */
    private static boolean needsViaProxy(String mcVersion) {
        if (mcVersion == null || mcVersion.isEmpty()) {
            return false;
        }
        String[] parts = mcVersion.split("\\.");
        try {
            int major = Integer.parseInt(parts[0]);
            int minor = parts.length > 1 ? Integer.parseInt(parts[1]) : 0;
            if (major > 1) {
                return true;
            }
            if (major != 1) {
                return false;
            }
            if (minor < 12) {
                return true;
            }
            if (minor == 12) {
                int patch = parts.length > 2 ? Integer.parseInt(parts[2]) : 0;
                return patch < 2;
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private void startViaProxy(String mcVersion, int viaPort) throws Exception {
        if (portOpen("127.0.0.1", viaPort)) {
            plugin.getLogger().info(Messages.t("检测到 ", "Detected existing ViaProxy on ") + viaPort + Messages.t(" 已有 ViaProxy 在监听，直接复用", ", reusing it"));
            return;
        }
        File dir = new File(plugin.getDataFolder(), "viaproxy");
        if (!dir.exists() && !dir.mkdirs()) {
            throw new IllegalStateException(Messages.t("无法创建目录 ", "Unable to create directory ") + dir);
        }
        File jar = new File(dir, "ViaProxy.jar");
        locateOrExtract("ViaProxy.jar", jar, "ViaProxy");
        quietViaBackwards(dir);
        extractViaPatch(dir);
        String java = resolveJava();
        plugin.getLogger().info(Messages.t("服务端核心 ", "Server core ") + mcVersion + Messages.t(" 需要协议桥接，启用 ViaProxy 链路（", " needs protocol bridging; enabling ViaProxy on port ") + viaPort + ")");
        final String viaTarget = viaTargetVersion(mcVersion);
        plugin.getLogger().info(Messages.t("ViaProxy 目标版本: ", "ViaProxy target version: ") + viaTarget + (viaTarget.equals(mcVersion) ? "" : Messages.t("（服务端 ", " (server ") + mcVersion + ")"));
        if (newerThan2641(mcVersion)) {
            plugin.getLogger().warning(Messages.t("内置翻译核心 ViaProxy 3.5.1 最高支持到 26.4.1（协议 779），当前服务端 " + mcVersion
                            + " 超过该范围：老客户端可能无法通过翻译核心进入，需要等待翻译核心支持该版本",
                    "Bundled ViaProxy 3.5.1 supports up to 26.4.1 (protocol 779); server " + mcVersion
                            + " is newer, so legacy clients may be unable to join via the translation core until it is updated"));
        }
        // 不通过命令行传 --target-version：Windows 的 ProcessBuilder 会重新转义引号，
        // "26.2" 被当成 YAML 数字(Double)时 ViaProxy 会停在 Failed to load CLI arguments 不退出也不监听，
        // 最终表现为“等待 ViaProxy 端口超时”。改用 viaproxy.yml 配置文件，单引号强制字符串，跨平台稳定。
        writeViaProxyConfig(new File(dir, "viaproxy.yml"), viaPort, serverPort, viaTarget);
        plugin.getLogger().info(Messages.t("ViaProxy 启动配置已写入 viaproxy.yml", "ViaProxy startup config written to viaproxy.yml"));
        // ViaProxy 自带最低内存检查（<256MB 直接退出）；部分 JVM 版本 256M 堆可用值略低于 256MiB，
        // 这里给到 384M，避免 ViaProxy 启动即报 "less than 256MB of RAM"。
        ProcessBuilder pb = new ProcessBuilder(java,
                "-Xms64M", "-Xmx" + heapMb(true) + "M", "-XX:+UseSerialGC",
                "-jar", jar.getAbsolutePath(), "cli");
        pb.directory(dir);
        pb.redirectErrorStream(true);
        File log = new File(dir, "viaproxy.log");
        final long logStart = log.isFile() ? log.length() : 0L;
        pb.redirectOutput(ProcessBuilder.Redirect.appendTo(log));
        this.viaProcess = pb.start();
        long deadline = System.currentTimeMillis() + 120000L;
        while (System.currentTimeMillis() < deadline) {
            if (portOpen("127.0.0.1", viaPort)) {
                plugin.getLogger().info(Messages.t("ViaProxy 已就绪，监听 127.0.0.1:", "ViaProxy ready on 127.0.0.1:") + viaPort);
                return;
            }
            if (!viaProcess.isAlive()) {
                throw new IllegalStateException(Messages.t("ViaProxy 进程已退出，详见 ", "ViaProxy process exited; see ") + log.getAbsolutePath()
                        + logTail(log, 20));
            }
            String failure = logFailure(log, logStart);
            if (failure != null) {
                throw new IllegalStateException(Messages.t("ViaProxy 启动失败：", "ViaProxy failed to start: ") + failure
                        + Messages.t("，详见 ", "; see ") + log.getAbsolutePath() + logTail(log, 20));
            }
            Thread.sleep(500L);
        }
        throw new IllegalStateException(Messages.t("等待 ViaProxy 端口超时，详见 ", "Timed out waiting for the ViaProxy port; see ")
                + log.getAbsolutePath() + logTail(log, 20));
    }

    /** 写 viaproxy.yml，避免命令行 --target-version 在 Windows 被拆掉引号后解析成数字。 */
    private static void writeViaProxyConfig(File file, int viaPort, int serverPort, String viaTarget) throws Exception {
        PrintWriter w = new PrintWriter(file, "UTF-8");
        w.println("# Generated by LegacyBridge");
        w.println("frontend:");
        w.println("  bind-address: 127.0.0.1:" + viaPort);
        w.println("  online-mode: false");
        w.println("backend:");
        w.println("  address: 127.0.0.1:" + serverPort);
        w.println("  version: '" + viaTarget.replace("'", "''") + "'");
        w.println("  connect-timeout: 8000");
        w.println("  auth-method: NONE");
        w.println("advanced:");
        w.println("  ignore-protocol-translation-errors: true");
        w.println("config-version: 2");
        w.close();
    }

    private static String logFailure(File log, long startOffset) {
        try {
            if (!log.isFile()) return null;
            long len = log.length();
            if (len <= startOffset) return null;
            java.io.RandomAccessFile raf = new java.io.RandomAccessFile(log, "r");
            int readLen = (int) Math.min(len - startOffset, 65536L);
            byte[] buf = new byte[readLen];
            raf.seek(len - readLen);
            raf.readFully(buf);
            raf.close();
            String text = new String(buf, "UTF-8");
            if (text.contains("Failed to load CLI arguments") || text.contains("ClassCastException")) {
                return "Failed to load CLI arguments / config (see viaproxy.log)";
            }
            return null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String logTail(File log, int maxLines) {
        try {
            if (!log.isFile() || log.length() <= 0) return "";
            long len = log.length();
            java.io.RandomAccessFile raf = new java.io.RandomAccessFile(log, "r");
            byte[] buf = new byte[(int) Math.min(len, 32768L)];
            raf.seek(len - buf.length);
            raf.readFully(buf);
            raf.close();
            String text = new String(buf, "UTF-8").replace("\r", "");
            String[] lines = text.split("\n");
            StringBuilder sb = new StringBuilder();
            int start = Math.max(0, lines.length - maxLines);
            sb.append(System.lineSeparator()).append("---- viaproxy.log tail ----").append(System.lineSeparator());
            for (int i = start; i < lines.length; i++) {
                sb.append(lines[i]).append(System.lineSeparator());
            }
            sb.append("---- end viaproxy.log ----");
            return sb.toString();
        } catch (Throwable ignored) {
            return "";
        }
    }

    /** 服务端版本是否比内置 ViaProxy 3.5.1 支持的最高版本 26.4.1 还新（如 26.5）。 */
    private static boolean newerThan2641(String mcVersion) {
        if (mcVersion == null) return false;
        try {
            final String[] p = mcVersion.split("-")[0].split("\\.");
            if (p.length < 2) return false;
            final int major = Integer.parseInt(p[0]);
            if (major > 26) return true;
            if (major < 26) return false;
            final int minor = Integer.parseInt(p[1]);
            if (minor > 4) return true;
            if (minor < 4) return false;
            return p.length > 2 && Integer.parseInt(p[2]) > 1;
        } catch (Throwable t) {
            return false;
        }
    }

    /**
     * ViaProxy 的版本名有的是合并段（如 1.21-1.21.1），直接传 1.21.1 可能识别不到。
     * 这里把常见的精确版本映射到 ViaProxy 3.5.1 的规范名称。
     */
    private static String viaTargetVersion(String mcVersion) {
        switch (mcVersion) {
            case "1.21":
            case "1.21.1":
                return "1.21-1.21.1";
            case "1.21.2":
            case "1.21.3":
                return "1.21.2-1.21.3";
            case "1.21.7":
            case "1.21.8":
                return "1.21.7-1.21.8";
            case "1.21.9":
            case "1.21.10":
                return "1.21.9-1.21.10";
            case "26.1":
            case "26.1.1":
            case "26.1.2":
                return "26.1-26.1.2";
            case "1.20":
            case "1.20.1":
                return "1.20-1.20.1";
            case "1.20.3":
            case "1.20.4":
                return "1.20.3-1.20.4";
            case "1.20.5":
            case "1.20.6":
                return "1.20.5-1.20.6";
            case "1.19.1":
            case "1.19.2":
                return "1.19.1-1.19.2";
            case "1.18":
            case "1.18.1":
                return "1.18-1.18.1";
            case "1.16.4":
            case "1.16.5":
                return "1.16.4-1.16.5";
            default:
                return mcVersion;
        }
    }

    /** 让 ViaBackwards 不再打印“世界高度不支持”“缺少某某模拟”这类提示，保持日志干净。 */
    /**
     * 3.0.43：释放 ViaProxy 覆盖补丁（LegacyBridge-ViaPatch.jar）到 viaproxy/jars/。
     * ViaProxy 启动时会把 jars/ 下的 jar 加载到类路径最前（日志 "Loaded overriding jar"），
     * 用来修内置 ViaBackwards 1.17/1.18 处理器对 PLAYER_ACTION 朝向字段用错类型的问题：
     * 老客户端丢物品、挖方块等操作会触发 "Unable to read type Unsigned Byte, found ByteType" 被踢。
     */
    private void extractViaPatch(File dir) {
        try {
            InputStream in = plugin.getResource("LegacyBridge-ViaPatch.jar");
            if (in == null) {
                return;
            }
            File jars = new File(dir, "jars");
            if (!jars.isDirectory() && !jars.mkdirs()) {
                return;
            }
            File target = new File(jars, "LegacyBridge-ViaPatch.jar");
            File tmp = new File(jars, "LegacyBridge-ViaPatch.jar.tmp");
            OutputStream out = new FileOutputStream(tmp);
            byte[] buf = new byte[16384];
            int n;
            try {
                while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            } finally {
                try { out.close(); } catch (Exception ignored) {}
                try { in.close(); } catch (Exception ignored) {}
            }
            if (target.exists()) target.delete();
            if (!tmp.renameTo(target)) {
                copyFile(tmp, target);
                tmp.delete();
            }
            plugin.getLogger().info(Messages.t("已释放 ViaProxy 协议补丁 ", "Extracted ViaProxy protocol patch ") + target.getName());
        } catch (Throwable t) {
            plugin.getLogger().warning(Messages.t("释放 ViaProxy 协议补丁失败: ", "Failed to extract ViaProxy protocol patch: ") + t);
        }
    }

    private void quietViaBackwards(File dir) {
        try {
            File f = new File(dir, "viabackwards.yml");
            if (!f.exists()) {
                PrintWriter w = new PrintWriter(f, "UTF-8");
                w.println("suppress-emulation-warnings: true");
                w.close();
                return;
            }
            String text = new String(java.nio.file.Files.readAllBytes(f.toPath()), "UTF-8");
            if (text.contains("suppress-emulation-warnings: true")) {
                return;
            }
            if (text.contains("suppress-emulation-warnings: false")) {
                text = text.replace("suppress-emulation-warnings: false", "suppress-emulation-warnings: true");
            } else {
                text = text + System.lineSeparator() + "suppress-emulation-warnings: true" + System.lineSeparator();
            }
            java.nio.file.Files.write(f.toPath(), text.getBytes("UTF-8"));
        } catch (Exception ignored) {
        }
    }

    /**
     * 3.0.40 起：翻译核心（LegacyBridge-Proxy.jar，8 MB）重新内置在插件 jar 里，找不到本地文件时直接从 jar 释放；ViaProxy.jar（53 MB）仍不内置，
     * 缺失时由插件自动下载（豆包 CDN 镜像 -> GitHub 代理 -> GitHub 原站，3.0.39 起连接 8 秒 / 读取 30 秒快速切源）。
     * 查找顺序：目标位置 -> 数据目录根下的同名文件 -> 数据目录根下的 LegacyBridge-*-Proxy.jar / *-ViaProxy.jar
     * -> 内置资源（翻译核心）-> 自动下载（ViaProxy）。找到后复制到 target，目标位置已存在则直接使用。
     */
    private void locateOrExtract(String name, File target, String human) throws Exception {
        final File dataDir = plugin.getDataFolder();
        final String suffix = "ViaProxy.jar".equals(name) ? "-ViaProxy.jar" : "-Proxy.jar";
        // 3.0.41：翻译核心（LegacyBridge-Proxy.jar，8 MB）内置在插件 jar 里，和插件同版本。
        // 必须先于“本地已有文件”检查直接释放覆盖：否则升级插件后 plugins/LegacyBridge/proxy/ 里
        // 3.0.40 及更早的旧翻译核心会被继续沿用，新插件里的修复永远不生效。
        // ViaProxy.jar 没有内置资源（plugin.getResource 返回 null），会落到后面的查找/下载流程。
        InputStream embedded = plugin.getResource(name);
        if (embedded != null) {
            if (!target.getParentFile().exists() && !target.getParentFile().mkdirs()) {
                throw new IllegalStateException(Messages.t("无法创建目录 ", "Unable to create directory ") + target.getParentFile());
            }
            File tmp = new File(target.getParentFile(), target.getName() + ".tmp");
            OutputStream out = new FileOutputStream(tmp);
            byte[] buf = new byte[65536];
            int n;
            try {
                while ((n = embedded.read(buf)) > 0) out.write(buf, 0, n);
            } finally {
                try { out.close(); } catch (Exception ignored) {}
                try { embedded.close(); } catch (Exception ignored) {}
            }
            boolean replaced = target.exists();
            if (replaced) target.delete();
            if (!tmp.renameTo(target)) {
                copyFile(tmp, target);
                tmp.delete();
            }
            plugin.getLogger().info(Messages.t(replaced ? "已更新内置组件 " : "已释放内置组件 ",
                    replaced ? "Updated built-in component " : "Extracted built-in component ") + name + " -> " + target.getName());
            return;
        }
        final java.util.List<File> candidates = new java.util.ArrayList<File>();
        candidates.add(target);
        candidates.add(new File(dataDir, name));
        File[] files = dataDir.listFiles();
        if (files != null) {
            java.util.Arrays.sort(files, new java.util.Comparator<File>() {
                @Override
                public int compare(File a, File b) { return a.getName().compareTo(b.getName()); }
            });
            for (File f : files) {
                String n = f.getName();
                if (f.isFile() && n.startsWith("LegacyBridge") && n.endsWith(suffix) && !n.equals(name)) {
                    candidates.add(f);
                }
            }
        }
        // 3.0.45：ViaProxy 组件升到 3.5.1（支持 26.4.1）后，本地已有的旧版 -ViaProxy.jar 要按 MD5 区分：
        // 校验一致的直接复用；只有旧版（MD5 不一致）时先记下来，优先尝试下载新版，下载不到（离线 / 关闭自动下载）再退回旧版。
        final boolean via = "ViaProxy.jar".equals(name);
        final String expectedMd5 = via ? MD5_VIAPROXY : MD5_PROXY;
        File fallback = null;
        for (File c : candidates) {
            if (!c.isFile() || c.length() < 1024L * 1024L) continue;
            if (via && expectedMd5 != null && !expectedMd5.equalsIgnoreCase(md5Of(c))) {
                if (fallback == null) fallback = c;
                continue;
            }
            useComponent(c, target);
            return;
        }
        // 3.0.38：本地找不到组件时自动下载（豆包 CDN 镜像 -> GitHub 代理 -> GitHub 原站），下载到数据目录后载入
        String ver0 = plugin.getDescription().getVersion();
        File downloaded = new File(dataDir, "LegacyBridge-" + ver0 + "-" + human + ".jar");
        if (tryDownloadComponent(human, downloaded)) {
            useComponent(downloaded, target);
            return;
        }
        if (fallback != null) {
            plugin.getLogger().warning(Messages.t("本地现有的 " + fallback.getName() + " 是旧版 ViaProxy 组件（3.5.0，最高支持 26.4），新版下载失败，暂时沿用旧版；26.4.1 及更新的服务端可能进不去",
                    "Existing " + fallback.getName() + " is the older ViaProxy component (3.5.0, up to 26.4) and downloading the new one failed; using the old one for now (26.4.1+ servers may not work)"));
            useComponent(fallback, target);
            return;
        }
        String ver = plugin.getDescription().getVersion();
        throw new IllegalStateException(Messages.t(
                "缺少组件 " + name + "：自动下载失败（已依次尝试豆包 CDN 镜像、GitHub 加速代理、GitHub 原站；也可能是 config.yml 里关闭了 auto-download-components）。"
                        + "请手动下载 LegacyBridge-" + ver + "-" + human + ".jar 放到 " + dataDir.getPath()
                        + " 后重启服务端；也可在 config.yml 的 component-download-urls 里填写可用的下载地址。"
                        + "目录里已有的旧版本组件（文件名以 -" + human + ".jar 结尾）同样可以直接复用",
                "Missing component " + name + ": automatic download failed (tried Doubao CDN mirror, GitHub proxy and GitHub)."
                        + " Put LegacyBridge-" + ver + "-" + human + ".jar into " + dataDir.getPath()
                        + " and restart, or add a working URL to component-download-urls in config.yml."
                        + " An older component ending with -" + human + ".jar in that folder can be reused as well"));
    }

    /**
     * 3.0.38 起：缺少组件时由插件自己下载。依次尝试 config 里的自定义地址、豆包 CDN 镜像、GitHub 加速代理、GitHub 原站；3.0.39 起连接 8 秒、读取 30 秒无数据即快速切换下一个源；
     * 先写 .part 临时文件，校验大小和 MD5 后再改名，失败不影响已有文件。
     */
    private boolean tryDownloadComponent(String human, File dest) {
        if (!plugin.getConfig().getBoolean("auto-download-components", true)) {
            plugin.getLogger().info(Messages.t("config.yml 已关闭组件自动下载（auto-download-components: false），跳过下载 ",
                    "Component auto-download disabled in config.yml, skipping ") + dest.getName());
            return false;
        }
        final String ver = plugin.getDescription().getVersion();
        final boolean via = "ViaProxy".equals(human);
        final String expected = via ? MD5_VIAPROXY : MD5_PROXY;
        final java.util.List<String> urls = new java.util.ArrayList<String>();
        try {
            for (String u : plugin.getConfig().getStringList("component-download-urls")) {
                if (u != null && !u.trim().isEmpty()) {
                    urls.add(u.trim().replace("{file}", dest.getName()).replace("{version}", ver));
                }
            }
        } catch (Exception ignored) {
        }
        urls.add("https://aka.doubaocdn.com/s/" + (via ? CDN_VIAPROXY_ID : CDN_PROXY_ID));
        urls.add(PROXY_PREFIX + RELEASE_BASE + ver + "/" + dest.getName());
        urls.add(RELEASE_BASE + ver + "/" + dest.getName());
        for (int ui = 0; ui < urls.size(); ui++) {
            final String u = urls.get(ui);
            // 3.0.39：GitHub 代理对新发布的 Release 偶尔会先返回一次 404（节点还没缓存），隔 2 秒重试一次再换下一个源
            final boolean isProxy = u.startsWith(PROXY_PREFIX);
            final int attempts = isProxy ? 2 : 1;
            for (int attempt = 1; attempt <= attempts; attempt++) {
                File part = new File(dest.getParentFile(), dest.getName() + ".part");
                HttpURLConnection conn = null;
                InputStream in = null;
                OutputStream out = null;
                try {
                    plugin.getLogger().info(Messages.t("缺少组件 ", "Component missing, downloading ") + dest.getName()
                            + Messages.t("，正在自动下载（首次启动会稍慢）：", ", auto-downloading: ") + u);
                    URL url = new URL(u);
                    conn = (HttpURLConnection) url.openConnection();
                    conn.setInstanceFollowRedirects(true);
                    conn.setConnectTimeout(8000);
                    // 3.0.39：单次读取超过 30 秒没有新数据就判定该源卡住，立即换下一个源（豆包 CDN 不行就自动走 GitHub 代理）
                    conn.setReadTimeout(30000);
                    conn.setRequestProperty("User-Agent", "LegacyBridge/" + ver);
                    int code = conn.getResponseCode();
                    if (code != 200) {
                        plugin.getLogger().warning(Messages.t("下载源返回 HTTP ", "Download source returned HTTP ") + code + " -> " + u
                                + (attempt < attempts ? Messages.t("（2 秒后重试一次）", " (retrying once in 2s)") : ""));
                        if (attempt < attempts) {
                            try { Thread.sleep(2000); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
                            continue;
                        }
                        continue;
                    }
                    long total = -1;
                    try { total = conn.getContentLengthLong(); } catch (Throwable ignored) {}
                    MessageDigest md = MessageDigest.getInstance("MD5");
                    in = new java.io.BufferedInputStream(conn.getInputStream());
                    out = new FileOutputStream(part);
                    byte[] buf = new byte[65536];
                    long got = 0, lastLog = 0;
                    int n;
                    while ((n = in.read(buf)) > 0) {
                        out.write(buf, 0, n);
                        md.update(buf, 0, n);
                        got += n;
                        if (total > 0 && got - lastLog >= 8L * 1024 * 1024) {
                            lastLog = got;
                            plugin.getLogger().info(Messages.t("下载进度 ", "Download progress ") + (got / 1024 / 1024) + "/"
                                    + (total / 1024 / 1024) + " MB (" + (got * 100 / total) + "%)");
                        }
                    }
                    out.close(); out = null;
                    in.close(); in = null;
                    if (got < 1024L * 1024L) {
                        plugin.getLogger().warning(Messages.t("下载内容过小，换下一个源：", "Downloaded data too small, trying next source: ") + u);
                        part.delete();
                        continue;
                    }
                    String hex = toHex(md.digest());
                    if (expected != null && !expected.equalsIgnoreCase(hex)) {
                        plugin.getLogger().warning(Messages.t("MD5 校验不一致（期望 ", "MD5 mismatch (expected ") + expected + ", "
                                + Messages.t("实际 ", "got ") + hex + "），换下一个源：" + u);
                        part.delete();
                        continue;
                    }
                    if (dest.exists()) dest.delete();
                    if (!part.renameTo(dest)) {
                        copyFile(part, dest);
                        part.delete();
                    }
                    plugin.getLogger().info(Messages.t("组件下载完成并通过 MD5 校验：", "Component downloaded and MD5 verified: ")
                            + dest.getName() + " (" + (got / 1024) + " KB) <- " + u);
                    return true;
                } catch (Exception e) {
                    plugin.getLogger().warning(Messages.t("自动下载失败（", "Auto-download failed (") + u + "）：" + e);
                    try { if (out != null) out.close(); } catch (Exception ignored) {}
                    try { if (in != null) in.close(); } catch (Exception ignored) {}
                    if (part.exists()) part.delete();
                    if (attempt < attempts) {
                        try { Thread.sleep(2000); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
                    }
                } finally {
                    if (conn != null) conn.disconnect();
                }
            }
        }
        return false;
    }

    /** 把找到的组件文件放到目标位置（viaproxy/ViaProxy.jar）并打日志。 */
    private void useComponent(File c, File target) throws Exception {
        if (!target.equals(c)) {
            if (!target.getParentFile().exists() && !target.getParentFile().mkdirs()) {
                throw new IllegalStateException(Messages.t("无法创建目录 ", "Unable to create directory ") + target.getParentFile());
            }
            copyFile(c, target);
            plugin.getLogger().info(Messages.t("已载入组件 ", "Loaded component ") + c.getName() + " -> " + target.getName());
        } else {
            plugin.getLogger().info(Messages.t("使用已有组件 ", "Using existing component ") + target.getName());
        }
    }

    /** 文件 MD5（十六进制小写）；读失败返回空串。 */
    private static String md5Of(File f) {
        InputStream in = null;
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            in = new java.io.BufferedInputStream(new java.io.FileInputStream(f));
            byte[] buf = new byte[65536];
            int n;
            while ((n = in.read(buf)) > 0) md.update(buf, 0, n);
            return toHex(md.digest());
        } catch (Throwable t) {
            return "";
        } finally {
            try { if (in != null) in.close(); } catch (Exception ignored) {}
        }
    }

    private static String toHex(byte[] bytes) {
        char[] hex = "0123456789abcdef".toCharArray();
        char[] out = new char[bytes.length * 2];
        for (int i = 0; i < bytes.length; i++) {
            int v = bytes[i] & 0xFF;
            out[i * 2] = hex[v >>> 4];
            out[i * 2 + 1] = hex[v & 0x0F];
        }
        return new String(out);
    }

    private static void copyFile(File src, File dst) throws Exception {
        InputStream in = new java.io.FileInputStream(src);
        OutputStream out = new FileOutputStream(dst);
        byte[] buf = new byte[65536];
        int n;
        boolean ok = false;
        try {
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            ok = true;
        } finally {
            try { in.close(); } catch (Exception ignored) {}
            try { out.close(); } catch (Exception ignored) {}
            if (!ok) dst.delete();
        }
    }

    private void extract(File target) throws Exception {
        extractResource("LegacyBridge-Proxy.jar", target);
    }

    private void extractResource(String resource, File target) throws Exception {
        InputStream in = plugin.getResource(resource);
        if (in == null) {
            throw new IllegalStateException(Messages.t("插件内缺少 ", "Plugin resource missing: ") + resource);
        }
        OutputStream out = new FileOutputStream(target);
        byte[] buf = new byte[8192];
        int n;
        while ((n = in.read(buf)) > 0) {
            out.write(buf, 0, n);
        }
        out.close();
        in.close();
    }

    private void writeConfig(File file, int backendPort) throws Exception {
        PrintWriter w = new PrintWriter(file, "UTF-8");
        w.println("bind-address = \"127.0.0.1\"");
        w.println("bind-port = " + proxyPort);
        w.println("remote-address = \"127.0.0.1\"");
        w.println("remote-port = " + backendPort);
        w.println("world-seed = \"-1849830396072973239\"");
        w.println("strict-version-check = false");
        w.println("locale = \"zh_CN\"");
        w.println("render-distance = 4");
        w.println("haproxy-support = false");
        w.println("online-mode = false");
        w.println("skip-title-messages = false");
        w.close();
    }

    /**
     * 优先配置值；否则优先使用当前服务端 JVM（1.13+ 核心通常就是 Java 17/21/25），
     * 再退回 JAVA_HOME，最后才是 PATH。避免面板只改了启动脚本、PATH 仍是 Java 11 的情况。
     */
    /**
     * 找出一个 Java 17+（代理与 ViaProxy 都是 class 61 字节码）。
     * 核心是 Java 8/11 的老服上，java.home 指向的正是那个 8/11，直接用会立刻
     * UnsupportedClassVersionError，所以必须逐个候选探测版本号，而不是盲取 java.home。
     */
    private String resolveJava() {
        if (!javaPath.isEmpty()) {
            return javaPath;
        }
        final boolean win = System.getProperty("os.name", "").toLowerCase().contains("win");
        final String exe = win ? "java.exe" : "java";
        final java.util.List<String> candidates = new java.util.ArrayList<String>();

        final String currentHome = System.getProperty("java.home");
        if (currentHome != null && !currentHome.isEmpty()) {
            candidates.add(new File(new File(currentHome, "bin"), exe).getAbsolutePath());
        }
        addHome(candidates, System.getenv("LEGACYBRIDGE_JAVA"), exe);
        addHome(candidates, System.getenv("JAVA_HOME"), exe);
        addHome(candidates, System.getenv("JDK_HOME"), exe);
        addHome(candidates, System.getenv("JRE_HOME"), exe);
        // 面板常见的「插件目录里放绿色版 JRE」用法
        final File dataDir = plugin.getDataFolder();
        for (String name : new String[]{"jre", "jdk", "java", "runtime", "../jre", "../jdk", "../../jre", "../../jdk"}) {
            addHome(candidates, new File(dataDir, name).getAbsolutePath(), exe);
        }
        // 系统里常见的 JDK 安装目录
        if (win) {
            for (String base : new String[]{"C:\\Program Files\\Java", "C:\\Program Files\\Eclipse Adoptium",
                    "C:\\Program Files\\Microsoft", "C:\\Program Files\\Zulu", "C:\\Program Files\\BellSoft",
                    "C:\\Program Files\\Amazon Corretto"}) {
                addChildren(candidates, new File(base), exe);
            }
        } else {
            for (String base : new String[]{"/usr/lib/jvm", "/usr/java", "/opt/java", "/opt/jdk", "/usr/local/java"}) {
                addChildren(candidates, new File(base), exe);
            }
            // 面板/用户目录里手动装的 JDK（很多服主就放在 ~/tools 或 SDKMAN 里）
            final String userHome = System.getProperty("user.home", "");
            for (String rel : new String[]{"/.jdks", "/tools", "/java", "/jdk", "/jvm", "/.sdkman/candidates/java"}) {
                if (userHome.isEmpty()) break;
                addChildren(candidates, new File(userHome + rel), exe);
            }
        }
        // PATH 里的 java
        final String path = System.getenv("PATH");
        if (path != null) {
            for (String dir : path.split(File.pathSeparator)) {
                if (dir == null || dir.trim().isEmpty()) continue;
                final File f = new File(dir.trim(), exe);
                if (f.isFile()) candidates.add(f.getAbsolutePath());
            }
        }

        for (String candidate : candidates) {
            if (candidate == null || candidate.isEmpty()) continue;
            if (!new File(candidate).isFile()) continue;
            final int major = javaMajor(candidate);
            if (major >= 17) {
                if (major != javaMajorCurrent()) {
                    plugin.getLogger().info(Messages.t("检测到 Java ", "Found Java ") + major + Messages.t("（", " (") + candidate + ")");
                }
                return candidate;
            }
        }
        // 一个合格的都没有：返回当前 java（会失败，但错误信息里能看到路径）
        if (!candidates.isEmpty()) {
            return candidates.get(0);
        }
        return "java";
    }

    private static void addHome(java.util.List<String> out, String home, String exe) {
        if (home == null || home.trim().isEmpty()) return;
        final String h = home.trim();
        out.add(new File(new File(h, "bin"), exe).getAbsolutePath());
        out.add(new File(h, exe).getAbsolutePath());
    }

    private static void addChildren(java.util.List<String> out, File base, String exe) {
        final File[] kids = base.listFiles();
        if (kids == null) return;
        java.util.Arrays.sort(kids);
        for (File kid : kids) {
            if (!kid.isDirectory()) continue;
            out.add(new File(new File(kid, "bin"), exe).getAbsolutePath());
            out.add(new File(kid, "Contents/Home/bin/" + exe).getAbsolutePath());
        }
    }

    private static int javaMajorCurrent() {
        final String v = System.getProperty("java.version", "");
        return parseMajor(v);
    }

    /** 运行 java -version 并解析大版本号；失败返回 -1。 */
    private static int javaMajor(String javaBinary) {
        try {
            final ProcessBuilder pb = new ProcessBuilder(javaBinary, "-version");
            pb.redirectErrorStream(true);
            final Process p = pb.start();
            final java.io.BufferedReader reader = new java.io.BufferedReader(new java.io.InputStreamReader(p.getInputStream()));
            String line = reader.readLine();
            final StringBuilder all = new StringBuilder();
            while (line != null) {
                all.append(line).append('\n');
                line = reader.readLine();
            }
            p.waitFor();
            final java.util.regex.Matcher m = java.util.regex.Pattern
                    .compile("version \"(\\d+)(?:\\.(\\d+))?").matcher(all.toString());
            if (!m.find()) return -1;
            int major = Integer.parseInt(m.group(1));
            if (major == 1 && m.group(2) != null) {
                major = Integer.parseInt(m.group(2)); // 1.8.0_504 -> 8
            }
            return major;
        } catch (Throwable t) {
            return -1;
        }
    }

    private static int parseMajor(String v) {
        if (v == null || v.isEmpty()) return -1;
        final String[] parts = v.split("[.\\-_+]");
        try {
            int major = Integer.parseInt(parts[0]);
            if (major == 1 && parts.length > 1) {
                major = Integer.parseInt(parts[1]);
            }
            return major;
        } catch (Throwable t) {
            return -1;
        }
    }

    /**
     * 3.0.41：代理进程堆上限按物理内存自动放大（ViaProxy 默认 384M、翻译核心 256M）。
     * 26.4 协议链（ViaVersion + ViaBackwards + ViaLegacy）在 384M 下老年代很容易跑到 80% 以上，
     * 大世界 / 视野调大 / 多人同时在线时会频繁 Full GC（卡顿）甚至堆耗尽。
     * 规则：ViaProxy 取 物理内存/8（384M–1024M），翻译核心取 物理内存/16（256M–512M）；读不到物理内存时用默认值。
     */
    private static int heapMb(boolean viaProxy) {
        final int base = viaProxy ? 384 : 256;
        final int cap = viaProxy ? 1024 : 512;
        final long total = totalRamMb();
        if (total <= 0L) return base;
        final long byRam = viaProxy ? total / 8L : total / 16L;
        final int mb = (int) Math.max(base, Math.min(cap, byRam));
        return mb;
    }

    private static long totalRamMb() {
        try {
            java.lang.management.OperatingSystemMXBean osBean = java.lang.management.ManagementFactory.getOperatingSystemMXBean();
            if (osBean instanceof com.sun.management.OperatingSystemMXBean) {
                com.sun.management.OperatingSystemMXBean sun = (com.sun.management.OperatingSystemMXBean) osBean;
                long bytes;
                try {
                    bytes = sun.getTotalMemorySize();
                } catch (Throwable t) {
                    bytes = sun.getTotalPhysicalMemorySize();
                }
                if (bytes > 0L) return bytes / (1024L * 1024L);
            }
        } catch (Throwable ignored) {
        }
        return -1L;
    }

    private static boolean portOpen(String host, int port) {
        Socket socket = new Socket();
        try {
            socket.connect(new InetSocketAddress(host, port), 300);
            return true;
        } catch (Exception e) {
            return false;
        } finally {
            try {
                socket.close();
            } catch (Exception ignored) {
            }
        }
    }
}

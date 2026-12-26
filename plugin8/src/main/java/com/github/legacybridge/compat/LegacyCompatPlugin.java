package com.github.legacybridge.compat;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * LegacyBridge 兼容版插件：服务端核心 1.8.8 - 26.4 通用。
 *
 * <p>插件只用 Java 8 与 Bukkit 1.8 的基础 API，不碰 NMS / Netty / Adventure。
 * 老版本客户端由随插件释放的独立翻译代理处理，代理用 Java 17 单独进程运行，
 * 因此核心本身用 Java 8 也不影响。</p>
 */
public class LegacyCompatPlugin extends JavaPlugin {

    private ProxyLauncher proxy;
    private LegacyCombatListener combatListener;
    private RelayServer relay;
    private boolean mainPortMode;
    private int bindPort;
    private int proxyPort;
    private int serverPort;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        if (FoliaCompat.isFolia()) {
            getLogger().info(Messages.t(" 检测到 Folia 核心：已启用区域线程调度兼容", " Folia detected: region-thread scheduling compatibility enabled", " Folia detected: region-thread scheduling enabled"));
        }
        Messages.init(getConfig().getString("language", "zh_CN"));
        final int configuredServer = getConfig().getInt("server-port", 0);
        this.serverPort = configuredServer > 0 ? configuredServer : Bukkit.getPort();
        final int configuredBind = getConfig().getInt("bind-port", 0);
        final int configuredProxy = getConfig().getInt("proxy-port", 0);

        // 面板只给一个端口时，bind-port 往往等于 server-port；这里自动避开服务端端口，
        // 扫描面板声明/附近的可用端口，并把结果写回 config.yml，下个周期沿用。
        this.bindPort = PortAllocator.choose(Messages.t("对外端口", "external port"), configuredBind, this.serverPort, getLogger());
        this.proxyPort = PortAllocator.choose(Messages.t("翻译代理", "translation proxy"), configuredProxy, this.serverPort,
                getLogger(), this.bindPort);
        if (this.bindPort != configuredBind) {
            getConfig().set("bind-port", this.bindPort);
            saveConfig();
        }
        if (this.proxyPort != configuredProxy) {
            getConfig().set("proxy-port", this.proxyPort);
            saveConfig();
        }
        final String javaPath = getConfig().getString("java-path", "");

        this.combatListener = new LegacyCombatListener(this);
        this.combatListener.register();

        this.proxy = new ProxyLauncher(this, javaPath, this.proxyPort, this.serverPort);
        try {
            proxy.start();
        } catch (Exception e) {
            final String reason = String.valueOf(e.getMessage());
            getLogger().severe(Messages.t("翻译代理启动失败：", "Translation proxy failed to start: ") + reason);
            if (!reason.contains("缺少组件") && !reason.contains("Missing component")) {
                getLogger().severe(Messages.t("请确认本机有 Java 17+，或在 config.yml 里把 java-path 指向它。", "Make sure Java 17+ is available, or point java-path in config.yml to it."));
            }
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        // 优先挂到服务端主端口：老客户端和现代客户端都连同一个端口，面板无需额外放行。
        this.mainPortMode = new LegacyPortForwarder(getLogger(), "127.0.0.1", this.proxyPort, this.proxy.getViaPort())
                .attach(Bukkit.getServer());
        if (!this.mainPortMode) {
            this.relay = new RelayServer(getLogger(), this.bindPort, this.proxyPort, this.serverPort);
            try {
                relay.start();
            } catch (Exception e) {
                getLogger().severe(Messages.t("主端口分流不可用，备用端口 ", "Main-port forwarding is unavailable; fallback port ") + this.bindPort + Messages.t(" 也绑定失败：", " also failed to bind: ") + e.getMessage());
                getLogger().severe(Messages.t("请在 config.yml 指定 bind-port，或让面板再分配一个端口。", "Set bind-port in config.yml, or allocate another port in the panel."));
                getServer().getPluginManager().disablePlugin(this);
                return;
            }
        }

        getLogger().info("================================================");
        getLogger().info(Messages.t(" 日志语言：", " Log language: ") + Messages.language());
        getLogger().info(Messages.t(" LegacyBridge 兼容版已启动", " LegacyBridge compatibility layer started", " LegacyBridge compatibility layer initialised"));
        getLogger().info(Messages.t(" 服务端核心：", " Server core: ") + Bukkit.getVersion());
        if (this.mainPortMode) {
            getLogger().info(Messages.t(" 接入方式：主端口 ", " Access: main port ") + this.serverPort + Messages.t(" 单端口分流（无需额外端口）", " single-port forwarding (no extra port)", " single-port forwarding (no additional port)"));
        } else {
            getLogger().info(Messages.t(" 接入方式：独立端口 ", " Access: standalone port ") + this.bindPort + Messages.t("（主端口分流不可用）", " (main-port forwarding unavailable)"));
            if (PortAllocator.panelLooksSinglePort()) {
                getLogger().warning(Messages.t("面板只声明了 1 个端口且主端口分流失败；请在面板再分配一个端口，或把 bind-port 设为该端口。", "The panel exposes only one port and main-port forwarding failed; allocate another port or set bind-port to it."));
            }
        }
        getLogger().info(Messages.t(" 服务端端口：", " Server port: ") + this.serverPort + Messages.t("  本地代理端口：", "  local proxy port: ") + this.proxyPort);
        getLogger().info(Messages.t(" 支持客户端：b1.7.3 - 1.6.4（老版本）与现代客户端直连", " Clients: b1.7.3 - 1.6.4 (legacy) and modern clients"));
        getLogger().info("================================================");
    }

    @Override
    public void onDisable() {
        if (relay != null) {
            relay.stop();
        }
        if (proxy != null) {
            proxy.stop();
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        sender.sendMessage("[LegacyBridge] " + Messages.t("核心 ", "core ") + Bukkit.getVersion()
                + (this.mainPortMode ? Messages.t("，主端口 ", ", main port ") + this.serverPort + Messages.t(" 单端口分流", " single-port forwarding")
                : Messages.t("，对外端口 ", ", external port ") + this.bindPort)
                + Messages.t("，本地代理端口 ", ", local proxy port ") + this.proxyPort
                + (proxy != null && proxy.isRunning() ? Messages.t("，代理运行中", ", proxy running") : Messages.t("，代理未运行", ", proxy stopped")));
        return true;
    }
}

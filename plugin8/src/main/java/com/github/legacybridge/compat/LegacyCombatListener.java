package com.github.legacybridge.compat;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.plugin.messaging.PluginMessageListener;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 旧版客户端没有 1.9+ 的近战攻击冷却。如果原样转发旧客户端的连续攻击，
 * 1.9+ 服务端会把第二次及之后的点击按攻击蓄力比例打折（最低 0.2 倍），
 * 表现就是“伤害太低”。收到翻译核心的标记后，把该玩家在服务端的
 * generic.attackSpeed 调高，使攻击冷却几乎为 0，从而恢复旧版满伤害。
 *
 * <p>反射访问 Bukkit 属性 API，保证同一份插件可运行在 1.8.8–26.4 核心上；
 * 1.8.8 本身没有攻击冷却属性，自动跳过。</p>
 */
public final class LegacyCombatListener implements Listener, PluginMessageListener {

    public static final String CHANNEL = "legacybridge:combat";
    private static final double LEGACY_ATTACK_SPEED = 256.0D;

    private final JavaPlugin plugin;
    private final Set<UUID> legacyPlayers = ConcurrentHashMap.newKeySet();

    public LegacyCombatListener(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void register() {
        try {
            plugin.getServer().getMessenger().registerIncomingPluginChannel(plugin, CHANNEL, this);
        } catch (Throwable t) {
            plugin.getLogger().warning("Legacy combat channel registration failed: " + t);
        }
        plugin.getServer().getPluginManager().registerEvents(this, plugin);
    }

    @Override
    public void onPluginMessageReceived(String channel, Player player, byte[] message) {
        if (!CHANNEL.equals(channel)) {
            return;
        }
        legacyPlayers.add(player.getUniqueId());
        apply(player);
        // 个别核心在加入完成的下一 tick 才把玩家实体放进世界，再补一次。
        FoliaCompat.runLater(plugin, player, () -> {
            if (player.isOnline()) {
                apply(player);
            }
        }, 2L);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onRespawn(PlayerRespawnEvent event) {
        final Player player = event.getPlayer();
        if (!legacyPlayers.contains(player.getUniqueId())) {
            return;
        }
        FoliaCompat.runLater(plugin, player, () -> {
            if (player.isOnline()) {
                apply(player);
            }
        }, 1L);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        legacyPlayers.remove(event.getPlayer().getUniqueId());
    }

    private void apply(Player player) {
        try {
            final Class<?> attributeClass = Class.forName("org.bukkit.attribute.Attribute");
            final Object attackSpeed = findAttribute(attributeClass);
            if (attackSpeed == null) {
                return;
            }
            final Class<?> livingClass = Class.forName("org.bukkit.entity.LivingEntity");
            final Method getAttribute = livingClass.getMethod("getAttribute", attributeClass);
            final Object instance = getAttribute.invoke(player, attackSpeed);
            if (instance == null) {
                return;
            }
            final Class<?> instanceClass = Class.forName("org.bukkit.attribute.AttributeInstance");
            final Method setBaseValue = instanceClass.getMethod("setBaseValue", double.class);
            setBaseValue.invoke(instance, LEGACY_ATTACK_SPEED);
            plugin.getLogger().info("Legacy attack cooldown disabled for " + player.getName());
        } catch (Throwable ignored) {
            // 1.8.8 没有攻击速度属性；更高版本 API 改名时静默跳过，不影响其他功能。
        }
    }

    private static Object findAttribute(Class<?> attributeClass) {
        final String[] names = {"GENERIC_ATTACK_SPEED", "ATTACK_SPEED", "attack_speed"};
        for (String name : names) {
            try {
                final Field field = attributeClass.getField(name);
                final Object value = field.get(null);
                if (value != null) {
                    return value;
                }
            } catch (Throwable ignored) {
            }
        }
        return null;
    }
}
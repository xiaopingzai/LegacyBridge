package com.github.legacybridge.compat;

import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.lang.reflect.Method;
import java.util.function.Consumer;

/**
 * Folia 兼容：Folia 取消了 Bukkit 全局调度器（Bukkit.getScheduler() 会直接抛异常），
 * 实体相关逻辑必须调度到该玩家所属的区域线程（EntityScheduler）。
 * 这里用反射调用，保证同一份插件仍能编译并运行在 1.8.8–26.4（含 Folia）。
 */
final class FoliaCompat {

    private static final boolean FOLIA = detect();

    private FoliaCompat() {
    }

    private static boolean detect() {
        try {
            Class.forName("io.papermc.paper.threadedregions.RegionizedServer");
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    static boolean isFolia() {
        return FOLIA;
    }

    /** 在玩家所属线程延迟 ticks 后执行；非 Folia 走原 Bukkit 调度器。 */
    @SuppressWarnings("unchecked")
    static void runLater(JavaPlugin plugin, Player player, Runnable task, long ticks) {
        if (FOLIA) {
            try {
                final Object entityScheduler = player.getClass().getMethod("getScheduler").invoke(player);
                final Method runDelayed = entityScheduler.getClass().getMethod("runDelayed",
                        java.lang.Class.forName("org.bukkit.plugin.Plugin"),
                        Consumer.class, Runnable.class, long.class);
                runDelayed.invoke(entityScheduler, plugin, (Consumer<Object>) t -> task.run(), null, ticks);
                return;
            } catch (Throwable ignored) {
                // 落到下面的兜底
            }
            try {
                final Object globalScheduler = plugin.getServer().getClass()
                        .getMethod("getGlobalRegionScheduler").invoke(plugin.getServer());
                final Method runDelayed = globalScheduler.getClass().getMethod("runDelayed",
                        java.lang.Class.forName("org.bukkit.plugin.Plugin"), Consumer.class, long.class);
                runDelayed.invoke(globalScheduler, plugin, (Consumer<Object>) t -> task.run(), ticks);
                return;
            } catch (Throwable ignored) {
                // 最后退回 Bukkit 调度器（至少不抛异常）
            }
        }
        try {
            plugin.getServer().getScheduler().runTaskLater(plugin, task, ticks);
        } catch (Throwable t) {
            plugin.getLogger().warning("调度任务失败：" + t);
        }
    }
}

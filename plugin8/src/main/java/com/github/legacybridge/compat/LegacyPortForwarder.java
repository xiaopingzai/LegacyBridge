package com.github.legacybridge.compat;

import io.netty.channel.Channel;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelPipeline;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

/**
 * 把分流器挂到服务端现有监听端口上（Paper/Spigot 通用反射实现）。
 * 不改 server-port、不额外开公网端口；现代客户端仍由原管线处理。
 */
final class LegacyPortForwarder {

    private final Logger logger;
    private final String proxyHost;
    private final int proxyPort;
    private final int viaPort;

    LegacyPortForwarder(Logger logger, String proxyHost, int proxyPort) {
        this(logger, proxyHost, proxyPort, -1);
    }

    LegacyPortForwarder(Logger logger, String proxyHost, int proxyPort, int viaPort) {
        this.logger = logger;
        this.proxyHost = proxyHost;
        this.proxyPort = proxyPort;
        this.viaPort = viaPort;
    }

    boolean attach(Object bukkitServer) {
        try {
            final Method getServer = bukkitServer.getClass().getMethod("getServer");
            final Object mcServer = getServer.invoke(bukkitServer);
            final java.util.List<?> value = findChannels(mcServer);
            if (value == null) {
                this.logger.warning("[LegacyBridge] " + Messages.t("未找到服务端监听通道，改用独立端口模式", "Server listener not found; using standalone-port mode"));
                return false;
            }
            int wrapped = 0;
            for (Object future : value) {
                final Object channel = future.getClass().getMethod("channel").invoke(future);
                if (channel instanceof Channel && wrapAcceptor((Channel) channel)) {
                    wrapped++;
                }
            }
            if (wrapped == 0) {
                this.logger.warning("[LegacyBridge] " + Messages.t("未找到服务端 acceptor，改用独立端口模式", "Server acceptor not found; using standalone-port mode"));
                return false;
            }
            this.logger.info("[LegacyBridge] " + Messages.t("已接入主端口分流（", "Main-port forwarding attached (") + wrapped + Messages.t(" 个监听通道）", " listener(s))"));
            return true;
        } catch (Throwable t) {
            this.logger.warning("[LegacyBridge] " + Messages.t("主端口分流挂载失败，改用独立端口模式: ", "Main-port forwarding failed; using standalone-port mode: ") + t);
            return false;
        }
    }

    private boolean wrapAcceptor(Channel serverChannel) {
        final ChannelPipeline pipeline = serverChannel.pipeline();
        for (java.util.Map.Entry<String, ChannelHandler> entry : pipeline) {
            final ChannelHandler handler = entry.getValue();
            final String simple = handler.getClass().getSimpleName();
            if (simple.contains("ServerBootstrapAcceptor") || simple.contains("Acceptor")) {
                if (this.wrapAcceptorChildHandler(handler)) return true;
            }
        }
        return false;
    }

    private boolean wrapAcceptorChildHandler(Object acceptor) {
        for (Field field : acceptor.getClass().getDeclaredFields()) {
            if (!ChannelHandler.class.isAssignableFrom(field.getType())
                    && !ChannelInitializer.class.isAssignableFrom(field.getType())) {
                continue;
            }
            field.setAccessible(true);
            final Object childHandler;
            try {
                childHandler = field.get(acceptor);
            } catch (Throwable ignored) {
                continue;
            }
            if (!(childHandler instanceof ChannelInitializer)) continue;
            final ChannelInitializer<?> original = (ChannelInitializer<?>) childHandler;
            final ChannelInitializer<Channel> wrapped = new ChannelInitializer<Channel>() {
                @Override
                protected void initChannel(Channel ch) throws Exception {
                    final Method init = ChannelInitializer.class.getDeclaredMethod("initChannel", Channel.class);
                    init.setAccessible(true);
                    init.invoke(original, ch);
                    ch.pipeline().addFirst("lb-detect", new LegacyDetectHandler(logger, proxyHost, proxyPort, viaPort));
                }
            };
            try {
                field.set(acceptor, wrapped);
                return true;
            } catch (Throwable ignored) {
            }
        }
        return false;
    }

    /**
     * 找出服务端那条「监听通道列表」。
     * <p>
     * 1.8.8–1.21 各版本字段名/所在类都不一样（1.18/1.19 叫 ServerConnection，字段还是混淆名 f），
     * 所以这里不再猜字段名，而是从 MinecraftServer 出发向下扫两层，找
     * {@code List<ChannelFuture>}；只有在泛型信息被擦掉时才退回「名字叫 channels」。
     * </p>
     */
    private static java.util.List<?> findChannels(Object mcServer) {
        final java.util.List<java.util.List<?>> strong = new java.util.ArrayList<java.util.List<?>>();
        final java.util.List<java.util.List<?>> named = new java.util.ArrayList<java.util.List<?>>();
        final java.util.List<Object> queue = new java.util.ArrayList<Object>();
        final java.util.Set<Object> seen = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<Object, Boolean>());
        queue.add(mcServer);
        int depth = 0;
        while (!queue.isEmpty() && depth < 3) {
            final java.util.List<Object> next = new java.util.ArrayList<Object>();
            for (Object node : queue) {
                if (node == null || seen.contains(node)) continue;
                seen.add(node);
                final String cn = node.getClass().getName();
                if (!(cn.startsWith("net.minecraft.") || cn.startsWith("io.papermc.") || cn.contains("ServerConnection"))) {
                    continue;
                }
                for (Class<?> c = node.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                    for (java.lang.reflect.Field field : c.getDeclaredFields()) {
                        final Class<?> type = field.getType();
                        if (List.class.isAssignableFrom(type)) {
                            try {
                                field.setAccessible(true);
                                final Object value = field.get(node);
                                if (!(value instanceof List)) continue;
                                final List<?> list = (List<?>) value;
                                if (hasChannelFuture(field)) {
                                    strong.add(list);
                                } else if (field.getName().equals("channels")) {
                                    named.add(list);
                                }
                            } catch (Throwable ignored) {
                            }
                            continue;
                        }
                        if (type.isPrimitive() || type == String.class || Collection.class.isAssignableFrom(type)
                                || Map.class.isAssignableFrom(type)) {
                            continue;
                        }
                        try {
                            field.setAccessible(true);
                            final Object value = field.get(node);
                            if (value != null) next.add(value);
                        } catch (Throwable ignored) {
                        }
                    }
                }
            }
            queue.clear();
            queue.addAll(next);
            depth++;
        }
        for (List<?> l : strong) {
            if (!l.isEmpty()) return l;
        }
        if (!strong.isEmpty()) return strong.get(0);
        for (List<?> l : named) {
            if (!l.isEmpty()) return l;
        }
        return null;
    }

    private static boolean hasChannelFuture(java.lang.reflect.Field field) {
        try {
            final java.lang.reflect.Type generic = field.getGenericType();
            if (generic instanceof java.lang.reflect.ParameterizedType) {
                final java.lang.reflect.Type arg = ((java.lang.reflect.ParameterizedType) generic).getActualTypeArguments()[0];
                return arg.getTypeName().contains("ChannelFuture");
            }
        } catch (Throwable ignored) {
        }
        return false;
    }
}

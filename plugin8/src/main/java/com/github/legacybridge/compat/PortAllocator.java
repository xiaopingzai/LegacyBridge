package com.github.legacybridge.compat;

import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 面板/单端口环境下的端口分配器。
 *
 * <p>优先使用配置端口；被服务端自己占用、被别的进程占用或与保留端口冲突时，
 * 依次扫描配置端口附近、服务端端口附近、25565-25620，最后才用系统临时端口。
 * 面板常见的 {@code P_SERVER_ALLOCATIONS}/{@code SERVER_ALLOCATIONS} 里的端口
 * 会排在最前面，因此“面板给两个端口”时会自动挑另一个，不再写死 25565/25570。</p>
 */
final class PortAllocator {

    private static final Pattern PORT_FIELD = Pattern.compile("\"port\"\\s*:\\s*(\\d+)");
    private static final int SCAN_SPAN = 64;

    private PortAllocator() {
    }

    static int choose(String label, int preferred, int serverPort, Logger logger, int... reserved) {
        final Set<Integer> candidates = new LinkedHashSet<>();
        add(candidates, preferred);

        final Set<Integer> allocated = panelPorts();
        candidates.addAll(allocated);

        if (preferred > 0) {
            for (int i = 1; i <= SCAN_SPAN; i++) add(candidates, preferred + i);
        }
        if (serverPort > 0) {
            for (int i = 1; i <= SCAN_SPAN; i++) add(candidates, serverPort + i);
        }
        for (int p = 25565; p <= 25620; p++) add(candidates, p);

        for (int port : candidates) {
            if (port == serverPort || contains(reserved, port)) continue;
            if (isFree(port)) {
                if (preferred > 0 && port != preferred) {
                    logger.info(Messages.t("端口 ", "Port ") + preferred + Messages.t(" 不可用，", " is unavailable; ")
                            + label + Messages.t("自动改用 ", " switched to ") + port);
                }
                return port;
            }
        }

        try (ServerSocket socket = new ServerSocket()) {
            socket.setReuseAddress(true);
            socket.bind(new InetSocketAddress(0));
            final int port = socket.getLocalPort();
            logger.warning(Messages.t("未找到常规可用端口，", "No regular port available; ")
                    + label + Messages.t("使用系统临时端口 ", " uses system temporary port ") + port);
            return port;
        } catch (Exception e) {
            throw new IllegalStateException(Messages.t("无法为", "Unable to allocate a port for ") + label, e);
        }
    }

    /** 面板只声明了一个端口时给出一次提示，普通本机开服不提示。 */
    static boolean panelLooksSinglePort() {
        final Set<Integer> ports = panelPorts();
        return !ports.isEmpty() && ports.size() <= 1;
    }

    static Set<Integer> panelPorts() {
        final Set<Integer> ports = new LinkedHashSet<>();
        for (String key : new String[]{"LEGACYBRIDGE_PORTS", "P_SERVER_ALLOCATIONS", "SERVER_ALLOCATIONS", "ALLOCATED_PORTS"}) {
            final String raw = System.getenv(key);
            if (raw == null || raw.trim().isEmpty()) continue;
            final Matcher m = PORT_FIELD.matcher(raw);
            boolean found = false;
            while (m.find()) {
                add(ports, Integer.parseInt(m.group(1)));
                found = true;
            }
            if (!found) {
                for (String part : raw.split("[^0-9]+")) {
                    if (!part.isEmpty()) add(ports, Integer.parseInt(part));
                }
            }
        }
        return ports;
    }

    private static void add(Set<Integer> ports, int port) {
        if (port > 0 && port <= 65535) ports.add(port);
    }

    private static boolean contains(int[] values, int port) {
        if (values == null) return false;
        for (int value : values) if (value == port) return true;
        return false;
    }

    private static boolean isFree(int port) {
        try (ServerSocket socket = new ServerSocket()) {
            socket.setReuseAddress(true);
            socket.bind(new InetSocketAddress(port));
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}

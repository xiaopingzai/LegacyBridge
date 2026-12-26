package com.github.legacybridge.compat;

import java.io.InputStream;
import java.io.OutputStream;
import java.io.PushbackInputStream;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.logging.Logger;

/**
 * 单端口分流：读首包判断老客户端还是现代客户端，分别转发到代理或服务端。
 */
public class RelayServer {

    private final Logger logger;
    private final int bindPort;
    private final int proxyPort;
    private final int serverPort;
    private volatile boolean running;
    private ServerSocket serverSocket;

    public RelayServer(Logger logger, int bindPort, int proxyPort, int serverPort) {
        this.logger = logger;
        this.bindPort = bindPort;
        this.proxyPort = proxyPort;
        this.serverPort = serverPort;
    }

    public void start() throws Exception {
        this.serverSocket = new ServerSocket();
        this.serverSocket.setReuseAddress(true);
        this.serverSocket.bind(new InetSocketAddress(bindPort), 128);
        this.running = true;
        Thread t = new Thread(this::acceptLoop, "LegacyBridge-Accept");
        t.setDaemon(true);
        t.start();
        logger.info(Messages.t("对外端口 ", "External port ") + bindPort + Messages.t(" 已监听", " is listening"));
    }

    public void stop() {
        running = false;
        try {
            if (serverSocket != null) {
                serverSocket.close();
            }
        } catch (Exception ignored) {
        }
    }

    private void acceptLoop() {
        while (running) {
            try {
                final Socket client = serverSocket.accept();
                Thread t = new Thread(() -> handle(client), "LegacyBridge-Conn");
                t.setDaemon(true);
                t.start();
            } catch (Exception e) {
                if (running) {
                    logger.warning(Messages.t("接受连接失败: ", "Failed to accept connection: ") + e.getMessage());
                }
            }
        }
    }

    private void handle(Socket client) {
        Socket upstream = null;
        try {
            client.setTcpNoDelay(true);
            PushbackInputStream in = new PushbackInputStream(client.getInputStream(), 8);
            byte[] head = new byte[5];
            int read = 0;
            client.setSoTimeout(300); // 探测包可能只有 2 字节，最多等 300ms 凑 FA 头
            while (read < 5) {
                int n;
                try {
                    n = in.read(head, read, 5 - read);
                } catch (java.net.SocketTimeoutException te) {
                    break;
                }
                if (n < 0) {
                    break;
                }
                read += n;
                if (read >= 1 && isDecided(head, read)) {
                    break;
                }
            }
            client.setSoTimeout(0);
            if (read <= 0) {
                client.close();
                return;
            }
            if ((head[0] & 0xFF) == 0xFE) {
                replyLegacyPing(client, in, head, read);
                return;
            }
            in.unread(head, 0, read);
            int targetPort = isLegacy(head, read) ? proxyPort : serverPort;
            upstream = new Socket();
            upstream.connect(new InetSocketAddress("127.0.0.1", targetPort), 5000);
            upstream.setTcpNoDelay(true);
            Thread up = pipe(in, upstream.getOutputStream());
            Thread down = pipe(upstream.getInputStream(), client.getOutputStream());
            up.join();
            down.join();
        } catch (Exception e) {
            closeQuietly(client);
            closeQuietly(upstream);
        }
    }

    /**
     * 在转发层直接回服务器列表探测。代理的 Netty 链在“先收到 1 字节 FE、再收到其余”时
     * 回包会被半包卡住，这里由中继自己读完整包并应答，保证列表状态正常。
     */
    private void replyLegacyPing(Socket client, PushbackInputStream in, byte[] head, int read) throws Exception {
        boolean modern = read >= 3 && (head[1] & 0xFF) == 0x01 && (head[2] & 0xFF) == 0xFA;
        int protocol = 0;
        if (modern) {
            while (read < 5) {
                int n = in.read(head, read, 5 - read);
                if (n < 0) break;
                read += n;
            }
            if (read >= 5) {
                int chars = ((head[3] & 0xFF) << 8) | (head[4] & 0xFF);
                int total = 8 + chars * 2;
                byte[] full = new byte[total];
                System.arraycopy(head, 0, full, 0, Math.min(read, total));
                int got = Math.min(read, total);
                while (got < total) {
                    int n = in.read(full, got, total - got);
                    if (n < 0) break;
                    got += n;
                }
                if (got >= total) {
                    protocol = full[5 + chars * 2 + 2] & 0xFF;
                }
            }
        }
        boolean fivePart = protocol >= 47;
        String motd = "\u00a7a\u00a7lLegacyBridge \u00a77| \u00a7f1.7.3-1.6.4";
        String body = fivePart
                ? "\u00a71\u0000" + protocol + "\u0000" + versionName(protocol) + "\u0000" + motd + "\u00000\u000020"
                : motd + "\u00a70\u00a720";
        java.io.OutputStream out = client.getOutputStream();
        out.write(0xFF);
        out.write((body.length() >> 8) & 0xFF);
        out.write(body.length() & 0xFF);
        out.write(body.getBytes(java.nio.charset.StandardCharsets.UTF_16BE));
        out.flush();
        try { client.close(); } catch (Exception ignored) {}
    }

    private static String versionName(int protocol) {
        return LegacyProtocol8.versionName(protocol);
    }

    /** 首字节够判断时提前结束读取，避免现代客户端等待。 */
    private boolean isDecided(byte[] head, int read) {
        int first = head[0] & 0xFF;
        if (first == 0xFE) {
            return read >= 3; // FE 01 FA 三段齐了才判 1.4+，否则靠 300ms 超时按老格式回
        }
        if (first == 0x02) {
            return true; // beta/1.6.x 握手首字节就是包 id 0x02
        }
        if (first == 0x01 && read >= 5) {
            return true;
        }
        return read >= 5;
    }

    private boolean isLegacy(byte[] head, int read) {
        int first = head[0] & 0xFF;
        if (first == 0xFE) {
            return true; // legacy ping
        }
        if (first == 0x02) {
            return true; // b1.7.3 - 1.6.4 握手：0x02 + 协议号字节 + 字符串
        }
        if (first == 0x01 && read >= 5) {
            int protocol = ((head[1] & 0xFF) << 24) | ((head[2] & 0xFF) << 16)
                    | ((head[3] & 0xFF) << 8) | (head[4] & 0xFF);
            return LegacyProtocol8.isLegacyLoginProtocol(protocol);
        }
        return false;
    }

    private Thread pipe(final InputStream in, final OutputStream out) {
        Thread t = new Thread(() -> {
            byte[] buf = new byte[8192];
            try {
                int n;
                while ((n = in.read(buf)) > 0) {
                    out.write(buf, 0, n);
                    out.flush();
                }
            } catch (Exception ignored) {
            } finally {
                try {
                    out.close();
                } catch (Exception ignored) {
                }
            }
        }, "LegacyBridge-Pipe");
        t.setDaemon(true);
        t.start();
        return t;
    }

    private static void closeQuietly(Socket socket) {
        try {
            if (socket != null) {
                socket.close();
            }
        } catch (Exception ignored) {
        }
    }
}

package com.github.dirtpowered.betatorelease.legacy164.proxy;

import com.github.dirtpowered.betatorelease.Main;
import com.github.dirtpowered.betatorelease.Server;
import com.github.dirtpowered.betatorelease.legacy164.session.Legacy164Session;
import com.github.steveice10.mc.protocol.MinecraftProtocol;
import com.github.steveice10.mc.protocol.LegacyGateProtocol;
import com.github.steveice10.mc.protocol.packet.ingame.server.ServerJoinGamePacket;
import com.github.steveice10.packetlib.Client;
import com.github.steveice10.packetlib.event.session.ConnectedEvent;
import com.github.steveice10.packetlib.event.session.DisconnectedEvent;
import com.github.steveice10.packetlib.event.session.PacketReceivedEvent;
import com.github.steveice10.packetlib.event.session.PacketSentEvent;
import com.github.steveice10.mc.protocol.packet.ingame.server.ServerKeepAlivePacket;
import com.github.steveice10.mc.protocol.packet.ingame.client.ClientSettingsPacket;
import com.github.steveice10.mc.protocol.packet.login.server.LoginSuccessPacket;
import com.github.steveice10.mc.protocol.data.game.setting.ChatVisibility;
import com.github.steveice10.mc.protocol.data.game.setting.SkinPart;
import com.github.steveice10.mc.protocol.data.game.entity.player.Hand;
import com.github.steveice10.mc.protocol.packet.ingame.client.ClientKeepAlivePacket;
import com.github.steveice10.packetlib.event.session.SessionAdapter;
import com.github.steveice10.packetlib.packet.Packet;
import com.github.steveice10.packetlib.tcp.TcpSessionFactory;

/**
 * 1.6.4 会话的精简后端连接。
 * <p>
 * 与 b1.7.3 的 {@code ModernClient} 平行：以 offline 用户名建立 packetlib 1.12.2 客户端连接到
 * 远程现代服；下行包交给 {@link Legacy164Session} 翻译。本类不改动现有 b1.7.3 后端链路。
 */
public class ModernClient164 {

    private Client client;
    private final Legacy164Session session;
    private final Server server;

    public ModernClient164(Legacy164Session session, Server server) {
        this.session = session;
        this.server = server;
    }

    public void connect() {
        final LegacyGateProtocol protocol = new LegacyGateProtocol(session.getPlayerName());
        client = new Client(server.getConfiguration().getRemoteAddress(),
                server.getConfiguration().getRemotePort(), protocol, new TcpSessionFactory());

        client.getSession().addListener(new SessionAdapter() {
            @Override
            public void packetReceived(PacketReceivedEvent event) {
                if (event.getPacket() instanceof ServerKeepAlivePacket ka) {
                    Main.LOGGER.debug("[1.6.4][KA] recv id={}{}", ka.getPingId(),
                            protocol.isJoinSeen() ? "" : " (进入世界前，跳过应答)");
                }
                if (event.getPacket() instanceof ServerJoinGamePacket && !protocol.isJoinSeen()) {
                    protocol.markJoinSeen();
                    Main.LOGGER.debug("[1.6.4][KA] 已进入世界，心跳恢复应答");
                }
                session.handleModernPacket(event.getPacket());
            }

            @Override
            public void connected(ConnectedEvent event) {
                Main.LOGGER.debug("[1.6.4] {} 已连接后端现代服", session.getPlayerName());
            }

            @Override
            public void disconnected(DisconnectedEvent event) {
                final String raw = event.getReason();
                Main.LOGGER.warn("[1.6.4] 后端断开: " + raw, event.getCause());
                String dumpName = null;
                if (ViaKickReason.isViaProxyUnhandledError(raw)) {
                    // 完整原文就在上面那行（含 ViaVersion 的 “Source N: 处理器类” 列表），
                    // 对应堆栈在 viaproxy.log 的 “Caught unhandled netty exception”。
                    // 两样一起存成同目录的“翻译错误-时间.txt”，玩家只需发这一个文件。
                    dumpName = ViaErrorDump.write(raw, session.getPlayerName(), event.getCause());
                    Main.LOGGER.warn("[1.6.4] ViaProxy 协议翻译异常：完整记录已保存到 proxy/{}，请把这个文件发给作者", dumpName);
                }
                session.disconnect(ViaKickReason.format(raw, dumpName));
            }
        });

        client.getSession().connect();
    }

    public void sendModernPacket(Packet modernPacket) {
        String dn = modernPacket.getClass().getSimpleName();
        if (dn.contains("PlaceBlock") || dn.contains("UseItem") || dn.contains("PlayerAction")) {
        }
        if (isConnected()) {
            client.getSession().send(modernPacket);
        }
    }

    public boolean isConnected() {
        return client != null && client.getSession().isConnected();
    }

    public void disconnect(String reason) {
        if (isConnected()) {
            client.getSession().disconnect(reason);
        }
        session.disconnect(reason);
    }
}

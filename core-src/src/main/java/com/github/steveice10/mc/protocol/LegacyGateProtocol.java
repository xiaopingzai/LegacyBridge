package com.github.steveice10.mc.protocol;

import com.github.steveice10.mc.auth.data.GameProfile;
import com.github.steveice10.mc.auth.exception.request.InvalidCredentialsException;
import com.github.steveice10.mc.auth.exception.request.RequestException;
import com.github.steveice10.mc.auth.exception.request.ServiceUnavailableException;
import com.github.steveice10.mc.auth.service.SessionService;
import com.github.steveice10.mc.protocol.data.SubProtocol;
import com.github.steveice10.mc.protocol.packet.ingame.client.ClientKeepAlivePacket;
import com.github.steveice10.mc.protocol.packet.ingame.server.ServerDisconnectPacket;
import com.github.steveice10.mc.protocol.packet.ingame.server.ServerKeepAlivePacket;
import com.github.steveice10.mc.protocol.packet.ingame.server.ServerSetCompressionPacket;
import com.github.steveice10.mc.protocol.packet.login.client.EncryptionResponsePacket;
import com.github.steveice10.mc.protocol.packet.login.server.EncryptionRequestPacket;
import com.github.steveice10.mc.protocol.packet.login.server.LoginDisconnectPacket;
import com.github.steveice10.mc.protocol.packet.login.server.LoginSetCompressionPacket;
import com.github.steveice10.mc.protocol.packet.login.server.LoginSuccessPacket;
import com.github.steveice10.mc.protocol.util.CryptUtil;
import com.github.steveice10.packetlib.Client;
import com.github.steveice10.packetlib.Session;
import com.github.steveice10.packetlib.event.session.PacketReceivedEvent;
import com.github.steveice10.packetlib.event.session.SessionAdapter;
import com.github.steveice10.packetlib.packet.Packet;

import javax.crypto.SecretKey;
import java.math.BigInteger;
import java.net.Proxy;
import java.security.PublicKey;

/**
 * 带“心跳闸门”的客户端协议实现。
 *
 * <p>背景：Paper 26.x（新版原版协议）在真正进入世界之前有一段配置阶段，配置阶段的连接每秒也会下发心跳。
 * 配置结束、切换到游戏阶段时，服务端会换成新的连接处理器，而新处理器的“待应答心跳队列”是空的
 * （CommonListenerCookie → KeepAlive#copyForListenerHandoff 只复制延迟统计，不复制待应答队列）。
 * 如果翻译核心恰好在切换的瞬间把配置阶段那次心跳应答回去，新版服务端就会判定
 * “sending keepalive response (xxx) without matching challenge” 并把玩家直接踢下线。
 * 首次连接、机器较慢时配置阶段超过 1 秒，就会出现心跳，命中该窗口的概率明显变大。</p>
 *
 * <p>做法：在收到进入游戏后的第一个包（JoinGame）之前，配置阶段的心跳只接收不应答；
 * 进入游戏阶段后恢复为收到心跳立刻应答（此时队列归新的游戏阶段处理器所有，不会再落到切换窗口里）。</p>
 */
public class LegacyGateProtocol extends MinecraftProtocol {
    private volatile boolean joinSeen;

    public LegacyGateProtocol(String username) {
        super(username);
    }

    /** 是否已经收到进入游戏后的第一个包（JoinGame）。 */
    public boolean isJoinSeen() {
        return joinSeen;
    }

    public void markJoinSeen() {
        this.joinSeen = true;
    }

    @Override
    public void newClientSession(Client client, Session session) {
        if (this.getProfile() != null) {
            session.setFlag("profile", this.getProfile());
            session.setFlag("access-token", this.getAccessToken());
        }
        this.setSubProtocol(this.getSubProtocol(), true, session);
        session.addListener(new GateClientListener(this));
    }

    /**
     * 与上游 ClientListener 行为一致，唯一区别是心跳应答受 {@link #isJoinSeen()} 闸门控制。
     */
    private static final class GateClientListener extends SessionAdapter {
        private final LegacyGateProtocol gate;

        private GateClientListener(LegacyGateProtocol gate) {
            this.gate = gate;
        }

        @Override
        public void packetReceived(PacketReceivedEvent event) {
            MinecraftProtocol protocol = (MinecraftProtocol) event.getSession().getPacketProtocol();
            if (protocol.getSubProtocol() == SubProtocol.LOGIN) {
                if (event.getPacket() instanceof EncryptionRequestPacket packet) {
                    SecretKey key = CryptUtil.generateSharedKey();
                    Proxy proxy = (Proxy) event.getSession().getFlag("auth-proxy");
                    if (proxy == null) {
                        proxy = Proxy.NO_PROXY;
                    }
                    GameProfile profile = (GameProfile) event.getSession().getFlag("profile");
                    String serverHash = new BigInteger(CryptUtil.getServerIdHash(packet.getServerId(), (PublicKey) packet.getPublicKey(), key)).toString(16);
                    String accessToken = (String) event.getSession().getFlag("access-token");
                    try {
                        new SessionService(proxy).joinServer(profile, accessToken, serverHash);
                    } catch (ServiceUnavailableException e) {
                        event.getSession().disconnect("Login failed: Authentication service unavailable.", e);
                        return;
                    } catch (InvalidCredentialsException e) {
                        event.getSession().disconnect("Login failed: Invalid login session.", e);
                        return;
                    } catch (RequestException e) {
                        event.getSession().disconnect("Login failed: Authentication error: " + e.getMessage(), e);
                        return;
                    }
                    event.getSession().send(new EncryptionResponsePacket(key, packet.getPublicKey(), packet.getVerifyToken()));
                    this.gate.enableEncryption(key);
                } else if (event.getPacket() instanceof LoginSuccessPacket packet) {
                    event.getSession().setFlag("profile", packet.getProfile());
                    this.gate.setSubProtocol(SubProtocol.GAME, true, event.getSession());
                } else if (event.getPacket() instanceof LoginDisconnectPacket packet) {
                    event.getSession().disconnect(packet.getReason().getFullText());
                } else if (event.getPacket() instanceof LoginSetCompressionPacket packet) {
                    event.getSession().setCompressionThreshold(packet.getThreshold());
                }
            } else if (protocol.getSubProtocol() == SubProtocol.GAME) {
                if (event.getPacket() instanceof ServerKeepAlivePacket ka) {
                    if (this.gate.isJoinSeen()) {
                        event.getSession().send(new ClientKeepAlivePacket(ka.getPingId()));
                    }
                    // 未收到 JoinGame 前属于“进入世界前”的心跳：只接收不应答，避免落到服务端切换处理的窗口里。
                } else if (event.getPacket() instanceof ServerDisconnectPacket packet) {
                    event.getSession().disconnect(packet.getReason().getFullText());
                } else if (event.getPacket() instanceof ServerSetCompressionPacket packet) {
                    event.getSession().setCompressionThreshold(packet.getThreshold());
                }
            }
        }

        @Override
        public void connected(com.github.steveice10.packetlib.event.session.ConnectedEvent event) {
            MinecraftProtocol protocol = (MinecraftProtocol) event.getSession().getPacketProtocol();
            if (protocol.getSubProtocol() == SubProtocol.LOGIN) {
                GameProfile profile = (GameProfile) event.getSession().getFlag("profile");
                protocol.setSubProtocol(SubProtocol.HANDSHAKE, true, event.getSession());
                event.getSession().send(new com.github.steveice10.mc.protocol.packet.handshake.client.HandshakePacket(340, event.getSession().getHost(), event.getSession().getPort(), com.github.steveice10.mc.protocol.data.handshake.HandshakeIntent.LOGIN));
                protocol.setSubProtocol(SubProtocol.LOGIN, true, event.getSession());
                event.getSession().send(new com.github.steveice10.mc.protocol.packet.login.client.LoginStartPacket(profile != null ? profile.getName() : ""));
            }
        }
    }
}

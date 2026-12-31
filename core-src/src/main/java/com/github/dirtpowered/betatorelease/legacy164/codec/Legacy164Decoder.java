package com.github.dirtpowered.betatorelease.legacy164.codec;

import com.github.dirtpowered.betatorelease.Main;
import com.github.dirtpowered.betatorelease.legacy164.packet.ServerboundPackets164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.ClientChat164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.ClientCommand164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.ClientAbilities164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.ClientConfirmTransaction164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.ClientContainerClose164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.ClientCreativeSlot164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.ClientHeldItem164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.ClientInteract164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.ClientPlayerCommand164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.ClientPluginMessage164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.ClientSignUpdate164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.ClientWindowClick164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.ClientInformation164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.ClientPlayerInput164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.ClientEnchantItem164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.ClientRespawn164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.ClientDisconnect164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.ClientKeepAlivePacket164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.ClientPosition164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.ClientPositionRotation164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.ClientPlayerAction164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.ClientProtocolPacket164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.ClientRotation164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.ClientStatusOnly164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.ClientSwing164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.ClientUseItemOn164;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ReplayingDecoder;

import java.util.List;

/**
 * 1.6.4 上行解码器（客户端 → 代理）。
 * <p>
 * PreNetty 裸包：首字节包 id，字段大端排列，无长度前缀。已解析的包交由会话层转发现代后端；
 * 其余未实现包按 1.6.4 字段格式安全跳过，保证 readerIndex 前进、字节流不错位；
 * 完全无法识别的包 id 记录告警并断开，避免在错位缓冲上继续误解析。
 */
public class Legacy164Decoder extends ReplayingDecoder<Object> {

    private final LegacyDialect dialect;

    public Legacy164Decoder() {
        this.dialect = LegacyDialect.of(LegacyProtocol.V1_6_4);
    }

    public Legacy164Decoder(int protocolVersion) {
        this.dialect = LegacyDialect.of(protocolVersion);
    }

    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf buf, List<Object> out) {
        final int packetId = buf.readUnsignedByte();
        if (Boolean.getBoolean("legacybridge.traceIn")) {
            final int peek = Math.min(24, buf.readableBytes());
            final StringBuilder hex = new StringBuilder();
            for (int i = 0; i < peek; i++) {
                hex.append(String.format("%02X ", buf.getUnsignedByte(buf.readerIndex() + i)));
            }
            Main.LOGGER.debug("[1.6.4][上行] 0x{} len={} hex={}", String.format("%02X", packetId), peek, hex.toString().trim());
        }
        final ServerboundPackets164 type = ServerboundPackets164.byId(packetId);

        if (type == null) {
            // 旧版本上行包 id 空间与 1.6.4 不同，未知包整帧丢弃，不能断线。
            Main.LOGGER.debug("[1.6.4] 未注册上行包 0x{}，已丢弃整帧", String.format("%02X", packetId));
            buf.skipBytes(buf.readableBytes());
            return;
        }

        switch (type) {
            case CLIENT_PROTOCOL:
                if (this.dialect.protocolVersion() <= 29) {
                    // 1.0–1.2.5 上行的 0x02 是旧登录握手（单个 UTF-16 字符串），
                    // 与 1.3+ 的“协议号+用户名+host+port”不同，不能按现代格式读。
                    PacketTypes164.readString(buf);
                    break;
                }
                out.add(ClientProtocolPacket164.read(buf));
                break;
            case LOGIN:
                // 1.0–1.2 首包：int 协议版本 + 用户名 + 密码 + 种子 + 维度。
                out.add(com.github.dirtpowered.betatorelease.legacy164.packet.data.ClientLoginPacket164.read(buf, this.dialect.protocolVersion()));
                break;
            case KEEP_ALIVE:
                out.add(ClientKeepAlivePacket164.read(buf));
                break;
            case CHAT:
                out.add(ClientChat164.read(buf));
                break;
            case MOVE_PLAYER_STATUS_ONLY:
                out.add(ClientStatusOnly164.read(buf));
                break;
            case MOVE_PLAYER_POS:
                out.add(ClientPosition164.read(buf));
                break;
            case MOVE_PLAYER_ROT:
                out.add(ClientRotation164.read(buf));
                break;
            case MOVE_PLAYER_POS_ROT:
                out.add(ClientPositionRotation164.read(buf));
                break;
            case SET_CARRIED_ITEM:
                out.add(ClientHeldItem164.read(buf));
                break;
            case SWING:
                out.add(ClientSwing164.read(buf));
                break;
            case CLIENT_INFORMATION:
                out.add(ClientInformation164.read(buf, this.dialect.protocolVersion()));
                break;
            case INTERACT:
                out.add(ClientInteract164.read(buf));
                break;
            case PLAYER_COMMAND:
                out.add(ClientPlayerCommand164.read(buf, this.dialect.protocolVersion()));
                break;
            case CONTAINER_CLOSE:
                out.add(ClientContainerClose164.read(buf));
                break;
            case CONTAINER_CLICK:
                out.add(ClientWindowClick164.read(buf, this.dialect));
                break;
            case CONTAINER_ACK:
                out.add(ClientConfirmTransaction164.read(buf));
                break;
            case SET_CREATIVE_MODE_SLOT:
                out.add(ClientCreativeSlot164.read(buf, this.dialect));
                break;
            case SIGN_UPDATE:
                out.add(ClientSignUpdate164.read(buf));
                break;
            case PLAYER_ABILITIES:
                out.add(ClientAbilities164.read(buf, this.dialect));
                break;
            case CUSTOM_PAYLOAD:
                out.add(ClientPluginMessage164.read(buf));
                break;
            case PLAYER_ACTION:
                out.add(ClientPlayerAction164.read(buf, this.dialect.hasDigFace()));
                break;
            case USE_ITEM_ON:
                out.add(ClientUseItemOn164.read(buf, this.dialect));
                break;
            case CLIENT_COMMAND:
                // 0xCD：1 字节动作，0=重生，1=统计。
                out.add(ClientCommand164.read(buf));
                break;
            case RESPAWN:
                // 0x09：部分版本死亡界面走这条，不再静默跳过。
                out.add(ClientRespawn164.read(buf, this.dialect.protocolVersion()));
                break;
            case PLAYER_INPUT:
                if (this.dialect.protocolVersion() < 28) {
                    // 1.0 的 0x1B 是 18 字节的 POSITION（x/y/stance/z/onGround），
                    // 和 1.2+ 的 10 字节船/马输入不是同一个包；忽略，别让后续包错位。
                    buf.skipBytes(18);
                } else {
                    // 0x1B：船/马/矿车转向。
                    out.add(ClientPlayerInput164.read(buf));
                }
                break;
            case CONTAINER_BUTTON_CLICK:
                // 0x6C：附魔台按钮。
                out.add(ClientEnchantItem164.read(buf));
                break;
            case DISCONNECT:
                // 0xFF：客户端退出，主动收尾，避免半开连接。
                out.add(ClientDisconnect164.INSTANCE);
                break;
            case COMMAND_SUGGESTION:
                // 0xCB：1.4–1.6 只有一个 UTF-16 字符串，没有 assumeCommand 布尔。
                out.add(com.github.dirtpowered.betatorelease.legacy164.packet.data.ClientTabComplete164.read(buf));
                break;
            case SERVER_PING: {
                // 0xFE：服务器列表探测。ReplayingDecoder 可能只收到半个包，
                // 必须按 FE 01 FA <short len> <payload> 的长度校验，缺字节就回退重放。
                needMore(buf, 1);
                final int sub = buf.getUnsignedByte(buf.readerIndex());
                if (sub == 0x01) {
                    needMore(buf, 2);
                    if (buf.getUnsignedByte(buf.readerIndex() + 1) == 0xFA) {
                        needMore(buf, 4);
                        final int len = buf.getUnsignedShort(buf.readerIndex() + 2);
                        needMore(buf, 3 + len);
                        final byte[] data = new byte[3 + len];
                        buf.readBytes(data);
                        out.add(new com.github.dirtpowered.betatorelease.legacy164.packet.data.LegacyPing164(data));
                    } else {
                        final byte[] data = new byte[2];
                        buf.readBytes(data);
                        out.add(new com.github.dirtpowered.betatorelease.legacy164.packet.data.LegacyPing164(data));
                    }
                } else {
                    final byte[] data = new byte[buf.readableBytes()];
                    buf.readBytes(data);
                    out.add(new com.github.dirtpowered.betatorelease.legacy164.packet.data.LegacyPing164(data));
                }
                break;
            }
            default:
                skipUnknown(type, buf);
                Main.LOGGER.debug("[1.6.4] 上行包 {} 暂未上译，已跳过字段", type.name());
                break;
        }
    }

    /** ReplayingDecoder 的“再等等”：读越界会触发回退重放，凑满整包再解析。 */
    private static void needMore(ByteBuf buf, int bytes) {
        if (buf.readableBytes() < bytes) {
            buf.readByte();
        }
    }

    /**
     * 按 1.6.4 字段格式丢弃未实现包的剩余字段，保证缓冲位置前进。
     * 长度/格式对照 ViaLegacy {@code ServerboundPackets1_6_4} 跳过规则。
     */
    private void skipUnknown(ServerboundPackets164 type, ByteBuf buf) {
        switch (type) {
            case INTERACT:
                buf.skipBytes(9);
                break;
            case RESPAWN:
                buf.skipBytes(8);
                PacketTypes164.readString(buf);
                break;
            case PLAYER_COMMAND:
                buf.skipBytes(9);
                break;
            case PLAYER_INPUT:
                buf.skipBytes(10);
                break;
            case CONTAINER_CLOSE:
                buf.skipBytes(1);
                break;
            case CONTAINER_CLICK:
                buf.skipBytes(7);
                ItemStack164.read(buf, this.dialect.itemStackNbtMode(), this.dialect);
                break;
            case CONTAINER_ACK:
                buf.skipBytes(4);
                break;
            case SET_CREATIVE_MODE_SLOT:
                buf.skipBytes(2);
                ItemStack164.read(buf);
                break;
            case CONTAINER_BUTTON_CLICK:
                buf.skipBytes(2);
                break;
            case SIGN_UPDATE:
                buf.skipBytes(10);
                for (int i = 0; i < 4; i++) {
                    PacketTypes164.readString(buf);
                }
                break;
            case PLAYER_ABILITIES:
                // 1.2：4 boolean；1.3–1.5：掩码 + 两个 byte 速度；1.6：掩码 + 两个 float。
                buf.skipBytes(this.dialect.abilitiesKind() == 2 ? 9 : (this.dialect.abilitiesKind() == 1 ? 3 : 4));
                break;
            case COMMAND_SUGGESTION:
                PacketTypes164.readString(buf);
                break;
            case CLIENT_COMMAND:
                buf.skipBytes(1);
                break;
            case CUSTOM_PAYLOAD: {
                PacketTypes164.readString(buf);
                final short len = PacketTypes164.readShort(buf);
                buf.skipBytes(len);
                break;
            }
            case SHARED_KEY:
                PacketTypes164.readByteArray(buf);
                PacketTypes164.readByteArray(buf);
                break;
            case SERVER_PING: {
                buf.skipBytes(2);
                PacketTypes164.readString(buf);
                buf.skipBytes(2);
                final byte x = PacketTypes164.readByte(buf);
                if (x >= 73) {
                    PacketTypes164.readString(buf);
                    buf.skipBytes(4);
                }
                break;
            }
            case DISCONNECT:
                PacketTypes164.readString(buf);
                break;
            case LOGIN:
                buf.skipBytes(4);
                PacketTypes164.readString(buf);
                buf.skipBytes(5);
                break;
            default:
                // 无长度信息的兜底：不断言具体长度，交由会话层断开
                throw new IllegalStateException("未知跳过规则: " + type);
        }
    }
}

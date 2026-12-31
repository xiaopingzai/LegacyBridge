package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.LegacyProtocol;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ServerboundPackets164;
import io.netty.buffer.ByteBuf;

/**
 * 1.0.0 – 1.2.5 上行 LOGIN（0x01）。
 * <p>
 * 这些版本没有 0x02 握手包（那是 1.3 引入的服务器列表握手），客户端连上就直接发本包：
 * int 协议版本、用户名、密码（未使用）、long 地图种子、byte 维度。
 * 首包即 0x01，接入层据此把连接判定为 1.0–1.2 世代。
 */
public class ClientLoginPacket164 {

    private int protocolVersion;
    private String username;
    private String password;
    private long mapSeed;
    private byte dimension;

    public ClientLoginPacket164() {
    }

    public static ClientLoginPacket164 read(ByteBuf buf, int protocolVersion) {
        final ClientLoginPacket164 packet = new ClientLoginPacket164();
        packet.protocolVersion = PacketTypes164.readInt(buf);
        packet.username = PacketTypes164.readString(buf);
        if (protocolVersion <= LegacyProtocol.V1_0_1) {
            // b1.8 / 1.0.x：用户名后固定 16 字节（密码 string + 种子 long + 维度 byte + 保留）。
            buf.skipBytes(16);
        } else if (protocolVersion == LegacyProtocol.V1_1) {
            // 1.1：8 字节 + string + 8 字节。
            buf.skipBytes(8);
            packet.password = PacketTypes164.readString(buf);
            buf.skipBytes(8);
        } else if (protocolVersion <= LegacyProtocol.V1_2_4_5) {
            // 1.2.x：密码 string + 11 字节（种子 long + 维度 byte + 保留 2 字节）。
            packet.password = PacketTypes164.readString(buf);
            buf.skipBytes(11);
        } else {
            // 1.3–1.6.4：握手后的补给登录包，尾部固定 5 字节。
            buf.skipBytes(5);
        }
        return packet;
    }

    public int getPacketId() {
        return ServerboundPackets164.LOGIN.getId();
    }

    public int getProtocolVersion() {
        return protocolVersion;
    }

    public String getUsername() {
        return username;
    }

    public byte getDimension() {
        return dimension;
    }
}

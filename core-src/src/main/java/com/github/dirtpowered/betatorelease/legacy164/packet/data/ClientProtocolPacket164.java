package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ServerboundPackets164;
import io.netty.buffer.ByteBuf;

/**
 * 1.6.4 上行 CLIENT_PROTOCOL（0x02，握手 + 登录开始）。
 * <p>
 * 字段：协议版本（1 字节，1.6.4 = 78）、用户名、主机名、端口。
 * offline 模式下服务端不发起加密，客户端不会再发 SHARED_KEY。
 */
public class ClientProtocolPacket164 {

    private int protocolVersion;
    private String username;
    private String serverHost;
    private int serverPort;

    public ClientProtocolPacket164() {
    }

    public static ClientProtocolPacket164 read(ByteBuf buf) {
        final ClientProtocolPacket164 packet = new ClientProtocolPacket164();
        packet.protocolVersion = PacketTypes164.readUnsignedByte(buf);
        packet.username = PacketTypes164.readString(buf);
        packet.serverHost = PacketTypes164.readString(buf);
        packet.serverPort = PacketTypes164.readInt(buf);
        return packet;
    }

    public void write(ByteBuf buf) {
        PacketTypes164.writeUnsignedByte(buf, this.protocolVersion);
        PacketTypes164.writeString(buf, this.username);
        PacketTypes164.writeString(buf, this.serverHost);
        PacketTypes164.writeInt(buf, this.serverPort);
    }

    public int getPacketId() {
        return ServerboundPackets164.CLIENT_PROTOCOL.getId();
    }

    public int getProtocolVersion() {
        return protocolVersion;
    }

    public String getUsername() {
        return username;
    }

    public String getServerHost() {
        return serverHost;
    }

    public int getServerPort() {
        return serverPort;
    }
}

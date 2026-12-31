package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/** 1.3+ 下行 SERVER_AUTH_DATA（0xFD）：serverId 字符串 + 公钥 + 校验令牌。 */
public class ServerAuthData164 implements Legacy164OutboundPacket {
    private final String serverId;
    private final byte[] publicKey;
    private final byte[] verifyToken;

    public ServerAuthData164(String serverId, byte[] publicKey, byte[] verifyToken) {
        this.serverId = serverId == null ? "" : serverId;
        this.publicKey = publicKey == null ? new byte[0] : publicKey;
        this.verifyToken = verifyToken == null ? new byte[0] : verifyToken;
    }

    @Override
    public void write(ByteBuf buf) {
        PacketTypes164.writeString(buf, this.serverId);
        PacketTypes164.writeByteArray(buf, this.publicKey);
        PacketTypes164.writeByteArray(buf, this.verifyToken);
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.SERVER_AUTH_DATA.getId();
    }
}
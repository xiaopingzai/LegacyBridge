package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/** 1.3+ 下行 SHARED_KEY（0xFC）：两段 short 长度字节数组。 */
public class SharedKey164 implements Legacy164OutboundPacket {
    private final byte[] sharedSecret;
    private final byte[] verifyToken;

    public SharedKey164(byte[] sharedSecret, byte[] verifyToken) {
        this.sharedSecret = sharedSecret == null ? new byte[0] : sharedSecret;
        this.verifyToken = verifyToken == null ? new byte[0] : verifyToken;
    }

    @Override
    public void write(ByteBuf buf) {
        PacketTypes164.writeShort(buf, (short) this.sharedSecret.length);
        buf.writeBytes(this.sharedSecret);
        PacketTypes164.writeShort(buf, (short) this.verifyToken.length);
        buf.writeBytes(this.verifyToken);
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.SHARED_KEY.getId();
    }
}
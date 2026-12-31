package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/** 1.6.4 下行 CUSTOM_SOUND（0x3E）：音效名 + 定点坐标(x8) + 音量 + 音调字节。 */
public class SoundEffect164 implements Legacy164OutboundPacket {

    private final String sound;
    private final int x;
    private final int y;
    private final int z;
    private final float volume;
    private final int pitch;

    public SoundEffect164(String sound, double x, double y, double z, float volume, float pitch) {
        this.sound = sound;
        this.x = (int) Math.floor(x * 8.0D);
        this.y = (int) Math.floor(y * 8.0D);
        this.z = (int) Math.floor(z * 8.0D);
        this.volume = volume;
        this.pitch = Math.max(0, Math.min(255, (int) (pitch * 63.0F)));
    }

    @Override
    public void write(ByteBuf buf) {
        PacketTypes164.writeString(buf, this.sound, 256);
        PacketTypes164.writeInt(buf, this.x);
        PacketTypes164.writeInt(buf, this.y);
        PacketTypes164.writeInt(buf, this.z);
        PacketTypes164.writeFloat(buf, this.volume);
        PacketTypes164.writeUnsignedByte(buf, this.pitch);
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.CUSTOM_SOUND.getId();
    }
}

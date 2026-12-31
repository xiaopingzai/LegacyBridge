package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/**
 * b1.8 – 1.5.2 下行 SET_HEALTH（0x08）。
 * <p>
 * 这整段版本的血量包都是 8 字节：short 血量 + short 饱食度，<b>没有</b>饱和度 float。
 * 饱和度是 1.6.1 才加入的字段（1.6.x 才是 float + short + float 的 10 字节形态）。
 * 早期版本多写 4 字节会让客户端把后续包 id 当成饱和度低字节，直接错位断连。
 */
public class UpdateHealthPacket152 implements Legacy164OutboundPacket {

    private final short health;
    private final short food;

    public UpdateHealthPacket152(short health, short food) {
        this.health = health;
        this.food = food;
    }

    @Override
    public void write(ByteBuf buf) {
        PacketTypes164.writeShort(buf, this.health);
        PacketTypes164.writeShort(buf, this.food);
        // 1.3–1.5.2 的血量包是 8 字节：short 血量 + short 饱食度 + float 饱和度。
        buf.writeFloat(0.0F);
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.SET_HEALTH.getId();
    }
}

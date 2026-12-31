package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/**
 * 1.6.4 下行 PLAYER_POSITION（0x0D）：x/feetY/stance/z、yaw/pitch、onGround。
 * stance 为站立时眼睛相对脚底的偏移，沿用 b1.7.3 的 1.62 换算。
 */
public class PlayerPositionPacket164 implements Legacy164OutboundPacket {

    private static final double STANCE = 1.6200000047683716D;

    private final double x;
    private final double y;
    private final double z;
    private final float yaw;
    private final float pitch;
    private final boolean onGround;

    public PlayerPositionPacket164(double x, double y, double z, float yaw, float pitch, boolean onGround) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.yaw = yaw;
        this.pitch = pitch;
        this.onGround = onGround;
    }

    public void write(ByteBuf buf) {
        PacketTypes164.writeDouble(buf, this.x);
        // 1.6.x 客户端的 posY 是眼睛高度（feet = 报文 y - 1.62），所以下行要把脚底 y 换算成眼睛 y。
        PacketTypes164.writeDouble(buf, this.y + STANCE);
        PacketTypes164.writeDouble(buf, this.y + STANCE);
        PacketTypes164.writeDouble(buf, this.z);
        PacketTypes164.writeFloat(buf, this.yaw);
        PacketTypes164.writeFloat(buf, this.pitch);
        PacketTypes164.writeByte(buf, (byte) (this.onGround ? 1 : 0));
    }

    public int getPacketId() {
        return ClientboundPackets164.PLAYER_POSITION.getId();
    }
}

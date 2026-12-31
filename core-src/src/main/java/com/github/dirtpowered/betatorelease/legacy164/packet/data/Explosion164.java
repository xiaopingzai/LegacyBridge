package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

import java.util.List;

/**
 * 1.6.4 下行 EXPLODE（0x3C）：double x/y/z + float radius + int count + 每块 3 个有符号 byte
 * （绝对方块坐标 - (int)中心坐标）+ 3 float 玩家推力。
 * 1.6.4 {@code ee.a(DataOutput)} 发送端与 {@code ee.a(DataInput)} 接收端均已反编译核对：
 * 发送 byte = 块坐标 - (int)中心，客户端读入后加回 (int)中心。
 */
public class Explosion164 implements Legacy164OutboundPacket {

    private final double x;
    private final double y;
    private final double z;
    private final float radius;
    /** 每项为显示坐标绝对值 [x, y, z]。 */
    private final List<int[]> blocks;
    private final float pushX;
    private final float pushY;
    private final float pushZ;
    /** 1.3+ 才有末尾 3 个 float 的玩家推力；1.0–1.2.5 的 EXPLODE 到方块列表就结束。 */
    private final boolean pushTail;

    public Explosion164(double x, double y, double z, float radius, List<int[]> blocks,
                        float pushX, float pushY, float pushZ, boolean pushTail) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.radius = radius;
        this.blocks = blocks;
        this.pushX = pushX;
        this.pushY = pushY;
        this.pushZ = pushZ;
        this.pushTail = pushTail;
    }

    private static byte relative(int blockCoord, int centerCoord) {
        final int d = blockCoord - centerCoord;
        return (byte) Math.max(-128, Math.min(127, d));
    }

    @Override
    public void write(ByteBuf buf) {
        PacketTypes164.writeDouble(buf, this.x);
        PacketTypes164.writeDouble(buf, this.y);
        PacketTypes164.writeDouble(buf, this.z);
        PacketTypes164.writeFloat(buf, this.radius);
        PacketTypes164.writeInt(buf, this.blocks.size());
        final int cx = (int) this.x;
        final int cy = (int) this.y;
        final int cz = (int) this.z;
        for (int[] block : this.blocks) {
            PacketTypes164.writeByte(buf, relative(block[0], cx));
            PacketTypes164.writeByte(buf, relative(block[1], cy));
            PacketTypes164.writeByte(buf, relative(block[2], cz));
        }
        if (this.pushTail) {
            PacketTypes164.writeFloat(buf, this.pushX);
            PacketTypes164.writeFloat(buf, this.pushY);
            PacketTypes164.writeFloat(buf, this.pushZ);
        }
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.EXPLODE.getId();
    }
}

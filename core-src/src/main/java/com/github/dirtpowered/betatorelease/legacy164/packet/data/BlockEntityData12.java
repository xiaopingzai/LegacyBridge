package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/**
 * 1.2.x 下行 BLOCK_ENTITY_DATA（0x84）：int x、short y、int z、byte action、int a、int b、int c。
 * 1.2 只有刷怪笼使用它（action=1，a=实体数字 id，b/c 保留 0）；
 * 1.3 起才改成坐标 + NBT compound。
 */
public class BlockEntityData12 implements Legacy164OutboundPacket {

    private final int x;
    private final short y;
    private final int z;
    private final byte action;
    private final int a;
    private final int b;
    private final int c;

    public BlockEntityData12(int x, int y, int z, int action, int a, int b, int c) {
        this.x = x;
        this.y = (short) y;
        this.z = z;
        this.action = (byte) action;
        this.a = a;
        this.b = b;
        this.c = c;
    }

    @Override
    public void write(ByteBuf buf) {
        PacketTypes164.writeInt(buf, this.x);
        PacketTypes164.writeShort(buf, this.y);
        PacketTypes164.writeInt(buf, this.z);
        PacketTypes164.writeByte(buf, this.action);
        PacketTypes164.writeInt(buf, this.a);
        PacketTypes164.writeInt(buf, this.b);
        PacketTypes164.writeInt(buf, this.c);
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.BLOCK_ENTITY_DATA.getId();
    }
}

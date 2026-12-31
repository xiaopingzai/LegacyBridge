package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/**
 * 1.6.4 下行 MAP_ITEM_DATA（0x83）。
 * <p>
 * 1.6.4 的线格式是：short 物品 id（必须是 358 地图）、short 地图编号、short 长度、字节数组。
 * 载荷不是 1.7 之后的矩形块，而是「一列」：
 * <pre>
 *   byte 0      : 子类型（0 = 颜色列，1 = 图标，2 = 缩放）
 *   byte x      : 列号（0..127）
 *   byte y      : 起始行（0..127）
 *   byte[]      : 从 y 开始的颜色（最多 128 字节）
 *   byte 2 子类型: byte scale
 * </pre>
 * 所以一张 128x128 的现代地图要拆成 128 个列包发送。
 */
public class MapData164 implements Legacy164OutboundPacket {

    /** 1.6.4 地图物品 id（Item.map）。客户端收到其它 id 会打 "Unknown itemid"。 */
    public static final short MAP_ITEM_ID = 358;

    private final short mapId;
    private final byte[] payload;
    private final boolean shortLength;

    public MapData164(int mapId, byte[] payload, boolean shortLength) {
        this.shortLength = shortLength;
        this.mapId = (short) mapId;
        this.payload = payload == null ? new byte[0] : payload;
    }

    @Override
    public void write(ByteBuf buf) {
        PacketTypes164.writeShort(buf, MAP_ITEM_ID);
        PacketTypes164.writeShort(buf, this.mapId);
        if (this.shortLength) {
            PacketTypes164.writeShort(buf, (short) this.payload.length);
        } else {
            buf.writeByte(this.payload.length & 0xFF);
        }
        buf.writeBytes(this.payload);
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.MAP_ITEM_DATA.getId();
    }
}

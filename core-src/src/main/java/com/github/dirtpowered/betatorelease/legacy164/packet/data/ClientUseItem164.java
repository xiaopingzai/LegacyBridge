package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.ItemStack164;
import com.github.dirtpowered.betatorelease.legacy164.codec.LegacyDialect;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import io.netty.buffer.ByteBuf;
import lombok.Getter;

/**
 * 1.6.4 上行 USE_ITEM（0x08）。
 * <p>1.6.4 的 C08PacketPlayerBlockPlacement 在“右键空气/吃东西/喝药/拉弓”时
 * 发送 x=-1、y=-1、z=-1、direction=-1，后面跟手持物品栈。1.3+ 的方块右键
 * 走 0x0F，因此 0x08 必须单独接住，否则吃东西完全没有反应。</p>
 */
@Getter
public class ClientUseItem164 {

    private final int x;
    private final int y;
    private final int z;
    private final int direction;

    public ClientUseItem164(int x, int y, int z, int direction) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.direction = direction;
    }

    public static ClientUseItem164 read(ByteBuf buf, LegacyDialect dialect) {
        final int x = PacketTypes164.readInt(buf);
        final int y = PacketTypes164.readInt(buf);
        final int z = PacketTypes164.readInt(buf);
        final int direction = PacketTypes164.readInt(buf);
        // 后面是手持物品栈；必须读掉，保证同一 TCP 帧里的后续包不错位。
        ItemStack164.read(buf, dialect.itemStackNbtMode(), dialect);
        return new ClientUseItem164(x, y, z, direction);
    }
}

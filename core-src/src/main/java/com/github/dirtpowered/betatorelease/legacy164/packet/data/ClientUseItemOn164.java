package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.ItemStack164;
import com.github.dirtpowered.betatorelease.legacy164.codec.LegacyDialect;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import io.netty.buffer.ByteBuf;
import lombok.Getter;

/**
 * 1.3+ 上行 USE_ITEM_ON / 放置方块（0x0F）：坐标、面、手持物品、光标三分量。
 */
@Getter
public class ClientUseItemOn164 {

    private final int x;
    private final int y;
    private final int z;
    private final int face;
    private final ItemStack164 heldItem;
    private final float cursorX;
    private final float cursorY;
    private final float cursorZ;

    public ClientUseItemOn164(int x, int y, int z, int face, ItemStack164 heldItem, float cursorX, float cursorY, float cursorZ) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.face = face;
        this.heldItem = heldItem;
        this.cursorX = cursorX;
        this.cursorY = cursorY;
        this.cursorZ = cursorZ;
    }

    public static ClientUseItemOn164 read(ByteBuf buf, LegacyDialect dialect) {
        final int x = PacketTypes164.readInt(buf);
        final int y = PacketTypes164.readUnsignedByte(buf);
        final int z = PacketTypes164.readInt(buf);
        final int face = PacketTypes164.readUnsignedByte(buf);
        ItemStack164 heldItem = ItemStack164.read(buf, dialect.itemStackNbtMode(), dialect);
        // 1.0–1.2.5 没有光标三分量；1.3 起才追加 cursorX/Y/Z。
        final float cx = dialect.hasPlaceCursor() ? PacketTypes164.readByte(buf) / 16.0F : 0.5F;
        final float cy = dialect.hasPlaceCursor() ? PacketTypes164.readByte(buf) / 16.0F : 0.5F;
        final float cz = dialect.hasPlaceCursor() ? PacketTypes164.readByte(buf) / 16.0F : 0.5F;
        return new ClientUseItemOn164(x, y, z, face, heldItem, cx, cy, cz);
    }
}

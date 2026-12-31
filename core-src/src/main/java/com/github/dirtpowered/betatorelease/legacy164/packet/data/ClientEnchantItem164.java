package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import io.netty.buffer.ByteBuf;
import lombok.Getter;

/**
 * 1.6.4 上行 CONTAINER_BUTTON_CLICK（0x6C）：附魔台按钮。
 * 现代对应 ClientEnchantItemPacket（windowId + enchantment）。
 */
@Getter
public class ClientEnchantItem164 {

    private final int windowId;
    private final int enchantment;

    public ClientEnchantItem164(int windowId, int enchantment) {
        this.windowId = windowId;
        this.enchantment = enchantment;
    }

    public static ClientEnchantItem164 read(ByteBuf buf) {
        return new ClientEnchantItem164(PacketTypes164.readUnsignedByte(buf),
                PacketTypes164.readUnsignedByte(buf));
    }
}

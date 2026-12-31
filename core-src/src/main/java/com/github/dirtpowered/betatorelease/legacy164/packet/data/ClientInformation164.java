package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import io.netty.buffer.ByteBuf;
import lombok.Getter;

/**
 * 上行 CLIENT_INFORMATION（0xCC）：客户端设置（1.3.1 起才有）。
 * <p>
 * 真实线格式：locale 字符串 + viewDistance byte + chatFlags byte，
 * 1.3.x 只有 difficulty byte（共 3 字节）；1.4.2+ 末尾还有 showCape boolean（共 4 字节）。
 * chatFlags 低 3 位是聊天模式（0 全显 / 1 仅命令 / 2 隐藏），bit3 是聊天颜色开关。
 */
@Getter
public class ClientInformation164 {

    private final String locale;
    private final int viewDistance;
    private final int chatFlags;
    private final boolean chatColors;
    private final int skinParts;

    public ClientInformation164(String locale, int viewDistance, int chatFlags,
                                boolean chatColors, int skinParts) {
        this.locale = locale;
        this.viewDistance = viewDistance;
        this.chatFlags = chatFlags;
        this.chatColors = chatColors;
        this.skinParts = skinParts;
    }

    public static ClientInformation164 read(ByteBuf buf) {
        return read(buf, 78);
    }

    public static ClientInformation164 read(ByteBuf buf, int protocolVersion) {
        final String locale = PacketTypes164.readString(buf);
        final int viewDistance = PacketTypes164.readUnsignedByte(buf);
        final int rawFlags = PacketTypes164.readUnsignedByte(buf);
        final int chatMode = rawFlags & 7;
        final boolean chatColors = (rawFlags & 8) != 0;
        if (protocolVersion >= 47) {
            // 1.4.2+：difficulty byte + showCape boolean
            PacketTypes164.readUnsignedByte(buf); // difficulty
            PacketTypes164.readByte(buf);         // showCape
        } else if (protocolVersion >= 39) {
            // 1.3.x：只有 difficulty byte，没有 showCape
            PacketTypes164.readUnsignedByte(buf);
        } else {
            // 1.0–1.2 不发此包；若收到按 4 字节上限做防御性跳过。
            PacketTypes164.readUnsignedByte(buf);
            PacketTypes164.readByte(buf);
        }
        // 旧协议没有独立的皮肤部位位掩码；客户端渲染始终按全部部位开启处理。
        return new ClientInformation164(locale, viewDistance, chatMode, chatColors, 0x7F);
    }
}

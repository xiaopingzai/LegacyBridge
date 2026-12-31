package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import io.netty.buffer.ByteBuf;
import lombok.Getter;

/**
 * 1.6.4 上行 INTERACT（0x07）。
 * <p>
 * 1.0–1.6.4 的线格式是 int playerEntityId + int targetEntity + byte action，共 9 字节；
 * 任何 action（包括 2）都没有额外光标 float。1.7+ 才改成
 * int target + byte action + 3 float，并把 playerEntityId 去掉。
 * <p>
 * 动作编号也和 1.7+ 相反：1.6.4 中 1=攻击、0=右键交互、2=右键精确交互。
 */
@Getter
public class ClientInteract164 {
    private final int playerEntityId;
    private final int target;
    private final int action;
    private final float cursorX;
    private final float cursorY;
    private final float cursorZ;

    public ClientInteract164(int playerEntityId, int target, int action,
                             float cursorX, float cursorY, float cursorZ) {
        this.playerEntityId = playerEntityId;
        this.target = target;
        this.action = action;
        this.cursorX = cursorX;
        this.cursorY = cursorY;
        this.cursorZ = cursorZ;
    }

    public static ClientInteract164 read(ByteBuf buf) {
        final int playerEntityId = PacketTypes164.readInt(buf);
        final int target = PacketTypes164.readInt(buf);
        final int action = PacketTypes164.readUnsignedByte(buf);
        // 动作 2 也没有光标坐标；永远只读这 9 字节，避免吞掉后续数据包。
        return new ClientInteract164(playerEntityId, target, action, 0F, 0F, 0F);
    }
}

package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import io.netty.buffer.ByteBuf;
import lombok.Getter;

/** 1.6.4 上行 PLAYER_COMMAND（0x13）：int 实体、byte 动作、int 跳跃提升。 */
@Getter
public class ClientPlayerCommand164 {
    private final int entityId;
    private final int action;
    private final int jumpBoost;

    public ClientPlayerCommand164(int entityId, int action, int jumpBoost) {
        this.entityId = entityId;
        this.action = action;
        this.jumpBoost = jumpBoost;
    }

    /**
     * 1.6.1+ 是 int + byte + int（9 字节）；1.0–1.5.2 只有 int + byte（5 字节）。
     * 老版本若按 9 字节读，会把下一个包的前 4 字节吞进来，之后整条流永久错位。
     */
    public static ClientPlayerCommand164 read(ByteBuf buf, int protocolVersion) {
        final int entityId = PacketTypes164.readInt(buf);
        final int action = PacketTypes164.readUnsignedByte(buf);
        final int jumpBoost = protocolVersion >= 73 ? PacketTypes164.readInt(buf) : 0;
        return new ClientPlayerCommand164(entityId, action, jumpBoost);
    }
}

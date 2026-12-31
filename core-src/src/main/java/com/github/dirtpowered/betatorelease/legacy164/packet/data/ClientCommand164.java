package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import io.netty.buffer.ByteBuf;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 1.6.4 上行 0xCD CLIENT_COMMAND。
 * <p>
 * 1 字节动作：1 = 重生（死亡界面点 Respawn，已反编译 1.6.4 bdi.bA() 核实），0 = 请求统计。
 * 此前解码器只跳过这 1 字节、不生成对象，导致客户端点“重生”没有任何反应，
 * 死亡界面卡住不动。
 */
@Getter
@AllArgsConstructor
public class ClientCommand164 {

    private final int action;

    public static ClientCommand164 read(ByteBuf buf) {
        return new ClientCommand164(PacketTypes164.readUnsignedByte(buf));
    }
}

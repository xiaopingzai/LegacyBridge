package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import io.netty.buffer.ByteBuf;
import lombok.Getter;

/** 1.6.4 上行 PLAYER_ABILITIES（0xCA）：byte flags、float flySpeed、float walkSpeed。 */
@Getter
public class ClientAbilities164 {
    private final int flags;
    private final float flySpeed;
    private final float walkSpeed;
    public ClientAbilities164(int flags, float flySpeed, float walkSpeed) {
        this.flags = flags; this.flySpeed = flySpeed; this.walkSpeed = walkSpeed;
    }
    public static ClientAbilities164 read(ByteBuf buf, com.github.dirtpowered.betatorelease.legacy164.codec.LegacyDialect dialect) {
        final int kind = dialect.abilitiesKind();
        if (kind == 0) {
            // 1.2.4–1.2.5：4 个 boolean（无敌、飞行中、允许飞行、创造）。
            int flags = 0;
            if (PacketTypes164.readByte(buf) != 0) flags |= 0x01;
            if (PacketTypes164.readByte(buf) != 0) flags |= 0x02;
            if (PacketTypes164.readByte(buf) != 0) flags |= 0x04;
            if (PacketTypes164.readByte(buf) != 0) flags |= 0x08;
            return new ClientAbilities164(flags, 0.05F, 0.1F);
        }
        if (kind == 1) {
            // 1.3–1.5.2：掩码 + 两个“速度/255”的 byte。
            final int flags = PacketTypes164.readUnsignedByte(buf);
            final float flySpeed = PacketTypes164.readUnsignedByte(buf) / 255.0F;
            final float walkSpeed = PacketTypes164.readUnsignedByte(buf) / 255.0F;
            return new ClientAbilities164(flags, flySpeed, walkSpeed);
        }
        // 1.6+：掩码 + 两个 float（9 字节）。
        return new ClientAbilities164(PacketTypes164.readUnsignedByte(buf),
                PacketTypes164.readFloat(buf), PacketTypes164.readFloat(buf));
    }
}

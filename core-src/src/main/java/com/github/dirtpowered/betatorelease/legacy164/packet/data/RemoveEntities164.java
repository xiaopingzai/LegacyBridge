package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/**
 * 1.6.4 下行 REMOVE_ENTITIES（0x1D）：批量移除实体。
 * 线格式：byte count，随后 count 个 int entityId。
 */
public class RemoveEntities164 implements Legacy164OutboundPacket {

    private final int[] entityIds;
    private final int kind;

    public RemoveEntities164(int[] entityIds) {
        this(entityIds, 0);
    }

    /** @param kind 0 = byte 计数 + 数组（1.3+）；1 = 单个 int（b1.8–1.2.x） */
    public RemoveEntities164(int[] entityIds, int kind) {
        this.entityIds = entityIds;
        this.kind = kind;
    }

    @Override
    public void write(ByteBuf buf) {
        if (this.kind == 1) {
            // b1.8–1.2.x 的 DestroyEntity 一次只带一个 int，多的必须在会话层拆成多包。
            if (this.entityIds.length > 0) {
                PacketTypes164.writeInt(buf, this.entityIds[0]);
            }
            return;
        }
        PacketTypes164.writeUnsignedByte(buf, this.entityIds.length);
        for (int id : this.entityIds) {
            PacketTypes164.writeInt(buf, id);
        }
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.REMOVE_ENTITIES.getId();
    }
}

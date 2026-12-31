package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import com.github.steveice10.mc.protocol.data.game.entity.attribute.Attribute;
import com.github.steveice10.mc.protocol.data.game.entity.attribute.AttributeType;
import io.netty.buffer.ByteBuf;

import java.util.ArrayList;
import java.util.List;

/**
 * 1.6.4 下行 UPDATE_ATTRIBUTES（0x2C）：实体属性。
 * <p>
 * 1.6.4 的属性线格式只有「属性名 + 基础值」：
 * int entityId、int count、每项 (UTF-16BE 字符串 key + double value)。
 * 1.7 才加入 modifier 列表，因此这里不能按 1.12 的完整结构写。
 * <p>
 * 1.12 的 AttributeType 里有攻击速度、护甲、幸运等 1.6.4 不存在的属性；
 * 未知属性一律丢弃，只下发 1.6.4 客户端实际注册的 5 项。
 */
public class EntityProperties164 implements Legacy164OutboundPacket {

    private final int entityId;
    private final List<Attribute> attributes;
    private final boolean hasModifiers;

    public EntityProperties164(int entityId) {
        this(entityId, List.of(), false);
    }

    public EntityProperties164(int entityId, List<Attribute> attributes) {
        this(entityId, attributes, false);
    }

    public EntityProperties164(int entityId, List<Attribute> attributes, boolean hasModifiers) {
        this.entityId = entityId;
        this.attributes = attributes == null ? List.of() : attributes;
        this.hasModifiers = hasModifiers;
    }

    @Override
    public void write(ByteBuf buf) {
        final List<Attribute> mapped = new ArrayList<>();
        for (Attribute attribute : this.attributes) {
            if (attribute == null || attribute.getType() == null) {
                continue;
            }
            if (legacyKey(attribute.getType()) != null) {
                mapped.add(attribute);
            }
        }
        PacketTypes164.writeInt(buf, this.entityId);
        PacketTypes164.writeInt(buf, mapped.size());
        for (Attribute attribute : mapped) {
            PacketTypes164.writeString(buf, legacyKey(attribute.getType()));
            PacketTypes164.writeDouble(buf, attribute.getValue());
            if (this.hasModifiers) {
                // 1.6.2 起每个属性后面多一个 short 修饰符数量；1.6.1 没有这一段，
                // 多写 2 字节会让 1.6.1 把下一条属性名长度读成修饰符数量。
                PacketTypes164.writeShort(buf, (short) 0);
            }
        }
    }

    /**
     * 1.12 属性枚举 → 1.6.4 协议属性名。
     * 1.6.1 与 1.6.4 客户端都只注册了这 5 项；发送马跳/僵尸增援等未注册名字时，
     * 客户端会用 default=0、min=Double.MIN_NORMAL 兜底并抛
     * “Default value cannot be lower than minimum value!” 崩溃。
     */
    private static String legacyKey(AttributeType type) {
        return switch (type) {
            case GENERIC_MAX_HEALTH -> "generic.maxHealth";
            case GENERIC_FOLLOW_RANGE -> "generic.followRange";
            case GENERIC_KNOCKBACK_RESISTANCE -> "generic.knockbackResistance";
            case GENERIC_MOVEMENT_SPEED -> "generic.movementSpeed";
            case GENERIC_ATTACK_DAMAGE -> "generic.attackDamage";
            default -> null;
        };
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.UPDATE_ATTRIBUTES.getId();
    }
}

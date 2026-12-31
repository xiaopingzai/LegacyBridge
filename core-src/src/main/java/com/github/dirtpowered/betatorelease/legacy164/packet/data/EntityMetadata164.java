package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.ItemMappings164;
import com.github.dirtpowered.betatorelease.legacy164.codec.ItemStack164;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import com.github.steveice10.mc.protocol.data.game.entity.metadata.EntityMetadata;
import com.github.steveice10.mc.protocol.data.game.entity.metadata.ItemStack;
import com.github.steveice10.mc.protocol.data.game.entity.metadata.MetadataType;
import com.github.steveice10.mc.protocol.data.message.Message;
import com.github.steveice10.mc.protocol.data.game.entity.type.MobType;
import io.netty.buffer.ByteBuf;

/**
 * 1.6.4 下行 SET_ENTITY_DATA（0x28）：实体元数据。
 * <p>
 * 1.12 的 index 语义与 1.6.4 不同：1.12 在 index 5 插入了 noGravity，导致其后字段整体后移一位；
 * 1.6.4 的计数/物品/生命等字段也都比 1.12 早一位。这里按 1.6.4 的真实索引重排：
 * <ul>
 *   <li>0 flags（byte）、1 air（short）、2 name（string）、3 nameVisible（byte）、4 silent（byte）</li>
 *   <li>6 health（float）、7 potionColor（int）、8 potionAmbient（byte）、9 arrows（byte）</li>
 *   <li>10 item（itemstack）</li>
 * </ul>
 * 1.12 的 index 7/8/9/10 分别对应上述 6/7/8/9；index 6 只有物品实体是 itemstack。
 * 其余按实体类型而异的索引无法通用，直接丢弃，避免 ClassCastException。
 */
public class EntityMetadata164 implements Legacy164OutboundPacket {

    private static final EntityMetadata[] EMPTY = new EntityMetadata[0];

    private final int entityId;
    private final MobType mobType;
    private final EntityMetadata[] metadata;
    private final int protocolVersion;

    public EntityMetadata164(int entityId) {
        this(entityId, null, EMPTY, 78);
    }

    public EntityMetadata164(int entityId, EntityMetadata[] metadata) {
        this(entityId, null, metadata, 78);
    }

    public EntityMetadata164(int entityId, MobType mobType, EntityMetadata[] metadata) {
        this(entityId, mobType, metadata, 78);
    }

    public EntityMetadata164(int entityId, MobType mobType, EntityMetadata[] metadata, int protocolVersion) {
        this.entityId = entityId;
        this.mobType = mobType;
        this.metadata = metadata == null ? EMPTY : metadata;
        this.protocolVersion = protocolVersion;
    }

    /**
     * 1.12 index → 1.6.4 index；返回 -1 表示该字段在 1.6.4 不存在，丢弃。
     * 物品实体在 1.12 用 6 号、1.6.4 用 10 号；1.12 的 10 号在生物上是箭数，
     * 在物品实体上仍是物品，具体类型在写包时再按值判定。
     */
    static int legacyIndex(EntityMetadata entry) {
        final int modernIndex = entry.getId();
        final Object value = entry.getValue();
        if (modernIndex == 6) {
            return value instanceof ItemStack ? 10 : -1;
        }
        if (modernIndex == 10) {
            // 1.12 的 10 号在生物上是箭数，在物品实体上可能是 itemstack；
            // 1.6.4 的名称在 EntityLiving 的 10 号（字符串），不能混用。
            if (value instanceof String || value instanceof ItemStack || value instanceof Message) {
                return 10;
            }
            return value instanceof Number ? 9 : -1;
        }
        if (modernIndex == 11) {
            // 1.6.4 的名称可见标记在 11 号，只有布尔值能进去。
            return value instanceof Boolean ? 11 : -1;
        }
        return switch (modernIndex) {
            case 0 -> 0;   // flags
            case 1 -> 1;   // air
            case 2 -> -1;  // 1.6.x 的名称在 10，不在基类 2
            case 3 -> -1;  // 1.6.x 的可见标记在 11
            case 4 -> 4;   // silent
            case 7 -> 6;   // health
            case 8 -> 7;   // potion color
            case 9 -> 8;   // potion ambient
            default -> -1;
        };
    }

    /** 1.6.4 按 index 规定的线格式类型。 */
    static int legacyTypeForIndex(int legacyIndex) {
        return switch (legacyIndex) {
            case 1 -> 1;            // short：空气值
            case 2 -> 4;            // string：nametag
            case 6 -> 3;            // float：生命
            case 7 -> 2;            // int：药水颜色
            case 8, 9, 11 -> 0;     // byte：药水环境光 / 箭数 / 名称可见
            case 10 -> 4;           // 字符串名称；物品在写包时按值改成 5
            default -> 0;           // byte：flags / 静默
        };
    }

    /** 是否有任何一个字段能映射到 1.6.4 的 DataWatcher 索引。 */
    public static boolean hasLegacyEntries(EntityMetadata[] metadata) {
        return hasLegacyEntries(null, metadata);
    }

    public static boolean hasLegacyEntries(MobType mobType, EntityMetadata[] metadata) {
        if (metadata == null) {
            return false;
        }
        for (EntityMetadata entry : metadata) {
            if (entry == null) {
                continue;
            }
            if (legacyIndex(entry) >= 0
                    || LegacyEntityMetadata.index(mobType, entry.getId(), entry.getValue()) >= 0) {
                return true;
            }
        }
        return false;
    }

    /** 只写 metadata 列表本体（不含实体 id），供 SpawnMob/SpawnPlayer 复用。 */
    static void writeMetadata(ByteBuf buf, EntityMetadata[] metadata) {
        writeMetadata(buf, null, metadata, 78);
    }

    static void writeMetadata(ByteBuf buf, MobType mobType, EntityMetadata[] metadata) {
        writeMetadata(buf, mobType, metadata, 78);
    }

    static void writeMetadata(ByteBuf buf, MobType mobType, EntityMetadata[] metadata, int protocolVersion) {
        // 1.6.4 僵尸村民的 13 号是 isVillager（byte），1.12 没有对应字段，按实体类型补 1；
        // 12 号是 isChild，两边同义，由 1.12 的 metadata 正常映射，不能预先覆盖。
        if (mobType == MobType.ZOMBIE_VILLAGER) {
            writeRecord(buf, 13, 0, (byte) 1, MetadataType.BYTE, protocolVersion);
        }
        if (mobType == MobType.WITHER_SKELETON) {
            writeRecord(buf, 13, 0, (byte) 1, MetadataType.BYTE, protocolVersion);
        }
        if (metadata != null) {
            for (EntityMetadata entry : metadata) {
                writeEntry(buf, mobType, entry, protocolVersion);
            }
        }
        PacketTypes164.writeByte(buf, (byte) 127); // 终止
    }

    private static void writeEntry(ByteBuf buf, MobType mobType, EntityMetadata entry, int protocolVersion) {
        if (entry == null) {
            return;
        }
        final Object value = entry.getValue();
        if (value == null) {
            return;
        }
        if (value instanceof ItemStack stack && (stack.getId() <= 0 || stack.getAmount() <= 0)) {
            return; // 空物品栈不能写入 DataWatcher 10，否则 1.6.x 客户端会报 "Item entity has no item?!"
        }
        final MetadataType type = entry.getType();
        if (type == null) {
            return;
        }

        // 实体专属字段优先：1.12 index 与 1.6.4 不同，必须按 mob 类型换算。
        final int specificIdx = LegacyEntityMetadata.index(mobType, entry.getId(), value);
        if (specificIdx >= 0) {
            final int wireType = LegacyEntityMetadata.wireType(mobType, entry.getId(), specificIdx);
            final Object converted = LegacyEntityMetadata.value(mobType, entry.getId(), specificIdx, value);
            writeRecord(buf, specificIdx, wireType, converted, type, protocolVersion);
            return;
        }

        final int legacyIdx = legacyIndex(entry);
        if (legacyIdx < 0) {
            return;
        }
        // 10 号既可能是名称字符串（生物），也可能是 itemstack（物品实体/展示框/掉落方块）。
        if (legacyIdx == 10 && !(value instanceof ItemStack) && !(value instanceof String)
                && !(value instanceof Message)) {
            return;
        }
        if (legacyIdx == 6 && !(value instanceof Number)) {
            return;
        }
        final int wireType = legacyIdx == 10 && value instanceof ItemStack
                ? 5 : legacyTypeForIndex(legacyIdx);
        writeRecord(buf, legacyIdx, wireType, value, type, protocolVersion);
    }

    private static void writeRecord(ByteBuf buf, int legacyIdx, int wireType, Object value, MetadataType type, int protocolVersion) {
        PacketTypes164.writeByte(buf, (byte) ((wireType << 5) | (legacyIdx & 31)));
        switch (wireType) {
            case 0 -> PacketTypes164.writeByte(buf, (byte) toInt(value));
            case 1 -> PacketTypes164.writeShort(buf, (short) toInt(value));
            case 2 -> PacketTypes164.writeInt(buf, toInt(value));
            case 3 -> PacketTypes164.writeFloat(buf, toFloat(value));
            case 4 -> PacketTypes164.writeString(buf, toStringValue(type, value), 64);
            case 5 -> writeItemStack(buf, value, protocolVersion);
            default -> {
            }
        }
    }

    @Override
    public void write(ByteBuf buf) {
        PacketTypes164.writeInt(buf, this.entityId);
        writeMetadata(buf, this.mobType, this.metadata, this.protocolVersion);
    }

    private static int toInt(Object value) {
        if (value instanceof Boolean bool) {
            return bool ? 1 : 0;
        }
        if (value instanceof Number number) {
            return number.intValue();
        }
        return 0;
    }

    private static float toFloat(Object value) {
        return value instanceof Number number ? number.floatValue() : 0F;
    }

    static void writeItemStack(ByteBuf buf, Object value) {
        writeItemStack(buf, value, 78);
    }

    static void writeItemStack(ByteBuf buf, Object value, int protocolVersion) {
        if (!(value instanceof ItemStack stack) || stack.getId() <= 0) {
            new ItemStack164().write(buf, 2, null);
            return;
        }
        final ItemStack164 converted = com.github.dirtpowered.betatorelease.legacy164.codec.ItemStackConverter164.to164(stack, protocolVersion);
        if (converted.isEmpty() || converted.getId() <= 0) {
            new ItemStack164().write(buf, 2, null);
            return;
        }
        converted.write(buf, 2, null);
    }

    private static String toStringValue(MetadataType type, Object value) {
        if (type == MetadataType.CHAT && value instanceof Message message) {
            // 1.6.4 的 nametag 是纯文本，聊天组件扁平化后写入
            final String full = message.getFullText();
            return full == null ? "" : full;
        }
        return String.valueOf(value);
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.SET_ENTITY_DATA.getId();
    }
}

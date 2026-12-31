package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import com.github.steveice10.mc.protocol.data.game.entity.metadata.EntityMetadata;
import com.github.steveice10.mc.protocol.data.game.entity.metadata.ItemStack;
import com.github.steveice10.mc.protocol.data.game.entity.metadata.MetadataType;
import com.github.steveice10.mc.protocol.data.game.entity.type.MobType;
import com.github.steveice10.mc.protocol.data.message.Message;
import io.netty.buffer.ByteBuf;

/**
 * 1.0–1.5.2 的 SET_ENTITY_DATA（0x28）。
 * <p>
 * 这些版本的 DataWatcher 索引和 1.6.4 不同，不能复用 {@link EntityMetadata164}：
 * <ul>
 *   <li>1.0–1.3.2：只转发 0 flags、1 air、6 health 这类各代稳定的基础字段</li>
 *   <li>1.4.2–1.4.5：增加 8 药水颜色、9 药水环境光、10 箭数</li>
 *   <li>1.4.6–1.5.2：名称在 5/6，药水颜色 8、环境光 9、箭数 10</li>
 *   <li>1.4.6–1.5.2：掉落物 itemstack 仍在 10，和箭数同索引、靠类型区分</li>
 * </ul>
 * 没有把握的字段宁可跳过，也不要把 1.6 的索引整体塞进老版本导致整条流错位。
 */
public class EntityMetadataLegacy implements Legacy164OutboundPacket {

    private static final EntityMetadata[] EMPTY = new EntityMetadata[0];

    private final int entityId;
    private final int protocolVersion;
    private final MobType mobType;
    private final EntityMetadata[] metadata;
    private final String displayName;

    public EntityMetadataLegacy(int entityId, int protocolVersion, EntityMetadata[] metadata, String displayName) {
        this(entityId, protocolVersion, null, metadata, displayName);
    }

    public EntityMetadataLegacy(int entityId, int protocolVersion, MobType mobType,
                                EntityMetadata[] metadata, String displayName) {
        this.entityId = entityId;
        this.protocolVersion = protocolVersion;
        this.mobType = mobType;
        this.metadata = metadata == null ? EMPTY : metadata;
        this.displayName = displayName == null ? "" : displayName;
    }

    @Override
    public void write(ByteBuf buf) {
        PacketTypes164.writeInt(buf, this.entityId);
        for (EntityMetadata entry : this.metadata) {
            writeEntry(buf, entry);
        }
        if (this.protocolVersion >= 51 && !this.displayName.trim().isEmpty()) {
            // 1.5.2 的 EntityLiving：名称 5(String) + 名称可见 6(byte)；
            // 1.6.4 改为 10/11，由 EntityMetadata164 处理。
            PacketTypes164.writeByte(buf, (byte) ((4 << 5) | 5));
            PacketTypes164.writeString(buf, this.displayName, 64);
            PacketTypes164.writeByte(buf, (byte) ((0 << 5) | 6));
            PacketTypes164.writeByte(buf, (byte) 1);
        }
        PacketTypes164.writeByte(buf, (byte) 127);
    }

    private void writeEntry(ByteBuf buf, EntityMetadata entry) {
        if (entry == null || entry.getValue() == null) {
            return;
        }
        final int modernIndex = entry.getId();
        final Object value = entry.getValue();

        // 名称/可见标记统一在 write() 末尾按 1.5 的 5/6 发送，避免重复。
        if (modernIndex == 2 || modernIndex == 3 || modernIndex == 10 && value instanceof String) {
            return;
        }

        // 1.4.2+ 的实体专属字段（羊颜色/史莱姆大小/爬行者充能/幼年/蝙蝠倒挂等）。
        // 1.0–1.3.2 先放行 16 号羊颜色/史莱姆大小、17 号爬行者充能，其余等实测。
        if (this.protocolVersion >= 47
                || this.protocolVersion >= 22 && LegacyEntityMetadata.supportedBefore47(this.mobType, modernIndex)) {
            final int specificIndex = LegacyEntityMetadata.index(this.mobType, modernIndex, value);
            if (specificIndex >= 0) {
                final int specificType = LegacyEntityMetadata.wireType(this.mobType, modernIndex, specificIndex);
                final Object converted = LegacyEntityMetadata.value(this.mobType, modernIndex, specificIndex, value);
                PacketTypes164.writeByte(buf, (byte) ((specificType << 5) | (specificIndex & 31)));
                switch (specificType) {
                    case 0 -> PacketTypes164.writeByte(buf, (byte) toInt(converted));
                    case 1 -> PacketTypes164.writeShort(buf, (short) toInt(converted));
                    case 2 -> PacketTypes164.writeInt(buf, toInt(converted));
                    case 3 -> PacketTypes164.writeFloat(buf, toFloat(converted));
                    case 4 -> PacketTypes164.writeString(buf, asPlainText(converted), 64);
                    default -> {
                    }
                }
                return;
            }
        }

        final int legacyIndex;
        final int wireType;
        switch (modernIndex) {
            case 0 -> {
                legacyIndex = 0;
                wireType = 0;
            }
            case 1 -> {
                legacyIndex = 1;
                wireType = 1;
            }
            case 6 -> {
                if (value instanceof ItemStack) {
                    // 1.4.6–1.5.2 的掉落物实体仍是 AddEntity(type=2)+索引 10 的 ItemStack。
                    if (this.protocolVersion < 51) {
                        return;
                    }
                    legacyIndex = 10;
                    wireType = 5;
                } else {
                    // 1.6.4 的 health(6, float) 在 1.5.2 没有对应字段；
                    // 1.5.2 的索引 6 是“名称可见”byte，不能被 float 覆盖。
                    return;
                }
            }
            case 7 -> {
                // 1.6.4 药水颜色(7, int) -> 1.4.2+ 的 8。
                if (this.protocolVersion < 47 || !(value instanceof Number)) {
                    return;
                }
                legacyIndex = 8;
                wireType = 2;
            }
            case 8 -> {
                // 1.6.4 药水环境光(8, byte) -> 1.4.2+ 的 9。
                if (this.protocolVersion < 47) {
                    return;
                }
                legacyIndex = 9;
                wireType = 0;
            }
            case 9 -> {
                // 1.6.4 箭数(9, byte) -> 1.4.2+ 的 10。
                if (this.protocolVersion < 47) {
                    return;
                }
                legacyIndex = 10;
                wireType = 0;
            }
            case 10 -> {
                // 1.6.4 的 10 可能是名称(String)或箭数/物品数量(Number)，
                // 名称已在末尾单独写 5，这里只接数字型箭数。
                if (this.protocolVersion < 47 || !(value instanceof Number)) {
                    return;
                }
                legacyIndex = 10;
                wireType = 0;
            }
            default -> {
                // 实体专属 metadata（羊颜色/史莱姆大小/村民职业等）在 1.12 → 1.6.4
                // 之间索引并非一一对应，未建立完整反查表前不能盲透传，否则会覆盖
                // 老客户端同索引的其它字段。
                return;
            }
        }

        PacketTypes164.writeByte(buf, (byte) ((wireType << 5) | (legacyIndex & 31)));
        switch (wireType) {
            case 0 -> PacketTypes164.writeByte(buf, (byte) toInt(value));
            case 1 -> PacketTypes164.writeShort(buf, (short) toInt(value));
            case 2 -> PacketTypes164.writeInt(buf, toInt(value));
            case 3 -> PacketTypes164.writeFloat(buf, toFloat(value));
            case 4 -> PacketTypes164.writeString(buf, asPlainText(value), 64);
            case 5 -> EntityMetadata164.writeItemStack(buf, value);
            default -> {
            }
        }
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

    private static String asPlainText(Object value) {
        if (value instanceof Message message) {
            final String text = message.getFullText();
            return text == null ? "" : text;
        }
        return String.valueOf(value);
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.SET_ENTITY_DATA.getId();
    }
}

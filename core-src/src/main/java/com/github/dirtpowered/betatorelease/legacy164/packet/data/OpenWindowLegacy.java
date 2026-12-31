package com.github.dirtpowered.betatorelease.legacy164.packet.data;

import com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket;
import com.github.dirtpowered.betatorelease.legacy164.codec.PacketTypes164;
import com.github.dirtpowered.betatorelease.legacy164.packet.ClientboundPackets164;
import io.netty.buffer.ByteBuf;

/**
 * 多世代 OpenWindow（0x64）编码器。
 * <p>
 * 字段：byte windowId，byte inventoryType，string title（最长 32 字符），byte slots；
 * 1.5.0 起在尾部追加 boolean useProvidedTitle：标准容器名写 0，让老客户端按其内建
 * 本地化容器名显示；自定义标题写 1 并采用 title 字段。1.6.1+ 且类型为马（11）时还要追加 int ownerEntityId。
 * <p>
 * 1.6.4 客户端的真实 inventory type：0 箱子、1 工作台、2 熔炉、3 发射器、4 附魔台、
 * 5 酿造台、6 村民、7 信标、8 铁砧、9 漏斗、10 投掷器、11 马。
 * 更老的客户端只认识其中一部分，低版本不认识的类型退回 0（箱子）。
 */
public class OpenWindowLegacy implements Legacy164OutboundPacket {

    private final int protocolVersion;
    private final byte windowId;
    private final byte windowType;
    private final String title;
    private final boolean useProvidedTitle;
    private final byte slots;
    private final int ownerEntityId;

    public OpenWindowLegacy(int protocolVersion, int windowId, int modernType,
                            String title, int slots, int ownerEntityId) {
        this.protocolVersion = protocolVersion;
        this.windowId = (byte) windowId;
        this.windowType = (byte) legacyWindowType(modernType, protocolVersion);
        final String rawTitle = title == null ? "" : title;
        final String customTitle = extractCustomTitle(rawTitle);
        if (customTitle != null) {
            this.title = truncate(customTitle, 32);
            this.useProvidedTitle = true;
        } else if (modernType == 12) {
            // 1.11+ 潜影盒在老客户端没有独立窗口类型，借箱子界面显示；
            // 给一个明确标题，玩家能知道打开的是潜影盒而不是普通箱子。
            this.title = "Shulker Box";
            this.useProvidedTitle = true;
        } else {
            // 标准容器名使用客户端内置本地化文案；老客户端自己按语言显示。
            this.title = truncate(defaultLegacyTitle(this.windowType & 0xFF), 32);
            this.useProvidedTitle = false;
        }
        this.slots = (byte) Math.max(0, Math.min(255, slots));
        this.ownerEntityId = ownerEntityId;
    }

    /** 兼容旧调用：按 1.6.4 能力换算。 */
    public static int legacyWindowType(int modernType) {
        return legacyWindowType(modernType, 78);
    }

    /**
     * 1.12 WindowType 协议号 → 1.6.4 inventory type。
     * 1.12：0 generic / 1 anvil / 2 beacon / 3 brewing / 4 chest / 5 crafting / 6 dispenser /
     * 7 dropper / 8 enchant / 9 furnace / 10 hopper / 11 villager / 12 shulker / 13 horse。
     */
    public static int legacyWindowType(int modernType, int protocolVersion) {
        final int type;
        switch (modernType) {
            case 0: type = 0; break;   // generic -> chest
            case 1: type = 8; break;   // anvil
            case 2: type = 7; break;   // beacon
            case 3: type = 5; break;   // brewing stand
            case 4: type = 0; break;   // chest
            case 5: type = 1; break;   // crafting table
            case 6: type = 3; break;   // dispenser
            case 7: type = 10; break;  // dropper
            case 8: type = 4; break;   // enchanting table
            case 9: type = 2; break;   // furnace
            case 10: type = 9; break;  // hopper
            case 11: type = 6; break;  // villager
            case 12: type = 0; break;  // shulker box（老版本无，退回箱子）
            case 13: type = 11; break; // horse
            default: type = 0; break;
        }
        // 1.3.x 及更早只认识 0–6；1.4.2–1.4.7 认识 0–8；1.5.x 认识 0–10；1.6.1+ 才认识 11（马）。
        if (protocolVersion < 47 && type >= 7) {
            return 0;
        }
        if (protocolVersion < 60 && type >= 9) {
            return 0;
        }
        if (protocolVersion < 73 && type == 11) {
            return 0;
        }
        return type;
    }

    /**
     * 从 1.12 窗口标题（可能是聊天 JSON 或纯文本）提取自定义标题。
     * 返回 null 表示这是标准容器翻译键，应让老客户端显示自己的本地化默认名称。
     */
    static String extractCustomTitle(String raw) {
        if (raw == null) {
            return null;
        }
        String s = raw.trim();
        if (s.isEmpty()) {
            return null;
        }
        if (s.startsWith("{")) {
            if (s.contains("\"translate\"")) {
                // 标准翻译键（container.chest / container.furnace 等）交给客户端本地化。
                return null;
            }
            final String text = extractJsonStringField(s, "text");
            if (text != null) {
                s = text.trim();
            } else {
                return null;
            }
        }
        // 1.12.2 村民的 PacketPlayOutOpenWindow 标题在一些核心（Paper 1.12.2）上会把实体 NBT
        // 转成文本组件（{"text":"{name:\"Villager\",id:\"...\"}"}），解出来是一段 SNBT；
        // 直接塞给 1.6.4 客户端会显示成 "{name:\"Villager\",id:..." 乱码标题，这里回退默认本地化名。
        if (s.startsWith("{") || s.startsWith("[") || s.contains("\"name\":") || s.contains("name:\"")) {
            return null;
        }
        if (s.isEmpty() || s.startsWith("container.") || s.startsWith("gui.")) {
            return null;
        }
        if (isLegacyDefaultTitle(s)) {
            return null;
        }
        // 1.13+ 核心（经 ViaVersion 回退到 1.12.2）会把窗口标题里的 TranslatableComponent
        // 转成纯文本翻译键，例如 1.20.4 村民的 "entity.minecraft.villager.none"。
        // 老客户端没有这些键的本地化表，原样下发会显示成键名，这里回退到默认本地化标题。
        if (looksLikeTranslationKey(s)) {
            return null;
        }
        return s;
    }

    private static boolean looksLikeTranslationKey(String s) {
        if (s.length() < 3 || s.indexOf('.') < 0) {
            return false;
        }
        for (int i = 0; i < s.length(); i++) {
            final char c = s.charAt(i);
            final boolean ok = (c >= 'a' && c <= 'z') || (c >= '0' && c <= '9')
                    || c == '.' || c == '_' || c == '-';
            if (!ok) {
                return false;
            }
        }
        return true;
    }

    private static boolean isLegacyDefaultTitle(String s) {
        return s.equalsIgnoreCase("Chest") || s.equalsIgnoreCase("Large Chest")
                || s.equalsIgnoreCase("Crafting Table") || s.equalsIgnoreCase("Furnace")
                || s.equalsIgnoreCase("Dispenser") || s.equalsIgnoreCase("Enchanting Table")
                || s.equalsIgnoreCase("Brewing Stand") || s.equalsIgnoreCase("Villager")
                || s.equalsIgnoreCase("Beacon") || s.equalsIgnoreCase("Anvil")
                || s.equalsIgnoreCase("Hopper") || s.equalsIgnoreCase("Dropper")
                || s.equalsIgnoreCase("Horse") || s.equalsIgnoreCase("Inventory");
    }

    private static String extractJsonStringField(String json, String field) {
        final String needle = "\"" + field + "\"";
        int idx = json.indexOf(needle);
        if (idx < 0) {
            return null;
        }
        idx = json.indexOf(':', idx + needle.length());
        if (idx < 0) {
            return null;
        }
        idx++;
        while (idx < json.length() && Character.isWhitespace(json.charAt(idx))) {
            idx++;
        }
        if (idx >= json.length() || json.charAt(idx) != '"') {
            return null;
        }
        final StringBuilder sb = new StringBuilder();
        idx++;
        while (idx < json.length()) {
            final char c = json.charAt(idx++);
            if (c == '"') {
                return sb.toString();
            }
            if (c == '\\' && idx < json.length()) {
                final char n = json.charAt(idx++);
                switch (n) {
                    case 'n': sb.append('\n'); break;
                    case 'r': sb.append('\r'); break;
                    case 't': sb.append('\t'); break;
                    case '"': sb.append('"'); break;
                    case '\\': sb.append('\\'); break;
                    case '/': sb.append('/'); break;
                    case 'u':
                        if (idx + 4 <= json.length()) {
                            try {
                                sb.append((char) Integer.parseInt(json.substring(idx, idx + 4), 16));
                                idx += 4;
                            } catch (NumberFormatException ignored) {
                                // 非法转义按普通文本跳过
                            }
                        }
                        break;
                    default: sb.append(n); break;
                }
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private static String defaultLegacyTitle(int legacyType) {
        switch (legacyType) {
            case 1: return "Crafting Table";
            case 2: return "Furnace";
            case 3: return "Dispenser";
            case 4: return "Enchanting Table";
            case 5: return "Brewing Stand";
            case 6: return "Villager";
            case 7: return "Beacon";
            case 8: return "Anvil";
            case 9: return "Hopper";
            case 10: return "Dropper";
            case 11: return "Horse";
            default: return "Chest";
        }
    }

    private static String truncate(String value, int maxChars) {
        return value.length() <= maxChars ? value : value.substring(0, maxChars);
    }

    @Override
    public void write(ByteBuf buf) {
        PacketTypes164.writeByte(buf, this.windowId);
        PacketTypes164.writeByte(buf, this.windowType);
        PacketTypes164.writeString(buf, this.title);
        PacketTypes164.writeUnsignedByte(buf, this.slots & 0xFF);
        if (this.protocolVersion >= 60) {
            // 1.5+：useProvidedTitle 布尔；标准容器名写 0（客户端本地化默认标题），
            // 服务器自定义标题（JSON text / 纯文本）写 1 并采用 title 字段。
            PacketTypes164.writeByte(buf, (byte) (this.useProvidedTitle ? 1 : 0));
        }
        if (this.protocolVersion >= 73 && (this.windowType & 0xFF) == 11) {
            // 1.6.1+ 的马界面必须附带 ownerEntityId，否则后续字节全部错位。
            PacketTypes164.writeInt(buf, this.ownerEntityId);
        }
    }

    @Override
    public int getPacketId() {
        return ClientboundPackets164.OPEN_SCREEN.getId();
    }
}

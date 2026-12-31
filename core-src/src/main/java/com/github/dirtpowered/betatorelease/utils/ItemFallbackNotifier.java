package com.github.dirtpowered.betatorelease.utils;

import com.github.dirtpowered.betaprotocollib.packet.Version_B1_7.data.V1_7_3ChatPacketData;
import com.github.dirtpowered.betatorelease.network.session.Session;
import com.github.steveice10.mc.protocol.data.game.entity.metadata.ItemStack;
import com.github.steveice10.opennbt.tag.builtin.CompoundTag;
import com.github.steveice10.opennbt.tag.builtin.Tag;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 回退物品聊天标注。
 *
 * <p>现代物品在 beta 1.7.3 无映射、被占位为 beta 物品时，向客户端发一条聊天提示，
 * 标明现代物品 id:data 与（若 NBT 带自定义名）显示名。同一物品在一次会话内只提示一次，
 * 避免打开物品栏时刷屏。</p>
 *
 * <p>注意：beta 1.7.3 协议物品栈没有 DisplayName/NBT 通道，无法把名字写进物品本身；
 * 这里只能通过聊天消息告知，物品栏图标与名称仍是占位 beta 物品。</p>
 */
public final class ItemFallbackNotifier {

    private static final Pattern TEXT_FIELD = Pattern.compile("\"text\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"");

    private ItemFallbackNotifier() {
    }

    /** 若该现代物品被回退占位，向会话发送一条去重后的聊天标注。 */
    public static void notifyFallbackItem(Session session, ItemStack item) {
        if (session == null || item == null || item.getId() == 0 || !session.isLoggedIn()) {
            return;
        }
        int modernId = item.getId();
        int modernData = item.getData();
        String key = modernId + ":" + modernData;
        if (!session.getNotifiedItems().add(key)) {
            return;
        }

        String displayName = extractDisplayName(item.getNBT());
        String label = (displayName == null || displayName.isBlank())
                ? ("#" + key) : displayName;
        String message = "§e[高版本物品] §f" + label + " §7(现代 " + key + ") 在 beta 中以占位物显示";

        for (String part : LegacyTextWrapper.wrapText(message)) {
            session.sendPacket(new V1_7_3ChatPacketData(part));
        }
    }

    /** 从 NBT display.Name 提取纯文本；1.12.2 的 Name 是 JSON 文本组件字符串。 */
    private static String extractDisplayName(CompoundTag nbt) {
        if (nbt == null) {
            return null;
        }
        Tag displayTag = nbt.get("display");
        if (!(displayTag instanceof CompoundTag display)) {
            return null;
        }
        Tag nameTag = display.get("Name");
        if (nameTag == null) {
            return null;
        }
        Object value = nameTag.getValue();
        if (value == null) {
            return null;
        }
        String raw = value.toString();
        Matcher matcher = TEXT_FIELD.matcher(raw);
        if (matcher.find()) {
            return matcher.group(1).replace("\\\"", "\"").replace("\\\\", "\\");
        }
        return raw;
    }
}

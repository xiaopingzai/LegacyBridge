package com.github.dirtpowered.betatorelease.legacy164.packet;

/**
 * 1.6.4 服务端侧（客户端 → 代理）包 id 表。
 * <p>
 * id 与名称对照 ViaLegacy {@code ServerboundPackets1_6_4}。真实字段解析随登录/PLAY
 * 阶段逐步补齐；本枚举先固化包 id 与查表路由。
 */
public enum ServerboundPackets164 {

    KEEP_ALIVE(0),
    LOGIN(1),
    CLIENT_PROTOCOL(2),
    CHAT(3),
    INTERACT(7),
    RESPAWN(9),
    MOVE_PLAYER_STATUS_ONLY(10),
    MOVE_PLAYER_POS(11),
    MOVE_PLAYER_ROT(12),
    MOVE_PLAYER_POS_ROT(13),
    PLAYER_ACTION(14),
    USE_ITEM_ON(15),
    SET_CARRIED_ITEM(16),
    SWING(18),
    PLAYER_COMMAND(19),
    PLAYER_INPUT(27),
    CONTAINER_CLOSE(101),
    CONTAINER_CLICK(102),
    CONTAINER_ACK(106),
    SET_CREATIVE_MODE_SLOT(107),
    CONTAINER_BUTTON_CLICK(108),
    SIGN_UPDATE(130),
    PLAYER_ABILITIES(202),
    COMMAND_SUGGESTION(203),
    CLIENT_INFORMATION(204),
    CLIENT_COMMAND(205),
    CUSTOM_PAYLOAD(250),
    SHARED_KEY(252),
    SERVER_PING(254),
    DISCONNECT(255);

    private static final ServerboundPackets164[] REGISTRY = new ServerboundPackets164[256];

    static {
        for (ServerboundPackets164 packet : values()) {
            REGISTRY[packet.id] = packet;
        }
    }

    private final int id;

    ServerboundPackets164(int id) {
        this.id = id;
    }

    public int getId() {
        return this.id;
    }

    public static ServerboundPackets164 byId(int id) {
        if (id < 0 || id >= REGISTRY.length) {
            return null;
        }
        return REGISTRY[id];
    }
}

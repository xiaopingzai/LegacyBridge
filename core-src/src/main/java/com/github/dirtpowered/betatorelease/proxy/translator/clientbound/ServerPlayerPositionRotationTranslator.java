package com.github.dirtpowered.betatorelease.proxy.translator.clientbound;

import com.github.dirtpowered.betaprotocollib.packet.Version_B1_7.data.V1_7_3PlayerLookMovePacketData;
import com.github.dirtpowered.betatorelease.configuration.Configuration;
import com.github.dirtpowered.betatorelease.network.session.BetaPlayer;
import com.github.dirtpowered.betatorelease.network.session.Session;
import com.github.dirtpowered.betatorelease.proxy.translator.ModernToBetaHandler;
import com.github.steveice10.mc.protocol.data.game.entity.player.Hand;
import com.github.steveice10.mc.protocol.data.game.setting.ChatVisibility;
import com.github.steveice10.mc.protocol.data.game.setting.SkinPart;
import com.github.steveice10.mc.protocol.packet.ingame.client.ClientSettingsPacket;
import com.github.steveice10.mc.protocol.packet.ingame.client.player.ClientPlayerChangeHeldItemPacket;
import com.github.steveice10.mc.protocol.packet.ingame.client.player.ClientPlayerPositionRotationPacket;
import com.github.steveice10.mc.protocol.packet.ingame.client.world.ClientTeleportConfirmPacket;
import com.github.steveice10.mc.protocol.packet.ingame.server.entity.player.ServerPlayerPositionRotationPacket;

public class ServerPlayerPositionRotationTranslator implements ModernToBetaHandler<ServerPlayerPositionRotationPacket> {
    private static final double STANCE = 1.6200000047683716D;

    @Override
    public void translate(ServerPlayerPositionRotationPacket packet, Session betaSession) {
        final double x = packet.getX();
        final double y = packet.getY() + STANCE;
        final double z = packet.getZ();
        final double rawFeetY = packet.getY();
        final int oldBase = betaSession.getWindowBaseRaw();
        final int newBase = com.github.dirtpowered.betatorelease.network.session.BetaHeightShift.desiredBase(oldBase, rawFeetY);
        final boolean switched = newBase != oldBase;
        if (switched) {
            betaSession.setWindowBaseRaw(newBase);
            // 窗口切换时旧区块/新窗口的垂直坐标错位，客户端在收到新切片前会悬空下坠。
            // 先在旧客户端区块里给新位置脚下放一个临时石头（随后会被新窗口切片真实方块覆盖），
            // 再发位置包，最后重发切片，保证整个切换过程脚下有支撑。
            int supportY = (int) Math.floor(rawFeetY) - 1 - newBase;
            if (betaSession.isLoggedIn() && supportY >= 0 && supportY < 128) {
                betaSession.sendPacketRaw(new com.github.dirtpowered.betaprotocollib.packet.Version_B1_7.data.V1_7_3BlockChangePacketData(
                        (int) Math.floor(x), supportY, (int) Math.floor(z), 1, 0));
            }
        }

        float yaw = packet.getYaw();
        float pitch = packet.getPitch();

        BetaPlayer betaPlayer = betaSession.getBetaPlayer();
        betaPlayer.setOnGround(false);
        betaPlayer.updateLocation(x, y, z, yaw, pitch);

        // send client settings only in the initial login phase
        if (!betaSession.isLoggedIn()) {
            Configuration config = betaSession.getServer().getConfiguration();
            betaSession.getModernClient().sendModernPacket(new ClientSettingsPacket(config.getLocale().getCode(), config.getRenderDistance(), ChatVisibility.FULL, true, SkinPart.values(),
                    /* 0 - left, 1 - right */ Hand.OFF_HAND));

            // send held item change on join because there's no way to send the current server-side slot to the client
            betaSession.getModernClient().sendModernPacket(new ClientPlayerChangeHeldItemPacket(0));
        }

        betaSession.getModernClient().sendModernPacket(new ClientPlayerPositionRotationPacket(false, x, y, z, yaw, pitch));
        betaSession.getModernClient().sendModernPacket(new ClientTeleportConfirmPacket(packet.getTeleportId()));
        betaSession.sendPacket(new V1_7_3PlayerLookMovePacketData(x, y, y, z, yaw, pitch, false));

        if (switched) {
            betaSession.resendWindowChunks();
        }

        betaSession.setLoggedIn(true);
    }
}
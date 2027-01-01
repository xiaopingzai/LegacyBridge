package com.github.dirtpowered.betatorelease.proxy.translator.serverbound;

import com.github.dirtpowered.betaprotocollib.data.BetaItemStack;
import com.github.dirtpowered.betaprotocollib.packet.Version_B1_7.data.V1_7_3PickupSpawnPacketData;
import com.github.dirtpowered.betatorelease.network.session.Session;
import com.github.dirtpowered.betatorelease.proxy.translator.BetaToModernHandler;
import com.github.steveice10.mc.protocol.data.game.entity.metadata.Position;
import com.github.steveice10.mc.protocol.data.game.entity.player.PlayerAction;
import com.github.steveice10.mc.protocol.data.game.world.block.BlockFace;
import com.github.steveice10.mc.protocol.packet.ingame.client.player.ClientPlayerActionPacket;

/**
 * Alpha 1.2.6 的 0x15（客户端丢物品）上行。Alpha 没有 b1.7.3 的“挖方块包状态 3/4”丢物品，
 * 而是单独发一条带物品的 0x15；这里转成现代的“丢物品 / 丢一整组”动作。
 */
public class DropItemPacketHandler implements BetaToModernHandler<V1_7_3PickupSpawnPacketData> {

    @Override
    public void handlePacket(Session session, V1_7_3PickupSpawnPacketData packetClass) {
        BetaItemStack stack = packetClass.getItemStack();
        boolean wholeStack = stack != null && stack.getAmount() > 1;
        PlayerAction action = wholeStack ? PlayerAction.DROP_ITEM_STACK : PlayerAction.DROP_ITEM;
        session.getModernClient().sendModernPacket(new ClientPlayerActionPacket(action,
                new Position(0, 0, 0), BlockFace.UP));
    }
}

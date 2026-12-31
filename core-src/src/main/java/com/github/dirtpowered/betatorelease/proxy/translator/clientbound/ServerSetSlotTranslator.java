package com.github.dirtpowered.betatorelease.proxy.translator.clientbound;

import com.github.dirtpowered.betaprotocollib.packet.Version_B1_7.data.V1_7_3SetSlotPacketData;
import com.github.dirtpowered.betatorelease.data.remap.BlockMappings;
import com.github.dirtpowered.betatorelease.network.session.Session;
import com.github.dirtpowered.betatorelease.proxy.translator.ModernToBetaHandler;
import com.github.dirtpowered.betatorelease.utils.ItemFallbackNotifier;
import com.github.dirtpowered.betatorelease.utils.Utils;
import com.github.steveice10.mc.protocol.data.game.entity.metadata.ItemStack;
import com.github.steveice10.mc.protocol.data.game.window.WindowType;
import com.github.steveice10.mc.protocol.packet.ingame.server.window.ServerSetSlotPacket;

public class ServerSetSlotTranslator implements ModernToBetaHandler<ServerSetSlotPacket> {

    @Override
    public void translate(ServerSetSlotPacket packet, Session betaSession) {
        int slot = packet.getSlot();
        WindowType windowType = betaSession.getBetaPlayer().getWindowType(packet.getWindowId());

        if (windowType == WindowType.GENERIC_INVENTORY && slot == 45)
            return; // skip offhand slot

        ItemStack item = packet.getItem();
        if (item != null) {
            BlockMappings.RemappedItem remap = BlockMappings.getRemappedItem(item.getId(), item.getData());
            if (remap.fallback()) {
                ItemFallbackNotifier.notifyFallbackItem(betaSession, item);
            }
        }

        betaSession.sendPacket(new V1_7_3SetSlotPacketData(packet.getWindowId(), slot, Utils.itemStackToBetaItemStack(item)));
    }
}

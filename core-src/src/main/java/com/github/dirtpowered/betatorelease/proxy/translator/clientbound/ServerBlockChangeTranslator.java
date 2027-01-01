package com.github.dirtpowered.betatorelease.proxy.translator.clientbound;

import com.github.dirtpowered.betaprotocollib.packet.Version_B1_7.data.V1_7_3BlockChangePacketData;
import com.github.dirtpowered.betatorelease.Main;
import com.github.dirtpowered.betatorelease.data.chunk.BlockStorage;
import com.github.dirtpowered.betatorelease.data.remap.BlockMappings;
import com.github.dirtpowered.betatorelease.network.session.BetaHeightShift;
import com.github.dirtpowered.betatorelease.network.session.Session;
import com.github.dirtpowered.betatorelease.proxy.translator.ModernToBetaHandler;
import com.github.dirtpowered.betatorelease.utils.LegacyDoorDataFixer;
import com.github.dirtpowered.betatorelease.utils.Utils;
import com.github.steveice10.mc.protocol.data.game.entity.metadata.Position;
import com.github.steveice10.mc.protocol.data.game.world.block.BlockChangeRecord;
import com.github.steveice10.mc.protocol.data.game.world.block.BlockState;
import com.github.steveice10.mc.protocol.packet.ingame.server.world.ServerBlockChangePacket;

public class ServerBlockChangeTranslator implements ModernToBetaHandler<ServerBlockChangePacket> {

    @Override
    public void translate(ServerBlockChangePacket packet, Session betaSession) {
        BlockChangeRecord record = packet.getRecord();
        Position position = record.getPosition();
        BlockState block = record.getBlock();

        int x = position.getX();
        int y = position.getY();
        int z = position.getZ();
        betaSession.updateCachedBlock(x, y, z, block);
        final int displayY = y - betaSession.getWindowBaseRaw();

        int blockId = block.getId();
        int blockData = block.getData();

        // Check if chunk is loaded. Beta 1.7.3 client will crash if block is changed in unloaded chunk
        BlockStorage storage = betaSession.getBlockStorage();
        if (!storage.isChunkLoaded(x >> 4, z >> 4)) {
            Main.LOGGER.warn("Attempted to change block at unloaded chunk: {} {} {}", x, y, z);
            return;
        }

        final int windowBase = betaSession.getWindowBaseRaw();
        if (displayY < 0 || displayY > 127) {
            // 不在当前 128 层窗口内：只更新原始区块缓存，等窗口滚动重发切片时再生效。
            betaSession.updateCachedBlock(x, y, z, block);
            return;
        }

        BlockMappings.RemappedBlock remap = betaSession.alphaBlock(BlockMappings.getRemappedBlock(blockId, blockData));
        storage.setBlockAt(x, displayY, z, remap.blockId(), remap.blockData());

        int remapped = remap.blockData();
        if (Utils.isDoor(remap.blockId())) {
            if ((blockData & 0x8) != 0) {
                // we can skip it, cuz multi-block change packet will handle it
                return;
            } else {
                remapped = LegacyDoorDataFixer.getLegacyDoorData(betaSession, x, displayY, z, blockData);
            }
        }

        betaSession.sendPacket(new V1_7_3BlockChangePacketData(x, y, z, remap.blockId(), remapped));
    }
}
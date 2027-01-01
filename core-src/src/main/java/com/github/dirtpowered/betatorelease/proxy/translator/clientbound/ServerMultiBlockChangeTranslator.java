package com.github.dirtpowered.betatorelease.proxy.translator.clientbound;

import com.github.dirtpowered.betaprotocollib.packet.Version_B1_7.data.V1_7_3MultiBlockChangePacketData;
import com.github.dirtpowered.betatorelease.Main;
import com.github.dirtpowered.betatorelease.data.chunk.Block;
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
import com.github.steveice10.mc.protocol.packet.ingame.server.world.ServerMultiBlockChangePacket;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class ServerMultiBlockChangeTranslator implements ModernToBetaHandler<ServerMultiBlockChangePacket> {

    @Override
    public void translate(ServerMultiBlockChangePacket packet, Session betaSession) {
        BlockChangeRecord[] records = packet.getRecords();
        int size = records.length;
        if (size == 0) return;

        Position firstPos = records[0].getPosition();
        int chunkX = firstPos.getX() >> 4;
        int chunkZ = firstPos.getZ() >> 4;

        // Check if chunk is loaded. Beta 1.7.3 client will crash if block is changed in unloaded chunk
        BlockStorage storage = betaSession.getBlockStorage();
        if (!storage.isChunkLoaded(chunkX, chunkZ)) {
            Main.LOGGER.warn("Attempted to change blocks at unloaded chunk: {} {} {}", firstPos.getX(), firstPos.getY(), firstPos.getZ());
            return;
        }

        final int base = betaSession.getWindowBaseRaw();
        byte[] blocks = new byte[size];
        byte[] data = new byte[size];
        short[] coordinates = new short[size];
        int count = 0;
        Set<Block> doors = new HashSet<>();

        for (int i = 0; i < size; i++) {
            BlockChangeRecord record = records[i];
            BlockState blockState = record.getBlock();
            Position pos = record.getPosition();
            // 无论是否在当前窗口，都先同步进原始区块缓存，保证滚动窗口后不回退成旧方块。
            betaSession.updateCachedBlock(pos.getX(), pos.getY(), pos.getZ(), blockState);

            final int displayY = pos.getY() - base;
            if (displayY < 0 || displayY > 127) {
                continue; // 窗口外的方块变更不能发给 1.7.3 客户端，否则越界崩溃
            }

            BlockMappings.RemappedBlock remap = betaSession.alphaBlock(BlockMappings.getRemappedBlock(blockState.getId(), blockState.getData()));
            storage.setBlockAt(pos.getX(), displayY, pos.getZ(), remap.blockId(), remap.blockData());

            if (Utils.isDoor(remap.blockId())) {
                doors.add(new Block(pos.getX(), displayY, pos.getZ(), remap.blockId(), remap.blockData()));
                continue;
            }

            int blockData = remap.blockData();
            blocks[count] = (byte) remap.blockId();
            data[count] = (byte) blockData;
            coordinates[count] = (short) ((pos.getX() & 0xF) << 12 | (pos.getZ() & 0xF) << 8 | displayY & 0xFF);
            count++;
        }

        /* Update doors
         * Same as in ServerChunkDataTranslator,
         * We need 2 halves of the door to calculate the correct data
         */
        if (!doors.isEmpty()) {
            int newSize = count + doors.size();
            blocks = Arrays.copyOf(blocks, newSize);
            data = Arrays.copyOf(data, newSize);
            coordinates = Arrays.copyOf(coordinates, newSize);

            int index = count;
            for (Block door : doors) {
                blocks[index] = (byte) door.getBlockId();
                data[index] = (byte) LegacyDoorDataFixer.getLegacyDoorData(betaSession, door.getX(), door.getY(), door.getZ(), door.getBlockData());
                coordinates[index] = (short) ((door.getX() & 0xF) << 12 | (door.getZ() & 0xF) << 8 | door.getY() & 0xFF);
                index++;
            }
            count = newSize;
        }
        if (count == 0) return;
        if (count != blocks.length) {
            blocks = Arrays.copyOf(blocks, count);
            data = Arrays.copyOf(data, count);
            coordinates = Arrays.copyOf(coordinates, count);
        }
        betaSession.sendPacket(new V1_7_3MultiBlockChangePacketData(chunkX, chunkZ, coordinates, blocks, data, count));
    }
}
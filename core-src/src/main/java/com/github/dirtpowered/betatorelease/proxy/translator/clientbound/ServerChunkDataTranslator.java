package com.github.dirtpowered.betatorelease.proxy.translator.clientbound;

import com.github.dirtpowered.betaprotocollib.packet.Version_B1_7.data.V1_7_3BlockChangePacketData;
import com.github.dirtpowered.betaprotocollib.packet.Version_B1_7.data.V1_7_3MapChunkPacketData;
import com.github.dirtpowered.betaprotocollib.packet.Version_B1_7.data.V1_7_3PreChunkPacketData;
import com.github.dirtpowered.betaprotocollib.packet.Version_B1_7.data.V1_7_3UpdateSignPacketData;
import com.github.dirtpowered.betaprotocollib.utils.BlockLocation;
import com.github.dirtpowered.betatorelease.Main;
import com.github.dirtpowered.betatorelease.data.chunk.BetaChunk;
import com.github.dirtpowered.betatorelease.data.chunk.Block;
import com.github.dirtpowered.betatorelease.data.remap.BlockMappings;
import com.github.dirtpowered.betatorelease.network.session.BetaHeightShift;
import com.github.dirtpowered.betatorelease.network.session.Session;
import com.github.dirtpowered.betatorelease.proxy.translator.ModernToBetaHandler;
import com.github.dirtpowered.betatorelease.utils.LegacyDoorDataFixer;
import com.github.dirtpowered.betatorelease.utils.Utils;
import com.github.steveice10.mc.protocol.data.game.chunk.Chunk;
import com.github.steveice10.mc.protocol.data.game.chunk.Column;
import com.github.steveice10.mc.protocol.data.game.world.block.BlockState;
import com.github.steveice10.mc.protocol.packet.ingame.server.world.ServerChunkDataPacket;
import com.github.steveice10.opennbt.tag.builtin.CompoundTag;

import java.util.HashSet;
import java.util.Set;

public class ServerChunkDataTranslator implements ModernToBetaHandler<ServerChunkDataPacket> {

    @Override
    public void translate(ServerChunkDataPacket packet, Session betaSession) {
        Column chunkColumn = packet.getColumn();
        betaSession.cacheWindowChunk(chunkColumn);
        sendColumn(betaSession, chunkColumn);
    }

    /** 窗口滚动后重发所有已缓存区块的当前 128 层切片。 */
    public static void resendAll(Session betaSession) {
        for (Column column : new java.util.ArrayList<>(betaSession.getWindowChunks())) {
            sendColumn(betaSession, column);
        }
    }

    private static void sendColumn(Session betaSession, Column chunkColumn) {
        int xPosition = chunkColumn.getX();
        int zPosition = chunkColumn.getZ();

        BetaChunk betaChunk = new BetaChunk(xPosition, zPosition);
        boolean fullChunk = chunkColumn.hasBiomeData();

        //https://wiki.vg/index.php?title=Protocol&oldid=689#Pre-Chunk_.280x32.29
        if (fullChunk)
            betaSession.sendPacket(new V1_7_3PreChunkPacketData(xPosition, zPosition, true /* allocate space */));

        Chunk[] chunks = chunkColumn.getChunks();
        Set<BlockLocation> signLocations = new HashSet<>();
        Set<Block> doors = new HashSet<>();

        try {
            // 1.18+ 经 ViaBackwards 后 Column 前移了 rawshift/16 段（rawY = serverY + rawshift）；
            // 取 raw 段 [firstSection, firstSection+8) 映射到客户端 0–127。
            final int baseRaw = betaSession.getWindowBaseRaw();
            final int firstSection = baseRaw >> 4;
            for (int index = Math.min(chunks.length - firstSection, 8) - 1; index >= 0; index--) {
                Chunk chunk = chunks[index + firstSection];
                if (chunk == null)
                    continue;

                final int columnCurrentHeight = index * 16; // 客户端显示层 (0-127)

                for (int x = 0; x < 16; x++) {
                    for (int y = 0; y < 16; y++) {
                        for (int z = 0; z < 16; z++) {
                            BlockState blockState = chunk.getBlocks().get(x, y, z);
                            BlockMappings.RemappedBlock remap = betaSession.alphaBlock(BlockMappings.getRemappedBlock(blockState.getId(), blockState.getData()));

                            int xBlock = x + xPosition * 16;
                            int yBlock = y + columnCurrentHeight;
                            int zBlock = z + zPosition * 16;

                            betaSession.getBlockStorage().setBlockAt(xBlock, yBlock, zBlock, remap.blockId(), remap.blockData());

                            if (Utils.isDoor(remap.blockId()))
                                doors.add(new Block(xBlock, yBlock, zBlock, remap.blockId(), remap.blockData()));

                            if (Utils.isSign(remap.blockId()))
                                signLocations.add(new BlockLocation(xBlock, yBlock, zBlock));

                            betaChunk.setBlock(x, y + columnCurrentHeight, z, remap.blockId());
                            betaChunk.setMetaData(x, y + columnCurrentHeight, z, remap.blockData());
                            betaChunk.setBlockLight(x, y + columnCurrentHeight, z, chunk.getBlockLight().get(x, y, z));

                            if (chunkColumn.hasSkylight()) { // there's no skylight in end/nether
                                betaChunk.setSkyLight(x, y + columnCurrentHeight, z, chunk.getSkyLight().get(x, y, z));
                            }
                        }
                    }
                }
            }

            // 老 Beta 客户端按方块自身光照渲染；现代核心的 skyLight 在顶层实心方块内为 0（且方块变更后缓存光照可能滞后）。
            // 对每个柱从顶向下找最高的不透明方块：其上方空气与它自身都按天空直射 15 处理，下方保留原天光（洞穴/屋顶阴影）。
            for (int bx = 0; bx < 16; bx++) {
                for (int bz = 0; bz < 16; bz++) {
                    boolean openSky = true;
                    for (int by = 127; by >= 0 && openSky; by--) {
                        int id = betaChunk.getBlockId(bx, by, bz);
                        if (id == 0 || id == 8 || id == 9 || id == 18 || id == 20 || id == 78 || id == 79) {
                            betaChunk.setSkyLight(bx, by, bz, 15);
                        } else {
                            betaChunk.setSkyLight(bx, by, bz, 15);
                            openSky = false;
                        }
                    }
                }
            }

            betaSession.sendPacket(new V1_7_3MapChunkPacketData(betaChunk.getX() * 16, (short) 0, betaChunk.getZ() * 16, 16, 128, 16, betaChunk.serializeTileData()));
            // update tile entities
            for (int i = 0; i < chunkColumn.getTileEntities().length; i++) {
                CompoundTag tag = chunkColumn.getTileEntities()[i];
                int x = (int) tag.get("x").getValue();
                int y = (int) tag.get("y").getValue() - betaSession.getWindowBaseRaw();
                int z = (int) tag.get("z").getValue();

                if (signLocations.contains(new BlockLocation(x, y, z))) {
                    betaSession.sendPacket(new V1_7_3UpdateSignPacketData(x, y, z, Utils.getLegacySignLines(tag)));
                }
            }
            // update doors
            for (Block block : doors) {
                int x = block.getX();
                int y = block.getY();
                int z = block.getZ();

                int fixedData = LegacyDoorDataFixer.getLegacyDoorData(betaSession, x, y, z, block.getBlockData());
                betaSession.sendPacket(new V1_7_3BlockChangePacketData(x, y, z, block.getBlockId(), fixedData));
            }
        } catch (ArrayIndexOutOfBoundsException e) {
            Main.LOGGER.error("Chunk error:", e);
        }
    }
}
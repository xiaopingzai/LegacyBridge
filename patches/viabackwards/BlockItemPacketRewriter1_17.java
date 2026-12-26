/*
 * Decompiled with CFR 0.152.
 */
package com.viaversion.viabackwards.protocol.v1_17to1_16_4.rewriter;

import com.viaversion.nbt.tag.CompoundTag;
import com.viaversion.viaversion.api.data.entity.EntityTracker;
import com.viaversion.nbt.tag.LongArrayTag;
import com.viaversion.nbt.tag.NumberTag;
import com.viaversion.nbt.tag.Tag;
import com.viaversion.viabackwards.ViaBackwards;
import com.viaversion.viabackwards.api.rewriters.BackwardsItemRewriter;
import com.viaversion.viabackwards.api.rewriters.MapColorRewriter;
import com.viaversion.viabackwards.protocol.v1_17_1to1_17.Protocol1_17_1To1_17;
import com.viaversion.viabackwards.protocol.v1_17_1to1_17.storage.InventoryStateIds;
import com.viaversion.viabackwards.protocol.v1_17_1to1_17.storage.ProtocolStorables1_17_1;
import com.viaversion.viabackwards.protocol.v1_17to1_16_4.Protocol1_17To1_16_4;
import com.viaversion.viabackwards.protocol.v1_17to1_16_4.data.MapColorMappings1_16_4;
import com.viaversion.viabackwards.protocol.v1_17to1_16_4.storage.PlayerLastCursorItem;
import com.viaversion.viabackwards.protocol.v1_17to1_16_4.storage.ProtocolStorables1_17;
import com.viaversion.viaversion.api.Via;
import com.viaversion.viaversion.api.minecraft.BlockChangeRecord;
import com.viaversion.viaversion.api.minecraft.BlockPosition;
import com.viaversion.viaversion.api.minecraft.chunks.Chunk;
import com.viaversion.viaversion.api.minecraft.chunks.ChunkSection;
import com.viaversion.viaversion.api.minecraft.chunks.DataPalette;
import com.viaversion.viaversion.api.minecraft.chunks.PaletteType;
import com.viaversion.viaversion.api.minecraft.item.Item;
import com.viaversion.viaversion.api.protocol.packet.PacketWrapper;
import com.viaversion.viaversion.api.protocol.packet.State;
import com.viaversion.viaversion.api.protocol.remapper.PacketHandlers;
import com.viaversion.viaversion.api.type.Types;
import com.viaversion.viaversion.api.type.types.chunk.ChunkType1_16_2;
import com.viaversion.viaversion.api.type.types.chunk.ChunkType1_17;
import com.viaversion.viaversion.protocols.v1_16_1to1_16_2.packet.ClientboundPackets1_16_2;
import com.viaversion.viaversion.protocols.v1_16_1to1_16_2.packet.ServerboundPackets1_16_2;
import com.viaversion.viaversion.protocols.v1_16_4to1_17.packet.ClientboundPackets1_17;
import com.viaversion.viaversion.protocols.v1_16_4to1_17.packet.ServerboundPackets1_17;
import com.viaversion.viaversion.rewriter.ParticleRewriter;
import com.viaversion.viaversion.rewriter.RecipeRewriter;
import com.viaversion.viaversion.util.CompactArrayUtil;
import com.viaversion.viaversion.util.MathUtil;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.BitSet;

public final class BlockItemPacketRewriter1_17
extends BackwardsItemRewriter<ClientboundPackets1_17, ServerboundPackets1_16_2, Protocol1_17To1_16_4> {
    private static final int BEDROCK_BLOCK_STATE = 33;

    public BlockItemPacketRewriter1_17(Protocol1_17To1_16_4 protocol) {
        super(protocol, Types.ITEM1_13_2, Types.ITEM1_13_2_SHORT_ARRAY);
    }

    @Override
    protected void registerPackets() {
        new RecipeRewriter<ClientboundPackets1_17>(this.protocol).register(ClientboundPackets1_17.UPDATE_RECIPES);
        ((Protocol1_17To1_16_4)this.protocol).registerServerbound(ServerboundPackets1_16_2.EDIT_BOOK, wrapper -> this.handleItemToServer(wrapper.user(), wrapper.passthrough(Types.ITEM1_13_2)));
        ((Protocol1_17To1_16_4)this.protocol).replaceServerbound(ServerboundPackets1_16_2.CONTAINER_CLICK, new PacketHandlers(){

            @Override
            public void register() {
                this.map(Types.BYTE);
                this.handler(wrapper -> {
                    ProtocolStorables1_17_1 storables1_17_1;
                    InventoryStateIds stateIds;
                    short slot = wrapper.passthrough(Types.SHORT);
                    byte button = wrapper.passthrough(Types.BYTE);
                    wrapper.read(Types.SHORT);
                    int mode = wrapper.passthrough(Types.VAR_INT);
                    Item clicked = BlockItemPacketRewriter1_17.this.handleItemToServer(wrapper.user(), wrapper.read(Types.ITEM1_13_2));
                    if (slot >= 0 && clicked != null) {
                        wrapper.write(Types.VAR_INT, 1);
                        wrapper.write(Types.SHORT, slot);
                        wrapper.write(Types.ITEM1_13_2, null);
                    } else {
                        wrapper.write(Types.VAR_INT, 0);
                    }
                    if (mode != 0 && (stateIds = (storables1_17_1 = (ProtocolStorables1_17_1)wrapper.user().storables(Via.getManager().getProtocolManager().getProtocol(Protocol1_17_1To1_17.class))).inventoryStateIds()) != null) {
                        stateIds.setStateId(wrapper.get(Types.BYTE, 0).byteValue(), -1);
                    }
                    ProtocolStorables1_17 storables = (ProtocolStorables1_17)wrapper.user().storables(BlockItemPacketRewriter1_17.this.protocol);
                    PlayerLastCursorItem state = storables.playerLastCursorItem();
                    if (mode == 0 && button == 0 && clicked != null) {
                        state.setLastCursorItem(clicked);
                    } else if (mode == 0 && button == 1 && clicked != null) {
                        if (state.isSet()) {
                            state.setLastCursorItem(clicked);
                        } else {
                            state.setLastCursorItem(clicked, (clicked.amount() + 1) / 2);
                        }
                    } else if (mode != 5 || slot != -999 || button != 0 && button != 4) {
                        state.setLastCursorItem(null);
                    }
                    Item carried = state.getLastCursorItem();
                    if (carried == null) {
                        wrapper.write(Types.ITEM1_13_2, clicked);
                    } else {
                        wrapper.write(Types.ITEM1_13_2, carried);
                    }
                });
            }
        });
        ((Protocol1_17To1_16_4)this.protocol).replaceClientbound(ClientboundPackets1_17.CONTAINER_SET_SLOT, wrapper -> {
            byte windowId = wrapper.passthrough(Types.BYTE);
            short slot = wrapper.passthrough(Types.SHORT);
            Item carried = wrapper.read(Types.ITEM1_13_2);
            if (carried != null && windowId == -1 && slot == -1) {
                ProtocolStorables1_17 storables = (ProtocolStorables1_17)wrapper.user().storables(this.protocol);
                storables.playerLastCursorItem().setLastCursorItem(carried);
            }
            wrapper.write(Types.ITEM1_13_2, this.handleItemToClient(wrapper.user(), carried));
        });
        ((Protocol1_17To1_16_4)this.protocol).registerServerbound(ServerboundPackets1_16_2.CONTAINER_ACK, null, wrapper -> {
            wrapper.cancel();
            if (!ViaBackwards.getConfig().handlePingsAsInvAcknowledgements()) {
                return;
            }
            byte inventoryId = wrapper.read(Types.BYTE);
            short confirmationId = wrapper.read(Types.SHORT);
            boolean accepted = wrapper.read(Types.BOOLEAN);
            if (inventoryId == 0 && accepted) {
                PacketWrapper pongPacket = wrapper.create(ServerboundPackets1_17.PONG);
                pongPacket.write(Types.INT, Integer.valueOf(confirmationId));
                pongPacket.sendToServer(Protocol1_17To1_16_4.class);
            }
        });
        ((Protocol1_17To1_16_4)this.protocol).replaceClientbound(ClientboundPackets1_17.LEVEL_PARTICLES, new PacketHandlers(){

            @Override
            public void register() {
                this.map(Types.INT);
                this.map(Types.BOOLEAN);
                this.map(Types.DOUBLE);
                this.map(Types.DOUBLE);
                this.map(Types.DOUBLE);
                this.map(Types.FLOAT);
                this.map(Types.FLOAT);
                this.map(Types.FLOAT);
                this.map(Types.FLOAT);
                this.map(Types.INT);
                this.handler(wrapper -> {
                    int yShift = YShift117.shift(wrapper);
                    if (yShift != 0) {
                        wrapper.set(Types.DOUBLE, 1, wrapper.get(Types.DOUBLE, 1) + yShift);
                    }
                    int id = wrapper.get(Types.INT, 0);
                    if (id == 16) {
                        wrapper.passthrough(Types.FLOAT);
                        wrapper.passthrough(Types.FLOAT);
                        wrapper.passthrough(Types.FLOAT);
                        wrapper.passthrough(Types.FLOAT);
                        wrapper.read(Types.FLOAT);
                        wrapper.read(Types.FLOAT);
                        wrapper.read(Types.FLOAT);
                    } else if (id == 37) {
                        wrapper.set(Types.INT, 0, -1);
                        wrapper.cancel();
                    }
                });
                this.handler(((ParticleRewriter)((Protocol1_17To1_16_4)BlockItemPacketRewriter1_17.this.protocol).getParticleRewriter()).levelParticlesHandler1_13(Types.INT));
            }
        });
        ((Protocol1_17To1_16_4)this.protocol).mergePacket(ClientboundPackets1_17.SET_BORDER_SIZE, ClientboundPackets1_16_2.SET_BORDER, 0);
        ((Protocol1_17To1_16_4)this.protocol).mergePacket(ClientboundPackets1_17.SET_BORDER_LERP_SIZE, ClientboundPackets1_16_2.SET_BORDER, 1);
        ((Protocol1_17To1_16_4)this.protocol).mergePacket(ClientboundPackets1_17.SET_BORDER_CENTER, ClientboundPackets1_16_2.SET_BORDER, 2);
        ((Protocol1_17To1_16_4)this.protocol).mergePacket(ClientboundPackets1_17.INITIALIZE_BORDER, ClientboundPackets1_16_2.SET_BORDER, 3);
        ((Protocol1_17To1_16_4)this.protocol).mergePacket(ClientboundPackets1_17.SET_BORDER_WARNING_DELAY, ClientboundPackets1_16_2.SET_BORDER, 4);
        ((Protocol1_17To1_16_4)this.protocol).mergePacket(ClientboundPackets1_17.SET_BORDER_WARNING_DISTANCE, ClientboundPackets1_16_2.SET_BORDER, 5);
        ((Protocol1_17To1_16_4)this.protocol).registerClientbound(ClientboundPackets1_17.LIGHT_UPDATE, new PacketHandlers(){

            @Override
            public void register() {
                this.map(Types.VAR_INT);
                this.map(Types.VAR_INT);
                this.map(Types.BOOLEAN);
                this.handler(wrapper -> {
                    // LegacyBridge：缓存整列 24 段光照的原始掩码，按当前上下翻带切片输出，翻带时重发。
                    EntityTracker tracker = wrapper.user().getEntityTracker(BlockItemPacketRewriter1_17.this.protocol);
                    int x = wrapper.get(Types.VAR_INT, 0);
                    int z = wrapper.get(Types.VAR_INT, 1);
                    boolean trustEdges = wrapper.get(Types.BOOLEAN, 0);
                    long[] skyLightMask = wrapper.read(Types.LONG_ARRAY_PRIMITIVE);
                    long[] blockLightMask = wrapper.read(Types.LONG_ARRAY_PRIMITIVE);
                    long[] emptySkyLightMask = wrapper.read(Types.LONG_ARRAY_PRIMITIVE);
                    long[] emptyBlockLightMask = wrapper.read(Types.LONG_ARRAY_PRIMITIVE);
                    java.util.List<byte[]> skyArrays = YShift117.readLightArrays(wrapper);
                    java.util.List<byte[]> blockArrays = YShift117.readLightArrays(wrapper);
                    YShift117.CachedLight light = new YShift117.CachedLight(x, z, trustEdges, skyLightMask,
                            blockLightMask, emptySkyLightMask, emptyBlockLightMask, skyArrays, blockArrays);
                    if (tracker.currentMinY() < 0) {
                        YShift117.cacheLight(wrapper.user(), light);
                    }
                    int startFromSection = YShift117.startSection(wrapper.user(),
                            YShift117.overworldShift(wrapper.user()));
                    YShift117.writeLightBody(wrapper, light, startFromSection);
                });
            }
        });
        ((Protocol1_17To1_16_4)this.protocol).replaceClientbound(ClientboundPackets1_17.SECTION_BLOCKS_UPDATE, new PacketHandlers(){

            @Override
            public void register() {
                this.map(Types.LONG);
                this.map(Types.BOOLEAN);
                this.handler(wrapper -> {
                    BlockChangeRecord[] records;
                    long chunkPos = wrapper.get(Types.LONG, 0);
                    int chunkY = (int)(chunkPos << 44 >> 44);
                    int yShift = YShift117.shift(wrapper);
                    if (yShift != 0) {
                        chunkY += yShift >> 4;
                        chunkPos = chunkPos & 0xFFFFFFFFFFF00000L | (long)chunkY & 0xFFFFFL;
                        wrapper.set(Types.LONG, 0, chunkPos);
                    }
                    if (chunkY < 0 || chunkY > 15) {
                        wrapper.cancel();
                        return;
                    }
                    int baseChunkX = (int)(chunkPos >> 42);
                    int baseChunkY = (int)(chunkPos << 44 >> 44);
                    int baseChunkZ = (int)(chunkPos << 22 >> 42);
                    for (BlockChangeRecord record : records = wrapper.passthrough(Types.VAR_LONG_BLOCK_CHANGE_ARRAY)) {
                        int mappedId = ((Protocol1_17To1_16_4)BlockItemPacketRewriter1_17.this.protocol).getMappingData().getNewBlockStateId(record.getBlockId());
                        YShift117.setMasterBlock(wrapper.user(),
                                (baseChunkX << 4) + record.getSectionX(),
                                (baseChunkY << 4) + record.getSectionY(),
                                (baseChunkZ << 4) + record.getSectionZ(), mappedId);
                        if (ViaBackwards.getConfig().bedrockAtY0() && chunkY == 0 && record.getSectionY() == 0) {
                            record.setBlockId(33);
                            continue;
                        }
                        record.setBlockId(mappedId);
                    }
                });
            }
        });
        ((Protocol1_17To1_16_4)this.protocol).replaceClientbound(ClientboundPackets1_17.BLOCK_UPDATE, new PacketHandlers(){

            @Override
            public void register() {
                this.map(Types.BLOCK_POSITION1_14);
                this.map(Types.VAR_INT);
                this.handler(wrapper -> {
                    BlockPosition origPos = wrapper.get(Types.BLOCK_POSITION1_14, 0);
                    int mappedId = ((Protocol1_17To1_16_4)BlockItemPacketRewriter1_17.this.protocol).getMappingData().getNewBlockStateId(wrapper.get(Types.VAR_INT, 0));
                    YShift117.setMasterBlock(wrapper.user(), origPos.x(), origPos.y(), origPos.z(), mappedId);
                    shiftBlockPosition(wrapper);
                    int y = wrapper.get(Types.BLOCK_POSITION1_14, 0).y();
                    if (y < 0 || y > 255) {
                        wrapper.cancel();
                        return;
                    }
                    if (ViaBackwards.getConfig().bedrockAtY0() && y == 0) {
                        wrapper.set(Types.VAR_INT, 0, 33);
                    } else {
                        wrapper.set(Types.VAR_INT, 0, mappedId);
                    }
                });
            }
        });
        ((Protocol1_17To1_16_4)this.protocol).registerClientbound(ClientboundPackets1_17.LEVEL_CHUNK, wrapper -> {
            EntityTracker tracker = wrapper.user().getEntityTracker(this.protocol);
            int currentWorldSectionHeight = tracker.currentWorldSectionHeight();
            Chunk chunk = wrapper.read(new ChunkType1_17(currentWorldSectionHeight));
            // LegacyBridge：先把整列 24 段统一映射成 1.16.2 方块状态（只映射一次并缓存），
            // 再按玩家当前所处的上下带切 16 段输出；翻带时直接用缓存重切，不再二次映射。
            ((Protocol1_17To1_16_4)this.protocol).getBlockRewriter().handleChunk(chunk);
            if (ViaBackwards.getConfig().bedrockAtY0() && chunk.getSections().length > 0) {
                ChunkSection lowestSection = chunk.getSections()[0];
                if (lowestSection != null) {
                    DataPalette blocks = lowestSection.palette(PaletteType.BLOCKS);
                    for (int x = 0; x < 16; ++x) {
                        for (int z = 0; z < 16; ++z) {
                            blocks.setIdAt(x, 0, z, 33);
                        }
                    }
                }
            }
            BitSet mask = chunk.getChunkMask() != null
                    ? (BitSet) chunk.getChunkMask().clone() : new BitSet(currentWorldSectionHeight);
            YShift117.CachedColumn col = new YShift117.CachedColumn(chunk.getX(), chunk.getZ(),
                    chunk.isFullChunk(), mask, chunk.getSections(), chunk.getBiomeData(),
                    chunk.getHeightMap(), chunk.getBlockEntities());
            if (tracker.currentMinY() < 0) {
                YShift117.cacheColumn(wrapper.user(), col);
            }
            int shift = YShift117.overworldShift(wrapper.user());
            int startFromSection = YShift117.startSection(wrapper.user(), shift);
            YShift117.writeColumn(wrapper, col, shift, startFromSection, tracker);
        });
        ((Protocol1_17To1_16_4)this.protocol).registerClientbound(ClientboundPackets1_17.BLOCK_ENTITY_DATA, wrapper -> {
            BlockPosition pos = wrapper.read(Types.BLOCK_POSITION1_14);
            int yShift = YShift117.shift(wrapper);
            if (yShift != 0) {
                pos = YShift117.shiftPos(pos, yShift);
            }
            wrapper.write(Types.BLOCK_POSITION1_14, pos);
            int y = pos.y();
            if (y < 0 || y > 255 || ViaBackwards.getConfig().bedrockAtY0() && y == 0) {
                wrapper.cancel();
            }
        });
        ((Protocol1_17To1_16_4)this.protocol).registerClientbound(ClientboundPackets1_17.BLOCK_DESTRUCTION, new PacketHandlers(){

            @Override
            public void register() {
                this.map(Types.VAR_INT);
                this.handler(wrapper -> {
                    BlockPosition pos = wrapper.read(Types.BLOCK_POSITION1_14);
                    int yShift = YShift117.shift(wrapper);
                    if (yShift != 0) {
                        pos = YShift117.shiftPos(pos, yShift);
                    }
                    wrapper.write(Types.BLOCK_POSITION1_14, pos);
                    int y = pos.y();
                    if (y < 0 || y > 255 || ViaBackwards.getConfig().bedrockAtY0() && y == 0) {
                        wrapper.cancel();
                    }
                });
            }
        });
        ((Protocol1_17To1_16_4)this.protocol).registerClientbound(ClientboundPackets1_17.MAP_ITEM_DATA, new PacketHandlers(){

            @Override
            public void register() {
                this.map(Types.VAR_INT);
                this.map(Types.BYTE);
                this.handler(wrapper -> wrapper.write(Types.BOOLEAN, true));
                this.map(Types.BOOLEAN);
                this.handler(wrapper -> {
                    int iconCount;
                    boolean hasMarkers = wrapper.read(Types.BOOLEAN);
                    if (hasMarkers) {
                        iconCount = wrapper.passthrough(Types.VAR_INT);
                    } else {
                        wrapper.write(Types.VAR_INT, 0);
                        iconCount = 0;
                    }
                    MapColorRewriter.rewriteMapColors(wrapper, MapColorMappings1_16_4::getMappedColor, iconCount);
                });
            }
        });

        // ===== LegacyBridge：负层窗口（1.16.5 及以下客户端）坐标平移 =====
        // 说明：部分包已被 ViaVersion 的 SharedRegistrations / BlockRewriter 预先注册（例如 BLOCK_EVENT、
        // LEVEL_EVENT、SOUND）。若重复 registerClientbound 会抛 IllegalArgumentException 并导致整个
        // Protocol1_17To1_16_4 加载失败，因此这里先检查是否已有映射：已有 → appendClientbound 追加偏移；
        // 没有 → 自己注册完整字段映射。
        if (((Protocol1_17To1_16_4)this.protocol).hasRegisteredClientbound(State.PLAY, ClientboundPackets1_17.BLOCK_EVENT.getId())) {
            ((Protocol1_17To1_16_4)this.protocol).appendClientbound(ClientboundPackets1_17.BLOCK_EVENT, wrapper -> shiftBlockPosition(wrapper));
        } else {
            ((Protocol1_17To1_16_4)this.protocol).registerClientbound(ClientboundPackets1_17.BLOCK_EVENT, new PacketHandlers(){
                @Override
                public void register() {
                    this.map(Types.BLOCK_POSITION1_14);
                    this.map(Types.BYTE);
                    this.map(Types.BYTE);
                    this.map(Types.INT);
                    this.handler(wrapper -> shiftBlockPosition(wrapper));
                }
            });
        }
        if (((Protocol1_17To1_16_4)this.protocol).hasRegisteredClientbound(State.PLAY, ClientboundPackets1_17.OPEN_SIGN_EDITOR.getId())) {
            ((Protocol1_17To1_16_4)this.protocol).appendClientbound(ClientboundPackets1_17.OPEN_SIGN_EDITOR, wrapper -> shiftBlockPosition(wrapper));
        } else {
            ((Protocol1_17To1_16_4)this.protocol).registerClientbound(ClientboundPackets1_17.OPEN_SIGN_EDITOR, wrapper -> {
                BlockPosition pos = wrapper.read(Types.BLOCK_POSITION1_14);
                wrapper.write(Types.BLOCK_POSITION1_14, YShift117.shiftPos(pos, YShift117.shift(wrapper)));
            });
        }
        if (((Protocol1_17To1_16_4)this.protocol).hasRegisteredClientbound(State.PLAY, ClientboundPackets1_17.LEVEL_EVENT.getId())) {
            ((Protocol1_17To1_16_4)this.protocol).appendClientbound(ClientboundPackets1_17.LEVEL_EVENT, wrapper -> shiftBlockPosition(wrapper));
        } else {
            ((Protocol1_17To1_16_4)this.protocol).registerClientbound(ClientboundPackets1_17.LEVEL_EVENT, new PacketHandlers(){
                @Override
                public void register() {
                    this.map(Types.INT);
                    this.map(Types.BLOCK_POSITION1_14);
                    this.map(Types.INT);
                    this.map(Types.BOOLEAN);
                    this.handler(wrapper -> shiftBlockPosition(wrapper));
                }
            });
        }
        if (((Protocol1_17To1_16_4)this.protocol).hasRegisteredClientbound(State.PLAY, ClientboundPackets1_17.SOUND.getId())) {
            // 现有 SoundRewriter 只 passthrough 了 soundId，其余字段仍留在输入缓冲区里，这里读出来重写并平移 Y。
            ((Protocol1_17To1_16_4)this.protocol).appendClientbound(ClientboundPackets1_17.SOUND, wrapper -> {
                int yShift = YShift117.shift(wrapper);
                int category = wrapper.read(Types.VAR_INT);
                int x = wrapper.read(Types.INT);
                int y = wrapper.read(Types.INT);
                int z = wrapper.read(Types.INT);
                float volume = wrapper.read(Types.FLOAT);
                float pitch = wrapper.read(Types.FLOAT);
                wrapper.write(Types.VAR_INT, category);
                wrapper.write(Types.INT, x);
                wrapper.write(Types.INT, y + yShift * 8);
                wrapper.write(Types.INT, z);
                wrapper.write(Types.FLOAT, volume);
                wrapper.write(Types.FLOAT, pitch);
            });
        } else {
            ((Protocol1_17To1_16_4)this.protocol).registerClientbound(ClientboundPackets1_17.SOUND, new PacketHandlers(){
                @Override
                public void register() {
                    this.map(Types.VAR_INT);
                    this.map(Types.VAR_INT);
                    this.map(Types.INT);
                    this.map(Types.INT);
                    this.map(Types.INT);
                    this.map(Types.FLOAT);
                    this.map(Types.FLOAT);
                    this.handler(wrapper -> {
                        int yShift = YShift117.shift(wrapper);
                        if (yShift != 0) {
                            wrapper.set(Types.INT, 1, wrapper.get(Types.INT, 1) + yShift * 8);
                        }
                    });
                }
            });
        }
        if (((Protocol1_17To1_16_4)this.protocol).hasRegisteredClientbound(State.PLAY, ClientboundPackets1_17.MOVE_VEHICLE.getId())) {
            ((Protocol1_17To1_16_4)this.protocol).appendClientbound(ClientboundPackets1_17.MOVE_VEHICLE, wrapper -> {
                int yShift = YShift117.shift(wrapper);
                if (yShift != 0) {
                    wrapper.set(Types.DOUBLE, 1, wrapper.get(Types.DOUBLE, 1) + yShift);
                }
            });
        } else {
            ((Protocol1_17To1_16_4)this.protocol).registerClientbound(ClientboundPackets1_17.MOVE_VEHICLE, new PacketHandlers(){
                @Override
                public void register() {
                    this.map(Types.DOUBLE);
                    this.map(Types.DOUBLE);
                    this.map(Types.DOUBLE);
                    this.map(Types.FLOAT);
                    this.map(Types.FLOAT);
                    this.handler(wrapper -> {
                        int yShift = YShift117.shift(wrapper);
                        if (yShift != 0) {
                            wrapper.set(Types.DOUBLE, 1, wrapper.get(Types.DOUBLE, 1) + yShift);
                        }
                    });
                }
            });
        }
        // 上行（客户端 1.16.2 格式 → 服务端 1.17 格式）
        ((Protocol1_17To1_16_4)this.protocol).registerServerbound(ServerboundPackets1_16_2.MOVE_PLAYER_POS, wrapper -> {
            double x = wrapper.read(Types.DOUBLE);
            double y = wrapper.read(Types.DOUBLE);
            double z = wrapper.read(Types.DOUBLE);
            boolean onGround = wrapper.read(Types.BOOLEAN);
            int yShift = YShift117.shift(wrapper);
            double serverY = y - yShift;
            // LegacyBridge：走到高处/低处时自动翻带（重发区块 + 通知核心 + 合成传送包）
            if (YShift117.maybeSwitch(wrapper, serverY, true, x, z,
                    YShift117.lastYaw(wrapper.user()), YShift117.lastPitch(wrapper.user()))) {
                yShift = YShift117.shift(wrapper);
            }
            wrapper.write(Types.DOUBLE, x);
            wrapper.write(Types.DOUBLE, y - yShift);
            wrapper.write(Types.DOUBLE, z);
            wrapper.write(Types.BOOLEAN, onGround);
        });
        ((Protocol1_17To1_16_4)this.protocol).registerServerbound(ServerboundPackets1_16_2.MOVE_PLAYER_POS_ROT, wrapper -> {
            double x = wrapper.read(Types.DOUBLE);
            double y = wrapper.read(Types.DOUBLE);
            double z = wrapper.read(Types.DOUBLE);
            float yaw = wrapper.read(Types.FLOAT);
            float pitch = wrapper.read(Types.FLOAT);
            boolean onGround = wrapper.read(Types.BOOLEAN);
            YShift117.rememberRotation(wrapper.user(), yaw, pitch);
            int yShift = YShift117.shift(wrapper);
            double serverY = y - yShift;
            if (YShift117.maybeSwitch(wrapper, serverY, true, x, z, yaw, pitch)) {
                yShift = YShift117.shift(wrapper);
            }
            wrapper.write(Types.DOUBLE, x);
            wrapper.write(Types.DOUBLE, y - yShift);
            wrapper.write(Types.DOUBLE, z);
            wrapper.write(Types.FLOAT, yaw);
            wrapper.write(Types.FLOAT, pitch);
            wrapper.write(Types.BOOLEAN, onGround);
        });
        ((Protocol1_17To1_16_4)this.protocol).registerServerbound(ServerboundPackets1_16_2.MOVE_VEHICLE, wrapper -> {
            double x = wrapper.read(Types.DOUBLE);
            double y = wrapper.read(Types.DOUBLE);
            double z = wrapper.read(Types.DOUBLE);
            float yaw = wrapper.read(Types.FLOAT);
            float pitch = wrapper.read(Types.FLOAT);
            int yShift = YShift117.shift(wrapper);
            wrapper.write(Types.DOUBLE, x);
            wrapper.write(Types.DOUBLE, y - yShift);
            wrapper.write(Types.DOUBLE, z);
            wrapper.write(Types.FLOAT, yaw);
            wrapper.write(Types.FLOAT, pitch);
        });
        ((Protocol1_17To1_16_4)this.protocol).registerServerbound(ServerboundPackets1_16_2.PLAYER_ACTION, wrapper -> {
            int status = wrapper.read(Types.VAR_INT);
            BlockPosition pos = wrapper.read(Types.BLOCK_POSITION1_14);
            byte face = wrapper.read(Types.BYTE);
            int yShift = YShift117.shift(wrapper);
            wrapper.write(Types.VAR_INT, status);
            wrapper.write(Types.BLOCK_POSITION1_14, YShift117.shiftPos(pos, -yShift));
            wrapper.write(Types.BYTE, face);
        });
        ((Protocol1_17To1_16_4)this.protocol).registerServerbound(ServerboundPackets1_16_2.USE_ITEM_ON, wrapper -> {
            int hand = wrapper.read(Types.VAR_INT);
            BlockPosition pos = wrapper.read(Types.BLOCK_POSITION1_14);
            int face = wrapper.read(Types.VAR_INT);
            float cx = wrapper.read(Types.FLOAT);
            float cy = wrapper.read(Types.FLOAT);
            float cz = wrapper.read(Types.FLOAT);
            boolean inside = wrapper.read(Types.BOOLEAN);
            int yShift = YShift117.shift(wrapper);
            wrapper.write(Types.VAR_INT, hand);
            wrapper.write(Types.BLOCK_POSITION1_14, YShift117.shiftPos(pos, -yShift));
            wrapper.write(Types.VAR_INT, face);
            wrapper.write(Types.FLOAT, cx);
            wrapper.write(Types.FLOAT, cy);
            wrapper.write(Types.FLOAT, cz);
            wrapper.write(Types.BOOLEAN, inside);
        });
        ((Protocol1_17To1_16_4)this.protocol).registerServerbound(ServerboundPackets1_16_2.SIGN_UPDATE, wrapper -> {
            BlockPosition pos = wrapper.read(Types.BLOCK_POSITION1_14);
            String l1 = wrapper.read(Types.STRING);
            String l2 = wrapper.read(Types.STRING);
            String l3 = wrapper.read(Types.STRING);
            String l4 = wrapper.read(Types.STRING);
            int yShift = YShift117.shift(wrapper);
            wrapper.write(Types.BLOCK_POSITION1_14, YShift117.shiftPos(pos, -yShift));
            wrapper.write(Types.STRING, l1);
            wrapper.write(Types.STRING, l2);
            wrapper.write(Types.STRING, l3);
            wrapper.write(Types.STRING, l4);
        });
        ((Protocol1_17To1_16_4)this.protocol).registerServerbound(ServerboundPackets1_16_2.BLOCK_ENTITY_TAG_QUERY, wrapper -> {
            BlockPosition pos = wrapper.read(Types.BLOCK_POSITION1_14);
            int transaction = wrapper.read(Types.VAR_INT);
            int yShift = YShift117.shift(wrapper);
            wrapper.write(Types.BLOCK_POSITION1_14, YShift117.shiftPos(pos, -yShift));
            wrapper.write(Types.VAR_INT, transaction);
        });
        ((Protocol1_17To1_16_4)this.protocol).registerServerbound(ServerboundPackets1_16_2.JIGSAW_GENERATE, wrapper -> {
            BlockPosition pos = wrapper.read(Types.BLOCK_POSITION1_14);
            int levels = wrapper.read(Types.VAR_INT);
            boolean keepJigsaws = wrapper.read(Types.BOOLEAN);
            int yShift = YShift117.shift(wrapper);
            wrapper.write(Types.BLOCK_POSITION1_14, YShift117.shiftPos(pos, -yShift));
            wrapper.write(Types.VAR_INT, levels);
            wrapper.write(Types.BOOLEAN, keepJigsaws);
        });
    }

    /** 给输出包里的第一个方块坐标加窗口偏移。调用前该包必须已 map/passthrough BLOCK_POSITION1_14。 */
    private static void shiftBlockPosition(PacketWrapper wrapper) {
        int yShift = YShift117.shift(wrapper);
        if (yShift != 0) {
            BlockPosition pos = wrapper.get(Types.BLOCK_POSITION1_14, 0);
            wrapper.set(Types.BLOCK_POSITION1_14, 0, YShift117.shiftPos(pos, yShift));
        }
    }

    private int cutLightMask(long[] mask, int startFromSection) {
        if (mask.length == 0) {
            return 0;
        }
        return this.cutMask(BitSet.valueOf(mask), startFromSection, true);
    }

    private int cutMask(BitSet mask, int startFromSection, boolean lightMask) {
        int cutMask = 0;
        int to = startFromSection + (lightMask ? 18 : 16);
        int i = startFromSection;
        int j = 0;
        while (i < to) {
            if (mask.get(i)) {
                cutMask |= 1 << j;
            }
            ++i;
            ++j;
        }
        return cutMask;
    }
}

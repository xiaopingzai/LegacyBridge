/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.viaversion.viaversion.api.Via
 *  com.viaversion.viaversion.api.data.entity.EntityTracker
 *  com.viaversion.viaversion.api.minecraft.BlockChangeRecord
 *  com.viaversion.viaversion.api.minecraft.BlockPosition
 *  com.viaversion.viaversion.api.minecraft.chunks.Chunk
 *  com.viaversion.viaversion.api.minecraft.chunks.PaletteType
 *  com.viaversion.viaversion.api.minecraft.item.Item
 *  com.viaversion.viaversion.rewriter.RecipeRewriter
 */
package com.viaversion.viabackwards.protocol.v1_17to1_16_4.rewriter;

import com.viaversion.viabackwards.ViaBackwards;
import com.viaversion.viabackwards.api.rewriters.BackwardsItemRewriter;
import com.viaversion.viabackwards.api.rewriters.MapColorRewriter;
import com.viaversion.viabackwards.protocol.v1_17_1to1_17.Protocol1_17_1To1_17;
import com.viaversion.viabackwards.protocol.v1_17_1to1_17.storage.InventoryStateIds;
import com.viaversion.viabackwards.protocol.v1_17_1to1_17.storage.ProtocolStorables1_17_1;
import com.viaversion.viabackwards.protocol.v1_17to1_16_4.Protocol1_17To1_16_4;
import com.viaversion.viabackwards.protocol.v1_17to1_16_4.data.MapColorMappings1_16_4;
import com.viaversion.viabackwards.protocol.v1_17to1_16_4.rewriter.YShift117;
import com.viaversion.viabackwards.protocol.v1_17to1_16_4.storage.PlayerLastCursorItem;
import com.viaversion.viabackwards.protocol.v1_17to1_16_4.storage.ProtocolStorables1_17;
import com.viaversion.viaversion.api.Via;
import com.viaversion.viaversion.api.data.entity.EntityTracker;
import com.viaversion.viaversion.api.minecraft.BlockChangeRecord;
import com.viaversion.viaversion.api.minecraft.BlockPosition;
import com.viaversion.viaversion.api.minecraft.chunks.Chunk;
import com.viaversion.viaversion.api.minecraft.chunks.PaletteType;
import com.viaversion.viaversion.api.minecraft.item.Item;
import com.viaversion.viaversion.api.protocol.Protocol;
import com.viaversion.viaversion.api.protocol.packet.ClientboundPacketType;
import com.viaversion.viaversion.api.protocol.packet.PacketWrapper;
import com.viaversion.viaversion.api.protocol.packet.State;
import com.viaversion.viaversion.api.protocol.remapper.PacketHandlers;
import com.viaversion.viaversion.api.type.Type;
import com.viaversion.viaversion.api.type.Types;
import com.viaversion.viaversion.api.type.types.chunk.ChunkType1_17;
import com.viaversion.viaversion.protocols.v1_16_1to1_16_2.packet.ClientboundPackets1_16_2;
import com.viaversion.viaversion.protocols.v1_16_1to1_16_2.packet.ServerboundPackets1_16_2;
import com.viaversion.viaversion.protocols.v1_16_4to1_17.packet.ClientboundPackets1_17;
import com.viaversion.viaversion.protocols.v1_16_4to1_17.packet.ServerboundPackets1_17;
import com.viaversion.viaversion.rewriter.RecipeRewriter;
import java.util.BitSet;
import java.util.List;

public final class BlockItemPacketRewriter1_17
extends BackwardsItemRewriter<ClientboundPackets1_17, ServerboundPackets1_16_2, Protocol1_17To1_16_4> {
    private static final int BEDROCK_BLOCK_STATE = 33;

    public BlockItemPacketRewriter1_17(Protocol1_17To1_16_4 protocol1_17To1_16_4) {
        super(protocol1_17To1_16_4, Types.ITEM1_13_2, Types.ITEM1_13_2_SHORT_ARRAY);
    }

    protected void registerPackets() {
        new RecipeRewriter(this.protocol).register((ClientboundPacketType)ClientboundPackets1_17.UPDATE_RECIPES);
        ((Protocol1_17To1_16_4)this.protocol).registerServerbound(ServerboundPackets1_16_2.EDIT_BOOK, packetWrapper -> this.handleItemToServer(packetWrapper.user(), packetWrapper.passthrough(Types.ITEM1_13_2)));
        ((Protocol1_17To1_16_4)this.protocol).replaceServerbound(ServerboundPackets1_16_2.CONTAINER_CLICK, new PacketHandlers(){

            @Override
            public void register() {
                this.map(Types.BYTE);
                this.handler(packetWrapper -> {
                    ProtocolStorables1_17_1 protocolStorables1_17_1;
                    InventoryStateIds inventoryStateIds;
                    short s = packetWrapper.passthrough(Types.SHORT);
                    byte by = packetWrapper.passthrough(Types.BYTE);
                    packetWrapper.read(Types.SHORT);
                    int n = packetWrapper.passthrough(Types.VAR_INT);
                    Item item = BlockItemPacketRewriter1_17.this.handleItemToServer(packetWrapper.user(), packetWrapper.read(Types.ITEM1_13_2));
                    if (s >= 0 && item != null) {
                        packetWrapper.write(Types.VAR_INT, 1);
                        packetWrapper.write(Types.SHORT, s);
                        packetWrapper.write(Types.ITEM1_13_2, null);
                    } else {
                        packetWrapper.write(Types.VAR_INT, 0);
                    }
                    if (n != 0 && (inventoryStateIds = (protocolStorables1_17_1 = (ProtocolStorables1_17_1)packetWrapper.user().storables((Protocol)Via.getManager().getProtocolManager().getProtocol(Protocol1_17_1To1_17.class))).inventoryStateIds()) != null) {
                        inventoryStateIds.setStateId(packetWrapper.get(Types.BYTE, 0).byteValue(), -1);
                    }
                    ProtocolStorables1_17 protocolStorables1_17 = (ProtocolStorables1_17)packetWrapper.user().storables(BlockItemPacketRewriter1_17.this.protocol);
                    PlayerLastCursorItem playerLastCursorItem = protocolStorables1_17.playerLastCursorItem();
                    if (n == 0 && by == 0 && item != null) {
                        playerLastCursorItem.setLastCursorItem(item);
                    } else if (n == 0 && by == 1 && item != null) {
                        if (playerLastCursorItem.isSet()) {
                            playerLastCursorItem.setLastCursorItem(item);
                        } else {
                            playerLastCursorItem.setLastCursorItem(item, (item.amount() + 1) / 2);
                        }
                    } else if (n != 5 || s != -999 || by != 0 && by != 4) {
                        playerLastCursorItem.setLastCursorItem(null);
                    }
                    Item item2 = playerLastCursorItem.getLastCursorItem();
                    if (item2 == null) {
                        packetWrapper.write(Types.ITEM1_13_2, item);
                    } else {
                        packetWrapper.write(Types.ITEM1_13_2, item2);
                    }
                });
            }
        });
        ((Protocol1_17To1_16_4)this.protocol).replaceClientbound(ClientboundPackets1_17.CONTAINER_SET_SLOT, packetWrapper -> {
            byte by = packetWrapper.passthrough(Types.BYTE);
            short s = packetWrapper.passthrough(Types.SHORT);
            Item item = packetWrapper.read(Types.ITEM1_13_2);
            if (item != null && by == -1 && s == -1) {
                ProtocolStorables1_17 protocolStorables1_17 = (ProtocolStorables1_17)packetWrapper.user().storables(this.protocol);
                protocolStorables1_17.playerLastCursorItem().setLastCursorItem(item);
            }
            packetWrapper.write(Types.ITEM1_13_2, this.handleItemToClient(packetWrapper.user(), item));
        });
        ((Protocol1_17To1_16_4)this.protocol).registerServerbound(ServerboundPackets1_16_2.CONTAINER_ACK, null, packetWrapper -> {
            packetWrapper.cancel();
            if (!ViaBackwards.getConfig().handlePingsAsInvAcknowledgements()) {
                return;
            }
            byte by = packetWrapper.read(Types.BYTE);
            short s = packetWrapper.read(Types.SHORT);
            boolean bl = packetWrapper.read(Types.BOOLEAN);
            if (by == 0 && bl) {
                PacketWrapper packetWrapper2 = packetWrapper.create(ServerboundPackets1_17.PONG);
                packetWrapper2.write(Types.INT, Integer.valueOf(s));
                packetWrapper2.sendToServer(Protocol1_17To1_16_4.class);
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
                this.handler(packetWrapper -> {
                    int n;
                    int n2 = YShift117.shift(packetWrapper);
                    if (n2 != 0) {
                        packetWrapper.set(Types.DOUBLE, 1, packetWrapper.get(Types.DOUBLE, 1) + (double)n2);
                    }
                    if ((n = packetWrapper.get(Types.INT, 0).intValue()) == 16) {
                        packetWrapper.passthrough(Types.FLOAT);
                        packetWrapper.passthrough(Types.FLOAT);
                        packetWrapper.passthrough(Types.FLOAT);
                        packetWrapper.passthrough(Types.FLOAT);
                        packetWrapper.read(Types.FLOAT);
                        packetWrapper.read(Types.FLOAT);
                        packetWrapper.read(Types.FLOAT);
                    } else if (n == 37) {
                        packetWrapper.set(Types.INT, 0, -1);
                        packetWrapper.cancel();
                    }
                });
                this.handler(((Protocol1_17To1_16_4)BlockItemPacketRewriter1_17.this.protocol).getParticleRewriter().levelParticlesHandler1_13((Type)Types.INT));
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
                this.handler(packetWrapper -> {
                    EntityTracker entityTracker = packetWrapper.user().getEntityTracker(BlockItemPacketRewriter1_17.this.protocol);
                    int n = packetWrapper.get(Types.VAR_INT, 0);
                    int n2 = packetWrapper.get(Types.VAR_INT, 1);
                    boolean bl = packetWrapper.get(Types.BOOLEAN, 0);
                    long[] lArray = packetWrapper.read(Types.LONG_ARRAY_PRIMITIVE);
                    long[] lArray2 = packetWrapper.read(Types.LONG_ARRAY_PRIMITIVE);
                    long[] lArray3 = packetWrapper.read(Types.LONG_ARRAY_PRIMITIVE);
                    long[] lArray4 = packetWrapper.read(Types.LONG_ARRAY_PRIMITIVE);
                    List<byte[]> list = YShift117.readLightArrays(packetWrapper);
                    List<byte[]> list2 = YShift117.readLightArrays(packetWrapper);
                    YShift117.CachedLight cachedLight = new YShift117.CachedLight(n, n2, bl, lArray, lArray2, lArray3, lArray4, list, list2);
                    if (entityTracker.currentMinY() < 0) {
                        YShift117.cacheLight(packetWrapper.user(), cachedLight);
                    }
                    int n3 = YShift117.startSection(packetWrapper.user(), YShift117.overworldShift(packetWrapper.user()));
                    YShift117.writeLightBody(packetWrapper, cachedLight, n3);
                });
            }
        });
        ((Protocol1_17To1_16_4)this.protocol).replaceClientbound(ClientboundPackets1_17.SECTION_BLOCKS_UPDATE, new PacketHandlers(){

            @Override
            public void register() {
                this.map(Types.LONG);
                this.map(Types.BOOLEAN);
                this.handler(packetWrapper -> {
                    BlockChangeRecord[] blockChangeRecordArray;
                    long l = packetWrapper.get(Types.LONG, 0);
                    int n = (int)(l << 44 >> 44);
                    int n2 = YShift117.shift(packetWrapper);
                    if (n2 != 0) {
                        l = l & 0xFFFFFFFFFFF00000L | (long)(n += n2 >> 4) & 0xFFFFFL;
                        packetWrapper.set(Types.LONG, 0, l);
                    }
                    if (n < 0 || n > 15) {
                        packetWrapper.cancel();
                        return;
                    }
                    int n3 = (int)(l >> 42);
                    int n4 = (int)(l << 44 >> 44);
                    int n5 = (int)(l << 22 >> 42);
                    for (BlockChangeRecord blockChangeRecord : blockChangeRecordArray = packetWrapper.passthrough(Types.VAR_LONG_BLOCK_CHANGE_ARRAY)) {
                        int n6 = ((Protocol1_17To1_16_4)BlockItemPacketRewriter1_17.this.protocol).getMappingData().getNewBlockStateId(blockChangeRecord.getBlockId());
                        YShift117.setMasterBlock(packetWrapper.user(), (n3 << 4) + blockChangeRecord.getSectionX(), (n4 << 4) + blockChangeRecord.getSectionY(), (n5 << 4) + blockChangeRecord.getSectionZ(), n6);
                        if (ViaBackwards.getConfig().bedrockAtY0() && n == 0 && blockChangeRecord.getSectionY() == 0) {
                            blockChangeRecord.setBlockId(33);
                            continue;
                        }
                        blockChangeRecord.setBlockId(n6);
                    }
                });
            }
        });
        ((Protocol1_17To1_16_4)this.protocol).replaceClientbound(ClientboundPackets1_17.BLOCK_UPDATE, new PacketHandlers(){

            @Override
            public void register() {
                this.map(Types.BLOCK_POSITION1_14);
                this.map(Types.VAR_INT);
                this.handler(packetWrapper -> {
                    BlockPosition blockPosition = packetWrapper.get(Types.BLOCK_POSITION1_14, 0);
                    int n = ((Protocol1_17To1_16_4)BlockItemPacketRewriter1_17.this.protocol).getMappingData().getNewBlockStateId(packetWrapper.get(Types.VAR_INT, 0));
                    YShift117.setMasterBlock(packetWrapper.user(), blockPosition.x(), blockPosition.y(), blockPosition.z(), n);
                    BlockItemPacketRewriter1_17.shiftBlockPosition(packetWrapper);
                    int n2 = packetWrapper.get(Types.BLOCK_POSITION1_14, 0).y();
                    if (n2 < 0 || n2 > 255) {
                        packetWrapper.cancel();
                        return;
                    }
                    if (ViaBackwards.getConfig().bedrockAtY0() && n2 == 0) {
                        packetWrapper.set(Types.VAR_INT, 0, 33);
                    } else {
                        packetWrapper.set(Types.VAR_INT, 0, n);
                    }
                });
            }
        });
        ((Protocol1_17To1_16_4)this.protocol).registerClientbound(ClientboundPackets1_17.LEVEL_CHUNK, packetWrapper -> {
            int n;
            int n2;
            Object object;
            BitSet bitSet;
            EntityTracker entityTracker = packetWrapper.user().getEntityTracker(this.protocol);
            int n3 = entityTracker.currentWorldSectionHeight();
            Chunk chunk = packetWrapper.read(new ChunkType1_17(n3));
            ((Protocol1_17To1_16_4)this.protocol).getBlockRewriter().handleChunk(chunk);
            if (ViaBackwards.getConfig().bedrockAtY0() && chunk.getSections().length > 0 && chunk.getSections()[0] != null) {
                com.viaversion.viaversion.api.minecraft.chunks.DataPalette dataPalette = chunk.getSections()[0].palette(PaletteType.BLOCKS);
                for (n2 = 0; n2 < 16; ++n2) {
                    for (n = 0; n < 16; ++n) {
                        dataPalette.setIdAt(n2, 0, n, 33);
                    }
                }
            }
            bitSet = chunk.getChunkMask() != null ? (BitSet)chunk.getChunkMask().clone() : new BitSet(n3);
            object = new YShift117.CachedColumn(chunk.getX(), chunk.getZ(), chunk.isFullChunk(), bitSet, chunk.getSections(), chunk.getBiomeData(), chunk.getHeightMap(), chunk.getBlockEntities());
            if (entityTracker.currentMinY() < 0) {
                YShift117.cacheColumn(packetWrapper.user(), (YShift117.CachedColumn)object);
            }
            n2 = YShift117.overworldShift(packetWrapper.user());
            n = YShift117.startSection(packetWrapper.user(), n2);
            YShift117.writeColumn(packetWrapper, (YShift117.CachedColumn)object, n2, n, entityTracker);
        });
        ((Protocol1_17To1_16_4)this.protocol).registerClientbound(ClientboundPackets1_17.BLOCK_ENTITY_DATA, packetWrapper -> {
            BlockPosition blockPosition = packetWrapper.read(Types.BLOCK_POSITION1_14);
            int n = YShift117.shift(packetWrapper);
            if (n != 0) {
                blockPosition = YShift117.shiftPos(blockPosition, n);
            }
            packetWrapper.write(Types.BLOCK_POSITION1_14, blockPosition);
            int n2 = blockPosition.y();
            if (n2 < 0 || n2 > 255 || ViaBackwards.getConfig().bedrockAtY0() && n2 == 0) {
                packetWrapper.cancel();
            }
        });
        ((Protocol1_17To1_16_4)this.protocol).registerClientbound(ClientboundPackets1_17.BLOCK_DESTRUCTION, new PacketHandlers(){

            @Override
            public void register() {
                this.map(Types.VAR_INT);
                this.handler(packetWrapper -> {
                    BlockPosition blockPosition = packetWrapper.read(Types.BLOCK_POSITION1_14);
                    int n = YShift117.shift(packetWrapper);
                    if (n != 0) {
                        blockPosition = YShift117.shiftPos(blockPosition, n);
                    }
                    packetWrapper.write(Types.BLOCK_POSITION1_14, blockPosition);
                    int n2 = blockPosition.y();
                    if (n2 < 0 || n2 > 255 || ViaBackwards.getConfig().bedrockAtY0() && n2 == 0) {
                        packetWrapper.cancel();
                    }
                });
            }
        });
        ((Protocol1_17To1_16_4)this.protocol).registerClientbound(ClientboundPackets1_17.MAP_ITEM_DATA, new PacketHandlers(){

            @Override
            public void register() {
                this.map(Types.VAR_INT);
                this.map(Types.BYTE);
                this.handler(packetWrapper -> packetWrapper.write(Types.BOOLEAN, true));
                this.map(Types.BOOLEAN);
                this.handler(packetWrapper -> {
                    int n;
                    boolean bl = packetWrapper.read(Types.BOOLEAN);
                    if (bl) {
                        n = packetWrapper.passthrough(Types.VAR_INT);
                    } else {
                        packetWrapper.write(Types.VAR_INT, 0);
                        n = 0;
                    }
                    MapColorRewriter.rewriteMapColors(packetWrapper, MapColorMappings1_16_4::getMappedColor, n);
                });
            }
        });
        if (((Protocol1_17To1_16_4)this.protocol).hasRegisteredClientbound(State.PLAY, ClientboundPackets1_17.BLOCK_EVENT.getId())) {
            ((Protocol1_17To1_16_4)this.protocol).appendClientbound(ClientboundPackets1_17.BLOCK_EVENT, packetWrapper -> BlockItemPacketRewriter1_17.shiftBlockPosition(packetWrapper));
        } else {
            ((Protocol1_17To1_16_4)this.protocol).registerClientbound(ClientboundPackets1_17.BLOCK_EVENT, new PacketHandlers(){

                @Override
                public void register() {
                    this.map(Types.BLOCK_POSITION1_14);
                    this.map(Types.BYTE);
                    this.map(Types.BYTE);
                    this.map(Types.INT);
                    this.handler(packetWrapper -> BlockItemPacketRewriter1_17.shiftBlockPosition(packetWrapper));
                }
            });
        }
        if (((Protocol1_17To1_16_4)this.protocol).hasRegisteredClientbound(State.PLAY, ClientboundPackets1_17.OPEN_SIGN_EDITOR.getId())) {
            ((Protocol1_17To1_16_4)this.protocol).appendClientbound(ClientboundPackets1_17.OPEN_SIGN_EDITOR, packetWrapper -> BlockItemPacketRewriter1_17.shiftBlockPosition(packetWrapper));
        } else {
            ((Protocol1_17To1_16_4)this.protocol).registerClientbound(ClientboundPackets1_17.OPEN_SIGN_EDITOR, packetWrapper -> {
                BlockPosition blockPosition = packetWrapper.read(Types.BLOCK_POSITION1_14);
                packetWrapper.write(Types.BLOCK_POSITION1_14, YShift117.shiftPos(blockPosition, YShift117.shift(packetWrapper)));
            });
        }
        if (((Protocol1_17To1_16_4)this.protocol).hasRegisteredClientbound(State.PLAY, ClientboundPackets1_17.LEVEL_EVENT.getId())) {
            ((Protocol1_17To1_16_4)this.protocol).appendClientbound(ClientboundPackets1_17.LEVEL_EVENT, packetWrapper -> BlockItemPacketRewriter1_17.shiftBlockPosition(packetWrapper));
        } else {
            ((Protocol1_17To1_16_4)this.protocol).registerClientbound(ClientboundPackets1_17.LEVEL_EVENT, new PacketHandlers(){

                @Override
                public void register() {
                    this.map(Types.INT);
                    this.map(Types.BLOCK_POSITION1_14);
                    this.map(Types.INT);
                    this.map(Types.BOOLEAN);
                    this.handler(packetWrapper -> BlockItemPacketRewriter1_17.shiftBlockPosition(packetWrapper));
                }
            });
        }
        if (((Protocol1_17To1_16_4)this.protocol).hasRegisteredClientbound(State.PLAY, ClientboundPackets1_17.SOUND.getId())) {
            ((Protocol1_17To1_16_4)this.protocol).appendClientbound(ClientboundPackets1_17.SOUND, packetWrapper -> {
                int n = YShift117.shift(packetWrapper);
                int n2 = packetWrapper.read(Types.VAR_INT);
                int n3 = packetWrapper.read(Types.INT);
                int n4 = packetWrapper.read(Types.INT);
                int n5 = packetWrapper.read(Types.INT);
                float f = packetWrapper.read(Types.FLOAT).floatValue();
                float f2 = packetWrapper.read(Types.FLOAT).floatValue();
                packetWrapper.write(Types.VAR_INT, n2);
                packetWrapper.write(Types.INT, n3);
                packetWrapper.write(Types.INT, n4 + n * 8);
                packetWrapper.write(Types.INT, n5);
                packetWrapper.write(Types.FLOAT, Float.valueOf(f));
                packetWrapper.write(Types.FLOAT, Float.valueOf(f2));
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
                    this.handler(packetWrapper -> {
                        int n = YShift117.shift(packetWrapper);
                        if (n != 0) {
                            packetWrapper.set(Types.INT, 1, packetWrapper.get(Types.INT, 1) + n * 8);
                        }
                    });
                }
            });
        }
        if (((Protocol1_17To1_16_4)this.protocol).hasRegisteredClientbound(State.PLAY, ClientboundPackets1_17.MOVE_VEHICLE.getId())) {
            ((Protocol1_17To1_16_4)this.protocol).appendClientbound(ClientboundPackets1_17.MOVE_VEHICLE, packetWrapper -> {
                int n = YShift117.shift(packetWrapper);
                if (n != 0) {
                    packetWrapper.set(Types.DOUBLE, 1, packetWrapper.get(Types.DOUBLE, 1) + (double)n);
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
                    this.handler(packetWrapper -> {
                        int n = YShift117.shift(packetWrapper);
                        if (n != 0) {
                            packetWrapper.set(Types.DOUBLE, 1, packetWrapper.get(Types.DOUBLE, 1) + (double)n);
                        }
                    });
                }
            });
        }
        ((Protocol1_17To1_16_4)this.protocol).registerServerbound(ServerboundPackets1_16_2.MOVE_PLAYER_POS, packetWrapper -> {
            double d = packetWrapper.read(Types.DOUBLE);
            double d2 = packetWrapper.read(Types.DOUBLE);
            double d3 = packetWrapper.read(Types.DOUBLE);
            boolean bl = packetWrapper.read(Types.BOOLEAN);
            int n = YShift117.shift(packetWrapper);
            double d4 = d2 - (double)n;
            if (YShift117.maybeSwitch(packetWrapper, d4, true, d, d3, YShift117.lastYaw(packetWrapper.user()), YShift117.lastPitch(packetWrapper.user()))) {
                n = YShift117.shift(packetWrapper);
            }
            packetWrapper.write(Types.DOUBLE, d);
            packetWrapper.write(Types.DOUBLE, d2 - (double)n);
            packetWrapper.write(Types.DOUBLE, d3);
            packetWrapper.write(Types.BOOLEAN, bl);
        });
        ((Protocol1_17To1_16_4)this.protocol).registerServerbound(ServerboundPackets1_16_2.MOVE_PLAYER_POS_ROT, packetWrapper -> {
            double d = packetWrapper.read(Types.DOUBLE);
            double d2 = packetWrapper.read(Types.DOUBLE);
            double d3 = packetWrapper.read(Types.DOUBLE);
            float f = packetWrapper.read(Types.FLOAT).floatValue();
            float f2 = packetWrapper.read(Types.FLOAT).floatValue();
            boolean bl = packetWrapper.read(Types.BOOLEAN);
            YShift117.rememberRotation(packetWrapper.user(), f, f2);
            int n = YShift117.shift(packetWrapper);
            double d4 = d2 - (double)n;
            if (YShift117.maybeSwitch(packetWrapper, d4, true, d, d3, f, f2)) {
                n = YShift117.shift(packetWrapper);
            }
            packetWrapper.write(Types.DOUBLE, d);
            packetWrapper.write(Types.DOUBLE, d2 - (double)n);
            packetWrapper.write(Types.DOUBLE, d3);
            packetWrapper.write(Types.FLOAT, Float.valueOf(f));
            packetWrapper.write(Types.FLOAT, Float.valueOf(f2));
            packetWrapper.write(Types.BOOLEAN, bl);
        });
        ((Protocol1_17To1_16_4)this.protocol).registerServerbound(ServerboundPackets1_16_2.MOVE_VEHICLE, packetWrapper -> {
            double d = packetWrapper.read(Types.DOUBLE);
            double d2 = packetWrapper.read(Types.DOUBLE);
            double d3 = packetWrapper.read(Types.DOUBLE);
            float f = packetWrapper.read(Types.FLOAT).floatValue();
            float f2 = packetWrapper.read(Types.FLOAT).floatValue();
            int n = YShift117.shift(packetWrapper);
            packetWrapper.write(Types.DOUBLE, d);
            packetWrapper.write(Types.DOUBLE, d2 - (double)n);
            packetWrapper.write(Types.DOUBLE, d3);
            packetWrapper.write(Types.FLOAT, Float.valueOf(f));
            packetWrapper.write(Types.FLOAT, Float.valueOf(f2));
        });
        ((Protocol1_17To1_16_4)this.protocol).registerServerbound(ServerboundPackets1_16_2.PLAYER_ACTION, packetWrapper -> {
            int n = packetWrapper.read(Types.VAR_INT);
            BlockPosition blockPosition = packetWrapper.read(Types.BLOCK_POSITION1_14);
            short by = packetWrapper.read(Types.UNSIGNED_BYTE);
            int n2 = YShift117.shift(packetWrapper);
            packetWrapper.write(Types.VAR_INT, n);
            packetWrapper.write(Types.BLOCK_POSITION1_14, YShift117.shiftPos(blockPosition, -n2));
            packetWrapper.write(Types.UNSIGNED_BYTE, by);
        });
        ((Protocol1_17To1_16_4)this.protocol).registerServerbound(ServerboundPackets1_16_2.USE_ITEM_ON, packetWrapper -> {
            int n = packetWrapper.read(Types.VAR_INT);
            BlockPosition blockPosition = packetWrapper.read(Types.BLOCK_POSITION1_14);
            int n2 = packetWrapper.read(Types.VAR_INT);
            float f = packetWrapper.read(Types.FLOAT).floatValue();
            float f2 = packetWrapper.read(Types.FLOAT).floatValue();
            float f3 = packetWrapper.read(Types.FLOAT).floatValue();
            boolean bl = packetWrapper.read(Types.BOOLEAN);
            int n3 = YShift117.shift(packetWrapper);
            packetWrapper.write(Types.VAR_INT, n);
            packetWrapper.write(Types.BLOCK_POSITION1_14, YShift117.shiftPos(blockPosition, -n3));
            packetWrapper.write(Types.VAR_INT, n2);
            packetWrapper.write(Types.FLOAT, Float.valueOf(f));
            packetWrapper.write(Types.FLOAT, Float.valueOf(f2));
            packetWrapper.write(Types.FLOAT, Float.valueOf(f3));
            packetWrapper.write(Types.BOOLEAN, bl);
        });
        ((Protocol1_17To1_16_4)this.protocol).registerServerbound(ServerboundPackets1_16_2.SIGN_UPDATE, packetWrapper -> {
            BlockPosition blockPosition = packetWrapper.read(Types.BLOCK_POSITION1_14);
            String string = packetWrapper.read(Types.STRING);
            String string2 = packetWrapper.read(Types.STRING);
            String string3 = packetWrapper.read(Types.STRING);
            String string4 = packetWrapper.read(Types.STRING);
            int n = YShift117.shift(packetWrapper);
            packetWrapper.write(Types.BLOCK_POSITION1_14, YShift117.shiftPos(blockPosition, -n));
            packetWrapper.write(Types.STRING, string);
            packetWrapper.write(Types.STRING, string2);
            packetWrapper.write(Types.STRING, string3);
            packetWrapper.write(Types.STRING, string4);
        });
        ((Protocol1_17To1_16_4)this.protocol).registerServerbound(ServerboundPackets1_16_2.BLOCK_ENTITY_TAG_QUERY, packetWrapper -> {
            BlockPosition blockPosition = packetWrapper.read(Types.BLOCK_POSITION1_14);
            int n = packetWrapper.read(Types.VAR_INT);
            int n2 = YShift117.shift(packetWrapper);
            packetWrapper.write(Types.BLOCK_POSITION1_14, YShift117.shiftPos(blockPosition, -n2));
            packetWrapper.write(Types.VAR_INT, n);
        });
        ((Protocol1_17To1_16_4)this.protocol).registerServerbound(ServerboundPackets1_16_2.JIGSAW_GENERATE, packetWrapper -> {
            BlockPosition blockPosition = packetWrapper.read(Types.BLOCK_POSITION1_14);
            int n = packetWrapper.read(Types.VAR_INT);
            boolean bl = packetWrapper.read(Types.BOOLEAN);
            int n2 = YShift117.shift(packetWrapper);
            packetWrapper.write(Types.BLOCK_POSITION1_14, YShift117.shiftPos(blockPosition, -n2));
            packetWrapper.write(Types.VAR_INT, n);
            packetWrapper.write(Types.BOOLEAN, bl);
        });
    }

    private static void shiftBlockPosition(PacketWrapper packetWrapper) {
        int n = YShift117.shift(packetWrapper);
        if (n != 0) {
            BlockPosition blockPosition = packetWrapper.get(Types.BLOCK_POSITION1_14, 0);
            packetWrapper.set(Types.BLOCK_POSITION1_14, 0, YShift117.shiftPos(blockPosition, n));
        }
    }

    private int cutLightMask(long[] lArray, int n) {
        if (lArray.length == 0) {
            return 0;
        }
        return this.cutMask(BitSet.valueOf(lArray), n, true);
    }

    private int cutMask(BitSet bitSet, int n, boolean bl) {
        int n2 = 0;
        int n3 = n + (bl ? 18 : 16);
        int n4 = n;
        int n5 = 0;
        while (n4 < n3) {
            if (bitSet.get(n4)) {
                n2 |= 1 << n5;
            }
            ++n4;
            ++n5;
        }
        return n2;
    }
}

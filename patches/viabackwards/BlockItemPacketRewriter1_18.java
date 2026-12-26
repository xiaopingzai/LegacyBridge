/*
 * Decompiled with CFR 0.152.
 */
package com.viaversion.viabackwards.protocol.v1_18to1_17_1.rewriter;

import com.viaversion.nbt.tag.CompoundTag;
import com.viaversion.viaversion.api.data.entity.EntityTracker;
import com.viaversion.viabackwards.api.rewriters.BackwardsItemRewriter;
import com.viaversion.viabackwards.protocol.v1_18to1_17_1.Protocol1_18To1_17_1;
import com.viaversion.viabackwards.protocol.v1_18to1_17_1.data.BlockEntityMappings1_17_1;
import com.viaversion.viaversion.api.data.ParticleMappings;
import com.viaversion.viaversion.api.minecraft.BlockPosition;
import com.viaversion.viaversion.api.minecraft.blockentity.BlockEntity;
import com.viaversion.viaversion.api.minecraft.chunks.BaseChunk;
import com.viaversion.viaversion.api.minecraft.chunks.Chunk;
import com.viaversion.viaversion.api.minecraft.chunks.ChunkSection;
import com.viaversion.viaversion.api.minecraft.chunks.DataPalette;
import com.viaversion.viaversion.api.minecraft.chunks.PaletteType;
import com.viaversion.viaversion.api.protocol.packet.PacketWrapper;
import com.viaversion.viaversion.api.protocol.remapper.PacketHandlers;
import com.viaversion.viaversion.api.type.Types;
import com.viaversion.viaversion.api.type.types.chunk.ChunkType1_17;
import com.viaversion.viaversion.api.type.types.chunk.ChunkType1_18;
import com.viaversion.viaversion.protocols.v1_16_4to1_17.packet.ServerboundPackets1_17;
import com.viaversion.viaversion.protocols.v1_17_1to1_18.packet.ClientboundPackets1_18;
import com.viaversion.viaversion.protocols.v1_17to1_17_1.packet.ClientboundPackets1_17_1;
import com.viaversion.viaversion.rewriter.RecipeRewriter;
import com.viaversion.viaversion.util.Key;
import com.viaversion.viaversion.util.MathUtil;
import java.util.ArrayList;
import java.util.BitSet;

public final class BlockItemPacketRewriter1_18
extends BackwardsItemRewriter<ClientboundPackets1_18, ServerboundPackets1_17, Protocol1_18To1_17_1> {
    private static final java.util.concurrent.atomic.AtomicBoolean LOG_ONCE = new java.util.concurrent.atomic.AtomicBoolean();
    public BlockItemPacketRewriter1_18(Protocol1_18To1_17_1 protocol) {
        super(protocol, Types.ITEM1_13_2, Types.ITEM1_13_2_ARRAY);
    }

    @Override
    protected void registerPackets() {
        new RecipeRewriter<ClientboundPackets1_18>(this.protocol).register(ClientboundPackets1_18.UPDATE_RECIPES);
        ((Protocol1_18To1_17_1)this.protocol).registerClientbound(ClientboundPackets1_18.LEVEL_EVENT, new PacketHandlers(){

            @Override
            public void register() {
                this.map(Types.INT);
                this.map(Types.BLOCK_POSITION1_14);
                this.map(Types.INT);
                this.handler(wrapper -> {
                    int id = wrapper.get(Types.INT, 0);
                    int data = wrapper.get(Types.INT, 1);
                    if (id == 1010) {
                        wrapper.set(Types.INT, 1, ((Protocol1_18To1_17_1)BlockItemPacketRewriter1_18.this.protocol).getMappingData().getNewItemId(data));
                    }
                });
            }
        });
        ((Protocol1_18To1_17_1)this.protocol).replaceClientbound(ClientboundPackets1_18.LEVEL_PARTICLES, new PacketHandlers(){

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
                    int id = wrapper.get(Types.INT, 0);
                    if (id == 3) {
                        int blockState = wrapper.read(Types.VAR_INT);
                        if (blockState == 7786) {
                            wrapper.set(Types.INT, 0, 3);
                        } else {
                            wrapper.set(Types.INT, 0, 2);
                        }
                        return;
                    }
                    ParticleMappings mappings = ((Protocol1_18To1_17_1)BlockItemPacketRewriter1_18.this.protocol).getMappingData().getParticleMappings();
                    if (mappings.isBlockParticle(id)) {
                        int data = wrapper.passthrough(Types.VAR_INT);
                        wrapper.set(Types.VAR_INT, 0, ((Protocol1_18To1_17_1)BlockItemPacketRewriter1_18.this.protocol).getMappingData().getNewBlockStateId(data));
                    } else if (mappings.isItemParticle(id)) {
                        BlockItemPacketRewriter1_18.this.passthroughClientboundItem(wrapper);
                    }
                    int newId = ((Protocol1_18To1_17_1)BlockItemPacketRewriter1_18.this.protocol).getMappingData().getNewParticleId(id);
                    if (newId != id) {
                        wrapper.set(Types.INT, 0, newId);
                    }
                });
            }
        });
        ((Protocol1_18To1_17_1)this.protocol).registerClientbound(ClientboundPackets1_18.BLOCK_ENTITY_DATA, new PacketHandlers(){

            @Override
            public void register() {
                this.map(Types.BLOCK_POSITION1_14);
                this.handler(wrapper -> {
                    int yShift = YShift118.shift(wrapper);
                    if (yShift > 0) {
                        BlockPosition rawPos = wrapper.get(Types.BLOCK_POSITION1_14, 0);
                        BlockPosition shifted = YShift118.shiftPos(rawPos, yShift);
                        wrapper.set(Types.BLOCK_POSITION1_14, 0, shifted);
                        if (shifted.y() < 0 || shifted.y() > 255) {
                            wrapper.cancel();
                            return;
                        }
                    }
                    int id = wrapper.read(Types.VAR_INT);
                    CompoundTag tag = wrapper.read(Types.NAMED_COMPOUND_TAG);
                    int mappedId = BlockEntityMappings1_17_1.mappedId(id);
                    if (mappedId == -1) {
                        wrapper.cancel();
                        return;
                    }
                    String identifier = (String)((Protocol1_18To1_17_1)BlockItemPacketRewriter1_18.this.protocol).getMappingData().blockEntities().get(id);
                    if (identifier == null) {
                        wrapper.cancel();
                        return;
                    }
                    CompoundTag newTag = tag == null ? new CompoundTag() : tag;
                    BlockPosition pos = wrapper.get(Types.BLOCK_POSITION1_14, 0);
                    newTag.putString("id", Key.namespaced(identifier));
                    newTag.putInt("x", pos.x());
                    newTag.putInt("y", pos.y());
                    newTag.putInt("z", pos.z());
                    BlockItemPacketRewriter1_18.this.handleSpawner(id, newTag);
                    wrapper.write(Types.UNSIGNED_BYTE, (short)mappedId);
                    wrapper.write(Types.NAMED_COMPOUND_TAG, newTag);
                });
            }
        });
        ((Protocol1_18To1_17_1)this.protocol).registerClientbound(ClientboundPackets1_18.LEVEL_CHUNK_WITH_LIGHT, ClientboundPackets1_17_1.LEVEL_CHUNK, wrapper -> {
            EntityTracker tracker = ((Protocol1_18To1_17_1)this.protocol).getEntityRewriter().tracker(wrapper.user());
            final int serverSec = tracker.currentWorldSectionHeight();
            ChunkType1_18 chunkType = new ChunkType1_18(serverSec, MathUtil.ceilLog2(((Protocol1_18To1_17_1)this.protocol).getMappingData().getBlockStateMappings().mappedSize()), MathUtil.ceilLog2(tracker.biomesSent()));
            Chunk oldChunk = wrapper.read(chunkType);
            ChunkSection[] src = oldChunk.getSections();
            // 1.17/1.17.1 客户端原生支持 1.18 的 384 格动态世界高度（Join Game 自带 min_y=-64、height=384），
            // 因此原样保留全部 24 个区段（含 y<0 的负层），不做坐标平移、不裁切光照。
            BitSet mask = new BitSet(serverSec);
            ChunkSection[] out = new ChunkSection[serverSec];
            int[] biomeData = new int[serverSec * 64];
            for (int i = 0; i < serverSec; i++) {
                ChunkSection section = i < src.length ? src[i] : null;
                if (section != null) {
                    DataPalette biomePalette = section.palette(PaletteType.BIOMES);
                    for (int k = 0; k < 64; k++) {
                        biomeData[i * 64 + k] = biomePalette.idAt(k);
                    }
                    if (section.getNonAirBlocksCount() == 0) {
                        section = null;
                    }
                }
                if (section != null) {
                    mask.set(i);
                    out[i] = section;
                }
            }
            ArrayList<CompoundTag> blockEntityTags = new ArrayList<CompoundTag>(oldChunk.blockEntities().size());
            for (BlockEntity blockEntity : oldChunk.blockEntities()) {
                CompoundTag tag;
                String id = (String)((Protocol1_18To1_17_1)this.protocol).getMappingData().blockEntities().get(blockEntity.typeId());
                if (id == null) continue;
                if (blockEntity.tag() != null) {
                    tag = blockEntity.tag();
                    this.handleSpawner(blockEntity.typeId(), tag);
                } else {
                    tag = new CompoundTag();
                }
                blockEntityTags.add(tag);
                tag.putInt("x", (oldChunk.getX() << 4) + blockEntity.sectionX());
                tag.putInt("y", blockEntity.y());
                tag.putInt("z", (oldChunk.getZ() << 4) + blockEntity.sectionZ());
                tag.putString("id", Key.namespaced(id));
            }
            BaseChunk chunk = new BaseChunk(oldChunk.getX(), oldChunk.getZ(), true, false, mask, out, biomeData, oldChunk.getHeightMap(), blockEntityTags);
            wrapper.write(new ChunkType1_17(serverSec), chunk);
            PacketWrapper lightPacket = wrapper.create(ClientboundPackets1_17_1.LIGHT_UPDATE);
            lightPacket.write(Types.VAR_INT, chunk.getX());
            lightPacket.write(Types.VAR_INT, chunk.getZ());
            lightPacket.write(Types.BOOLEAN, wrapper.read(Types.BOOLEAN));
            lightPacket.write(Types.LONG_ARRAY_PRIMITIVE, wrapper.read(Types.LONG_ARRAY_PRIMITIVE));
            lightPacket.write(Types.LONG_ARRAY_PRIMITIVE, wrapper.read(Types.LONG_ARRAY_PRIMITIVE));
            lightPacket.write(Types.LONG_ARRAY_PRIMITIVE, wrapper.read(Types.LONG_ARRAY_PRIMITIVE));
            lightPacket.write(Types.LONG_ARRAY_PRIMITIVE, wrapper.read(Types.LONG_ARRAY_PRIMITIVE));
            for (int pass = 0; pass < 2; pass++) {
                int len = wrapper.read(Types.VAR_INT);
                lightPacket.write(Types.VAR_INT, len);
                for (int i = 0; i < len; i++) {
                    lightPacket.write(Types.BYTE_ARRAY_PRIMITIVE, wrapper.read(Types.BYTE_ARRAY_PRIMITIVE));
                }
            }
            lightPacket.send(Protocol1_18To1_17_1.class);
        });
        ((Protocol1_18To1_17_1)this.protocol).cancelClientbound(ClientboundPackets1_18.SET_SIMULATION_DISTANCE);
    }

    private static boolean isBitSet(long[] mask, int bit) {
        int idx = bit >> 6;
        return idx >= 0 && idx < mask.length && ((mask[idx] >> (bit & 63)) & 1L) != 0L;
    }

    private static long[] cutLightMask(long[] mask, int sections) {
        long[] out = new long[(sections + 63) >> 6];
        for (int i = 0; i < sections; ++i) {
            if (isBitSet(mask, i)) {
                out[i >> 6] |= 1L << (i & 63);
            }
        }
        return out;
    }

    private void handleSpawner(int typeId, CompoundTag tag) {
        CompoundTag entity;
        CompoundTag spawnData;
        if (typeId == 8 && (spawnData = tag.getCompoundTag("SpawnData")) != null && (entity = spawnData.getCompoundTag("entity")) != null) {
            tag.put("SpawnData", entity);
        }
    }
}

package com.viaversion.viaversion.protocols.v1_17_1to1_18;

import com.viaversion.viaversion.api.connection.UserConnection;
import com.viaversion.viaversion.api.data.MappingData;
import com.viaversion.viaversion.api.data.MappingDataBase;
import com.viaversion.viaversion.api.minecraft.RegistryType;
import com.viaversion.viaversion.api.minecraft.entities.EntityTypes1_17;
import com.viaversion.viaversion.api.protocol.AbstractProtocol;
import com.viaversion.viaversion.api.protocol.remapper.PacketHandlers;
import com.viaversion.viaversion.api.type.Types;
import com.viaversion.viaversion.api.type.types.misc.ParticleType;
import com.viaversion.viaversion.api.type.types.version.Types1_18;
import com.viaversion.viaversion.connection.ProtocolStorablesBase;
import com.viaversion.viaversion.data.entity.EntityTrackerBase;
import com.viaversion.viaversion.protocols.v1_16_4to1_17.packet.ServerboundPackets1_17;
import com.viaversion.viaversion.protocols.v1_17_1to1_18.packet.ClientboundPackets1_18;
import com.viaversion.viaversion.protocols.v1_17_1to1_18.rewriter.ComponentRewriter1_18;
import com.viaversion.viaversion.protocols.v1_17_1to1_18.rewriter.EntityPacketRewriter1_18;
import com.viaversion.viaversion.protocols.v1_17_1to1_18.rewriter.ItemPacketRewriter1_18;
import com.viaversion.viaversion.protocols.v1_17_1to1_18.rewriter.WorldPacketRewriter1_18;
import com.viaversion.viaversion.protocols.v1_17_1to1_18.storage.ProtocolStorables1_18;
import com.viaversion.viaversion.protocols.v1_17to1_17_1.packet.ClientboundPackets1_17_1;
import com.viaversion.viaversion.rewriter.BlockRewriter;
import com.viaversion.viaversion.rewriter.ParticleRewriter;
import com.viaversion.viaversion.rewriter.TagRewriter;
import com.viaversion.viaversion.util.ProtocolLogger;

/**
 * LegacyBridge 覆盖补丁（基于 ViaVersion 5.13.2 反编译还原）：1.18.x 服务端 → 1.17.1 客户端。
 *
 * 原版协议类在 registerPackets() 里没有为 UPDATE_TAGS 注册处理器，因此 tagRewriter 里
 * 配置的标签（addEmptyTags / renameTag / 映射自带标签）对 1.17.1 客户端全部不生效。
 * 现代服务端（26.x）已把实体标签 freeze_immune_entity_types 改名为 immune_to_freezing，
 * ViaVersion 只在 Protocol1_16_4To1_17（≤1.16.4 客户端）补回该标签，1.17.1 客户端
 * 收到的实体标签缺少 freeze_immune_entity_types，进服时直接断开：
 *   Incomplete server tags, disconnecting. Missing: ... freeze_immune_entity_types
 * 这里给 UPDATE_TAGS 注册 tagRewriter.handleGeneric，并补一个空的 freeze_immune_entity_types 标签。
 */
public final class Protocol1_17_1To1_18
extends AbstractProtocol<ClientboundPackets1_17_1, ClientboundPackets1_18, ServerboundPackets1_17, ServerboundPackets1_17> {
    public static final MappingData MAPPINGS = new MappingDataBase("1.17", "1.18");
    public static final ProtocolLogger LOGGER = new ProtocolLogger(Protocol1_17_1To1_18.class);
    private final EntityPacketRewriter1_18 entityRewriter = new EntityPacketRewriter1_18(this);
    private final ItemPacketRewriter1_18 itemRewriter = new ItemPacketRewriter1_18(this);
    private final ParticleRewriter<ClientboundPackets1_17_1> particleRewriter = new ParticleRewriter<ClientboundPackets1_17_1>(this);
    private final ComponentRewriter1_18 componentRewriter = new ComponentRewriter1_18(this);
    private final BlockRewriter<ClientboundPackets1_17_1> blockRewriter = BlockRewriter.for1_14(this);
    private final TagRewriter<ClientboundPackets1_17_1> tagRewriter = new TagRewriter<ClientboundPackets1_17_1>(this);

    public Protocol1_17_1To1_18() {
        super(ClientboundPackets1_17_1.class, ClientboundPackets1_18.class, ServerboundPackets1_17.class, ServerboundPackets1_17.class);
    }

    @Override
    protected void registerPackets() {
        super.registerPackets();
        // 注：ViaVersion 5.13.2 的共享注册（RegistryRegistrations.registerTags1_17_1）已自动为
        // UPDATE_TAGS 注册 tagRewriter.handleGeneric，这里不能再注册一次（会报 “Packet type UPDATE_TAGS already registered”）。
        WorldPacketRewriter1_18.register(this);
        this.registerServerbound(ServerboundPackets1_17.CLIENT_INFORMATION, new PacketHandlers(){

            @Override
            public void register() {
                this.map(Types.STRING);
                this.map(Types.BYTE);
                this.map(Types.VAR_INT);
                this.map(Types.BOOLEAN);
                this.map(Types.UNSIGNED_BYTE);
                this.map(Types.VAR_INT);
                this.map(Types.BOOLEAN);
                this.read(Types.BOOLEAN);
            }
        });
    }

    @Override
    protected void onMappingDataLoaded() {
        ParticleType.Fillers.fill1_18(this, Types1_18.PARTICLE);
        this.tagRewriter.renameTag(RegistryType.BLOCK, "minecraft:lava_pool_stone_replaceables", "minecraft:lava_pool_stone_cannot_replace");
        // LegacyBridge 补丁：1.17/1.17.1 客户端进服时要求实体标签里必须有 freeze_immune_entity_types
        this.tagRewriter.addEmptyTags(RegistryType.ENTITY, "minecraft:freeze_immune_entity_types");
        super.onMappingDataLoaded();
    }

    @Override
    public MappingData getMappingData() {
        return MAPPINGS;
    }

    @Override
    public ProtocolLogger getLogger() {
        return LOGGER;
    }

    @Override
    public void init(UserConnection connection) {
        this.addEntityTracker(connection, new EntityTrackerBase(connection, EntityTypes1_17.PLAYER));
    }

    @Override
    public ProtocolStorablesBase createStorables() {
        return new ProtocolStorables1_18();
    }

    public EntityPacketRewriter1_18 getEntityRewriter() {
        return this.entityRewriter;
    }

    public ItemPacketRewriter1_18 getItemRewriter() {
        return this.itemRewriter;
    }

    @Override
    public BlockRewriter<ClientboundPackets1_17_1> getBlockRewriter() {
        return this.blockRewriter;
    }

    @Override
    public ParticleRewriter<ClientboundPackets1_17_1> getParticleRewriter() {
        return this.particleRewriter;
    }

    @Override
    public ComponentRewriter1_18 getComponentRewriter() {
        return this.componentRewriter;
    }

    @Override
    public TagRewriter<ClientboundPackets1_17_1> getTagRewriter() {
        return this.tagRewriter;
    }
}

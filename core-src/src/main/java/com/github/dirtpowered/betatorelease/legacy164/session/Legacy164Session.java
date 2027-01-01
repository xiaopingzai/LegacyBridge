package com.github.dirtpowered.betatorelease.legacy164.session;

import com.github.dirtpowered.betatorelease.legacy164.WorldShift;

import com.github.dirtpowered.betatorelease.Main;
import com.github.dirtpowered.betatorelease.Server;
import com.github.dirtpowered.betatorelease.configuration.Configuration;
import com.github.dirtpowered.betatorelease.legacy164.codec.ChunkSerializer164;
import com.github.dirtpowered.betatorelease.legacy164.codec.LegacyProtocol;
import com.github.dirtpowered.betatorelease.legacy164.codec.LegacyDialect;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.AddEntityLegacy;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.AddMobLegacy;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.AddPlayerLegacy;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.BlockChangeLegacy;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.LevelChunkPacket164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.LevelChunkOld164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.LoginLegacy;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.RespawnLegacy;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.ServerChat152;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.ServerChat164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.SetSlot164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.WindowItems164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.RemoveEntities164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.TeleportEntity164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.MoveEntityPos164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.MoveEntityRot164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.MoveEntityPosRot164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.AddMob164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.AddEntity164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.AddPlayer164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.BlockChange164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.MultiBlockChange164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.BlockBreakAnimation164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.SoundEffect164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.PlayerInfo164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.EntityMetadata164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.NameTagLegacy;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.EntityProperties164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.SetCarriedItem164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.EntityMotion164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.RotateHead164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.EntityEquipment164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.SetExperience164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.Abilities164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.Abilities152;
import com.github.dirtpowered.betatorelease.legacy164.codec.ObjectTypeConverter164;
import com.github.dirtpowered.betatorelease.legacy164.codec.ItemStack164;
import com.github.dirtpowered.betatorelease.legacy164.codec.ItemStackConverter164;
import com.github.dirtpowered.betatorelease.legacy164.codec.ItemMappings164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.ClientAbilities164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.ClientChat164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.ClientConfirmTransaction164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.ClientContainerClose164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.ClientCreativeSlot164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.ClientInteract164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.ClientPlayerCommand164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.ClientPluginMessage164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.ClientSignUpdate164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.ClientWindowClick164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.ClientHeldItem164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.ClientInformation164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.ClientPlayerInput164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.ClientEnchantItem164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.ClientRespawn164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.ClientKeepAlivePacket164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.ClientPosition164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.ClientPositionRotation164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.ClientProtocolPacket164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.ClientRotation164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.ClientStatusOnly164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.ClientSwing164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.KeepAlivePacket164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.LevelChunkPacket164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.LevelChunkOld164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.MapBulkChunk164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.LevelChunk13Packet;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.LevelChunkSection164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.LoginResponsePacket164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.PlayerPositionPacket164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.SetTimePacket164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.SetTimeLegacy;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.SpawnPositionPacket164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.UpdateHealthPacket164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.UpdateHealthPacket152;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.UpdateSign164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.SetExperienceByte;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.AbilitiesBoolean;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.PreChunkPacket164;
import com.github.dirtpowered.betatorelease.legacy164.proxy.ModernClient164;
import com.github.dirtpowered.betatorelease.model.ProtocolState;
import com.github.dirtpowered.betatorelease.data.lang.LangStorage;
import com.github.dirtpowered.betatorelease.utils.LegacyTextWrapper;
import com.github.dirtpowered.betatorelease.utils.Utils;
import com.github.dirtpowered.betatorelease.data.utils.MobNames;
import com.github.dirtpowered.betatorelease.data.utils.OldMobType;
import com.github.steveice10.mc.protocol.data.game.entity.player.Hand;
import com.github.steveice10.mc.protocol.data.game.setting.ChatVisibility;
import com.github.steveice10.mc.protocol.data.game.setting.SkinPart;
import com.github.steveice10.mc.protocol.data.game.entity.metadata.EntityMetadata;
import com.github.steveice10.mc.protocol.data.game.entity.metadata.MetadataType;
import com.github.steveice10.mc.protocol.data.game.entity.metadata.Position;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.ClientPlayerAction164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.ClientUseItem164;
import com.github.dirtpowered.betatorelease.legacy164.packet.data.ClientUseItemOn164;
import com.github.steveice10.mc.protocol.data.game.world.block.BlockChangeRecord;
import com.github.steveice10.mc.protocol.data.game.world.block.BlockState;
import com.github.steveice10.mc.protocol.data.game.chunk.Column;
import com.github.steveice10.mc.protocol.data.game.chunk.Chunk;
import com.github.steveice10.mc.protocol.data.game.entity.type.GlobalEntityType;
import com.github.steveice10.mc.protocol.data.game.entity.type.object.ObjectData;
import com.github.steveice10.mc.protocol.data.game.entity.type.PaintingType;
import com.github.steveice10.mc.protocol.data.game.entity.type.object.HangingDirection;
import com.github.steveice10.mc.protocol.data.game.PlayerListEntry;
import com.github.steveice10.mc.protocol.data.game.PlayerListEntryAction;
import com.github.dirtpowered.betatorelease.data.remap.BlockMappings;
import com.github.dirtpowered.betatorelease.data.remap.BlockMappings.RemappedBlock;
import com.github.steveice10.mc.protocol.packet.ingame.client.ClientChatPacket;
import com.github.steveice10.mc.protocol.packet.ingame.client.ClientRequestPacket;
import com.github.steveice10.mc.protocol.data.game.ClientRequest;
import com.github.steveice10.mc.protocol.packet.ingame.client.player.ClientPlayerActionPacket;
import com.github.steveice10.mc.protocol.packet.ingame.client.player.ClientPlayerInteractEntityPacket;
import com.github.steveice10.mc.protocol.packet.ingame.client.player.ClientPlayerStatePacket;
import com.github.steveice10.mc.protocol.packet.ingame.client.player.ClientPlayerAbilitiesPacket;
import com.github.steveice10.mc.protocol.packet.ingame.client.ClientPluginMessagePacket;
import com.github.steveice10.mc.protocol.packet.ingame.client.window.ClientCloseWindowPacket;
import com.github.steveice10.mc.protocol.packet.ingame.client.window.ClientWindowActionPacket;
import com.github.steveice10.mc.protocol.packet.ingame.client.window.ClientConfirmTransactionPacket;
import com.github.steveice10.mc.protocol.packet.ingame.client.window.ClientCreativeInventoryActionPacket;
import com.github.steveice10.mc.protocol.packet.ingame.client.window.ClientEnchantItemPacket;
import com.github.steveice10.mc.protocol.packet.ingame.client.world.ClientSteerVehiclePacket;
import com.github.steveice10.mc.protocol.packet.ingame.server.ServerDisconnectPacket;
import com.github.steveice10.mc.protocol.packet.ingame.server.entity.ServerEntitySetPassengersPacket;
import com.github.steveice10.mc.protocol.packet.ingame.client.world.ClientUpdateSignPacket;
import com.github.steveice10.mc.protocol.data.game.entity.player.InteractAction;
import com.github.steveice10.mc.protocol.data.game.entity.player.PlayerState;
import com.github.steveice10.mc.protocol.data.game.window.WindowAction;
import com.github.steveice10.mc.protocol.data.game.window.ClickItemParam;
import com.github.steveice10.mc.protocol.data.game.window.ShiftClickItemParam;
import com.github.steveice10.mc.protocol.data.game.window.MoveToHotbarParam;
import com.github.steveice10.mc.protocol.data.game.window.CreativeGrabParam;
import com.github.steveice10.mc.protocol.data.game.window.DropItemParam;
import com.github.steveice10.mc.protocol.data.game.window.SpreadItemParam;
import com.github.steveice10.mc.protocol.data.game.window.FillStackParam;
import com.github.steveice10.mc.protocol.packet.ingame.client.player.ClientPlayerPlaceBlockPacket;
import com.github.steveice10.mc.protocol.data.game.entity.player.PlayerAction;
import com.github.steveice10.mc.protocol.data.game.world.block.BlockFace;
import com.github.steveice10.mc.protocol.packet.ingame.client.ClientSettingsPacket;
import com.github.steveice10.mc.protocol.packet.ingame.client.player.ClientPlayerChangeHeldItemPacket;
import com.github.steveice10.mc.protocol.packet.ingame.client.player.ClientPlayerMovementPacket;
import com.github.steveice10.mc.protocol.packet.ingame.client.player.ClientPlayerPositionPacket;
import com.github.steveice10.mc.protocol.packet.ingame.client.player.ClientPlayerPositionRotationPacket;
import com.github.steveice10.mc.protocol.packet.ingame.client.player.ClientPlayerRotationPacket;
import com.github.steveice10.mc.protocol.packet.ingame.client.player.ClientPlayerSwingArmPacket;
import com.github.steveice10.mc.protocol.packet.ingame.client.world.ClientTeleportConfirmPacket;
import com.github.steveice10.mc.protocol.packet.ingame.server.ServerJoinGamePacket;
import com.github.steveice10.mc.protocol.packet.ingame.server.ServerChatPacket;
import com.github.steveice10.mc.protocol.packet.ingame.server.window.ServerSetSlotPacket;
import com.github.steveice10.mc.protocol.packet.ingame.server.window.ServerWindowItemsPacket;
import com.github.steveice10.mc.protocol.packet.ingame.server.entity.spawn.ServerSpawnMobPacket;
import com.github.steveice10.mc.protocol.packet.ingame.server.entity.spawn.ServerSpawnObjectPacket;
import com.github.steveice10.mc.protocol.packet.ingame.server.entity.spawn.ServerSpawnPlayerPacket;
import com.github.steveice10.mc.protocol.packet.ingame.server.world.ServerBlockChangePacket;
import com.github.steveice10.mc.protocol.packet.ingame.server.world.ServerMultiBlockChangePacket;
import com.github.steveice10.mc.protocol.packet.ingame.server.ServerPlayerListEntryPacket;
import com.github.steveice10.mc.protocol.packet.ingame.server.entity.ServerEntityMetadataPacket;
import com.github.steveice10.mc.protocol.packet.ingame.server.entity.ServerEntityStatusPacket;
import com.github.steveice10.mc.protocol.packet.ingame.server.entity.ServerEntityPropertiesPacket;
import com.github.steveice10.mc.protocol.packet.ingame.server.entity.player.ServerPlayerChangeHeldItemPacket;
import com.github.steveice10.mc.protocol.packet.ingame.server.entity.ServerEntityTeleportPacket;
import com.github.steveice10.mc.protocol.packet.ingame.server.entity.ServerEntityPositionPacket;
import com.github.steveice10.mc.protocol.packet.ingame.server.entity.ServerEntityPositionRotationPacket;
import com.github.steveice10.mc.protocol.packet.ingame.server.entity.ServerEntityRotationPacket;
import com.github.steveice10.mc.protocol.packet.ingame.server.entity.ServerEntityDestroyPacket;
import com.github.steveice10.mc.protocol.packet.ingame.server.entity.ServerEntityVelocityPacket;
import com.github.steveice10.mc.protocol.packet.ingame.server.entity.ServerEntityHeadLookPacket;
import com.github.steveice10.mc.protocol.packet.ingame.server.entity.ServerEntityEquipmentPacket;
import com.github.steveice10.mc.protocol.packet.ingame.server.entity.player.ServerPlayerSetExperiencePacket;
import com.github.steveice10.mc.protocol.packet.ingame.server.entity.player.ServerPlayerAbilitiesPacket;
import com.github.steveice10.mc.protocol.data.game.entity.EquipmentSlot;
import com.github.steveice10.mc.protocol.data.game.entity.type.MobType;
import com.github.steveice10.mc.protocol.data.game.entity.type.object.ObjectType;
import com.github.steveice10.mc.protocol.data.game.entity.metadata.ItemStack;
import com.github.steveice10.mc.protocol.data.game.MessageType;
import com.github.steveice10.mc.protocol.packet.ingame.server.ServerKeepAlivePacket;
import com.github.steveice10.mc.protocol.packet.ingame.server.world.ServerChunkDataPacket;
import com.github.steveice10.mc.protocol.packet.ingame.server.entity.player.ServerPlayerHealthPacket;
import com.github.steveice10.mc.protocol.packet.ingame.server.entity.player.ServerPlayerPositionRotationPacket;
import com.github.steveice10.mc.protocol.packet.ingame.server.world.ServerSpawnPositionPacket;
import com.github.steveice10.mc.protocol.packet.ingame.server.world.ServerUpdateTimePacket;
import com.github.steveice10.packetlib.packet.Packet;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import com.github.dirtpowered.betatorelease.legacy164.MapColorRemap;
import lombok.Getter;
import lombok.Setter;

import java.net.SocketAddress;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * 1.6.4 前端会话。
 * <p>
 * 与 b1.7.3 {@code Session} 平行，不依赖协议库 {@code Packet<?>} 体系。负责登录状态机、
 * 后端连接持有，以及后端现代包到 1.6.4 下行包的翻译分发。
 */
public class Legacy164Session extends SimpleChannelInboundHandler<Object> {
    /**
     * 当前 128 格垂直窗口的偏移：clientY = serverY + worldShift。
     * 窗口滚动时 worldShift 按 32 的倍数增减（-worldShift 即窗口底部的服务端 y）。
     */
    private int worldShift = WorldShift.Y;
    /** 该维度把 Column 区段 0 压到 ViaVersion 坐标时的原始偏移（主世界 1.18+ 为 64，其余 0）。 */
    private int sourceShift = WorldShift.Y;
    /** 当前维度 id：主世界 0，下界 -1，末地 1。 */
    private byte currentDimension = 0;
    /** 1.18+ 核心主世界坐标已被 ViaBackwards 负层补丁整体 +64；1.17 及以下为 0。 */
    private static final int RAW_OVERWORLD_SHIFT = Integer.getInteger("legacybridge.rawshift", 0);
    /** 传送/切窗后暂时丢弃客户端仍在旧坐标系里的移动包，避免把玩家拉回旧窗口。 */
    private long positionGuardUntil = 0L;
    private double expectedClientY = Double.NaN;
    /** ViaBackwards 上下翻带触发的合成传送包（teleportId=0）不回确认，避免干扰服务端传送状态。 */
    private boolean skipNextTeleportConfirm = false;
    /** 自动窗口滚动用：低于/高于安全区时上移 32 格。 */
    private static final int WINDOW_HEIGHT = 128;
    private static final int WINDOW_STEP = 32;
    private static final int WINDOW_LOW_MARGIN = 24;
    private static final int WINDOW_HIGH_MARGIN = 88;
    private static final int WINDOW_MAX_BASE = 128;

    private double lastYaw;
    private double lastPitch;

    /** 已收到的最新 Column 缓存，窗口滚动时重新按新窗口切片下发。 */
    private final Map<Long, Column> chunkCache = new HashMap<>();
    /** 已下发给客户端的实体；窗口滚动时按新高度决定隐藏/重放。 */
    private final Map<Integer, TrackedEntity> trackedEntities = new HashMap<>();
    /** 方块实体（告示牌/刷怪笼等）最新快照，窗口滚动后补发进窗口的那部分。 */
    private final Map<BlockPos, TileSnapshot> tileCache = new HashMap<>();

    private double shiftY(double y) {
        return y + worldShift;
    }

    private int shiftY(int y) {
        return y + worldShift;
    }

    private int shiftFixed(int absY) {
        return absY + worldShift * 32;
    }

    private double unshiftY(double y) {
        return y - worldShift;
    }

    /**
     * 1.6.x 客户端 BlockMinecraft 的 aru（地毯）碰撞盒 maxY 恒为 0（反编译 1.6.4 aru.b()
     * 中 bl2 恒为 false），因此玩家站在地毯上客户端脚底 y 是地毯方块底部（例如 101.0）；
     * 1.12.2 服务端地毯碰撞高 0.0625（顶面 101.0625），会把客户端位置判为 moved wrongly 并拉回。
     * 这里在客户端位置进入服务端时，仅当脚底贴在某格方块底部且该格是地毯时补上 0.0625。
     */
    private double serverYForClientPosition(double clientX, double clientY, double clientZ, boolean onGround) {
        final double serverY = unshiftY(clientY);
        if (!onGround) {
            return serverY;
        }
        final int protocol = this.dialect.protocolVersion();
        if (protocol < 73 || protocol > 78) {
            return serverY;
        }
        final double blockBase = Math.floor(serverY + 1.0E-4);
        if (Math.abs(serverY - blockBase) > 0.02D) {
            return serverY;
        }
        final int blockId = serverBlockIdAt((int) Math.floor(clientX), (int) blockBase, (int) Math.floor(clientZ));
        if (blockId == 171) {
            return blockBase + 0.0625D;
        }
        return serverY;
    }

    /** 读取缓存中的服务端原始方块 id（服务端坐标），找不到返回 -1。 */
    private int serverBlockIdAt(int serverX, int serverY, int serverZ) {
        final Column column = chunkCache.get(chunkKey(serverX >> 4, serverZ >> 4));
        if (column == null) {
            return -1;
        }
        final Chunk[] sections = column.getChunks();
        final int sec = serverY >> 4;
        if (sections == null || sec < 0 || sec >= sections.length || sections[sec] == null
                || sections[sec].getBlocks() == null) {
            return -1;
        }
        final BlockState state = sections[sec].getBlocks().get(serverX & 15, serverY & 15, serverZ & 15);
        return state == null ? -1 : state.getId();
    }

    /** 客户端本地方块 y → 上游（ViaProxy/服务端）坐标系 y。 */
    private int unshiftBlockY(int clientY) {
        return clientY - worldShift;
    }

    /**
     * 1.6.4 附魔台容器只有 1 个顶部槽位（放物品），1.12.2 有 2 个（物品 + 青金石）。
     * 其余容器槽位布局一致。这里做 1.6.4 槽位号 ↔ 1.12.2 槽位号换算。
     */
    /** 现代容器在 1.6.4 中不存在的隐藏槽位：附魔台青金石槽 = 1，酿造台烈焰粉燃料槽 = 4。 */
    private int hiddenModernSlot(int windowType) {
        if (windowType == 4) return 1;
        if (windowType == 5) return 4;
        return -1;
    }

    private boolean isHiddenModernSlot(int windowType, int modernSlot) {
        final int hidden = hiddenModernSlot(windowType);
        return hidden >= 0 && modernSlot == hidden;
    }

    private int toModernWindowSlot(int legacySlot) {
        final int hidden = hiddenModernSlot(this.openWindowType);
        if (legacySlot >= 0 && hidden >= 0 && legacySlot >= hidden) {
            return legacySlot + 1;
        }
        return legacySlot;
    }

    /** @return 1.6.4 槽位号；-1 表示该现代隐藏槽位在 1.6.4 客户端不存在。 */
    private int toLegacyWindowSlot(int modernSlot) {
        final int hidden = hiddenModernSlot(this.openWindowType);
        if (hidden >= 0) {
            if (modernSlot == hidden) {
                return -1;
            }
            if (modernSlot > hidden) {
                return modernSlot - 1;
            }
        }
        return modernSlot;
    }

    private boolean inWindow(double serverY) {
        final double clientY = serverY + worldShift;
        return clientY >= 0.0D && clientY < WINDOW_HEIGHT;
    }

    private boolean inWindow(int serverY) {
        final int clientY = serverY + worldShift;
        return clientY >= 0 && clientY < WINDOW_HEIGHT;
    }

    /** 当前窗口底部在 Column 中的区段下标（Column 区段 0 对应服务端 y=-sourceShift）。 */
    private int sourceSectionBase() {
        return (-this.worldShift + this.sourceShift) >> 4;
    }

    /** 根据玩家服务端 y 计算应使用的窗口底部（服务端坐标，16 的倍数）。 */
    private int desiredWindowBase(double serverY) {
        final int minBase = -this.sourceShift;
        int base = -this.worldShift;
        if (base < minBase) base = minBase;
        if (base > WINDOW_MAX_BASE) base = WINDOW_MAX_BASE;
        int guard = 0;
        while (serverY > base + WINDOW_HIGH_MARGIN && base < WINDOW_MAX_BASE && guard++ < 64) {
            base = Math.min(WINDOW_MAX_BASE, base + WINDOW_STEP);
        }
        while (serverY < base + WINDOW_LOW_MARGIN && base > minBase && guard++ < 64) {
            base = Math.max(minBase, base - WINDOW_STEP);
        }
        return base;
    }

    /** 记住新窗口下玩家应有的本地 y；在客户端真正切到新坐标前丢弃旧坐标系的移动包。 */
    private void armPositionGuard(double serverY) {
        this.expectedClientY = shiftY(serverY);
        this.positionGuardUntil = System.currentTimeMillis() + 1500L;
    }

    private boolean isStaleClientY(double clientY) {
        if (System.currentTimeMillis() >= positionGuardUntil || Double.isNaN(expectedClientY)) {
            return false;
        }
        if (Math.abs(clientY - expectedClientY) <= 2.0D) {
            positionGuardUntil = 0L;
            return false;
        }
        return true;
    }

    /**
     * 玩家高度变化时自动滚动 128 格窗口。
     *
     * @return 是否发生了窗口滚动（调用方需要把玩家重新定位到新的本地 y）
     */
    private boolean updateWindowForServerY(double serverY) {
        final int newBase = desiredWindowBase(serverY);
        if (-this.worldShift == newBase) {
            return false;
        }
        this.worldShift = -newBase;
        armPositionGuard(serverY);
        Main.LOGGER.debug("[1.6.4][高度窗口] 切换：baseY={} shift={} 缓存区块={} 实体={}",
                newBase, this.worldShift, this.chunkCache.size(), this.trackedEntities.size());
        resendWindow();
        return true;
    }

    /** 窗口滚动后：隐藏旧实体 → 用新切片覆盖全部已发送区块 → 补发窗口内的方块实体和实体。 */
    private void resendWindow() {
        hideAllTrackedEntities();
        for (Column column : new ArrayList<>(this.chunkCache.values())) {
            sendChunkSlice(column, true);
        }
        replayTiles();
        replayTrackedEntities();
    }

    private void resetForDimension(byte dimension) {
        this.currentDimension = dimension;
        this.sourceShift = dimension == 0 ? WorldShift.Y : 0;
        this.worldShift = this.sourceShift;
        this.positionGuardUntil = 0L;
        this.expectedClientY = Double.NaN;
        this.skipNextTeleportConfirm = false;
        this.chunkCache.clear();
        this.loadedChunks.clear();
        this.tileCache.clear();
        this.trackedEntities.clear();
        this.legacyMobTypes.clear();
        this.legacyCustomNames.clear();
        this.pendingItemSpawns.clear();
    }

    /**
     * ViaBackwards 上下翻带：中间协议坐标整体平移 delta（±128）。
     * 这里同步已缓存实体/方块实体/待生成物品的现代坐标，随后到达的传送包会让窗口重算并重发。
     * synthetic=true 表示紧接着会来一个合成传送包（teleportId=0），不需要回确认。
     */
    private void applyBandShift(int delta, boolean synthetic) {
        if (delta != 0) {
            for (TrackedEntity entity : this.trackedEntities.values()) {
                entity.y += delta;
            }
            if (!this.tileCache.isEmpty()) {
                final Map<BlockPos, TileSnapshot> shifted = new HashMap<>(this.tileCache.size());
                for (Map.Entry<BlockPos, TileSnapshot> entry : this.tileCache.entrySet()) {
                    final BlockPos pos = entry.getKey();
                    shifted.put(new BlockPos(pos.x(), pos.y() + delta, pos.z()), entry.getValue());
                }
                this.tileCache.clear();
                this.tileCache.putAll(shifted);
            }
            for (PendingItemSpawn spawn : this.pendingItemSpawns.values()) {
                spawn.y += delta;
            }
        }
        if (synthetic) {
            this.skipNextTeleportConfirm = true;
        }
        Main.LOGGER.debug("[1.6.4][翻带] delta={} synthetic={} 实体={} 方块实体={}",
                delta, synthetic, this.trackedEntities.size(), this.tileCache.size());
    }

    @Getter
    private final Server server;

    @Getter
    private final Channel channel;

    private final ModernClient164 modernClient;

    /** 客户端握手协议号，用于在 1.5.x 复用链路上分支差异包字段。 */
    private final int protocolVersion;
    private final LegacyDialect dialect;
    /** 1.0–1.4.5 掉落物需要先等 metadata 里的物品 id，再发 0x15。 */
    private final Map<Integer, PendingItemSpawn> pendingItemSpawns = new HashMap<>();
    /** 记录生物类型，末影龙被移除时补一个死亡状态，清掉 1.6.4 的 BOSS 血条。 */
    private final Map<Integer, MobType> legacyMobTypes = new HashMap<>();
    /** 服务端设置的自定义名称；为空时使用 MobNames 的本地化自动名称。 */
    private final Map<Integer, String> legacyCustomNames = new HashMap<>();

    /** 已下发过区块的坐标 key；1.0–1.6.4 的 UpdateSign 必须等区块到达，否则客户端找不到告示牌。 */
    private final Set<Long> loadedChunks = new HashSet<>();
    /** 1.4.6 – 1.5.2 档位：血量 short、聊天纯文本、能力速度 byte、无属性包。 */
    private boolean isLegacyPre16x() {
        return this.dialect.kind() != LegacyDialect.Kind.V1_6_X;
    }

    /** 1.6.x 起才有 UPDATE_ATTRIBUTES(0x2C)；更早档位客户端不认识该包 id，发了会解析错位。 */
    private boolean supportsUpdateAttributes() {
        return this.dialect.supportsUpdateAttributes();
    }

    @Getter
    @Setter
    private ProtocolState protocolState;

    @Getter
    @Setter
    private String playerName;

    @Getter
    @Setter
    private int entityId;

    /** 首次位置包是否已下发（用于只发一次客户端设置/持握物品）。 */
    @Getter
    @Setter
    private boolean loggedIn;

    /** 后端是否已进入 PLAY 状态（收到后端 JoinGame）。此前上行 PLAY 包在后端出站注册表未注册，必须丢弃。 */
    private boolean backendReady;
    /**
     * 1.12.2/现代协议 Click Window 的“光标物品”字段（客户端点击前鼠标上拿着的物品）。
     * 后端会通过 SetSlot(windowId=-1, slot=-1) 下发当前光标物品，这里保留其原始 1.12.2 栈
     * （含 ViaVersion 的物品追踪 NBT），点击时原样回传，现代服才能通过光标一致性校验。
     */
    private com.github.steveice10.mc.protocol.data.game.entity.metadata.ItemStack modernCursorItem;
    private int nextSyntheticActionId = 20000;
    private final java.util.Set<Integer> syntheticActionIds = new java.util.HashSet<>();
    private boolean enchantLapisRequested = false;
    private int closedContainerTopSlots = 0;
    private int closedEnchantWindowId = -1;

    /** 当前打开的容器窗口：1.6.4 客户端只接受 windowId 与当前容器一致的 SetSlot。 */
    private int openWindowId = 0;
    /** 当前容器顶部槽位数量（不含玩家背包 36 格）；用于把 windowId=0 的背包更新换算到当前容器槽位。 */
    private int openWindowContainerSlots = 0;
    /** 当前容器按 1.6.4 编号的窗口类型（2=熔炉，用于属性编号转换）。 */
    private int openWindowType = -1;
    /** 后端同步的各窗口槽位缓存（1.12.2 槽位编号），用于给 1.6.4 双击收集寻找一个空槽位作为落点。 */
    private final Map<Integer, ItemStack[]> modernWindowItemsById = new HashMap<>();


    /** 客户端上报的语言与视距（来自 CLIENT_INFORMATION），缺省回退服务端配置。 */
    private volatile String cachedLocale;
    /** 1.6.x 客户端在登录后才会发 CLIENT_INFORMATION；先缓存系统聊天，拿到语言后按客户端语言翻译再下发。 */
    private final java.util.List<String> pendingLocaleChat = new java.util.ArrayList<>();
    private java.util.concurrent.ScheduledFuture<?> pendingLocaleChatTask;
    private static final java.util.concurrent.ScheduledExecutorService LOCALE_CHAT_SCHEDULER =
            java.util.concurrent.Executors.newSingleThreadScheduledExecutor(r -> {
                final Thread thread = new Thread(r, "LegacyBridge-chat-locale");
                thread.setDaemon(true);
                return thread;
            });
    /** 最近一次 Tab 补全请求的原文，1.4–1.6 回包要按是否以 "/" 开头补前缀。 */
    private String lastTabText = "";
    private int cachedViewDistance = -1;

    /** 是否已经收到过一次正血量；用于过滤 Via 进服时的 health=0 占位包。 */
    private boolean firstHealthPacketSeen;

    /** 阶段3 勘察用：去重记录已到达的现代下行包类名（验收后移除）。 */

    /** UUID → 玩家列表缓存，供 ADD_PLAYER(0x14) 回查用户名。 */
    private final Map<UUID, CachedPlayer> playerCache = new HashMap<>();

    /** 玩家列表缓存条目。 */
    private static final class CachedPlayer {
        private String name;
        private boolean online;
        private int ping;
    }

    public Legacy164Session(Server server, Channel channel) {
        this(server, channel, LegacyProtocol.V1_6_4);
    }

    /**
     * @param protocolVersion 客户端握手协议号；1.5.0–1.5.2(60/61) 复用本会话，
     *                        仅在血量/聊天/能力三个下行包上与 1.6.4 有字段差异。
     */
    /** 后端连接是否已发起：1.3+ 客户端握手后再发 0x01 Login 时不能重复建连。 */
    private boolean backendStarted;

    public Legacy164Session(Server server, Channel channel, int protocolVersion) {
        this.server = server;
        this.channel = channel;
        this.protocolVersion = LegacyProtocol.canonical(protocolVersion);
        this.dialect = LegacyDialect.of(protocolVersion);
        this.protocolState = ProtocolState.HANDSHAKE;
        this.modernClient = new ModernClient164(this, server);
    }

    /** 幂等建连：1.3+ 客户端在 0x02 握手后还会补一个 0x01 Login，不能因此建两条后端连接。 */
    private void connectBackend() {
        if (backendStarted) {
            return;
        }
        backendStarted = true;
        modernClient.connect();
    }

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, Object msg) {
        if (msg instanceof com.github.dirtpowered.betatorelease.legacy164.packet.data.ClientDisconnect164) {
            ctx.close();
            return;
        }
        if (msg instanceof com.github.dirtpowered.betatorelease.legacy164.packet.data.LegacyPing164 ping) {
            respondPing(ping);
            return;
        }
        if (msg instanceof com.github.dirtpowered.betatorelease.legacy164.packet.data.ClientLoginPacket164 login) {
            // 1.0–1.2 没有 0x02 握手，首包就是 0x01 登录请求。
            this.playerName = login.getUsername();
            this.protocolState = ProtocolState.LOGIN;
            Main.LOGGER.debug("[1.6.4] 直连登录: name={} protocol={}",
                    playerName, login.getProtocolVersion());
            connectBackend();
            return;
        }
        if (msg instanceof ClientProtocolPacket164 handshake) {
            this.playerName = handshake.getUsername();
            this.protocolState = ProtocolState.LOGIN;
            Main.LOGGER.debug("[1.6.4] 握手: name={} protocol={} host={}:{}",
                    playerName, handshake.getProtocolVersion(),
                    handshake.getServerHost(), handshake.getServerPort());
            connectBackend();
            return;
        }
        if (msg instanceof ClientKeepAlivePacket164 keepAlive) {
            // 后端心跳由 packetlib ClientListener 自动应答，前端心跳回包不再二次转发后端，
            // 否则 challenge 已被自动应答消费，重复回包会被判无匹配 challenge 踢线。
            return;
        }
        if (msg instanceof ClientChat164 chat) {
            if (!backendReady) return;
            modernClient.sendModernPacket(new ClientChatPacket(chat.getMessage()));
            return;
        }
        if (msg instanceof com.github.dirtpowered.betatorelease.legacy164.packet.data.ClientCommand164 command) {
            if (!backendReady) return;
            // 反编译 1.6.4 客户端 bdi.bA() 确认：死亡界面点 Respawn 发 Packet205ClientCommand(action=1)，
            // 0 是请求统计。此前把 1 当统计丢弃，导致点重生毫无反应。
            if (command.getAction() == 1) {
                modernClient.sendModernPacket(new ClientRequestPacket(ClientRequest.RESPAWN));
            } else if (command.getAction() == 0) {
                modernClient.sendModernPacket(new ClientRequestPacket(ClientRequest.STATS));
            }
            return;
        }
        if (msg instanceof ClientRespawn164) {
            if (!backendReady) return;
            // 0x09 死亡重生（部分客户端走这条而不是 0xCD）。
            modernClient.sendModernPacket(new ClientRequestPacket(ClientRequest.RESPAWN));
            return;
        }
        if (msg instanceof ClientPlayerInput164 input) {
            if (!backendReady) return;
            modernClient.sendModernPacket(new ClientSteerVehiclePacket(input.getSideways(), input.getForward(),
                    input.isJumping(), input.isUnmount()));
            return;
        }
        if (msg instanceof ClientEnchantItem164 enchant) {
            if (!backendReady) return;
            modernClient.sendModernPacket(new ClientEnchantItemPacket(enchant.getWindowId(), enchant.getEnchantment()));
            return;
        }
        if (msg instanceof ClientStatusOnly164 status) {
            if (!backendReady) return;
            modernClient.sendModernPacket(new ClientPlayerMovementPacket(status.isOnGround()));
            return;
        }
        if (msg instanceof ClientPosition164 position) {
            if (!backendReady) return;
            if (isStaleClientY(position.getY())) return;
            if (Boolean.getBoolean("legacybridge.probe")) System.out.println("[CLIPOS] x=" + position.getX() + " y=" + position.getY() + " z=" + position.getZ() + " og=" + position.isOnGround());
            final double serverY = serverYForClientPosition(position.getX(), position.getY(), position.getZ(), position.isOnGround());
            if (updateWindowForServerY(serverY)) {
                sendPacket(new PlayerPositionPacket164(position.getX(), shiftY(serverY), position.getZ(),
                        (float) lastYaw, (float) lastPitch, position.isOnGround()));
            }
            modernClient.sendModernPacket(new ClientPlayerPositionPacket(
                    position.isOnGround(), position.getX(), serverY, position.getZ()));
            return;
        }
        if (msg instanceof ClientRotation164 rotation) {
            if (!backendReady) return;
            this.lastYaw = rotation.getYaw();
            this.lastPitch = rotation.getPitch();
            modernClient.sendModernPacket(new ClientPlayerRotationPacket(
                    rotation.isOnGround(), rotation.getYaw(), rotation.getPitch()));
            return;
        }
        if (msg instanceof ClientPositionRotation164 positionRotation) {
            if (!backendReady) return;
            if (isStaleClientY(positionRotation.getY())) return;
            if (Boolean.getBoolean("legacybridge.probe")) System.out.println("[CLIPOSR] x=" + positionRotation.getX() + " y=" + positionRotation.getY() + " z=" + positionRotation.getZ() + " og=" + positionRotation.isOnGround());
            this.lastYaw = positionRotation.getYaw();
            this.lastPitch = positionRotation.getPitch();
            final double serverY = serverYForClientPosition(positionRotation.getX(), positionRotation.getY(), positionRotation.getZ(), positionRotation.isOnGround());
            if (updateWindowForServerY(serverY)) {
                sendPacket(new PlayerPositionPacket164(positionRotation.getX(), shiftY(serverY),
                        positionRotation.getZ(), positionRotation.getYaw(), positionRotation.getPitch(),
                        positionRotation.isOnGround()));
            }
            modernClient.sendModernPacket(new ClientPlayerPositionRotationPacket(
                    positionRotation.isOnGround(), positionRotation.getX(), serverY,
                    positionRotation.getZ(), positionRotation.getYaw(), positionRotation.getPitch()));
            return;
        }
        if (msg instanceof ClientHeldItem164 heldItem) {
            if (!backendReady) return;
            modernClient.sendModernPacket(new ClientPlayerChangeHeldItemPacket(heldItem.getSlot()));
            return;
        }
        if (msg instanceof ClientPlayerAction164 action) {
            if (!backendReady) return;
            final PlayerAction modern;
            switch (action.getStatus()) {
                case 0: modern = PlayerAction.START_DIGGING; break;
                case 1: modern = PlayerAction.CANCEL_DIGGING; break;
                case 2: modern = PlayerAction.FINISH_DIGGING; break;
                case 3: modern = PlayerAction.DROP_ITEM; break;
                case 4: modern = PlayerAction.DROP_ITEM_STACK; break;
                case 5: modern = PlayerAction.RELEASE_USE_ITEM; break;
                default: return;
            }
            final Position pos = new Position(action.getX(), unshiftBlockY(action.getY()), action.getZ());
            final BlockFace face = action.getFace() >= 0 && action.getFace() < BlockFace.values().length
                    ? BlockFace.values()[action.getFace()] : BlockFace.UP;
            modernClient.sendModernPacket(new ClientPlayerActionPacket(modern, pos, face));
            return;
        }
        if (msg instanceof ClientUseItem164 useItem) {
            if (!backendReady) return;
            // 1.6.4 右键空气 = 使用手持物品（吃食物、喝药、拉弓、投掷等）。
            modernClient.sendModernPacket(new com.github.steveice10.mc.protocol.packet.ingame.client.player.ClientPlayerUseItemPacket(
                    com.github.steveice10.mc.protocol.data.game.entity.player.Hand.MAIN_HAND));
            return;
        }
        if (msg instanceof ClientUseItemOn164 use) {
            if (!backendReady) return;
            // 1.6.4 右键空气使用手持物品时，客户端实际发 0x0F，坐标为 -1/-1/-1、面 -1，
            // 并非 0x08；必须转为现代 UseItem，否则食物/药水/弓全部无反应。
            if (use.getX() == -1 && use.getZ() == -1 && (use.getFace() == 255 || use.getFace() == -1)) {
                modernClient.sendModernPacket(new com.github.steveice10.mc.protocol.packet.ingame.client.player.ClientPlayerUseItemPacket(
                        com.github.steveice10.mc.protocol.data.game.entity.player.Hand.MAIN_HAND));
                return;
            }
            final Position pos = new Position(use.getX(), unshiftBlockY(use.getY()), use.getZ());
            final BlockFace face = use.getFace() >= 0 && use.getFace() < BlockFace.values().length
                    ? BlockFace.values()[use.getFace()] : BlockFace.UP;
            modernClient.sendModernPacket(new ClientPlayerPlaceBlockPacket(pos, face, Hand.MAIN_HAND,
                    use.getCursorX(), use.getCursorY(), use.getCursorZ()));
            return;
        }
        if (msg instanceof ClientSwing164 swing) {
            if (!backendReady) return;
            if (swing.getAction() == 1) {
                modernClient.sendModernPacket(new ClientPlayerSwingArmPacket(Hand.MAIN_HAND));
            }
            return;
        }
        if (msg instanceof com.github.dirtpowered.betatorelease.legacy164.packet.data.ClientTabComplete164 tab) {
            this.lastTabText = tab.getText() == null ? "" : tab.getText();
            if (!backendReady) return;
            modernClient.sendModernPacket(new com.github.steveice10.mc.protocol.packet.ingame.client.ClientTabCompletePacket(this.lastTabText, false));
            return;
        }
        if (msg instanceof ClientInformation164 information) {
            final String previousLocale = this.cachedLocale;
            this.cachedLocale = information.getLocale();
            Main.LOGGER.debug("[1.6.4] ClientInformation locale={} view={} chat={} colors={}", information.getLocale(), information.getViewDistance(), information.getChatFlags(), information.isChatColors());
            this.cachedViewDistance = information.getViewDistance();
            if (previousLocale == null || previousLocale.isEmpty()
                    || previousLocale.equalsIgnoreCase(information.getLocale())) {
                // 客户端语言首次到达：把登录阶段缓存的系统消息按客户端语言补发。
                this.channel.eventLoop().execute(this::flushPendingLocaleChat);
            }
            if (backendReady) {
                final ChatVisibility visibility = information.getChatFlags() == 1 ? ChatVisibility.SYSTEM
                        : information.getChatFlags() >= 2 ? ChatVisibility.HIDDEN : ChatVisibility.FULL;
                modernClient.sendModernPacket(new ClientSettingsPacket(information.getLocale(),
                        Math.max(2, information.getViewDistance()), visibility, information.isChatColors(),
                        SkinPart.values(), Hand.MAIN_HAND));
            }
            if (previousLocale == null || !previousLocale.equals(information.getLocale())) {
                refreshNameTags();
            }
            return;
        }
        if (msg instanceof ClientInteract164 interact) {
            if (!backendReady) return;
            // 1.6.4：0=右键交互，1=攻击，2=右键交互（线上只有 9 字节，不带光标坐标；与 1.7+ 相反）。
            final InteractAction action = interact.getAction() == 1 ? InteractAction.ATTACK : InteractAction.INTERACT;
            modernClient.sendModernPacket(new ClientPlayerInteractEntityPacket(interact.getTarget(), action,
                    0F, 0F, 0F, Hand.MAIN_HAND));
            return;
        }
        if (msg instanceof ClientPlayerCommand164 command) {
            if (!backendReady) return;
            // 1.6.4 的 EntityAction 动作号和 1.12.2 枚举顺序不同（已反编 1.6.4 客户端 fc 包及发送点核对）：
            //   1 开始潜行、2 停止潜行、3 离开床、4 开始疾跑、5 停止疾跑、
            //   6 开始蓄力跳跃（骑乘）、7 停止蓄力跳跃。
            // 旧代码直接 PlayerState.values()[action] 会整体错一位，潜行/疾跑/下马床全部翻车。
            final PlayerState state;
            switch (command.getAction()) {
                case 1: state = PlayerState.START_SNEAKING; break;
                case 2: state = PlayerState.STOP_SNEAKING; break;
                case 3: state = PlayerState.LEAVE_BED; break;
                case 4: state = PlayerState.START_SPRINTING; break;
                case 5: state = PlayerState.STOP_SPRINTING; break;
                case 6: state = PlayerState.START_HORSE_JUMP; break;
                case 7: state = PlayerState.STOP_HORSE_JUMP; break;
                default: return;
            }
            modernClient.sendModernPacket(new ClientPlayerStatePacket(this.entityId,
                    state, command.getJumpBoost()));
            return;
        }
        if (msg instanceof ClientContainerClose164 close) {
            if (!backendReady) return;
            if (close.getWindowId() == this.openWindowId) {
                final int closingId = this.openWindowId;
                if (hiddenModernSlot(this.openWindowType) >= 0) {
                    // 即使隐藏槽已被消耗为空也要记住旧窗口 ID：
                    // 服务端对附魔/酿造的消耗结果（含玩家背包变化）常在 CloseWindow 之后才回传，
                    // 需要换算成玩家自身窗口 windowId=0 的 SetSlot 补发，客户端背包才会立刻同步。
                    returnHiddenSupplyItem();
                    this.closedEnchantWindowId = closingId;
                    this.closedContainerTopSlots = this.openWindowType == 4 ? 2 : 5;
                }
                this.enchantLapisRequested = false;
                this.openWindowId = 0;
                this.openWindowContainerSlots = 0;
                this.openWindowType = -1;
                this.modernCursorItem = null;
            }
            modernClient.sendModernPacket(new ClientCloseWindowPacket(close.getWindowId()));
            return;
        }
        if (msg instanceof ClientWindowClick164 click) {
            if (!backendReady) return;
            // 1.6.4 Click Window 的 mode 语义（已由 1.6.4 客户端/uy.Container 反编译核对）：
            //   0 普通点击（button 0 左 / 1 右；slot=-999 也是这里，左丢整叠/右丢一个）
            //   1 Shift 点击（button 0 左 / 1 右）
            //   2 数字键交换（button = 热键栏 0..8）
            //   3 创造模式取方块（Pick Block 克隆）
            //   4 丢弃键（button 0 丢一个 / 1 丢整叠）
            //   5 拖拽分堆（button 低 2 位=阶段 0 开始/1 加入/2 结束，高 2 位=0 左键/1 右键）
            //   6 双击收集（FILL_STACK）
            final int mode = click.getMode();
            final int button = click.getButton();
            WindowAction action = null;
            Object param = null;
            switch (mode) {
                case 0:
                    action = WindowAction.CLICK_ITEM;
                    param = button == 1 ? ClickItemParam.RIGHT_CLICK : ClickItemParam.LEFT_CLICK;
                    break;
                case 1:
                    action = WindowAction.SHIFT_CLICK_ITEM;
                    param = button == 1 ? ShiftClickItemParam.RIGHT_CLICK : ShiftClickItemParam.LEFT_CLICK;
                    break;
                case 2:
                    if (button >= 0 && button < MoveToHotbarParam.values().length) {
                        action = WindowAction.MOVE_TO_HOTBAR_SLOT;
                        param = MoveToHotbarParam.values()[button];
                    }
                    break;
                case 3:
                    action = WindowAction.CREATIVE_GRAB_MAX_STACK;
                    param = CreativeGrabParam.GRAB;
                    break;
                case 4:
                    action = WindowAction.DROP_ITEM;
                    param = button == 0 ? DropItemParam.DROP_FROM_SELECTED : DropItemParam.DROP_SELECTED_STACK;
                    break;
                case 5: {
                    final int phase = button & 3;          // 0 begin / 1 add / 2 end
                    final int dragButton = (button >> 2) & 3; // 0 left / 1 right
                    if (phase <= 2 && dragButton <= 1) {
                        action = WindowAction.SPREAD_ITEM;
                        param = SpreadItemParam.values()[dragButton * 3 + phase];
                    }
                    break;
                }
                case 6:
                    action = WindowAction.FILL_STACK;
                    param = FillStackParam.FILL;
                    break;
                default:
                    break;
            }
            if (action == null) return;
            // 注意：1.6.4 包里的 clickedItem 是“点击前槽位里的物品”校验令牌，不是光标物品。
            // 现代协议这一栏是光标物品，必须使用后端下发的光标栈（保留完整 NBT），否则现代服判定不一致而回滚。
            final com.github.steveice10.mc.protocol.data.game.entity.metadata.ItemStack item = modernCursorItem;
            int slot = toModernWindowSlot(click.getSlot());
            if (mode == 6) {
                // 1.21.5+（Paper 26.x）的 PICKUP_ALL 只会从“空槽/不可拿取槽”触发；
                // 原样点在有物品的槽位时服务端会直接忽略双击收集。这里改点一个空槽位：
                // 服务端仍会遍历整个容器把所有与光标相同的物品收进光标，结果与 1.6.4 客户端本地预测一致。
                final ItemStack[] items = modernWindowItemsById.get(click.getWindowId());
                if (items != null && (slot < 0 || slot >= items.length || items[slot] != null)) {
                    int empty = -1;
                    for (int i = 0; i < items.length; i++) {
                        if (isHiddenModernSlot(this.openWindowType, i)) {
                            continue; // 1.6.4 不存在的隐藏槽位（附魔台青金石/酿造台燃料）
                        }
                        if (items[i] == null || items[i].getAmount() <= 0) { empty = i; break; }
                    }
                    if (empty >= 0) slot = empty;
                }
            }
            modernClient.sendModernPacket(new ClientWindowActionPacket(click.getWindowId(), click.getActionId(),
                    slot, item, action, (com.github.steveice10.mc.protocol.data.game.window.WindowActionParam) param));
            return;
        }
        if (msg instanceof ClientConfirmTransaction164 confirm) {
            if (!backendReady) return;
            modernClient.sendModernPacket(new ClientConfirmTransactionPacket(confirm.getWindowId(),
                    confirm.getActionId(), confirm.isAccepted()));
            return;
        }
        if (msg instanceof ClientCreativeSlot164 creative) {
            if (!backendReady) return;
            final ItemStack164 raw = creative.getItem();
            final com.github.steveice10.mc.protocol.data.game.entity.metadata.ItemStack item =
                    raw == null || raw.getId() < 0 ? null
                            : new com.github.steveice10.mc.protocol.data.game.entity.metadata.ItemStack(
                                    raw.getId(), raw.getCount(), raw.getDamage());
            modernClient.sendModernPacket(new ClientCreativeInventoryActionPacket(creative.getSlot(), item));
            return;
        }
        if (msg instanceof ClientSignUpdate164 sign) {
            if (!backendReady) return;
            modernClient.sendModernPacket(new ClientUpdateSignPacket(
                    new Position(sign.getX(), sign.getY() - worldShift, sign.getZ()), sign.getLines()));
            return;
        }
        if (msg instanceof ClientAbilities164 abilities) {
            if (!backendReady) return;
            modernClient.sendModernPacket(new ClientPlayerAbilitiesPacket(
                    (abilities.getFlags() & 0x01) != 0, (abilities.getFlags() & 0x04) != 0,
                    (abilities.getFlags() & 0x02) != 0, (abilities.getFlags() & 0x08) != 0,
                    abilities.getFlySpeed(), abilities.getWalkSpeed()));
            return;
        }
        if (msg instanceof ClientPluginMessage164 plugin) {
            if (!backendReady) return;
            String channel = plugin.getChannel();
            byte[] payload = plugin.getData();
            if ("MC|Brand".equals(channel)) {
                channel = "minecraft:brand";
                // 1.6.4 的 MC|Brand 是裸 UTF-8；1.13+ 的 minecraft:brand 负载是
                // “VarInt 长度 + UTF-8”字符串。原样转发会被现代服判为
                // Invalid custom payload payload! 并踢出。
                payload = brandPayload(payload);
            } else if ("MC|ItemName".equals(channel)) {
                // 1.6.4 铁砧改名包是裸 UTF-8 字节；1.12.2 的 MC|ItemName 负载带 VarInt 长度前缀。
                // 不补前缀时 ViaProxy 会把以字符字节当长度的畸形串转成 rename_item，Paper 解码失败直接踢人。
                payload = prefixedUtf8Payload(payload, 50);
            }
            modernClient.sendModernPacket(new ClientPluginMessagePacket(channel, payload));
            return;
        }

        // 未识别的 1.6.4 原生包静默丢弃，避免控制台逐包刷屏。
    }

    /**
     * 后端现代包入口，按类型翻译为 1.6.4 下行包。未覆盖的包记录待阶段 3 补翻译。
     */
    public void handleModernPacket(Packet packet) {
        if (packet instanceof ServerJoinGamePacket joinGame) {
            onJoinGame(joinGame);
            return;
        }
        if (packet instanceof ServerChunkDataPacket chunk) {
            onChunk(chunk);
            return;
        }
        if (packet instanceof com.github.steveice10.mc.protocol.packet.ingame.server.world.ServerUnloadChunkPacket unload) {
            final long key = chunkKey(unload.getX(), unload.getZ());
            this.chunkCache.remove(key);
            this.loadedChunks.remove(key);
            this.tileCache.entrySet().removeIf(e -> (e.getKey().x() >> 4) == unload.getX()
                    && (e.getKey().z() >> 4) == unload.getZ());
            if (this.dialect.preChunkRequired()) {
                sendPacket(new PreChunkPacket164(unload.getX(), unload.getZ(), false));
            }
            return;
        }
        if (packet instanceof ServerSpawnPositionPacket spawn) {
            onSpawnPosition(spawn);
            return;
        }
        if (packet instanceof ServerPlayerHealthPacket health) {
            onHealth(health);
            return;
        }
        if (packet instanceof com.github.steveice10.mc.protocol.packet.ingame.server.ServerRespawnPacket respawn) {
            // 后端重生（死亡界面点 Respawn / 换维度）必须回 0x07，否则客户端永远停在死亡界面。
            resetForDimension((byte) respawn.getDimension());
            sendPacket(new RespawnLegacy(this.dialect.respawnKind(), (byte) respawn.getDimension(),
                    (byte) respawn.getDifficulty().ordinal(), (byte) respawn.getGameMode().ordinal(),
                    (short) 128, respawn.getWorldType().name().toLowerCase()));
            return;
        }
        if (packet instanceof ServerPlayerPositionRotationPacket position) {
            onPosition(position);
            return;
        }
        if (packet instanceof ServerUpdateTimePacket time) {
            onTime(time);
            return;
        }
        if (packet instanceof ServerKeepAlivePacket keepAlive) {
            onKeepAlive(keepAlive);
            return;
        }
        if (packet instanceof ServerChatPacket chat) {
            onChat(chat);
            return;
        }
        if (packet instanceof com.github.steveice10.mc.protocol.packet.ingame.server.ServerTitlePacket title) {
            onTitle(title);
            return;
        }
        if (packet instanceof ServerWindowItemsPacket windowItems) {
            onWindowItems(windowItems);
            return;
        }
        if (packet instanceof ServerSetSlotPacket setSlot) {
            onSetSlot(setSlot);
            return;
        }
        if (packet instanceof ServerSpawnMobPacket spawnMob) {
            onSpawnMob(spawnMob);
            return;
        }
        if (packet instanceof ServerSpawnObjectPacket spawnObject) {
            onSpawnObject(spawnObject);
            return;
        }
        if (packet instanceof ServerEntityTeleportPacket teleport) {
            onEntityTeleport(teleport);
            return;
        }
        if (packet instanceof ServerEntityPositionPacket movePos) {
            onEntityPosition(movePos);
            return;
        }
        if (packet instanceof ServerEntityPositionRotationPacket movePosRot) {
            onEntityPositionRotation(movePosRot);
            return;
        }
        if (packet instanceof ServerEntityRotationPacket moveRot) {
            onEntityRotation(moveRot);
            return;
        }
        if (packet instanceof ServerEntityDestroyPacket destroy) {
            onEntityDestroy(destroy);
            return;
        }
        if (packet instanceof ServerEntityVelocityPacket velocity) {
            onEntityVelocity(velocity);
            return;
        }
        if (packet instanceof ServerEntityHeadLookPacket headLook) {
            onEntityHeadLook(headLook);
            return;
        }
        if (packet instanceof ServerEntityEquipmentPacket equipment) {
            onEntityEquipment(equipment);
            return;
        }
        if (packet instanceof ServerPlayerSetExperiencePacket experience) {
            onSetExperience(experience);
            return;
        }
        if (packet instanceof ServerPlayerAbilitiesPacket abilities) {
            onAbilities(abilities);
            return;
        }
        if (packet instanceof ServerPlayerListEntryPacket playerInfo) {
            onPlayerListEntry(playerInfo);
            return;
        }
        if (packet instanceof ServerSpawnPlayerPacket spawnPlayer) {
            onSpawnPlayer(spawnPlayer);
            return;
        }
        if (packet instanceof ServerBlockChangePacket blockChange) {
            onBlockChange(blockChange);
            return;
        }
        if (packet instanceof ServerMultiBlockChangePacket multiBlockChange) {
            onMultiBlockChange(multiBlockChange);
            return;
        }
        if (packet instanceof com.github.steveice10.mc.protocol.packet.ingame.server.world.ServerBlockBreakAnimPacket breakAnim) {
            onBlockBreakAnim(breakAnim);
            return;
        }
        if (packet instanceof com.github.steveice10.mc.protocol.packet.ingame.server.world.ServerBlockValuePacket blockValue) {
            onBlockValue(blockValue);
            return;
        }
        if (packet instanceof com.github.steveice10.mc.protocol.packet.ingame.server.world.ServerPlaySoundPacket playSound) {
            onPlaySound(playSound);
            return;
        }
        if (packet instanceof com.github.steveice10.mc.protocol.packet.ingame.server.world.ServerPlayBuiltinSoundPacket builtinSound) {
            onBuiltinSound(builtinSound);
            return;
        }
        if (packet instanceof ServerEntityMetadataPacket metadata) {
            onEntityMetadata(metadata);
            return;
        }
        if (packet instanceof ServerEntityPropertiesPacket properties) {
            onEntityProperties(properties);
            return;
        }
        if (packet instanceof ServerPlayerChangeHeldItemPacket heldItem) {
            onServerHeldItem(heldItem);
            return;
        }
        if (packet instanceof com.github.steveice10.mc.protocol.packet.ingame.server.window.ServerOpenWindowPacket openWindow) {
            modernCursorItem = null;
            this.closedEnchantWindowId = -1;
            this.closedContainerTopSlots = 0;
            this.enchantLapisRequested = false;
            this.openWindowId = openWindow.getWindowId();
            // 1.12.2 的 slotCount 对容器是顶部槽位数（箱子 27、熔炉 3 等），不含玩家背包。
            this.openWindowContainerSlots = Math.max(0, openWindow.getSlots());
            this.openWindowType = com.github.dirtpowered.betatorelease.legacy164.packet.data.OpenWindowLegacy
                    .legacyWindowType(openWindow.getType().ordinal(), this.dialect.protocolVersion());
            sendPacket(new com.github.dirtpowered.betatorelease.legacy164.packet.data.OpenWindowLegacy(
                    this.dialect.protocolVersion(), openWindow.getWindowId(),
                    openWindow.getType().ordinal(), openWindow.getName(), openWindow.getSlots(),
                    openWindow.getOwnerEntityId()));
            return;
        }
        if (packet instanceof com.github.steveice10.mc.protocol.packet.ingame.server.window.ServerCloseWindowPacket closeWindow) {
            modernCursorItem = null;
            if (closeWindow.getWindowId() == this.openWindowId) {
                this.openWindowId = 0;
                this.openWindowContainerSlots = 0;
                this.openWindowType = -1;
            }
            sendPacket(new com.github.dirtpowered.betatorelease.legacy164.packet.data.CloseWindow164(closeWindow.getWindowId()));
            return;
        }
        if (packet instanceof ServerEntityStatusPacket status) {
            final int legacyStatus = mapEntityStatus(status.getStatus(), this.dialect.protocolVersion());
            if (legacyStatus >= 0) {
                sendPacket(new com.github.dirtpowered.betatorelease.legacy164.packet.data.EntityStatus164(
                        status.getEntityId(), (byte) legacyStatus));
            }
            return;
        }
        if (packet instanceof com.github.steveice10.mc.protocol.packet.ingame.server.entity.ServerEntityAnimationPacket anim) {
            // 1.12 Animation 枚举序号与 1.6.4 dj.b 动作号不同：
            // SWING_ARM(0)→1, DAMAGE(1)→2, LEAVE_BED(2)→3, EAT_FOOD(3)→4,
            // CRITICAL_HIT(4)→6, ENCHANTMENT_CRITICAL_HIT(5)→7。
            final int legacyAction = switch (anim.getAnimation()) {
                case SWING_ARM -> 1;
                case DAMAGE -> 2;
                case LEAVE_BED -> 3;
                case EAT_FOOD -> 4;
                case CRITICAL_HIT -> 6;
                case ENCHANTMENT_CRITICAL_HIT -> 7;
            };
            final TrackedEntity animTracked = trackedEntities.get(anim.getEntityId());
            if (animTracked != null) {
                // dj 客户端对动作 1 强转 EntityLivingBase，对动作 3 强转 EntityPlayer。
                if (legacyAction == 1 && animTracked.kind != TrackedEntity.MOB
                        && animTracked.kind != TrackedEntity.PLAYER) {
                    return;
                }
                if (legacyAction == 3 && animTracked.kind != TrackedEntity.PLAYER) {
                    return;
                }
            }
            sendPacket(new com.github.dirtpowered.betatorelease.legacy164.packet.data.Animate164(
                    anim.getEntityId(), legacyAction));
            return;
        }
        if (packet instanceof com.github.steveice10.mc.protocol.packet.ingame.server.entity.ServerEntityCollectItemPacket collect) {
            int collectorId = collect.getCollectorEntityId();
            final TrackedEntity collectorTracked = trackedEntities.get(collectorId);
            if (collectorTracked != null && collectorTracked.kind != TrackedEntity.MOB
                    && collectorTracked.kind != TrackedEntity.PLAYER) {
                // 1.6.4 ga 客户端无条件把 collector 强转为 EntityLivingBase，非活体会 CCE 崩端。
                collectorId = this.entityId;
            }
            sendPacket(new com.github.dirtpowered.betatorelease.legacy164.packet.data.CollectItem164(
                    collect.getCollectedEntityId(), collectorId));
            return;
        }
        if (packet instanceof com.github.steveice10.mc.protocol.packet.ingame.server.entity.spawn.ServerSpawnExpOrbPacket orb) {
            onSpawnExpOrb(orb);
            return;
        }
        if (packet instanceof com.github.steveice10.mc.protocol.packet.ingame.server.entity.ServerEntityAttachPacket attach) {
            if (!isHiddenTracked(attach.getEntityId())) {
                sendPacket(new com.github.dirtpowered.betatorelease.legacy164.packet.data.AttachEntity164(
                        attach.getEntityId(), attach.getAttachedToId(), this.dialect.protocolVersion() >= 73, true));
            }
            return;
        }
        if (packet instanceof com.github.steveice10.mc.protocol.packet.ingame.server.entity.ServerEntityEffectPacket effect) {
            if (isHiddenTracked(effect.getEntityId()) || !canReceiveLivingPacket(effect.getEntityId())) {
                return;
            }
            final int effectId = legacyEffectId(effect.getEffect());
            if (effectId > 0) {
                sendPacket(new com.github.dirtpowered.betatorelease.legacy164.packet.data.EntityEffect164(
                        effect.getEntityId(), effectId, effect.getAmplifier(),
                        Math.min(effect.getDuration(), Short.MAX_VALUE)));
            }
            return;
        }
        if (packet instanceof com.github.steveice10.mc.protocol.packet.ingame.server.entity.ServerEntityRemoveEffectPacket removeEffect) {
            if (isHiddenTracked(removeEffect.getEntityId()) || !canReceiveLivingPacket(removeEffect.getEntityId())) {
                return;
            }
            final int effectId = legacyEffectId(removeEffect.getEffect());
            if (effectId > 0) {
                sendPacket(new com.github.dirtpowered.betatorelease.legacy164.packet.data.RemoveEntityEffect164(
                        removeEffect.getEntityId(), effectId));
            }
            return;
        }
        if (packet instanceof com.github.steveice10.mc.protocol.packet.ingame.server.world.ServerExplosionPacket explosion) {
            final java.util.List<int[]> blocks = new java.util.ArrayList<>();
            for (com.github.steveice10.mc.protocol.data.game.world.block.ExplodedBlockRecord record : explosion.getExploded()) {
                if (!inWindow(record.getY())) {
                    continue;
                }
                blocks.add(new int[]{record.getX(), shiftY(record.getY()), record.getZ()});
            }
            // 客户端 ee.a(DataInput) 用 (int)中心double 加回相对 byte 得到绝对块坐标；
            // 中心 Y 必须先按客户端同样的截断方式取整再加窗口偏移，保证与块坐标的整数语义一致。
            final double sentY = (double) ((int) explosion.getY()) + (double) shiftY(0);
            sendPacket(new com.github.dirtpowered.betatorelease.legacy164.packet.data.Explosion164(
                    explosion.getX(), sentY, explosion.getZ(), explosion.getRadius(), blocks,
                    explosion.getPushX(), explosion.getPushY(), explosion.getPushZ(),
                    this.dialect.protocolVersion() >= 39));
            return;
        }
        if (packet instanceof com.github.steveice10.mc.protocol.packet.ingame.server.world.ServerPlayEffectPacket playEffect) {
            final int eventId = legacyWorldEventId(playEffect.getEffect());
            if (eventId >= 0) {
                final com.github.steveice10.mc.protocol.data.game.entity.metadata.Position pos = playEffect.getPosition();
                if (inWindow(pos.getY()) || (pos.getX() == 0 && pos.getY() == 0 && pos.getZ() == 0)) {
                    sendPacket(new com.github.dirtpowered.betatorelease.legacy164.packet.data.LevelEvent164(
                            eventId, pos.getX(), shiftY(pos.getY()), pos.getZ(), legacyWorldEventData(playEffect.getData()),
                            this.dialect.worldEventTrailingBoolean()));
                }
            }
            return;
        }
        if (packet instanceof com.github.steveice10.mc.protocol.packet.ingame.server.world.ServerSpawnParticlePacket particles) {
            final String particle = legacyParticleName(particles.getParticle());
            if (particle != null && inWindow(particles.getY())) {
                sendPacket(new com.github.dirtpowered.betatorelease.legacy164.packet.data.Particle164(
                        particle, particles.getX(), (float) shiftY(particles.getY()), particles.getZ(),
                        particles.getOffsetX(), particles.getOffsetY(), particles.getOffsetZ(),
                        particles.getVelocityOffset(), particles.getAmount()));
            }
            return;
        }
        if (packet instanceof com.github.steveice10.mc.protocol.packet.ingame.server.world.ServerNotifyClientPacket notify) {
            final int reason = legacyNotificationId(notify.getNotification());
            if (reason >= 0) {
                final int value = reason == 3 ? legacyNotificationValue(notify.getValue()) : 0;
                sendPacket(new com.github.dirtpowered.betatorelease.legacy164.packet.data.GameEvent164(reason, value));
            }
            return;
        }
        if (packet instanceof com.github.steveice10.mc.protocol.packet.ingame.server.entity.spawn.ServerSpawnGlobalEntityPacket global) {
            onSpawnGlobal(global);
            return;
        }
        if (packet instanceof ServerDisconnectPacket disconnect) {
            String text = disconnect.getReason() == null ? "Disconnected"
                    : disconnect.getReason().getFullText();
            if (this.dialect.jsonChat()) {
                String escaped = escapeLegacyJson(text);
                // 1.6.x 客户端 readString(256)；保证整个 JSON 不超过 256 字符，避免截断后 JSON 损坏。
                while (text.length() > 0 && escaped.length() + 11 > 256) {
                    text = text.substring(0, text.length() - 1);
                    escaped = escapeLegacyJson(text);
                }
                text = "{\"text\":\"" + escaped + "\"}";
            } else if (text.length() > 256) {
                text = text.substring(0, 256);
            }
            sendPacket(new com.github.dirtpowered.betatorelease.legacy164.packet.data.DisconnectPacket164(text));
            return;
        }
        if (packet instanceof ServerEntitySetPassengersPacket passengers) {
            for (int passenger : passengers.getPassengerIds()) {
                sendPacket(new com.github.dirtpowered.betatorelease.legacy164.packet.data.AttachEntity164(
                        passenger, passengers.getEntityId(), this.dialect.protocolVersion() >= 73, false));
            }
            return;
        }
        if (packet instanceof com.github.steveice10.mc.protocol.packet.ingame.server.window.ServerWindowPropertyPacket property) {
            int propertyId = property.getRawProperty();
            if (property.getWindowId() == this.openWindowId && this.openWindowType == 5) {
                // 1.6.4 酿造台只读属性 0（BrewTime，400→0 倒数）；现代燃料属性等直接丢弃。
                if (propertyId != 0) {
                    return;
                }
            }
            if (property.getWindowId() == this.openWindowId && this.openWindowType == 2) {
                // 1.12.2 熔炉属性：0=剩余燃烧时间、1=最大燃烧时间、2=烧炼进度、3=总烧炼时间；
                // 1.6.4 客户端（vp/asg 反编译）：0=烧炼进度、1=剩余燃烧时间、2=最大燃烧时间，
                // 且没有第 4 个属性。原样透传会把 1600 的燃烧时间当成烧炼进度，画出超长进度条。
                final int mapped = switch (propertyId) {
                    case 0 -> 1;
                    case 1 -> 2;
                    case 2 -> 0;
                    default -> -1;
                };
                if (mapped < 0) {
                    return;
                }
                propertyId = mapped;
            }
            sendPacket(new com.github.dirtpowered.betatorelease.legacy164.packet.data.WindowProperty164(
                    property.getWindowId(), propertyId, property.getValue()));
            return;
        }
        if (packet instanceof com.github.steveice10.mc.protocol.packet.ingame.server.window.ServerConfirmTransactionPacket confirm) {
            if (this.syntheticActionIds.remove(confirm.getActionId())) {
                modernClient.sendModernPacket(new ClientConfirmTransactionPacket(confirm.getWindowId(),
                        confirm.getActionId(), true));
                return;
            }
            sendPacket(new com.github.dirtpowered.betatorelease.legacy164.packet.data.ConfirmTransaction164(
                    confirm.getWindowId(), confirm.getActionId(), confirm.getAccepted()));
            return;
        }
        if (packet instanceof com.github.steveice10.mc.protocol.packet.ingame.server.world.ServerOpenTileEntityEditorPacket editor) {
            if (this.dialect.protocolVersion() >= 74) {
                final com.github.steveice10.mc.protocol.data.game.entity.metadata.Position pos = editor.getPosition();
                if (inWindow(pos.getY())) {
                    sendPacket(new com.github.dirtpowered.betatorelease.legacy164.packet.data.OpenSignEditor164(
                            pos.getX(), shiftY(pos.getY()), pos.getZ()));
                }
            }
            return;
        }
        if (packet instanceof com.github.steveice10.mc.protocol.packet.ingame.server.ServerPluginMessagePacket plugin) {
            if ("legacybridge:band".equalsIgnoreCase(plugin.getChannel())
                    && plugin.getData() != null && plugin.getData().length >= 5) {
                // ViaBackwards 1.17->1.16.4 上下翻带通知：老客户端 256 高度窗口从
                // 世界 -64..191 切到 64..319（或切回），现代中间坐标整体平移 delta。
                final byte[] d = plugin.getData();
                final boolean synthetic = d[0] != 0;
                final int delta = ((d[1] & 0xFF) << 24) | ((d[2] & 0xFF) << 16)
                        | ((d[3] & 0xFF) << 8) | (d[4] & 0xFF);
                applyBandShift(delta, synthetic);
                return;
            }
            if ("MC|TrList".equalsIgnoreCase(plugin.getChannel())
                    && this.dialect.protocolVersion() >= 39
                    && plugin.getData() != null && plugin.getData().length >= 5) {
                // 1.3.1+ 村民交易列表走 MC|TrList 自定义负载；1.12.2 带 uses/maxUses 尾字段，
                // 1.6.4 的客户端解析器没有这两个 int，原样透传会让字节流错位、交易界面空白或崩端。
                try {
                    final byte[] legacy = com.github.dirtpowered.betatorelease.legacy164.codec.TraderList164
                            .from112(plugin.getData(), this.dialect.protocolVersion());
                    sendPacket(new com.github.dirtpowered.betatorelease.legacy164.packet.data.PluginMessage164(
                            "MC|TrList", legacy));
                } catch (Exception ex) {
                    if (Main.LOGGER.isDebugEnabled()) {
                        Main.LOGGER.debug("[1.6.4] MC|TrList 转换失败: {}", ex.toString());
                    }
                }
                return;
            }
            final String channel = legacyPluginChannel(plugin.getChannel());
            if (channel != null) {
                sendPacket(new com.github.dirtpowered.betatorelease.legacy164.packet.data.PluginMessage164(
                        channel, plugin.getData()));
            }
            return;
        }
        if (packet instanceof com.github.steveice10.mc.protocol.packet.ingame.server.entity.player.ServerPlayerUseBedPacket bed) {
            final com.github.steveice10.mc.protocol.data.game.entity.metadata.Position pos = bed.getPosition();
            final TrackedEntity bedTracked = trackedEntities.get(bed.getEntityId());
            // 1.6.4 ec 客户端只接受玩家实体，其他 kind 会 (EntityPlayer) 强转失败崩端。
            if (inWindow(pos.getY()) && (bedTracked == null || bedTracked.kind == TrackedEntity.PLAYER)
                    && !isHiddenTracked(bed.getEntityId())) {
                sendPacket(new com.github.dirtpowered.betatorelease.legacy164.packet.data.UseBed164(
                        bed.getEntityId(), pos.getX(), shiftY(pos.getY()), pos.getZ()));
            }
            return;
        }
        if (packet instanceof com.github.steveice10.mc.protocol.packet.ingame.server.entity.spawn.ServerSpawnPaintingPacket painting) {
            onSpawnPainting(painting);
            return;
        }
        if (packet instanceof com.github.steveice10.mc.protocol.packet.ingame.server.world.ServerUpdateTileEntityPacket tile) {
            if (tile.getType() == null) {
                return;
            }
            final Position pos = tile.getPosition();
            final BlockPos key = new BlockPos(pos.getX(), pos.getY(), pos.getZ());
            if ("SIGN".equals(tile.getType().name())) {
                final String[] lines = new String[4];
                for (int i = 0; i < 4; i++) {
                    lines[i] = legacyChatText(tile.getNBT() == null ? null : tile.getNBT().get("Text" + (i + 1)));
                }
                this.tileCache.put(key, TileSnapshot.sign(lines));
                sendOrQueueTile(key);
            } else if (this.dialect.supportsLegacyTileEntityData()
                    && "MOB_SPAWNER".equals(tile.getType().name())) {
                // 1.2.x 的 0x84 不是 NBT：坐标 + action=1 + int 实体数字 id + 两个保留 int。
                // 1.2.5 服务端 dx.d() 里 new vp(x,y,z,1,EntityList.a(EntityId)) 就是这个布局。
                final int spawnerEntity = legacySpawnerEntityId(tile.getNBT());
                if (spawnerEntity > 0) {
                    this.tileCache.put(key, TileSnapshot.spawner(spawnerEntity));
                    sendOrQueueTile(key);
                }
            } else if (this.dialect.supportsBlockEntityData()) {
                // 1.6.4 的方块实体原始 NBT：刷怪笼/信标/头颅/花盆/旗帜/结构块等走这条。
                // 现代 NBT 里的 id 是 "minecraft:xxx"，老客户端按 "Chest"/"Beacon" 这种短名找
                // TileEntity 类，这里统一改写，避免客户端认不出实体类型直接忽略。
                this.tileCache.put(key, TileSnapshot.tile164(tile.getNBT(), tile.getType()));
                sendOrQueueTile(key);
            }
            return;
        }
        if (packet instanceof com.github.steveice10.mc.protocol.packet.ingame.server.world.ServerMapDataPacket map) {
            if (this.dialect.protocolVersion() >= 22) {
                sendLegacyMap(map);
            }
            return;
        }
        if (packet instanceof com.github.steveice10.mc.protocol.packet.ingame.server.ServerStatisticsPacket statistics) {
            {
                for (java.util.Map.Entry<com.github.steveice10.mc.protocol.data.game.statistic.Statistic, Integer> entry
                        : statistics.getStatistics().entrySet()) {
                    if (!(entry.getKey() instanceof com.github.steveice10.mc.protocol.data.game.statistic.GenericStatistic)) {
                        continue;
                    }
                    final int id = com.github.dirtpowered.betatorelease.legacy164.packet.data.AwardStats164
                            .legacyId(((com.github.steveice10.mc.protocol.data.game.statistic.GenericStatistic) entry.getKey()).name());
                    if (id >= 0) {
                        sendPacket(new com.github.dirtpowered.betatorelease.legacy164.packet.data.AwardStats164(
                                id, entry.getValue() == null ? 0 : entry.getValue(),
                                this.dialect.protocolVersion() < 73));
                    }
                }
            }
            return;
        }
        if (packet instanceof com.github.steveice10.mc.protocol.packet.ingame.server.ServerTabCompletePacket tab) {
            // 1.12+ 核心返回的候选本身已带 "/"（如 "/help"），再补前缀会变成 "//help"。
            sendPacket(new com.github.dirtpowered.betatorelease.legacy164.packet.data.TabComplete164(
                    tab.getMatches(), false));
            return;
        }
        if (packet instanceof com.github.steveice10.mc.protocol.packet.ingame.server.scoreboard.ServerScoreboardObjectivePacket objective) {
            sendPacket(new com.github.dirtpowered.betatorelease.legacy164.packet.data.Objective164(
                    objective.getName(), objective.getAction().ordinal(), objective.getDisplayName()));
            return;
        }
        if (packet instanceof com.github.steveice10.mc.protocol.packet.ingame.server.scoreboard.ServerUpdateScorePacket score) {
            sendPacket(new com.github.dirtpowered.betatorelease.legacy164.packet.data.Score164(
                    score.getEntry(), score.getAction().ordinal(), score.getObjective(), score.getValue()));
            return;
        }
        if (packet instanceof com.github.steveice10.mc.protocol.packet.ingame.server.scoreboard.ServerDisplayScoreboardPacket display) {
            sendPacket(new com.github.dirtpowered.betatorelease.legacy164.packet.data.DisplayScoreboard164(
                    display.getPosition().ordinal(), display.getScoreboardName()));
            return;
        }
        if (packet instanceof com.github.steveice10.mc.protocol.packet.ingame.server.scoreboard.ServerTeamPacket team) {
            sendPacket(new com.github.dirtpowered.betatorelease.legacy164.packet.data.Team164(
                    team.getTeamName(), team.getAction().ordinal(), team.getDisplayName(),
                    team.getPrefix(), team.getSuffix(), team.getFriendlyFire(), team.getPlayers()));
            return;
        }
        // 现代端新增、老客户端无对应物的包（1.8+ 进度/世界边界/解锁配方等）静默跳过。
    }

    private void onJoinGame(ServerJoinGamePacket packet) {
        this.entityId = packet.getEntityId();

        final String levelType = packet.getWorldType() == null
                ? "default" : packet.getWorldType().name().toLowerCase();
        final byte gameMode = (byte) packet.getGameMode().ordinal();
        final byte dimension = (byte) packet.getDimension();
        final byte difficulty = (byte) packet.getDifficulty().ordinal();
        final byte maxPlayers = (byte) Math.max(0, Math.min(Byte.MAX_VALUE, packet.getMaxPlayers()));

        resetForDimension(dimension);
        final LoginLegacy login = new LoginLegacy(this.dialect.loginKind(), entityId, playerName,
                levelType, gameMode, dimension, difficulty, (byte) 128, maxPlayers);
        sendPacket(login);

        // 登录后再补一个 0x07 Respawn：低版本客户端初始血量按 0 处理时会直接弹“You died!”，
        // 而服务端玩家其实是活的、不会发重生包，死亡界面就永久卡住。原版服务器进服/换维度
        // 也是靠这个包清空死亡界面与旧实体。
        sendPacket(new RespawnLegacy(this.dialect.respawnKind(), dimension, difficulty, gameMode,
                (short) 128, levelType));

        this.protocolState = ProtocolState.PLAY;
        this.backendReady = true;
        // 只在收到 JoinGame、协议状态确实进入 GAME 后补 ClientSettings。
        // 之前挂在 LoginSuccess 上的定时线程会在服务器卡顿时把 0x04 发进 LOGIN 状态，
        // 服务端直接抛 "Bad packet id 4" 断线。
        final String locale = cachedLocale == null || cachedLocale.isEmpty() ? "zh_CN" : cachedLocale;
        final int viewDistance = Math.max(2, cachedViewDistance <= 0 ? 8 : cachedViewDistance);
        modernClient.sendModernPacket(new ClientSettingsPacket(locale, viewDistance,
                com.github.steveice10.mc.protocol.data.game.setting.ChatVisibility.FULL, true,
                com.github.steveice10.mc.protocol.data.game.setting.SkinPart.values(),
                com.github.steveice10.mc.protocol.data.game.entity.player.Hand.MAIN_HAND));
        // 通知同机 Bukkit 插件：这名玩家来自旧版客户端。1.9+ 服务端有攻击冷却，
        // 而 b1.7.3–1.6.4 没有冷却，连续点击会被服务端按 0.2 倍伤害结算；
        // 插件收到后在服务端把该玩家的攻击速度属性调高，恢复旧版每次满伤害。
        modernClient.sendModernPacket(new ClientPluginMessagePacket("legacybridge:combat",
                "legacy164".getBytes(java.nio.charset.StandardCharsets.UTF_8)));
        Main.LOGGER.debug("[1.6.4] {} 登录响应已下发, entityId={}", playerName, entityId);
    }

    private void onChunk(ServerChunkDataPacket packet) {
        final Column column = packet.getColumn();
        final int loadedX = column.getX();
        final int loadedZ = column.getZ();
        final long key = chunkKey(loadedX, loadedZ);
        final boolean existed = this.chunkCache.put(key, column) != null;
        // 1.12.2 的区块包尾部带方块实体 NBT（告示牌、刷怪笼、信标等）。
        // 老客户端不读区块里的 NBT，只认单独的 UPDATE_SIGN(0x82) / BLOCK_ENTITY_DATA(0x84)，
        // 所以要在区块下发前把它们从 Column.tileEntities 摘出来缓存，区块到达后再逐项补发。
        indexChunkTiles(column);
        // 已存在的区块第二次覆盖（含窗口滚动后的重发）要把 8 个区段全部写进 primaryBitMask，
        // 空区段显式写空气，客户端才会清掉旧窗口/旧数据残留的方块。
        sendChunkSlice(column, existed);
        markChunkLoaded(loadedX, loadedZ);
    }

    /** 当前客户端世代的方块映射（含 1.5.x 去掉 1.6 新增方块 id 的降级）。 */
    private RemappedBlock remapBlock(int blockId, int blockData) {
        return BlockMappings.getRemappedBlock164(blockId, blockData, this.dialect.protocolVersion());
    }

    /** 按当前 128 格垂直窗口把一个 Column 切片下发。 */
    private void sendChunkSlice(Column column, boolean forceAllSections) {
        final int chunkKind = this.dialect.chunkKind();
        final int firstSection = sourceSectionBase();
        // 只有主世界(维度 0)有天空光。1.2–1.6.1 区块线格式没有 skyLightSent 标志位：
        // 1.4.6+ 客户端按下界/末地维度不消费天空光数组（1.5.2 abw.a、1.6.1 adm.a 已确认），
        // 但 1.05 前的 1.2.x/1.3.x/1.4.2–1.4.5 解压体固定读取天空光数组，必须照常写。
        final boolean hasSkylight = chunkKind == 2
                ? this.currentDimension == 0
                : chunkKind == 5
                ? (this.dialect.protocolVersion() < 51 || this.currentDimension == 0)
                : true;
        if (chunkKind == 5) {
            // 1.3.2 cn.java、1.5.2 dt/abw.java、1.6.1 ei.java 反编译确认解压体均为
            // 分组布局（blocks→meta→blockLight→skyLight→[add]→biome），不是按区段交错。
            this.channel.write(new LevelChunk13Packet(ChunkSerializer164.serialize13(column,
                    false, false, firstSection, forceAllSections, hasSkylight,
                    this.dialect.protocolVersion()), false));
            this.channel.flush();
            return;
        }
        if (chunkKind == 3) {
            // b1.8–1.1：整块格式，先发 PreChunk 再发 17 字节头的区块包。
            final ChunkSerializer164.OldChunk old = ChunkSerializer164.serializeWhole(column, firstSection, this.dialect.protocolVersion());
            this.channel.write(new PreChunkPacket164(old.chunkX(), old.chunkZ(), true));
            this.channel.write(new LevelChunkOld164(old));
            this.channel.flush();
            return;
        }
        final ChunkSerializer164.SerializedChunk chunk =
                ChunkSerializer164.serialize(column, firstSection, forceAllSections,
                        hasSkylight, this.dialect.chunkKind() == 2, this.dialect.protocolVersion());
        // 1.0–1.6.4 的客户端必须先收到 0x32 PreChunk(load=true) 才会把区块登记进
        // ChunkProvider，否则后续 0x33 区块体被直接丢弃（表现为"进图全空"）。
        if (this.dialect.preChunkRequired()) {
            this.channel.write(new PreChunkPacket164(chunk.chunkX(), chunk.chunkZ(), true));
        }
        switch (this.dialect.chunkKind()) {
            case 2 -> this.channel.write(new MapBulkChunk164(List.of(chunk), this.dialect.bulkChunkSkylight()));
            case 4 -> this.channel.write(new LevelChunkSection164(chunk));
            // 1.2.4/1.2.5：压缩长度后还有 4 字节未压缩长度。
            case 1 -> this.channel.write(new LevelChunkPacket164(chunk, true));
            // b1.8/1.0/1.1：13 字节头 + int 压缩长度 + 数据。
            default -> this.channel.write(new LevelChunkPacket164(chunk, false));
        }
        // PreChunk 与区块体合并为一次 flush。
        this.channel.flush();
    }

    /** 从区块包附带的方块实体 NBT 中提取老客户端需要单独补发的告示牌/刷怪笼/信标等。 */
    private void indexChunkTiles(Column column) {
        final com.github.steveice10.opennbt.tag.builtin.CompoundTag[] tiles = column.getTileEntities();
        if (tiles == null || tiles.length == 0) {
            return;
        }
        for (com.github.steveice10.opennbt.tag.builtin.CompoundTag nbt : tiles) {
            if (nbt == null) {
                continue;
            }
            final com.github.steveice10.opennbt.tag.builtin.Tag idTag = nbt.get("id");
            if (!(idTag instanceof com.github.steveice10.opennbt.tag.builtin.StringTag stringId)) {
                continue;
            }
            String id = stringId.getValue();
            if (id == null) {
                continue;
            }
            if (id.startsWith("minecraft:")) {
                id = id.substring(10);
            }
            final com.github.steveice10.opennbt.tag.builtin.Tag xTag = nbt.get("x");
            final com.github.steveice10.opennbt.tag.builtin.Tag yTag = nbt.get("y");
            final com.github.steveice10.opennbt.tag.builtin.Tag zTag = nbt.get("z");
            if (!(xTag instanceof com.github.steveice10.opennbt.tag.builtin.IntTag xv)
                    || !(yTag instanceof com.github.steveice10.opennbt.tag.builtin.IntTag yv)
                    || !(zTag instanceof com.github.steveice10.opennbt.tag.builtin.IntTag zv)) {
                continue;
            }
            final int x = xv.getValue();
            final int y = yv.getValue();
            final int z = zv.getValue();
            if (Math.abs(x - column.getX() * 16) > 16 || Math.abs(z - column.getZ() * 16) > 16) {
                continue; // 坐标异常（有的核心写相对坐标），忽略避免污染其它区块缓存
            }
            final BlockPos key = new BlockPos(x, y, z);
            if ("sign".equals(id)) {
                final String[] lines = new String[4];
                for (int i = 0; i < 4; i++) {
                    lines[i] = legacyChatText(nbt.get("Text" + (i + 1)));
                }
                this.tileCache.put(key, TileSnapshot.sign(lines));
            } else if (this.dialect.supportsLegacyTileEntityData() && "mob_spawner".equals(id)) {
                final int spawnerEntity = legacySpawnerEntityId(nbt);
                if (spawnerEntity > 0) {
                    this.tileCache.put(key, TileSnapshot.spawner(spawnerEntity));
                }
            } else if (this.dialect.supportsBlockEntityData()) {
                final com.github.steveice10.mc.protocol.data.game.world.block.UpdatedTileType type = switch (id) {
                    case "mob_spawner" -> com.github.steveice10.mc.protocol.data.game.world.block.UpdatedTileType.MOB_SPAWNER;
                    case "beacon" -> com.github.steveice10.mc.protocol.data.game.world.block.UpdatedTileType.BEACON;
                    case "skull" -> com.github.steveice10.mc.protocol.data.game.world.block.UpdatedTileType.SKULL;
                    default -> null;
                };
                if (type != null) {
                    this.tileCache.put(key, TileSnapshot.tile164(nbt, type));
                }
            }
        }
    }

    private void onSpawnPosition(ServerSpawnPositionPacket packet) {
        Position position = packet.getPosition();
        sendPacket(new SpawnPositionPacket164(position.getX(), shiftY(position.getY()), position.getZ()));
    }

    private void onHealth(ServerPlayerHealthPacket packet) {
        float health = packet.getHealth();
        if (!this.firstHealthPacketSeen) {
            this.firstHealthPacketSeen = true;
            if (health <= 0.0F) {
                // ViaVersion 在 26.x → 1.12.2 的进服首包里会先给一个 health=0 的占位包，
                // 服务端玩家其实满血。直接下发会让 1.6.4 客户端一进服就弹“You died!”并永久卡住；
                // 但只忽略这第一包，后续真实死亡（health=0）必须原样下发，否则客户端不死。
                return;
            }
        }
        if (this.dialect.healthKind() == 0) {
            // b1.8 – 1.5.2：short 血量（0 = 死亡，20 = 满血）+ short 饱食度，共 8 字节。
            final short legacyHealth = (short) Math.max(0, Math.min(20, Math.round(health)));
            sendPacket(new UpdateHealthPacket152(legacyHealth, (short) packet.getFood()));
            return;
        }
        sendPacket(new UpdateHealthPacket164(
                health, (short) packet.getFood(), packet.getSaturation()));
    }

    private void onPosition(ServerPlayerPositionRotationPacket packet) {
        final double x = packet.getX();
        final double y = packet.getY();
        final double z = packet.getZ();
        final float yaw = packet.getYaw();
        final float pitch = packet.getPitch();
        this.lastYaw = yaw;
        this.lastPitch = pitch;
        updateWindowForServerY(y);
        armPositionGuard(y);

        if (!isLoggedIn()) {
            final Configuration config = server.getConfiguration();
            final String locale = cachedLocale != null && !cachedLocale.isEmpty()
                    ? cachedLocale : config.getLocale().getCode();
            final int viewDistance = cachedViewDistance > 0
                    ? cachedViewDistance : config.getRenderDistance();
            modernClient.sendModernPacket(new ClientSettingsPacket(locale,
                    viewDistance, ChatVisibility.FULL, true, SkinPart.values(), Hand.OFF_HAND));
            modernClient.sendModernPacket(new ClientPlayerChangeHeldItemPacket(0));
        }

        modernClient.sendModernPacket(new ClientPlayerPositionRotationPacket(false, x, y, z, yaw, pitch));
        if (this.skipNextTeleportConfirm) {
            this.skipNextTeleportConfirm = false;
        } else {
            modernClient.sendModernPacket(new ClientTeleportConfirmPacket(packet.getTeleportId()));
        }

        if (Boolean.getBoolean("legacybridge.probe")) {
        }
        sendPacket(new PlayerPositionPacket164(x, shiftY(y), z, yaw, pitch, false));
        setLoggedIn(true);
    }

    private void onTime(ServerUpdateTimePacket packet) {
        long time = packet.getTime();
        if (time < 0) {
            time = time * -1;
        }
        if (this.dialect.timeHasWorldAge()) {
            sendPacket(new SetTimePacket164(packet.getWorldAge(), time));
        } else {
            sendPacket(new SetTimeLegacy(time));
        }
    }

    private void onKeepAlive(ServerKeepAlivePacket packet) {
        // 后端心跳由 packetlib 自动应答；这里仅向前端下发一个心跳包维持老客户端会话。
        sendPacket(new KeepAlivePacket164((int) packet.getPingId()));
    }

    private void onChat(ServerChatPacket packet) {
        if (packet.getType() == MessageType.NOTIFICATION) {
            return; // actionbar 提示条老版本无对应，跳过
        }
        String raw = packet.getRawMessage();
        if (raw == null || raw.isEmpty()) {
            return;
        }
        final String locale = this.cachedLocale;
        if (locale == null || locale.trim().isEmpty()) {
            synchronized (this.pendingLocaleChat) {
                this.pendingLocaleChat.add(raw);
                if (this.pendingLocaleChatTask == null) {
                    // 部分 1.6.x 客户端/第三方客户端可能不发 CLIENT_INFORMATION，超时后用默认语言兜底。
                    this.pendingLocaleChatTask = LOCALE_CHAT_SCHEDULER.schedule(
                            () -> this.channel.eventLoop().execute(this::flushPendingLocaleChat),
                            1200, java.util.concurrent.TimeUnit.MILLISECONDS);
                }
            }
            return;
        }
        deliverChat(raw);
    }

    private void flushPendingLocaleChat() {
        final java.util.List<String> batch;
        synchronized (this.pendingLocaleChat) {
            if (this.pendingLocaleChat.isEmpty()) {
                if (this.pendingLocaleChatTask != null) {
                    this.pendingLocaleChatTask.cancel(false);
                    this.pendingLocaleChatTask = null;
                }
                return;
            }
            batch = new java.util.ArrayList<>(this.pendingLocaleChat);
            this.pendingLocaleChat.clear();
            if (this.pendingLocaleChatTask != null) {
                this.pendingLocaleChatTask.cancel(false);
                this.pendingLocaleChatTask = null;
            }
        }
        for (String raw : batch) {
            deliverChat(raw);
        }
    }

    private void deliverChat(String raw) {
        String legacy = LangStorage.translate(raw, false, effectiveLocale());
        Main.LOGGER.debug("[1.6.4] chat raw={} locale={} -> [{}]", raw, effectiveLocale(), legacy);
        sendLegacyChat(legacy);
    }

    /**
     * 1.6.4 没有原生 Title / Subtitle 包（1.8 才加入 0x45），
     * 服务端 /title 与成就提示降级成聊天栏消息，至少不会完全丢失。
     * ACTION_BAR 不转：它通常高频刷新，转聊天会刷屏。
     */
    private void onTitle(com.github.steveice10.mc.protocol.packet.ingame.server.ServerTitlePacket packet) {
        if (this.server.getConfiguration().isSkipTitleMessages()) {
            return;
        }
        final com.github.steveice10.mc.protocol.data.game.TitleAction action = packet.getAction();
        if (action == null) {
            return;
        }
        final com.github.steveice10.mc.protocol.data.message.Message message;
        switch (action) {
            case TITLE:
                message = packet.getTitle();
                break;
            case SUBTITLE:
                message = packet.getSubtitle();
                break;
            default:
                // TIMES / CLEAR / RESET 没有老版对应；ACTION_BAR 高频，不转聊天。
                return;
        }
        if (message == null) {
            return;
        }
        final String text = message.getFullText();
        if (text == null || text.trim().isEmpty()) {
            return;
        }
        // Message 已经拍平成纯文本，不能再走 LangStorage（它按 JSON 组件解析）。
        sendLegacyChat(text);
    }

    private void sendLegacyChat(String text) {
        if (text == null || text.isEmpty()) {
            return;
        }
        for (String part : LegacyTextWrapper.wrapText(text)) {
            // 1.5.x 聊天是纯文本 + § 颜色码；1.6.4 必须包成 JSON 文本组件。
            sendPacket(isLegacyPre16x() ? new ServerChat152(part) : new ServerChat164(part));
        }
    }

    /** 1.12.2 玩家容器副手槽位；1.6.4 无副手概念，玩家自身窗口（windowId=0）下行时剔除。 */
    private static final int OFFHAND_SLOT = 45;

    private static boolean isLapisLazuli(ItemStack stack) {
        // 1.12.2 物品数字 ID：351（染料）: 4（青金石）
        return stack != null && stack.getAmount() > 0 && stack.getId() == 351 && stack.getData() == 4;
    }

    private static boolean isBlazePowder(ItemStack stack) {
        // 1.12.2 物品数字 ID：377（烈焰粉）
        return stack != null && stack.getAmount() > 0 && stack.getId() == 377;
    }

    private static boolean isHiddenSupplyItem(int windowType, ItemStack stack) {
        if (windowType == 4) return isLapisLazuli(stack);
        if (windowType == 5) return isBlazePowder(stack);
        return false;
    }

    private void sendSyntheticShiftClick(int windowId, int modernSlot, ItemStack stack) {
        int actionId = this.nextSyntheticActionId++;
        if (this.nextSyntheticActionId > 32000) {
            this.nextSyntheticActionId = 20000;
        }
        this.syntheticActionIds.add(actionId);
        modernClient.sendModernPacket(new ClientWindowActionPacket(windowId, actionId, modernSlot, stack,
                com.github.steveice10.mc.protocol.data.game.window.WindowAction.SHIFT_CLICK_ITEM,
                com.github.steveice10.mc.protocol.data.game.window.ShiftClickItemParam.LEFT_CLICK));
    }

    /**
     * 1.6.4 缺失的现代隐藏槽位自动补料：
     * - 附魔台（type 4）：1.12.2 槽位 1 青金石，物品进槽位 0 且隐藏槽为空时自动从背包移入青金石；
     * - 酿造台（type 5）：1.12.2 槽位 4 烈焰粉燃料，原料进槽位 3 且隐藏槽为空时自动从背包移入烈焰粉。
     * 关闭容器前再自动移回背包，避免 1.6.4 玩家无法使用附魔/酿造。
     */
    private void maybeAutoSupplyHiddenItem(int windowId) {
        final int hidden = hiddenModernSlot(this.openWindowType);
        if (this.openWindowId == 0 || hidden < 0 || windowId != this.openWindowId) {
            return;
        }
        final ItemStack[] cached = modernWindowItemsById.get(this.openWindowId);
        if (cached == null || cached.length <= hidden) {
            return;
        }
        final boolean triggerOccupied;
        if (this.openWindowType == 4) {
            triggerOccupied = cached.length > 0 && cached[0] != null && cached[0].getAmount() > 0;
        } else {
            // 酿造台：原料槽 3 有物品，且有至少一个待酿药水瓶（气泡水/药水）才补燃料
            triggerOccupied = cached.length > 3 && cached[3] != null && cached[3].getAmount() > 0
                    && cached.length > 2 && ((cached[0] != null && cached[0].getAmount() > 0)
                    || (cached[1] != null && cached[1].getAmount() > 0)
                    || (cached[2] != null && cached[2].getAmount() > 0));
        }
        if (!triggerOccupied) {
            this.enchantLapisRequested = false;
            return;
        }
        if (cached[hidden] != null && cached[hidden].getAmount() > 0) {
            this.enchantLapisRequested = false;
            return;
        }
        if (this.enchantLapisRequested) {
            return;
        }
        for (int i = hidden + 1; i < cached.length; i++) {
            if (isHiddenSupplyItem(this.openWindowType, cached[i])) {
                this.enchantLapisRequested = true;
                sendSyntheticShiftClick(this.openWindowId, i, cached[i]);
                return;
            }
        }
    }

    private boolean returnHiddenSupplyItem() {
        final int hidden = hiddenModernSlot(this.openWindowType);
        if (this.openWindowId == 0 || hidden < 0) {
            return false;
        }
        final ItemStack[] cached = modernWindowItemsById.get(this.openWindowId);
        if (cached != null && cached.length > hidden && isHiddenSupplyItem(this.openWindowType, cached[hidden])) {
            sendSyntheticShiftClick(this.openWindowId, hidden, cached[hidden]);
            return true;
        }
        return false;
    }

    private void onWindowItems(ServerWindowItemsPacket packet) {
        final ItemStack[] modern = packet.getItems();
        if (packet.getWindowId() == this.closedEnchantWindowId && packet.getWindowId() != this.openWindowId) {
            // 关闭附魔台/酿造台后服务器有时用 WindowItems(旧容器) 回传“隐藏槽物品已移回背包”的最终状态，
            // 把它按玩家背包槽位换算成 windowId=0 的 SetSlot 逐个补发给客户端。
            final int top = this.closedContainerTopSlots > 0 ? this.closedContainerTopSlots : 2;
            for (int i = top; i < modern.length && i < top + 36; i++) {
                final int rel = i - top;
                final int playerSlot = rel < 27 ? rel + 9 : rel - 27 + 36;
                if (playerSlot >= 9 && playerSlot <= 44) {
                    sendPacket(new SetSlot164(0, playerSlot,
                            ItemStackConverter164.to164(modern[i], this.dialect.protocolVersion()), this.dialect));
                }
            }
            return;
        }
        modernWindowItemsById.put(packet.getWindowId(), java.util.Arrays.copyOf(modern, modern.length));
        final boolean playerInventory = packet.getWindowId() == 0;
        if (playerInventory && this.openWindowId != 0 && this.openWindowContainerSlots > 0
                && modern.length >= 45) {
            // 容器打开时后端重发玩家背包（windowId=0）：1.6.4 客户端只认当前容器 windowId，
            // 把它按顶部槽位偏移映射进当前打开容器，顶部槽位沿用打开时缓存的内容。
            final ItemStack[] openCached = modernWindowItemsById.get(this.openWindowId);
            final int total = this.openWindowContainerSlots + 36;
            final ItemStack[] merged = new ItemStack[total];
            if (openCached != null) {
                System.arraycopy(openCached, 0, merged, 0,
                        Math.min(Math.min(openCached.length, this.openWindowContainerSlots), total));
            }
            for (int i = 0; i < 36 && this.openWindowContainerSlots + i < total; i++) {
                merged[this.openWindowContainerSlots + i] = modern[9 + i];
            }
            modernWindowItemsById.put(this.openWindowId, merged);
            final java.util.List<ItemStack164> converted = new java.util.ArrayList<>(total);
            for (int i = 0; i < total; i++) {
                converted.add(ItemStackConverter164.to164(merged[i], this.dialect.protocolVersion()));
            }
            sendPacket(new WindowItems164(this.openWindowId,
                    converted.toArray(new ItemStack164[0]), this.dialect));
            return;
        }
        final java.util.List<ItemStack164> converted = new java.util.ArrayList<>(modern.length);
        for (int i = 0; i < modern.length; i++) {
            if (playerInventory && i == OFFHAND_SLOT) {
                continue;
            }
            if (packet.getWindowId() == this.openWindowId && isHiddenModernSlot(this.openWindowType, i)) {
                // 1.6.4 附魔台/酿造台没有隐藏槽位；原样下发会让客户端容器数组越界崩溃。
                continue;
            }
            converted.add(ItemStackConverter164.to164(modern[i], this.dialect.protocolVersion()));
        }
        sendPacket(new WindowItems164(packet.getWindowId(),
                converted.toArray(new ItemStack164[0]), this.dialect));
        maybeAutoSupplyHiddenItem(packet.getWindowId());
    }

    private void onSetSlot(ServerSetSlotPacket packet) {
        // MCProtocolLib 把 windowId=-1 按无符号 byte 读成 255，两种写法都兼容。
        final int windowId = packet.getWindowId();
        final int slot = packet.getSlot();
        final boolean cursorUpdate = (windowId == -1 || windowId == 255) && slot == -1;
        if (cursorUpdate) {
            modernCursorItem = packet.getItem();
        } else if (windowId >= 0 && slot >= 0) {
            final ItemStack[] cached = modernWindowItemsById.get(windowId);
            if (cached != null && slot < cached.length) {
                cached[slot] = packet.getItem();
            }
        }
        // 关闭附魔台时，代理会先替 1.6.4 客户端把隐藏的青金石槽移回背包再关闭窗口；
        // 服务器对这个合成 Shift 点击的 SetSlot 往往在 CloseWindow 之后才到（windowId 仍是旧容器），
        // 此时容器已关，要把槽位换算成玩家自身窗口 windowId=0 的槽位下发，客户端背包才会立刻显示青金石。
        final int closedTop = this.closedContainerTopSlots > 0 ? this.closedContainerTopSlots : 2;
        if (windowId == this.closedEnchantWindowId && windowId != this.openWindowId && slot >= closedTop && slot < closedTop + 36) {
            final int rel = slot - closedTop;
            final int playerSlot = rel < 27 ? rel + 9 : rel - 27 + 36;
            if (playerSlot >= 9 && playerSlot <= 44) {
                sendPacket(new SetSlot164(0, playerSlot,
                        ItemStackConverter164.to164(packet.getItem(), this.dialect.protocolVersion()), this.dialect));
            }
            return;
        }
        // 1.6.4 客户端只处理 windowId == 当前打开容器 windowId 的 SetSlot。
        // 容器开着时 /give、捡起物品、插件改背包等会下发 windowId=0 的背包槽位更新，
        // 这里把玩家背包槽位 9..44 换算成当前容器里的背包区槽位再发，界面立即同步。
        if (windowId == 0 && this.openWindowId != 0) {
            if (slot >= 9 && slot <= 44 && this.openWindowContainerSlots > 0) {
                final int mappedSlot = slot + this.openWindowContainerSlots - 9;
                final ItemStack[] cached = modernWindowItemsById.get(this.openWindowId);
                if (cached != null && mappedSlot >= 0 && mappedSlot < cached.length) {
                    cached[mappedSlot] = packet.getItem();
                }
                final int legacyMapped = toLegacyWindowSlot(mappedSlot);
                if (legacyMapped >= 0) {
                    sendPacket(new SetSlot164(this.openWindowId, legacyMapped,
                            ItemStackConverter164.to164(packet.getItem(), this.dialect.protocolVersion()), this.dialect));
                }
            }
            return;
        }
        if (windowId == this.openWindowId && hiddenModernSlot(this.openWindowType) >= 0) {
            final int legacySlot = toLegacyWindowSlot(slot);
            if (legacySlot < 0) {
                // 隐藏槽位仍需更新缓存并尝试补料（例如燃料槽被服务端放入/消耗）
                maybeAutoSupplyHiddenItem(windowId);
                return;
            }
            sendPacket(new SetSlot164(windowId, legacySlot,
                    ItemStackConverter164.to164(packet.getItem(), this.dialect.protocolVersion()), this.dialect));
            maybeAutoSupplyHiddenItem(windowId);
            return;
        }
        if (!(windowId == 0 && slot == OFFHAND_SLOT)) {
            sendPacket(new SetSlot164(windowId, slot,
                    ItemStackConverter164.to164(packet.getItem(), this.dialect.protocolVersion()), this.dialect));
        }
    }

    private static byte clampRelByte(double movement) {
        int v = (int) Math.round(movement * 32.0D);
        return (byte) Math.max(-128, Math.min(127, v));
    }

    private static short clampRelShort(double velocity) {
        int v = Utils.toBetaVelocity(velocity);
        return (short) Math.max(-32768, Math.min(32767, v));
    }

    private void onSpawnMob(ServerSpawnMobPacket packet) {
        final MobType mobType = packet.getType();
        this.legacyMobTypes.put(packet.getEntityId(), mobType);
        // 1.17→1.16.4 的 ViaBackwards 补丁给 ADD_ENTITY/ADD_PLAYER/ADD_PAINTING/经验球
        // 加了主世界 +64 的负层偏移，但 ADD_MOB 漏了这一步；这里补上，否则生物出生时
        // 会落在低 64 格的区域（玩家在 y21 的平台，牛却生成在 y-43），窗口重放也对不上。
        final double spawnY = packet.getY()
                + (this.currentDimension == 0 ? (double) RAW_OVERWORLD_SHIFT : 0.0D);
        TrackedEntity t = newTracked(packet.getEntityId(), TrackedEntity.MOB,
                packet.getX(), spawnY, packet.getZ());
        t.yaw = (byte) Utils.toAbsoluteRotation(packet.getYaw());
        t.pitch = (byte) Utils.toAbsoluteRotation(packet.getPitch());
        t.headYaw = (byte) Utils.toAbsoluteRotation(packet.getHeadYaw());
        t.vx = clampRelShort(packet.getMotionX());
        t.vy = clampRelShort(packet.getMotionY());
        t.vz = clampRelShort(packet.getMotionZ());
        t.mobType = mobType;
        t.metadata = packet.getMetadata();
        if (inWindow(t.y)) {
            spawnTrackedEntity(t);
        }
    }

    private void onSpawnObject(ServerSpawnObjectPacket packet) {
        if (packet.getType() == com.github.steveice10.mc.protocol.data.game.entity.type.object.ObjectType.ITEM
                && this.dialect.hasSpawnItem()) {
            final TrackedEntity t = newTracked(packet.getEntityId(), TrackedEntity.ITEM,
                    packet.getX(), packet.getY(), packet.getZ());
            t.yaw = (byte) Utils.toAbsoluteRotation(packet.getYaw());
            t.pitch = (byte) Utils.toAbsoluteRotation(packet.getPitch());
            return;
        }
        if (ObjectTypeConverter164.fromObjectType(packet.getType()) == (byte) -1) {
            return; // 无老版对应对象类型，跳过生成
        }
        final TrackedEntity t = newTracked(packet.getEntityId(), TrackedEntity.OBJECT,
                packet.getX(), packet.getY(), packet.getZ());
        t.yaw = (byte) Utils.toAbsoluteRotation(packet.getYaw());
        t.pitch = (byte) Utils.toAbsoluteRotation(packet.getPitch());
        t.objectType = packet.getType();
        t.objectData = legacyObjectData(packet);
        t.vx = clampRelShort(packet.getMotionX());
        t.vy = clampRelShort(packet.getMotionY());
        t.vz = clampRelShort(packet.getMotionZ());
        // 1.6.4 的 1.12 协议里掉落物是 SpawnObject(ITEM) + EntityMetadata(itemstack) 两个包，
        // 1.6.4 客户端需要 metadata 里的物品栈才能建立 EntityItem。先等 metadata 到了再一起发，
        // 否则客户端可能先渲染出“Item entity has no item?!”的空掉落物。
        final boolean waitItemMetadata = packet.getType() == com.github.steveice10.mc.protocol.data.game.entity.type.object.ObjectType.ITEM;
        if (inWindow(t.y) && !waitItemMetadata) {
            spawnTrackedEntity(t);
        }
    }

    /** 1.12 的 SpawnObject data → 1.6.4 的 AddEntity data（各对象类型语义不同）。 */
    private int legacyObjectData(ServerSpawnObjectPacket packet) {
        final com.github.steveice10.mc.protocol.data.game.entity.type.object.ObjectType type = packet.getType();
        // 1.6.4 钓鱼钩 90 的 data 必须是玩家实体 id，客户端会 (EntityPlayer)a(data) 强转；
        // 传 0/其他非玩家 id 会直接不生成或 ClassCastException。
        if (type == com.github.steveice10.mc.protocol.data.game.entity.type.object.ObjectType.FISH_HOOK) {
            return this.entityId;
        }
        final com.github.steveice10.mc.protocol.data.game.entity.type.object.ObjectData data = packet.getData();
        if (data instanceof com.github.steveice10.mc.protocol.data.game.entity.type.object.ProjectileData projectile) {
            // 1.6.4 dd.a(DataInput) 只在 data>0 时读取速度；ownerId=0（机关发射）时用 1 占位，
            // 保证火球/箭的初速度被正确读取（箭的 owner 用 instanceof 检查，不会强转崩）。
            return projectile.getOwnerId() > 0 ? projectile.getOwnerId() : 1;
        }
        if (data instanceof com.github.steveice10.mc.protocol.data.game.entity.type.object.FallingBlockData falling) {
            final RemappedBlock remapped = remapBlock(falling.getId(), falling.getMetadata());
            // 1.6.4 sr 构造：低 16 位 blockId、高 16 位 metadata（bcw.a(dd) 已反编译确认）。
            return (remapped.blockId() & 0xFFFF) | ((remapped.blockData() & 0xF) << 16);
        }
        if (data instanceof com.github.steveice10.mc.protocol.data.game.entity.type.object.MinecartType minecart) {
            // 1.6.4 st.a：0 普通、1 箱、2 熔炉、3 TNT、4 刷怪笼、5 漏斗；命令块(6)无对应，退回普通矿车。
            final int ordinal = minecart.ordinal();
            return ordinal >= 0 && ordinal <= 5 ? ordinal : 0;
        }
        if (data instanceof com.github.steveice10.mc.protocol.data.game.entity.type.object.HangingDirection direction) {
            // 1.6.4 od 方向枚举 SOUTH/WEST/NORTH/EAST 与 1.12 相同。
            return direction.ordinal();
        }
        if (data instanceof com.github.steveice10.mc.protocol.data.game.entity.type.object.SplashPotionData potion) {
            return potion.getPotionData();
        }
        if (type == com.github.steveice10.mc.protocol.data.game.entity.type.object.ObjectType.GHAST_FIREBALL
                || type == com.github.steveice10.mc.protocol.data.game.entity.type.object.ObjectType.BLAZE_FIREBALL
                || type == com.github.steveice10.mc.protocol.data.game.entity.type.object.ObjectType.DRAGON_FIREBALL) {
            // 火球客户端创建实体时直接读取 dd.e/f/g 初速度，data 必须 >0 才会被编码。
            return 1;
        }
        return 0;
    }

    private void onSpawnExpOrb(com.github.steveice10.mc.protocol.packet.ingame.server.entity.spawn.ServerSpawnExpOrbPacket packet) {
        final TrackedEntity t = newTracked(packet.getEntityId(), TrackedEntity.ORB,
                packet.getX(), packet.getY(), packet.getZ());
        t.exp = packet.getExp();
        if (inWindow(t.y)) {
            spawnTrackedEntity(t);
        }
    }

    private void onSpawnGlobal(com.github.steveice10.mc.protocol.packet.ingame.server.entity.spawn.ServerSpawnGlobalEntityPacket packet) {
        final TrackedEntity t = newTracked(packet.getEntityId(), TrackedEntity.GLOBAL,
                packet.getX(), packet.getY(), packet.getZ());
        t.globalType = packet.getType();
        if (inWindow(t.y)) {
            spawnTrackedEntity(t);
        }
    }

    private void onSpawnPainting(com.github.steveice10.mc.protocol.packet.ingame.server.entity.spawn.ServerSpawnPaintingPacket packet) {
        final Position pos = packet.getPosition();
        final TrackedEntity t = newTracked(packet.getEntityId(), TrackedEntity.PAINTING,
                pos.getX(), pos.getY(), pos.getZ());
        t.paintingType = packet.getPaintingType();
        t.paintingDirection = packet.getDirection();
        if (inWindow(pos.getY())) {
            spawnTrackedEntity(t);
        }
    }

    private TrackedEntity newTracked(int id, int kind, double x, double y, double z) {
        final TrackedEntity old = this.trackedEntities.get(id);
        if (old != null && old.visible) {
            hideTrackedEntity(old);
        }
        // 实体 id 会被服务端复用，旧名称缓存不能带到新实体上。
        this.legacyCustomNames.remove(id);
        final TrackedEntity t = new TrackedEntity(id, kind, x, y, z);
        this.trackedEntities.put(id, t);
        return t;
    }

    /** 按缓存数据把实体真正下发给客户端（窗口变化后重放也走这里）。 */
    private void spawnTrackedEntity(TrackedEntity t) {
        switch (t.kind) {
            case TrackedEntity.MOB -> spawnMobNow(t);
            case TrackedEntity.OBJECT -> spawnObjectNow(t);
            case TrackedEntity.PLAYER -> spawnPlayerNow(t);
            case TrackedEntity.ORB -> {
                sendPacket(new com.github.dirtpowered.betatorelease.legacy164.packet.data.SpawnExpOrb164(
                        t.id, t.x, shiftY(t.y), t.z, t.exp));
            }
            case TrackedEntity.GLOBAL -> {
                sendPacket(new com.github.dirtpowered.betatorelease.legacy164.packet.data.GlobalEntity164(
                        t.id, t.globalType != null && t.globalType.ordinal() == 0 ? 1 : -1,
                        t.x, shiftY(t.y), t.z));
            }
            case TrackedEntity.PAINTING -> {
                final int bx = (int) Math.floor(t.x);
                final int by = (int) Math.floor(t.y);
                final int bz = (int) Math.floor(t.z);
                sendPacket(new com.github.dirtpowered.betatorelease.legacy164.packet.data.SpawnPainting164(
                        t.id, legacyPaintingTitle(t.paintingType), bx, shiftY(by), bz,
                        t.paintingDirection == null ? 0 : t.paintingDirection.ordinal()));
            }
            case TrackedEntity.ITEM -> {
                if (t.itemStack == null) {
                    return;
                }
                final int ax = Utils.toAbsolutePos(t.x);
                final int ay = shiftFixed(Utils.toAbsolutePos(t.y));
                final int az = Utils.toAbsolutePos(t.z);
                final com.github.dirtpowered.betatorelease.legacy164.codec.ItemStack164 convertedItem =
                        ItemStackConverter164.to164(t.itemStack, this.dialect.protocolVersion());
                if (convertedItem.isEmpty()) {
                    return;
                }
                sendPacket(new com.github.dirtpowered.betatorelease.legacy164.packet.data.SpawnItem164(
                        t.id, convertedItem.getId() & 0xFFFF, Math.max(1, convertedItem.getCount()),
                        convertedItem.getDamage(), ax, ay, az, t.yaw, t.pitch, (byte) 0,
                        this.dialect.spawnItemIdOffset(), this.dialect.spawnItemItemStack()));
            }
            default -> { return; }
        }
        t.visible = true;
    }

    private void spawnMobNow(TrackedEntity t) {
        byte type = OldMobType.fromMobType(t.mobType);
        // 1.0–1.5 的类型表是 1.6 的真子集：1.0/1.1 没有豹猫，1.3 没有凋灵/蝙蝠/女巫，
        // 1.4/1.5 没有马。越界 id 会让老客户端解析成未知实体甚至崩溃，必须按协议收敛。
        type = OldMobType.normalizeForProtocol(type, this.dialect.protocolVersion());
        final int x = Utils.toAbsolutePos(t.x);
        final int y = Utils.toAbsolutePos(t.y);
        final int z = Utils.toAbsolutePos(t.z);
        // 1.6.4 之前的 DataWatcher 索引完全不同：SpawnMob 里绝不能再塞 1.6 的
        // health(6)/name(10)/visible(11)，否则老客户端会把字段读成别的类型。
        // 老版本先发空 metadata 的 SpawnMob，随后单独发按世代重排的 SET_ENTITY_DATA。
        final boolean modernMetadata = this.dialect.protocolVersion() >= 73;
        final EntityMetadata[] spawnMetadata = modernMetadata ? withDisplayName(t.id, t.metadata) : null;
        // SpawnMob 自带初始 DataWatcher：必须把 MobType 一起传进去，否则羊颜色/猪鞍/村民职业/
        // 史莱姆大小/僵尸幼年/爬行者充能/骷髅类型/狼项圈等在初次生成时全部丢失。
        sendPacket(new AddMobLegacy(this.dialect.addMobKind(), t.id, type,
                x, shiftFixed(y), z, t.yaw, t.pitch, t.headYaw, t.vx, t.vy, t.vz,
                spawnMetadata, t.mobType));
        if (modernMetadata) {
            // 名称（10/11）已经含在 SpawnMob 的初始 metadata 里，不再重复发 SET_ENTITY_DATA。
            return;
        }
        final String display = this.dialect.protocolVersion() >= 51
                ? resolveLegacyDisplayName(t.id, t.metadata)
                : "";
        sendPacket(new com.github.dirtpowered.betatorelease.legacy164.packet.data.EntityMetadataLegacy(
                t.id, this.dialect.protocolVersion(), this.legacyMobTypes.get(t.id), t.metadata, display));
    }

    private void spawnObjectNow(TrackedEntity t) {
        final byte type = ObjectTypeConverter164.fromObjectType(t.objectType);
        if (type == -1) {
            t.visible = false;
            return;
        }
        final int x = Utils.toAbsolutePos(t.x);
        final int y = Utils.toAbsolutePos(t.y);
        final int z = Utils.toAbsolutePos(t.z);
        final AddEntityLegacy addEntity = new AddEntityLegacy(this.dialect.addEntityRotation(), t.id, type,
                x, shiftFixed(y), z, t.yaw, t.pitch, t.objectData, t.vx, t.vy, t.vz);
        // 窗口滚动重放 AddEntity 时不会自动带出物品实体/展示框等的 metadata，
        // 必须补发缓存的 DataWatcher，否则物品实体会变成空物品/图标丢失。
        // 两个包必须合并为一次 writeAndFlush，否则客户端可能在收到 metadata 前先渲染一帧空掉落物。
        if (t.metadata != null && t.metadata.length > 0) {
            if (this.dialect.protocolVersion() >= 73) {
                final EntityMetadata[] legacyMeta = withDisplayName(t.id, t.metadata);
                if (EntityMetadata164.hasLegacyEntries(null, legacyMeta)) {
                    sendPacketsAtomic(addEntity, new EntityMetadata164(t.id, null, legacyMeta, this.dialect.protocolVersion()));
                    return;
                }
            } else {
                sendPacketsAtomic(addEntity, new com.github.dirtpowered.betatorelease.legacy164.packet.data.EntityMetadataLegacy(
                        t.id, this.dialect.protocolVersion(), null, t.metadata, ""));
                return;
            }
        }
        sendPacket(addEntity);
    }

    /** 把多个下行包序列化进同一个 ByteBuf 一次性写出，保证客户端在同一网络批次内处理（如 AddEntity + Metadata）。 */
    private void sendPacketsAtomic(com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket... packets) {
        final io.netty.buffer.ByteBuf combined = io.netty.buffer.Unpooled.buffer();
        for (com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket packet : packets) {
            if (packet == null) {
                continue;
            }
            final int rawId = packet.getPacketId();
            final int id = this.dialect.remapOutbound(rawId);
            if (id < 0 || !this.dialect.allows(id)) {
                continue;
            }
            final io.netty.buffer.ByteBuf body = io.netty.buffer.Unpooled.buffer();
            packet.write(body);
            combined.writeByte(id);
            combined.writeBytes(body);
            body.release();
        }
        if (combined.isReadable()) {
            this.channel.writeAndFlush(combined);
        } else {
            combined.release();
        }
    }

    private void spawnPlayerNow(TrackedEntity t) {
        final CachedPlayer cached = t.uuid == null ? null : playerCache.get(t.uuid);
        final String name = cached != null && cached.name != null ? cached.name : "";
        final int x = Utils.toAbsolutePos(t.x);
        final int y = Utils.toAbsolutePos(t.y);
        final int z = Utils.toAbsolutePos(t.z);
        sendPacket(new AddPlayerLegacy(this.dialect.spawnPlayerMetadata(), t.id, name,
                x, shiftFixed(y), z, t.yaw, t.pitch, (short) 0,
                this.dialect.protocolVersion() >= 73 ? t.metadata : null));
    }

    private void hideTrackedEntity(TrackedEntity t) {
        if (t == null || !t.visible) {
            return;
        }
        t.visible = false;
        sendRemoveIds(new int[]{t.id});
    }

    private void hideAllTrackedEntities() {
        final List<Integer> ids = new ArrayList<>();
        for (TrackedEntity t : this.trackedEntities.values()) {
            if (t.visible) {
                t.visible = false;
                ids.add(t.id);
            }
        }
        if (!ids.isEmpty()) {
            final int[] arr = new int[ids.size()];
            for (int i = 0; i < arr.length; i++) arr[i] = ids.get(i);
            sendRemoveIds(arr);
        }
    }

    private void replayTrackedEntities() {
        for (TrackedEntity t : new ArrayList<>(this.trackedEntities.values())) {
            if (!t.visible && inWindow(t.y)) {
                spawnTrackedEntity(t);
            }
        }
    }

    private boolean isHiddenTracked(int entityId) {
        final TrackedEntity t = this.trackedEntities.get(entityId);
        return t != null && !t.visible;
    }

    private void sendRemoveIds(int[] ids) {
        if (ids == null || ids.length == 0) {
            return;
        }
        final int kind = this.dialect.removeEntitiesKind();
        if (kind == 1) {
            for (int id : ids) {
                sendPacket(new RemoveEntities164(new int[]{id}, 1));
            }
        } else {
            // 1.6.4 的 REMOVE_ENTITIES 计数是**有符号 byte**，客户端 new int[count]；
            // 一次卸载超过 127 个实体（远距离传送/跨区块）会变成负数并抛
            // NegativeArraySizeException 直接断线。按 120 个一批拆包。
            for (int off = 0; off < ids.length; off += 120) {
                final int len = Math.min(120, ids.length - off);
                final int[] batch = new int[len];
                System.arraycopy(ids, off, batch, 0, len);
                sendPacket(new RemoveEntities164(batch, 0));
            }
        }
    }

    private void onEntityTeleport(ServerEntityTeleportPacket packet) {
        final TrackedEntity t = this.trackedEntities.get(packet.getEntityId());
        if (t != null) {
            t.x = packet.getX();
            t.y = packet.getY();
            t.z = packet.getZ();
            t.yaw = (byte) Utils.toAbsoluteRotation(packet.getYaw());
            t.pitch = (byte) Utils.toAbsoluteRotation(packet.getPitch());
            if (!inWindow(t.y)) {
                hideTrackedEntity(t);
                return;
            }
            if (!t.visible) {
                spawnTrackedEntity(t);
                return;
            }
        } else if (!inWindow(packet.getY())) {
            return;
        }
        final int x = Utils.toAbsolutePos(packet.getX());
        final int y = Utils.toAbsolutePos(packet.getY());
        final int z = Utils.toAbsolutePos(packet.getZ());
        final byte yaw = (byte) Utils.toAbsoluteRotation(packet.getYaw());
        final byte pitch = (byte) Utils.toAbsoluteRotation(packet.getPitch());
        sendPacket(new TeleportEntity164(packet.getEntityId(), x, shiftFixed(y), z, yaw, pitch));
    }

    private void onEntityPosition(ServerEntityPositionPacket packet) {
        final byte dx = clampRelByte(packet.getMovementX());
        final byte dy = clampRelByte(packet.getMovementY());
        final byte dz = clampRelByte(packet.getMovementZ());
        final TrackedEntity t = this.trackedEntities.get(packet.getEntityId());
        if (t != null) {
            t.x += packet.getMovementX();
            t.y += packet.getMovementY();
            t.z += packet.getMovementZ();
            if (t.visible && !inWindow(t.y)) {
                hideTrackedEntity(t);
                return;
            }
            if (!t.visible) {
                if (inWindow(t.y)) {
                    spawnTrackedEntity(t);
                }
                return;
            }
        }
        sendPacket(new MoveEntityPos164(packet.getEntityId(), dx, dy, dz));
    }

    private void onEntityPositionRotation(ServerEntityPositionRotationPacket packet) {
        final byte dx = clampRelByte(packet.getMovementX());
        final byte dy = clampRelByte(packet.getMovementY());
        final byte dz = clampRelByte(packet.getMovementZ());
        final byte yaw = (byte) Utils.toAbsoluteRotation(packet.getYaw());
        final byte pitch = (byte) Utils.toAbsoluteRotation(packet.getPitch());
        final TrackedEntity t = this.trackedEntities.get(packet.getEntityId());
        if (t != null) {
            t.x += packet.getMovementX();
            t.y += packet.getMovementY();
            t.z += packet.getMovementZ();
            t.yaw = yaw;
            t.pitch = pitch;
            if (t.visible && !inWindow(t.y)) {
                hideTrackedEntity(t);
                return;
            }
            if (!t.visible) {
                if (inWindow(t.y)) {
                    spawnTrackedEntity(t);
                }
                return;
            }
        }
        sendPacket(new MoveEntityPosRot164(packet.getEntityId(), dx, dy, dz, yaw, pitch));
    }

    private void onEntityRotation(ServerEntityRotationPacket packet) {
        final byte yaw = (byte) Utils.toAbsoluteRotation(packet.getYaw());
        final byte pitch = (byte) Utils.toAbsoluteRotation(packet.getPitch());
        final TrackedEntity t = this.trackedEntities.get(packet.getEntityId());
        if (t != null) {
            t.yaw = yaw;
            t.pitch = pitch;
            if (!inWindow(t.y)) {
                hideTrackedEntity(t);
                return;
            }
            if (!t.visible) {
                spawnTrackedEntity(t);
                return;
            }
        }
        sendPacket(new MoveEntityRot164(packet.getEntityId(), yaw, pitch));
    }

    private void onEntityDestroy(ServerEntityDestroyPacket packet) {
        final int[] ids = packet.getEntityIds();
        if (ids != null && ids.length > 0) {
            final List<Integer> visibleIds = new ArrayList<>();
            for (int id : ids) {
                final TrackedEntity tracked = this.trackedEntities.remove(id);
                final boolean visible = tracked == null || tracked.visible;
                final MobType removed = this.legacyMobTypes.remove(id);
                this.legacyCustomNames.remove(id);
                if (removed == MobType.ENDER_DRAGON && visible) {
                    // 1.6.4 的末影龙 BOSS 条不会随实体销毁自动消失，补死亡状态。
                    sendPacket(new com.github.dirtpowered.betatorelease.legacy164.packet.data.EntityStatus164(
                            id, (byte) 2));
                }
                if (visible) {
                    visibleIds.add(id);
                }
            }
            if (!visibleIds.isEmpty()) {
                final int[] arr = new int[visibleIds.size()];
                for (int i = 0; i < arr.length; i++) arr[i] = visibleIds.get(i);
                sendRemoveIds(arr);
            }
        }
    }

    private void onEntityVelocity(ServerEntityVelocityPacket packet) {
        if (isHiddenTracked(packet.getEntityId())) {
            return;
        }
        final short vx = clampRelShort(packet.getMotionX());
        final short vy = clampRelShort(packet.getMotionY());
        final short vz = clampRelShort(packet.getMotionZ());
        sendPacket(new EntityMotion164(packet.getEntityId(), vx, vy, vz));
    }

    private void onEntityHeadLook(ServerEntityHeadLookPacket packet) {
        final TrackedEntity t = this.trackedEntities.get(packet.getEntityId());
        final byte headYaw = (byte) Utils.toAbsoluteRotation(packet.getHeadYaw());
        if (t != null) {
            t.headYaw = headYaw;
            if (!t.visible) {
                return;
            }
        }
        sendPacket(new RotateHead164(packet.getEntityId(), headYaw));
    }

    private static int legacyEquipmentSlot(EquipmentSlot slot) {
        if (slot == EquipmentSlot.MAIN_HAND) {
            return 0;
        } else if (slot == EquipmentSlot.BOOTS) {
            return 1;
        } else if (slot == EquipmentSlot.LEGGINGS) {
            return 2;
        } else if (slot == EquipmentSlot.CHESTPLATE) {
            return 3;
        } else if (slot == EquipmentSlot.HELMET) {
            return 4;
        }
        return -1; // 副手等 1.6.4 无对应槽位，跳过
    }

    private void onEntityEquipment(ServerEntityEquipmentPacket packet) {
        if (isHiddenTracked(packet.getEntityId())) {
            return;
        }
        // 1.6.4 客户端对本地玩家（uf.c）把装备槽编号直接当地牢护甲数组下标写入，
        // 没有 0=主手 / 1..4=靴/腿/胸/头 的转换；服务端若向本人发 0x05 槽 4 会直接
        // ArrayIndexOutOfBoundsException 崩端，槽 1..3 也会写错护甲位置。
        // 自身装备/手持物品由窗口 0 的 SetSlot/WindowItems 同步，这里必须丢弃。
        if (packet.getEntityId() == this.entityId) {
            return;
        }
        final int slot = legacyEquipmentSlot(packet.getSlot());
        if (slot < 0) {
            return;
        }
        sendPacket(new EntityEquipment164(packet.getEntityId(), slot,
                ItemStackConverter164.to164(packet.getItem(), this.dialect.protocolVersion()), this.dialect));
    }

    private void onSetExperience(ServerPlayerSetExperiencePacket packet) {
        if (this.dialect.experienceKind() == 0) {
            // b1.8：byte 进度 + byte 等级 + short 总经验（4 字节）。
            sendPacket(new SetExperienceByte(
                    Math.round(packet.getSlot() * 255.0F), packet.getLevel(), packet.getTotalExperience()));
            return;
        }
        sendPacket(new SetExperience164(packet.getSlot(), packet.getLevel(),
                packet.getTotalExperience()));
    }

    private void onAbilities(ServerPlayerAbilitiesPacket packet) {
        final int kind = this.dialect.abilitiesKind();
        if (kind < 0) {
            // b1.8–1.1 协议表里没有 0xCA，发出去会被当成未知包 id 直接错位。
            return;
        }
        if (kind == 0) {
            // 1.2.4–1.2.5：四个独立 boolean（无敌/飞行中/允许飞行/创造）。
            sendPacket(new AbilitiesBoolean(packet.getInvincible(), packet.getFlying(),
                    packet.getCanFly(), packet.getCreative()));
            return;
        }
        byte flags = 0;
        // 1.3 起标志位一致：0x01 无敌、0x02 正在飞行、0x04 允许飞行、0x08 创造。
        if (packet.getInvincible()) flags |= 0x01;
        if (packet.getFlying()) flags |= 0x02;
        if (packet.getCanFly()) flags |= 0x04;
        if (packet.getCreative()) flags |= 0x08;
        if (kind == 1) {
            // 1.3–1.5：速度字段是 byte（0–255 映射 0.0–1.0）。
            sendPacket(new Abilities152(flags, packet.getFlySpeed(), packet.getWalkSpeed()));
            return;
        }
        sendPacket(new Abilities164(flags, packet.getFlySpeed(), packet.getWalkSpeed()));
    }

    private void onPlayerListEntry(ServerPlayerListEntryPacket packet) {
        final PlayerListEntryAction action = packet.getAction();
        for (PlayerListEntry entry : packet.getEntries()) {
            if (entry.getProfile() == null) {
                continue;
            }
            final UUID uuid = entry.getProfile().getId();
            final String name = entry.getProfile().getName();
            final boolean online = action != PlayerListEntryAction.REMOVE_PLAYER;
            final CachedPlayer cached = playerCache.computeIfAbsent(uuid, k -> new CachedPlayer());
            cached.name = name;
            cached.online = online;
            cached.ping = entry.getPing();
            if (name == null || name.isEmpty()) {
                continue;
            }
            sendPacket(new PlayerInfo164(name, online, cached.ping));
        }
    }

    private void onSpawnPlayer(ServerSpawnPlayerPacket packet) {
        final TrackedEntity t = newTracked(packet.getEntityId(), TrackedEntity.PLAYER,
                packet.getX(), packet.getY(), packet.getZ());
        t.uuid = packet.getUUID();
        t.yaw = (byte) Utils.toAbsoluteRotation(packet.getYaw());
        t.pitch = (byte) Utils.toAbsoluteRotation(packet.getPitch());
        t.metadata = packet.getMetadata();
        if (inWindow(t.y)) {
            spawnTrackedEntity(t);
        }
    }

    /** 把方块变化同步进区块缓存，窗口滚动重切区段时才不会丢失后放置/破坏的方块。 */
    private void updateCachedBlock(Position pos, BlockState state) {
        final Column column = this.chunkCache.get(chunkKey(pos.getX() >> 4, pos.getZ() >> 4));
        if (column == null) {
            return;
        }
        final Chunk[] sections = column.getChunks();
        if (sections == null) {
            return;
        }
        final int sectionIndex = pos.getY() >> 4;
        if (sectionIndex < 0 || sectionIndex >= sections.length) {
            return;
        }
        Chunk section = sections[sectionIndex];
        if (section == null || section.getBlocks() == null) {
            section = new Chunk(true);
            if (section.getSkyLight() != null) {
                section.getSkyLight().fill(15);
            }
            sections[sectionIndex] = section;
        }
        ensureDirectStorageIfNeeded(section);
        try {
            section.getBlocks().set(pos.getX() & 15, pos.getY() & 15, pos.getZ() & 15, state);
        } catch (RuntimeException ex) {
            // MCProtocolLib 1.12.2 的调色板在 >256 种状态时切全局调色板存在越界 bug；
            // 正常路径已提前切到 13 位直存，这里兜底避免单个区块方块变化把整个连接打断。
            Main.LOGGER.warn("[1.6.4] 区块缓存方块更新失败 {}: {}", pos, ex.toString());
        }
    }

    /**
     * MCProtocolLib 1.12.2 的 BlockStorage 在第 257 种状态从 8 位调色板切 13 位全局调色板时，
     * 数组拷贝会误把方块位置索引当作调色板索引（Index 257 out of bounds for length 257）。
     * 区块缓存只用于我们内部重发 1.6.4 区块，提前在 240 种状态时切成 13 位直存即可彻底规避。
     */
    private static void ensureDirectStorageIfNeeded(Chunk section) {
        try {
            com.github.steveice10.mc.protocol.data.game.chunk.BlockStorage blocks = section.getBlocks();
            if (blocks.getBitsPerEntry() > 8 || blocks.getStates().size() < 240) {
                return;
            }
            java.lang.reflect.Field bitsField = com.github.steveice10.mc.protocol.data.game.chunk.BlockStorage.class.getDeclaredField("bitsPerEntry");
            java.lang.reflect.Field statesField = com.github.steveice10.mc.protocol.data.game.chunk.BlockStorage.class.getDeclaredField("states");
            java.lang.reflect.Field storageField = com.github.steveice10.mc.protocol.data.game.chunk.BlockStorage.class.getDeclaredField("storage");
            java.lang.reflect.Field chunkBlocksField = Chunk.class.getDeclaredField("blocks");
            bitsField.setAccessible(true);
            statesField.setAccessible(true);
            storageField.setAccessible(true);
            chunkBlocksField.setAccessible(true);
            com.github.steveice10.mc.protocol.data.game.chunk.BlockStorage direct =
                    new com.github.steveice10.mc.protocol.data.game.chunk.BlockStorage();
            bitsField.setInt(direct, 13);
            @SuppressWarnings("unchecked")
            java.util.List<BlockState> states = (java.util.List<BlockState>) statesField.get(direct);
            states.clear();
            storageField.set(direct, new com.github.steveice10.mc.protocol.data.game.chunk.FlexibleStorage(13, 4096));
            for (int y = 0; y < 16; y++) {
                for (int z = 0; z < 16; z++) {
                    for (int x = 0; x < 16; x++) {
                        direct.set(x, y, z, blocks.get(x, y, z));
                    }
                }
            }
            chunkBlocksField.set(section, direct);
        } catch (Throwable t) {
            Main.LOGGER.warn("[1.6.4] 切换区块直存调色板失败: {}", t.toString());
        }
    }

    private void onBlockChange(ServerBlockChangePacket packet) {
        final BlockChangeRecord record = packet.getRecord();
        final Position pos = record.getPosition();
        final BlockState state = record.getBlock();
        updateCachedBlock(pos, state);
        final BlockPos blockKey = new BlockPos(pos.getX(), pos.getY(), pos.getZ());
        final TileSnapshot previousTile = this.tileCache.get(blockKey);
        if (state.getId() == 0) {
            this.tileCache.remove(blockKey);
        } else if (previousTile != null && previousTile.kind == TileSnapshot.SIGN
                && remapBlock(state.getId(), state.getData()).blockId() != 63) {
            this.tileCache.remove(blockKey);
        }
        if (!inWindow(pos.getY())) {
            return;
        }
        final RemappedBlock remapped = remapBlock(state.getId(), state.getData());
        sendPacket(new BlockChangeLegacy(this.dialect.blockChangeKind() == 0, pos.getX(),
                shiftY(pos.getY()), pos.getZ(),
                remapped.blockId(), remapped.blockData()));
    }

    /** 1.12 音效 → 1.6.4 CUSTOM_SOUND(0x3E)，只映射 1.6.4 音效表里存在的名字。 */
    private static final java.util.Map<String, String> LEGACY_SOUNDS = new java.util.HashMap<>();

    static {
        LEGACY_SOUNDS.put("BLOCK_STONE_BREAK", "dig.stone");
        LEGACY_SOUNDS.put("BLOCK_STONE_STEP", "step.stone");
        LEGACY_SOUNDS.put("BLOCK_STONE_PLACE", "step.stone");
        LEGACY_SOUNDS.put("BLOCK_WOOD_BREAK", "dig.wood");
        LEGACY_SOUNDS.put("BLOCK_WOOD_STEP", "step.wood");
        LEGACY_SOUNDS.put("BLOCK_WOOD_PLACE", "step.wood");
        LEGACY_SOUNDS.put("BLOCK_GRASS_BREAK", "dig.grass");
        LEGACY_SOUNDS.put("BLOCK_GRASS_STEP", "step.grass");
        LEGACY_SOUNDS.put("BLOCK_GRASS_PLACE", "step.grass");
        LEGACY_SOUNDS.put("BLOCK_GRAVEL_BREAK", "dig.gravel");
        LEGACY_SOUNDS.put("BLOCK_GRAVEL_STEP", "step.gravel");
        LEGACY_SOUNDS.put("BLOCK_SAND_BREAK", "dig.sand");
        LEGACY_SOUNDS.put("BLOCK_SAND_STEP", "step.sand");
        LEGACY_SOUNDS.put("BLOCK_CLOTH_BREAK", "dig.cloth");
        LEGACY_SOUNDS.put("BLOCK_CLOTH_STEP", "step.cloth");
        LEGACY_SOUNDS.put("BLOCK_SNOW_STEP", "step.snow");
        LEGACY_SOUNDS.put("BLOCK_GLASS_BREAK", "random.glass");
        LEGACY_SOUNDS.put("BLOCK_GLASS_PLACE", "random.click");
        LEGACY_SOUNDS.put("BLOCK_METAL_BREAK", "dig.stone");
        LEGACY_SOUNDS.put("BLOCK_METAL_STEP", "step.stone");
        LEGACY_SOUNDS.put("UI_BUTTON_CLICK", "random.click");
        LEGACY_SOUNDS.put("ENTITY_ARROW_SHOOT", "random.bow");
        LEGACY_SOUNDS.put("ENTITY_PLAYER_HURT", "random.hurt");
        LEGACY_SOUNDS.put("ENTITY_PLAYER_BURP", "random.burp");
        LEGACY_SOUNDS.put("ENTITY_PLAYER_LEVELUP", "random.levelup");
        LEGACY_SOUNDS.put("ENTITY_ITEM_PICKUP", "random.pop");
        LEGACY_SOUNDS.put("ENTITY_EXPERIENCE_ORB_PICKUP", "random.orb");
        LEGACY_SOUNDS.put("ENTITY_GENERIC_EXPLODE", "random.explode");
        LEGACY_SOUNDS.put("ENTITY_GENERIC_SPLASH", "random.splash");
        LEGACY_SOUNDS.put("ENTITY_GENERIC_DRINK", "random.drink");
        LEGACY_SOUNDS.put("ENTITY_GENERIC_EAT", "random.eat");
        LEGACY_SOUNDS.put("ENTITY_ZOMBIE_AMBIENT", "mob.zombie.say");
        LEGACY_SOUNDS.put("ENTITY_SKELETON_AMBIENT", "mob.skeleton.say");
        LEGACY_SOUNDS.put("ENTITY_CREEPER_PRIMED", "mob.creeper.say");
        LEGACY_SOUNDS.put("BLOCK_FIRE_AMBIENT", "fire.fire");
        LEGACY_SOUNDS.put("BLOCK_FIRE_EXTINGUISH", "random.fizz");
        LEGACY_SOUNDS.put("BLOCK_WATER_AMBIENT", "liquid.water");
        LEGACY_SOUNDS.put("BLOCK_LAVA_AMBIENT", "liquid.lava");
        LEGACY_SOUNDS.put("BLOCK_PORTAL_AMBIENT", "portal.portal");
        LEGACY_SOUNDS.put("BLOCK_PORTAL_TRAVEL", "portal.travel");
        LEGACY_SOUNDS.put("BLOCK_NOTE_BLOCK_HARP", "note.harp");
        LEGACY_SOUNDS.put("BLOCK_NOTE_BLOCK_BASS", "note.bass");
        LEGACY_SOUNDS.put("WEATHER_RAIN", "ambient.weather.rain");
        LEGACY_SOUNDS.put("WEATHER_THUNDER", "ambient.weather.thunder");
    }

    private void onPlaySound(com.github.steveice10.mc.protocol.packet.ingame.server.world.ServerPlaySoundPacket packet) {
        if (packet.getSound() == null) {
            return;
        }
        if (!(packet.getSound() instanceof com.github.steveice10.mc.protocol.data.game.world.sound.BuiltinSound)) {
            return;
        }
        final String legacy = LEGACY_SOUNDS.get(((com.github.steveice10.mc.protocol.data.game.world.sound.BuiltinSound) packet.getSound()).name());
        if (legacy == null) {
            return;
        }
        sendPacket(new SoundEffect164(legacy, packet.getX(), shiftY(packet.getY()), packet.getZ(),
                packet.getVolume(), packet.getPitch()));
    }

    /** 1.12 内置音效（1.9+ 的 BuiltinSound）→ 1.6.4 音效名。 */
    private void onBuiltinSound(com.github.steveice10.mc.protocol.packet.ingame.server.world.ServerPlayBuiltinSoundPacket packet) {
        if (packet.getSound() == null) {
            return;
        }
        final String legacy = legacyBuiltinSound(packet.getSound().name());
        if (legacy == null) {
            return;
        }
        sendPacket(new SoundEffect164(legacy, packet.getX(), shiftY(packet.getY()), packet.getZ(),
                packet.getVolume(), packet.getPitch()));
    }

    private static String legacyBuiltinSound(String modern) {
        final String mapped = LEGACY_SOUNDS.get(modern);
        if (mapped != null) {
            return mapped;
        }
        switch (modern) {
            case "BLOCK_STONE_BREAK": return "dig.stone";
            case "BLOCK_STONE_HIT": return "dig.stone";
            case "BLOCK_STONE_FALL": return "dig.stone";
            case "BLOCK_STONE_PLACE": return "step.stone";
            case "BLOCK_STONE_STEP": return "step.stone";
            case "BLOCK_WOOD_BREAK": return "dig.wood";
            case "BLOCK_WOOD_HIT": return "dig.wood";
            case "BLOCK_WOOD_FALL": return "dig.wood";
            case "BLOCK_WOOD_PLACE": return "step.wood";
            case "BLOCK_WOOD_STEP": return "step.wood";
            case "BLOCK_GRASS_BREAK": return "dig.grass";
            case "BLOCK_GRASS_HIT": return "dig.grass";
            case "BLOCK_GRASS_FALL": return "dig.grass";
            case "BLOCK_GRASS_PLACE": return "step.grass";
            case "BLOCK_GRASS_STEP": return "step.grass";
            case "BLOCK_GRAVEL_BREAK": return "dig.gravel";
            case "BLOCK_GRAVEL_HIT": return "dig.gravel";
            case "BLOCK_GRAVEL_FALL": return "dig.gravel";
            case "BLOCK_GRAVEL_PLACE": return "step.gravel";
            case "BLOCK_GRAVEL_STEP": return "step.gravel";
            case "BLOCK_SAND_BREAK": return "dig.sand";
            case "BLOCK_SAND_HIT": return "dig.sand";
            case "BLOCK_SAND_FALL": return "dig.sand";
            case "BLOCK_SAND_PLACE": return "step.sand";
            case "BLOCK_SAND_STEP": return "step.sand";
            case "BLOCK_CLOTH_BREAK": return "dig.cloth";
            case "BLOCK_CLOTH_HIT": return "dig.cloth";
            case "BLOCK_CLOTH_FALL": return "dig.cloth";
            case "BLOCK_CLOTH_PLACE": return "step.cloth";
            case "BLOCK_CLOTH_STEP": return "step.cloth";
            case "BLOCK_SNOW_BREAK": return "dig.snow";
            case "BLOCK_SNOW_HIT": return "dig.snow";
            case "BLOCK_SNOW_FALL": return "dig.snow";
            case "BLOCK_SNOW_PLACE": return "step.snow";
            case "BLOCK_SNOW_STEP": return "step.snow";
            case "BLOCK_GLASS_BREAK": return "random.glass";
            case "BLOCK_GLASS_PLACE": return "random.click";
            case "BLOCK_METAL_BREAK": return "dig.stone";
            case "BLOCK_METAL_STEP": return "step.stone";
            case "BLOCK_CHEST_OPEN": return "random.chestopen";
            case "BLOCK_CHEST_CLOSE": return "random.chestclosed";
            case "BLOCK_ENDERCHEST_OPEN": return "random.chestopen";
            case "BLOCK_ENDERCHEST_CLOSE": return "random.chestclosed";
            case "BLOCK_WOODEN_DOOR_OPEN": return "random.door_open";
            case "BLOCK_WOODEN_DOOR_CLOSE": return "random.door_close";
            case "BLOCK_IRON_DOOR_OPEN": return "random.door_open";
            case "BLOCK_IRON_DOOR_CLOSE": return "random.door_close";
            case "BLOCK_WOODEN_TRAPDOOR_OPEN": return "random.door_open";
            case "BLOCK_WOODEN_TRAPDOOR_CLOSE": return "random.door_close";
            case "BLOCK_IRON_TRAPDOOR_OPEN": return "random.door_open";
            case "BLOCK_IRON_TRAPDOOR_CLOSE": return "random.door_close";
            case "BLOCK_FENCE_GATE_OPEN": return "random.door_open";
            case "BLOCK_FENCE_GATE_CLOSE": return "random.door_close";
            case "BLOCK_PISTON_EXTEND": return "tile.piston.out";
            case "BLOCK_PISTON_CONTRACT": return "tile.piston.in";
            case "BLOCK_LEVER_CLICK": return "random.click";
            case "BLOCK_STONE_BUTTON_CLICK_ON":
            case "BLOCK_STONE_BUTTON_CLICK_OFF":
            case "BLOCK_WOOD_BUTTON_CLICK_ON":
            case "BLOCK_WOOD_BUTTON_CLICK_OFF":
            case "BLOCK_STONE_PRESSUREPLATE_CLICK_ON":
            case "BLOCK_STONE_PRESSUREPLATE_CLICK_OFF":
            case "BLOCK_WOOD_PRESSUREPLATE_CLICK_ON":
            case "BLOCK_WOOD_PRESSUREPLATE_CLICK_OFF":
                return "random.click";
            case "BLOCK_NOTE_HARP": return "note.harp";
            case "BLOCK_NOTE_BASS": return "note.bass";
            case "BLOCK_NOTE_BASEDRUM": return "note.bassattack";
            case "BLOCK_NOTE_SNARE": return "note.snare";
            case "BLOCK_NOTE_HAT": return "note.hat";
            case "BLOCK_NOTE_GUITAR": return "note.guitar";
            case "BLOCK_NOTE_FLUTE": return "note.flute";
            case "BLOCK_NOTE_BELL": return "note.bell";
            case "BLOCK_NOTE_CHIME": return "note.chime";
            case "BLOCK_NOTE_XYLOPHONE": return "note.xylophone";
            case "BLOCK_NOTE_PLING": return "note.pling";
            case "ENTITY_PIG_AMBIENT": return "mob.pig.say";
            case "ENTITY_PIG_HURT": return "mob.pig.say";
            case "ENTITY_PIG_DEATH": return "mob.pig.death";
            case "ENTITY_COW_AMBIENT": return "mob.cow.say";
            case "ENTITY_COW_HURT": return "mob.cow.say";
            case "ENTITY_COW_DEATH": return "mob.cow.death";
            case "ENTITY_SHEEP_AMBIENT": return "mob.sheep.say";
            case "ENTITY_SHEEP_HURT": return "mob.sheep.say";
            case "ENTITY_SHEEP_DEATH": return "mob.sheep.death";
            case "ENTITY_SHEEP_SHEAR": return "mob.sheep.shear";
            case "ENTITY_CHICKEN_AMBIENT": return "mob.chicken.say";
            case "ENTITY_CHICKEN_HURT": return "mob.chicken.hurt";
            case "ENTITY_CHICKEN_DEATH": return "mob.chicken.hurt";
            case "ENTITY_CHICKEN_EGG": return "mob.chicken.plop";
            case "ENTITY_ZOMBIE_AMBIENT": return "mob.zombie.say";
            case "ENTITY_ZOMBIE_HURT": return "mob.zombie.hurt";
            case "ENTITY_ZOMBIE_DEATH": return "mob.zombie.death";
            case "ENTITY_SKELETON_AMBIENT": return "mob.skeleton.say";
            case "ENTITY_SKELETON_HURT": return "mob.skeleton.hurt";
            case "ENTITY_SKELETON_DEATH": return "mob.skeleton.death";
            case "ENTITY_CREEPER_PRIMED": return "creeper.primed";
            case "ENTITY_CREEPER_HURT": return "mob.creeper.say";
            case "ENTITY_CREEPER_DEATH": return "mob.creeper.death";
            case "ENTITY_SPIDER_AMBIENT": return "mob.spider.say";
            case "ENTITY_SPIDER_HURT": return "mob.spider.say";
            case "ENTITY_SPIDER_DEATH": return "mob.spider.death";
            case "ENTITY_ENDERMAN_AMBIENT": return "mob.endermen.idle";
            case "ENTITY_ENDERMAN_HURT": return "mob.endermen.hit";
            case "ENTITY_ENDERMAN_DEATH": return "mob.endermen.death";
            case "ENTITY_ENDERMAN_SCREAM": return "mob.endermen.scream";
            case "ENTITY_ENDERMAN_STARE": return "mob.endermen.stare";
            case "ENTITY_BLAZE_AMBIENT": return "mob.blaze.breathe";
            case "ENTITY_BLAZE_HURT": return "mob.blaze.hit";
            case "ENTITY_BLAZE_DEATH": return "mob.blaze.death";
            case "ENTITY_GHAST_AMBIENT": return "mob.ghast.moan";
            case "ENTITY_GHAST_HURT": return "mob.ghast.scream";
            case "ENTITY_GHAST_DEATH": return "mob.ghast.death";
            case "ENTITY_GHAST_SHOOT": return "mob.ghast.fireball";
            case "ENTITY_SLIME_ATTACK": return "mob.slime.attack";
            case "ENTITY_SLIME_JUMP": return "mob.slime.small";
            case "ENTITY_SLIME_SQUISH": return "mob.slime.small";
            case "ENTITY_WITCH_AMBIENT": return "mob.witch.idle";
            case "ENTITY_WITCH_HURT": return "mob.witch.hurt";
            case "ENTITY_WITCH_DEATH": return "mob.witch.death";
            case "ENTITY_WITHER_AMBIENT": return "mob.wither.idle";
            case "ENTITY_WITHER_HURT": return "mob.wither.hurt";
            case "ENTITY_WITHER_DEATH": return "mob.wither.death";
            case "ENTITY_DRAGON_AMBIENT": return "mob.enderdragon.growl";
            case "ENTITY_DRAGON_HURT": return "mob.enderdragon.hit";
            case "ENTITY_DRAGON_DEATH": return "mob.enderdragon.end";
            case "ENTITY_VILLAGER_AMBIENT": return "mob.villager.idle";
            case "ENTITY_VILLAGER_HURT": return "mob.villager.hit";
            case "ENTITY_VILLAGER_DEATH": return "mob.villager.death";
            case "ENTITY_VILLAGER_YES": return "mob.villager.yes";
            case "ENTITY_VILLAGER_NO": return "mob.villager.no";
            case "ENTITY_VILLAGER_TRADING": return "mob.villager.haggle";
            case "ENTITY_WOLF_AMBIENT": return "mob.wolf.bark";
            case "ENTITY_WOLF_HURT": return "mob.wolf.hurt";
            case "ENTITY_WOLF_DEATH": return "mob.wolf.death";
            case "ENTITY_WOLF_GROWL": return "mob.wolf.growl";
            case "ENTITY_WOLF_WHINE": return "mob.wolf.whine";
            case "ENTITY_WOLF_PANT": return "mob.wolf.panting";
            case "ENTITY_CAT_AMBIENT": return "mob.cat.meow";
            case "ENTITY_CAT_HURT": return "mob.cat.hitt";
            case "ENTITY_CAT_DEATH": return "mob.cat.hitt";
            case "ENTITY_CAT_PURR": return "mob.cat.purr";
            case "ENTITY_CAT_PURREOW": return "mob.cat.purreow";
            case "ENTITY_IRON_GOLEM_AMBIENT": return "mob.irongolem.say";
            case "ENTITY_IRON_GOLEM_HURT": return "mob.irongolem.hit";
            case "ENTITY_IRON_GOLEM_DEATH": return "mob.irongolem.death";
            case "ENTITY_IRON_GOLEM_ATTACK": return "mob.irongolem.throw";
            case "ENTITY_PLAYER_HURT": return "random.hurt";
            case "ENTITY_GENERIC_HURT": return "random.hurt";
            case "ENTITY_PLAYER_DEATH": return "random.hurt";
            case "ENTITY_GENERIC_DEATH": return "random.hurt";
            case "ENTITY_PLAYER_LEVELUP": return "random.levelup";
            case "ENTITY_PLAYER_BURP": return "random.burp";
            case "ENTITY_PLAYER_BREATH": return "random.breath";
            case "ENTITY_PLAYER_SPLASH": return "random.splash";
            case "ENTITY_GENERIC_SPLASH": return "random.splash";
            case "ENTITY_GENERIC_SWIM": return "random.swim";
            case "ENTITY_GENERIC_DRINK": return "random.drink";
            case "ENTITY_GENERIC_EAT": return "random.eat";
            case "ENTITY_GENERIC_EXPLODE": return "random.explode";
            case "ENTITY_GENERIC_EXTINGUISH_FIRE": return "random.fizz";
            case "ENTITY_ARROW_SHOOT": return "random.bow";
            case "ENTITY_ARROW_HIT": return "random.successful_hit";
            case "ENTITY_ARROW_HIT_PLAYER": return "random.successful_hit";
            case "ENTITY_ITEM_PICKUP": return "random.pop";
            case "ENTITY_ITEM_BREAK": return "random.break";
            case "ENTITY_EXPERIENCE_ORB_PICKUP": return "random.orb";
            case "ENTITY_EXPERIENCE_BOTTLE_THROW": return "random.bow";
            case "ENTITY_ITEMFRAME_ADD_ITEM":
            case "ENTITY_ITEMFRAME_REMOVE_ITEM":
            case "ENTITY_ITEMFRAME_PLACE":
            case "ENTITY_ITEMFRAME_ROTATE_ITEM":
            case "ENTITY_ITEMFRAME_BREAK":
                return "random.click";
            case "BLOCK_FIRE_AMBIENT": return "fire.fire";
            case "BLOCK_FIRE_EXTINGUISH": return "random.fizz";
            case "BLOCK_WATER_AMBIENT": return "liquid.water";
            case "BLOCK_LAVA_AMBIENT": return "liquid.lava";
            case "BLOCK_LAVA_POP": return "liquid.lavapop";
            case "BLOCK_PORTAL_AMBIENT": return "portal.portal";
            case "BLOCK_PORTAL_TRAVEL": return "portal.travel";
            case "BLOCK_PORTAL_TRIGGER": return "portal.trigger";
            case "BLOCK_END_PORTAL_SPAWN": return "mob.endermen.portal";
            case "BLOCK_END_PORTAL_FRAME_FILL": return "block.end_portal_frame.fill";
            case "WEATHER_RAIN": return "ambient.weather.rain";
            case "WEATHER_THUNDER": return "ambient.weather.thunder";
            case "ENTITY_LIGHTNING_BOLT_THUNDER": return "ambient.weather.thunder";
            case "ENTITY_LIGHTNING_BOLT_IMPACT": return "random.explode";
            default: return null;
        }
    }

    /** 1.12 挖掘裂纹 → 1.6.4 BLOCK_DESTRUCTION(0x37)。 */
    /** 现代 BLOCK_VALUE(0x0A) → 老 BLOCK_EVENT(0x36)：箱子开合、音符盒、活塞。 */
    private void onBlockValue(com.github.steveice10.mc.protocol.packet.ingame.server.world.ServerBlockValuePacket packet) {
        final com.github.steveice10.mc.protocol.data.game.entity.metadata.Position pos = packet.getPosition();
        final com.github.steveice10.mc.protocol.data.game.world.block.value.BlockValueType type = packet.getType();
        final com.github.steveice10.mc.protocol.data.game.world.block.value.BlockValue value = packet.getValue();
        int action = 0;
        int param = 0;
        if (type == com.github.steveice10.mc.protocol.data.game.world.block.value.ChestValueType.VIEWING_PLAYER_COUNT) {
            action = 1;
            param = value instanceof com.github.steveice10.mc.protocol.data.game.world.block.value.ChestValue chest
                    ? chest.getViewers() : 0;
        } else if (type instanceof com.github.steveice10.mc.protocol.data.game.world.block.value.NoteBlockValueType note) {
            action = 0;
            param = value instanceof com.github.steveice10.mc.protocol.data.game.world.block.value.NoteBlockValue nv
                    ? nv.getPitch() : note.ordinal();
        } else if (type == com.github.steveice10.mc.protocol.data.game.world.block.value.PistonValueType.PUSHING
                || type == com.github.steveice10.mc.protocol.data.game.world.block.value.PistonValueType.PULLING) {
            action = type == com.github.steveice10.mc.protocol.data.game.world.block.value.PistonValueType.PUSHING ? 1 : 0;
            param = value instanceof com.github.steveice10.mc.protocol.data.game.world.block.value.PistonValue piston
                    ? piston.ordinal() : 0;
        } else if (value instanceof com.github.steveice10.mc.protocol.data.game.world.block.value.GenericBlockValue generic) {
            action = generic.getValue();
            param = 0;
        }
        if (!inWindow(pos.getY())) {
            return;
        }
        final int legacyBlockId = remapBlock(packet.getBlockId(), 0).blockId();
        sendPacket(new com.github.dirtpowered.betatorelease.legacy164.packet.data.BlockAction164(
                pos.getX(), shiftY(pos.getY()), pos.getZ(), action, param, legacyBlockId,
                this.dialect.blockActionShortY(), this.dialect.blockActionHasBlockId()));
    }

    private void onBlockBreakAnim(com.github.steveice10.mc.protocol.packet.ingame.server.world.ServerBlockBreakAnimPacket packet) {
        final Position pos = packet.getPosition();
        if (!inWindow(pos.getY())) {
            return;
        }
        final int stage = packet.getStage() == com.github.steveice10.mc.protocol.data.game.entity.player.BlockBreakStage.RESET
                ? -1 : packet.getStage().ordinal();
        sendPacket(new BlockBreakAnimation164(packet.getBreakerEntityId(), pos.getX(), shiftY(pos.getY()),
                pos.getZ(), stage));
    }

    private void onMultiBlockChange(ServerMultiBlockChangePacket packet) {
        final BlockChangeRecord[] records = packet.getRecords();
        if (records == null || records.length == 0) {
            return;
        }
        // 直接翻译为真正的 0x34 CHUNK_BLOCKS_UPDATE：按区块分组，1.2.1+ 每条 4 字节
        // (short packed + short blockState)，b1.8–1.1 无 payloadLength、三段数组布局，
        // 由 MultiBlockChange164 按方言统一编码，避免逐块 0x35 刷屏。
        final Map<Long, List<MultiBlockChange164.Record>> chunks = new LinkedHashMap<>();
        for (BlockChangeRecord record : records) {
            final Position pos = record.getPosition();
            final BlockState state = record.getBlock();
            updateCachedBlock(pos, state);
            if (state.getId() == 0) {
                this.tileCache.remove(new BlockPos(pos.getX(), pos.getY(), pos.getZ()));
            }
            if (!inWindow(pos.getY())) {
                continue;
            }
            final RemappedBlock remapped = remapBlock(state.getId(), state.getData());
            final int chunkX = pos.getX() >> 4;
            final int chunkZ = pos.getZ() >> 4;
            final long key = ((long) chunkX << 32) ^ (chunkZ & 0xFFFFFFFFL);
            List<MultiBlockChange164.Record> list = chunks.get(key);
            if (list == null) {
                list = new ArrayList<>();
                chunks.put(key, list);
            }
            list.add(new MultiBlockChange164.Record(pos.getX(), shiftY(pos.getY()), pos.getZ(),
                    remapped.blockId(), remapped.blockData()));
        }
        for (Map.Entry<Long, List<MultiBlockChange164.Record>> entry : chunks.entrySet()) {
            final int chunkX = (int) (entry.getKey() >> 32);
            final int chunkZ = (int) (long) entry.getKey();
            sendPacket(new MultiBlockChange164(chunkX, chunkZ, entry.getValue(),
                    this.dialect.mergedMultiBlockMeta()));
        }
    }

    private static String escapeLegacyJson(String s) {
        final StringBuilder sb = new StringBuilder(s.length() + 8);
        for (int i = 0; i < s.length(); i++) {
            final char c = s.charAt(i);
            switch (c) {
                case '\\': sb.append("\\\\"); break;
                case '"': sb.append("\\\""); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default:
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
            }
        }
        return sb.toString();
    }

    /** 1.12.2 方块实体 Text1..4 是 JSON 聊天组件字符串（可能是 "abc"、{text:"abc"} 或空串 ""）；
     * 1.6.4 的 UPDATE_SIGN 只收纯文本，所以要把 JSON 解码成裸字符串，不能把引号原样写在告示牌上。 */
    private static String legacyChatText(com.github.steveice10.opennbt.tag.builtin.Tag tag) {
        if (!(tag instanceof com.github.steveice10.opennbt.tag.builtin.StringTag stringTag)) {
            return "";
        }
        final String raw = stringTag.getValue();
        if (raw == null || raw.isEmpty()) {
            return "";
        }
        final String trimmed = raw.trim();
        if (trimmed.startsWith("\"") || trimmed.startsWith("{") || trimmed.startsWith("[")) {
            try {
                final com.google.gson.JsonElement parsed =
                        new com.google.gson.JsonParser().parse(trimmed);
                final StringBuilder out = new StringBuilder();
                collectChatText(parsed, out);
                return out.toString();
            } catch (Exception ignored) {
                // 非法 JSON 按纯文本处理，避免整行丢失
            }
        }
        return raw;
    }

    private static void collectChatText(com.google.gson.JsonElement element, StringBuilder out) {
        if (element == null || element.isJsonNull()) {
            return;
        }
        if (element.isJsonPrimitive()) {
            out.append(element.getAsString());
            return;
        }
        if (element.isJsonArray()) {
            for (com.google.gson.JsonElement child : element.getAsJsonArray()) {
                collectChatText(child, out);
            }
            return;
        }
        if (!element.isJsonObject()) {
            return;
        }
        final com.google.gson.JsonObject obj = element.getAsJsonObject();
        if (obj.has("text") && obj.get("text").isJsonPrimitive()) {
            out.append(obj.get("text").getAsString());
        }
        if (obj.has("extra") && obj.get("extra").isJsonArray()) {
            for (com.google.gson.JsonElement child : obj.getAsJsonArray("extra")) {
                collectChatText(child, out);
            }
        }
    }

    private int legacyEffectId(com.github.steveice10.mc.protocol.data.game.entity.Effect effect) {
        try {
            final Object id = com.github.steveice10.mc.protocol.data.MagicValues.value(Integer.class, effect);
            // 1.5.2 的 mk 注册表只注册到 20（发 21–23 会 NPE）；1.6.1+ 到 23；更老保守到 19。
            final int max = this.dialect.protocolVersion() >= 73 ? 23
                    : this.dialect.protocolVersion() >= 51 ? 20 : 19;
            if (id instanceof Integer value && value >= 1 && value <= max) {
                return value;
            }
        } catch (RuntimeException ignored) {
        }
        return -1;
    }

    /** 1.6.4 客户端对属性/药水等包会强转活体或直接抛异常，非活体实体必须跳过。 */
    private boolean canReceiveLivingPacket(int entityId) {
        final TrackedEntity tracked = trackedEntities.get(entityId);
        return tracked == null || tracked.kind == TrackedEntity.MOB || tracked.kind == TrackedEntity.PLAYER;
    }

    private static int legacyWorldEventId(com.github.steveice10.mc.protocol.data.game.world.effect.WorldEffect effect) {
        try {
            final Object id = com.github.steveice10.mc.protocol.data.MagicValues.value(Integer.class, effect);
            if (id instanceof Integer value) {
                return value;
            }
        } catch (RuntimeException ignored) {
        }
        return -1;
    }

    private int legacyWorldEventData(com.github.steveice10.mc.protocol.data.game.world.effect.WorldEffectData data) {
        if (data instanceof com.github.steveice10.mc.protocol.data.game.world.effect.BreakBlockEffectData breakBlock) {
            // 2001 的 data 低 12 位是方块 id（高 4 位 meta）：1.13+ 方块经 ViaBackwards 降级后
            // 可能是 1.6.4 不存在的 id（如海草/海带 → double_plant 175），客户端 aqz.s[id] 为 null
            // 会直接 NPE 崩端（bfl.a 2001 分支）。必须和区块/BlockChange 走同一套方块映射。
            final com.github.dirtpowered.betatorelease.data.remap.BlockMappings.RemappedBlock remapped =
                    remapBlock(breakBlock.getBlockState().getId(), breakBlock.getBlockState().getData());
            return (remapped.blockId() & 0xFFF) | ((remapped.blockData() & 0xF) << 12);
        }
        if (data instanceof com.github.steveice10.mc.protocol.data.game.world.effect.BreakPotionEffectData potion) {
            return potion.getPotionId();
        }
        if (data instanceof com.github.steveice10.mc.protocol.data.game.world.effect.BonemealGrowEffectData grow) {
            return grow.getParticleCount();
        }
        if (data instanceof com.github.steveice10.mc.protocol.data.game.world.effect.RecordEffectData record) {
            return record.getRecordId();
        }
        if (data instanceof com.github.steveice10.mc.protocol.data.game.world.effect.SmokeEffectData smoke) {
            return smoke.ordinal();
        }
        return 0;
    }

    private static String legacyParticleName(com.github.steveice10.mc.protocol.data.game.world.Particle particle) {
        switch (particle) {
            case EXPLOSION_NORMAL: return "explode";
            case EXPLOSION_LARGE: return "largeexplode";
            case EXPLOSION_HUGE: return "hugeexplosion";
            case FIREWORKS_SPARK: return "fireworksSpark";
            case WATER_BUBBLE: return "bubble";
            case WATER_SPLASH: return "splash";
            case WATER_WAKE: return "wake";
            case SUSPENDED: return "suspended";
            case SUSPENDED_DEPTH: return "depthsuspend";
            case CRIT: return "crit";
            case CRIT_MAGIC: return "magicCrit";
            case SMOKE_NORMAL: return "smoke";
            case SMOKE_LARGE: return "largesmoke";
            case SPELL: return "spell";
            case SPELL_INSTANT: return "instantSpell";
            case SPELL_MOB: return "mobSpell";
            case SPELL_MOB_AMBIENT: return "mobSpellAmbient";
            case SPELL_WITCH: return "witchMagic";
            case DRIP_WATER: return "dripWater";
            case DRIP_LAVA: return "dripLava";
            case VILLAGER_ANGRY: return "angryVillager";
            case VILLAGER_HAPPY: return "happyVillager";
            case TOWN_AURA: return "townaura";
            case NOTE: return "note";
            case PORTAL: return "portal";
            case ENCHANTMENT_TABLE: return "enchantmenttable";
            case FLAME: return "flame";
            case LAVA: return "lava";
            case FOOTSTEP: return "footstep";
            case CLOUD: return "cloud";
            case REDSTONE: return "reddust";
            case SNOWBALL: return "snowballpoof";
            case SNOW_SHOVEL: return "snowshovel";
            case SLIME: return "slime";
            case HEART: return "heart";
            case WATER_DROP: return "droplet";
            case ITEM_TAKE: return "take";
            default: return null;
        }
    }

    private static int legacyNotificationId(com.github.steveice10.mc.protocol.data.game.world.notify.ClientNotification notification) {
        try {
            final Object id = com.github.steveice10.mc.protocol.data.MagicValues.value(Integer.class, notification);
            if (id instanceof Integer value && value >= 0 && value <= 5) {
                return value;
            }
        } catch (RuntimeException ignored) {
        }
        return -1;
    }

    private static int legacyNotificationValue(com.github.steveice10.mc.protocol.data.game.world.notify.ClientNotificationValue value) {
        try {
            final Object id = com.github.steveice10.mc.protocol.data.MagicValues.value(Integer.class, value);
            if (id instanceof Integer number) {
                return number;
            }
        } catch (RuntimeException ignored) {
        }
        return 0;
    }

    /** 把 legacy 裸品牌字节包成现代字符串负载。 */
    private static byte[] prefixedUtf8Payload(byte[] rawUtf8, int maxChars) {
        String text = rawUtf8 == null ? "" : new String(rawUtf8, java.nio.charset.StandardCharsets.UTF_8);
        if (text.length() > maxChars) {
            text = text.substring(0, maxChars);
        }
        final byte[] utf8 = text.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        final java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream(utf8.length + 5);
        int len = utf8.length;
        while ((len & ~0x7F) != 0) {
            out.write((len & 0x7F) | 0x80);
            len >>>= 7;
        }
        out.write(len);
        out.write(utf8, 0, utf8.length);
        return out.toByteArray();
    }

    private static byte[] brandPayload(byte[] raw) {
        int len = raw == null ? 0 : raw.length;
        int varLen = (len & 0x7F) == len ? 1 : (len < 0x4000 ? 2 : 3);
        byte[] out = new byte[varLen + len];
        int value = len;
        int i = 0;
        while ((value & ~0x7F) != 0) {
            out[i++] = (byte) ((value & 0x7F) | 0x80);
            value >>>= 7;
        }
        out[i++] = (byte) value;
        if (len > 0) System.arraycopy(raw, 0, out, i, len);
        return out;
    }

    private static String legacyPluginChannel(String channel) {
        if (channel == null) {
            return null;
        }
        if (channel.equalsIgnoreCase("minecraft:brand")) {
            return "MC|Brand";
        }
        if (channel.regionMatches(true, 0, "MC|", 0, 3)) {
            return channel;
        }
        if (channel.regionMatches(true, 0, "REGISTER", 0, 8)) {
            return "REGISTER";
        }
        if (channel.regionMatches(true, 0, "UNREGISTER", 0, 10)) {
            return "UNREGISTER";
        }
        return null;
    }

    private static String legacyPaintingTitle(com.github.steveice10.mc.protocol.data.game.entity.type.PaintingType type) {
        switch (type) {
            case KEBAB: return "Kebab";
            case AZTEC: return "Aztec";
            case ALBAN: return "Alban";
            case AZTEC2: return "Aztec2";
            case BOMB: return "Bomb";
            case PLANT: return "Plant";
            case WASTELAND: return "Wasteland";
            case POOL: return "Pool";
            case COURBET: return "Courbet";
            case SEA: return "Sea";
            case SUNSET: return "Sunset";
            case CREEBET: return "Creebet";
            case WANDERER: return "Wanderer";
            case GRAHAM: return "Graham";
            case MATCH: return "Match";
            case BUST: return "Bust";
            case STAGE: return "Stage";
            case VOID: return "Void";
            case SKULL_AND_ROSES: return "SkullAndRoses";
            case WITHER: return "Wither";
            case FIGHTERS: return "Fighters";
            case POINTER: return "Pointer";
            case PIG_SCENE: return "Pigscene";
            case BURNING_SKULL: return "BurningSkull";
            case SKELETON: return "Skeleton";
            case DONKEY_KONG: return "DonkeyKong";
            default: return "Kebab";
        }
    }

    /**
     * 1.12 的 EntityStatus 枚举序：0 TIPPED_ARROW、1 RABBIT_JUMP、2 LIVING_HURT、3 LIVING_DEATH、
     * 4 IRON_GOLEM_ATTACK……；1.6.4 的状态字节同样是 2 受伤、3 死亡、4 铁傀儡攻击、
     * 6/7 驯服、8 狼甩水、10 羊吃草、18 爱心等。1.0–1.5 只保留 2/3，
     * 避免把 1.6 才有的状态塞给更老客户端。
     */
    private static int mapEntityStatus(com.github.steveice10.mc.protocol.data.game.entity.EntityStatus status,
                                       int protocolVersion) {
        if (status == null) {
            return -1;
        }
        // 1.6.4 的 0x26 状态 0–20 与现代枚举前段基本一一对应；1.0–1.5 只保留最通用的受伤/死亡，
        // 避免把 1.6 才有的繁殖/粒子状态塞给更老客户端。
        return switch (status) {
            case LIVING_HURT -> 2;
            case LIVING_DEATH -> 3;
            case IRON_GOLEM_ATTACK -> protocolVersion >= 73 ? 4 : -1;
            case TAMEABLE_TAMING_FAILED -> protocolVersion >= 73 ? 6 : -1;
            case TAMEABLE_TAMING_SUCCEEDED -> protocolVersion >= 73 ? 7 : -1;
            case WOLF_SHAKE_WATER -> protocolVersion >= 73 ? 8 : -1;
            case PLAYER_FINISH_USING_ITEM -> protocolVersion >= 73 ? 9 : -1;
            case SHEEP_GRAZE_OR_TNT_CART_EXPLODE -> protocolVersion >= 73 ? 10 : -1;
            case IRON_GOLEM_HOLD_POPPY -> protocolVersion >= 73 ? 11 : -1;
            case VILLAGER_MATE -> protocolVersion >= 73 ? 12 : -1;
            case VILLAGER_ANGRY -> protocolVersion >= 73 ? 13 : -1;
            case VILLAGER_HAPPY -> protocolVersion >= 73 ? 14 : -1;
            case WITCH_EMIT_PARTICLES -> protocolVersion >= 73 ? 15 : -1;
            case ZOMBIE_VILLAGER_CURE -> protocolVersion >= 73 ? 16 : -1;
            case FIREWORK_EXPLODE -> protocolVersion >= 73 ? 17 : -1;
            case ANIMAL_EMIT_HEARTS -> protocolVersion >= 73 ? 18 : -1;
            case SQUID_RESET_ROTATION -> protocolVersion >= 73 ? 19 : -1;
            case MOB_EMIT_SMOKE -> protocolVersion >= 73 ? 20 : -1;
            default -> -1;
        };
    }

    private static boolean hasItemStackMetadata(EntityMetadata[] metadata) {
        if (metadata == null) {
            return false;
        }
        for (EntityMetadata entry : metadata) {
            if (entry != null && entry.getValue() instanceof com.github.steveice10.mc.protocol.data.game.entity.metadata.ItemStack stack
                    && stack.getId() > 0 && stack.getAmount() > 0) {
                return true;
            }
        }
        return false;
    }

    private void onEntityMetadata(ServerEntityMetadataPacket packet) {
        final TrackedEntity tracked = this.trackedEntities.get(packet.getEntityId());
        if (tracked != null && tracked.kind == TrackedEntity.ITEM) {
            for (com.github.steveice10.mc.protocol.data.game.entity.metadata.EntityMetadata entry
                    : packet.getMetadata()) {
                if (entry != null && entry.getValue() instanceof com.github.steveice10.mc.protocol.data.game.entity.metadata.ItemStack stack) {
                    tracked.itemStack = stack;
                    break;
                }
            }
            if (tracked.itemStack != null && inWindow(tracked.y)) {
                spawnTrackedEntity(tracked);
            }
            return;
        }
        if (tracked != null) {
            tracked.metadata = packet.getMetadata();
            if (!tracked.visible) {
                if (tracked.kind == TrackedEntity.OBJECT
                        && tracked.objectType == com.github.steveice10.mc.protocol.data.game.entity.type.object.ObjectType.ITEM
                        && inWindow(tracked.y)
                        && hasItemStackMetadata(packet.getMetadata())) {
                    spawnTrackedEntity(tracked);
                }
                return;
            }
        }
        if (this.dialect.protocolVersion() >= 73) {
            final EntityMetadata[] legacyMeta = withDisplayName(packet.getEntityId(), packet.getMetadata());
            final com.github.steveice10.mc.protocol.data.game.entity.type.MobType mobType =
                    this.legacyMobTypes.get(packet.getEntityId());
            if (EntityMetadata164.hasLegacyEntries(mobType, legacyMeta)) {
                sendPacket(new EntityMetadata164(packet.getEntityId(), mobType, legacyMeta, this.dialect.protocolVersion()));
            }
            return;
        }
        // 1.0–1.5.2：名称/药水/箭数/物品的 DataWatcher 索引与 1.6.4 不同，
        // 由 EntityMetadataLegacy 按世代单独写；只转发有把握的基础字段。
        final String display = this.dialect.protocolVersion() >= 51
                ? resolveLegacyDisplayName(packet.getEntityId(), packet.getMetadata())
                : null;
        sendPacket(new com.github.dirtpowered.betatorelease.legacy164.packet.data.EntityMetadataLegacy(
                packet.getEntityId(), this.dialect.protocolVersion(),
                this.legacyMobTypes.get(packet.getEntityId()), packet.getMetadata(), display));
    }

    /**
     * 给生物补上 1.6.4 的 index 2（名称）和 index 3（名称可见）。
     * 服务端已有自定义名称时保留自定义名称；没有时才使用客户端 locale 对应的本地化名称。
     * 1.0–1.4 的 metadata 字段布局不同，不能塞这段，否则会整条流错位。
     */
    /** 只发送名称两条记录，按客户端世代选择 5/6 或 10/11。 */
    private void sendDisplayName(int entityId, EntityMetadata[] metadata) {
        String display = null;
        if (metadata != null) {
            for (EntityMetadata entry : metadata) {
                if (entry != null && entry.getId() == 10 && entry.getValue() instanceof String text
                        && !text.trim().isEmpty()) {
                    display = text;
                    break;
                }
            }
        }
        if (display == null || display.trim().isEmpty()) {
            return;
        }
        sendPacket(new NameTagLegacy(entityId, display, this.dialect.protocolVersion()));
    }

    /**
     * 1.4.6–1.5.2 的名称：优先服务端自定义名（现代索引 2/10），
     * 没名字时只给当前版本没有的高版本生物补本地化名称。
     */
    private String resolveLegacyDisplayName(int entityId, EntityMetadata[] metadata) {
        String custom = null;
        if (metadata != null) {
            for (EntityMetadata entry : metadata) {
                if (entry == null) {
                    continue;
                }
                if (entry.getId() == 2 || entry.getId() == 10) {
                    final Object raw = entry.getValue();
                    if (raw instanceof String || raw instanceof com.github.steveice10.mc.protocol.data.message.Message) {
                        final String text = asPlainText(raw);
                        if (!text.trim().isEmpty()) {
                            custom = text;
                            break;
                        }
                    }
                }
            }
        }
        if (custom != null && !custom.trim().isEmpty()) {
            this.legacyCustomNames.put(entityId, custom);
            return custom;
        }
        custom = this.legacyCustomNames.get(entityId);
        if (custom != null && !custom.trim().isEmpty()) {
            return custom;
        }
        final MobType type = this.legacyMobTypes.get(entityId);
        if (type != null && MobNames.needsLabel(type, this.dialect.protocolVersion())) {
            return MobNames.displayName(type, effectiveLocale());
        }
        return "";
    }

    private EntityMetadata[] withDisplayName(int entityId, EntityMetadata[] metadata) {
        final MobType type = this.legacyMobTypes.get(entityId);
        if (type == null) {
            return metadata;
        }
        final java.util.List<EntityMetadata> out = new java.util.ArrayList<>();
        String customName = null;
        if (metadata != null) {
            for (EntityMetadata entry : metadata) {
                if (entry == null) {
                    continue;
                }
                final int entryId = entry.getId();
                final Object rawValue = entry.getValue();
                if (entryId == 2) {
                    if (rawValue instanceof String
                            || rawValue instanceof com.github.steveice10.mc.protocol.data.message.Message) {
                        final String text = asPlainText(rawValue);
                        if (!text.trim().isEmpty()) {
                            customName = text;
                        }
                        continue;
                    }
                    out.add(entry);
                    continue;
                }
                if (entryId == 10) {
                    if (rawValue instanceof String
                            || rawValue instanceof com.github.steveice10.mc.protocol.data.message.Message) {
                        final String text = asPlainText(rawValue);
                        if (!text.trim().isEmpty()) {
                            customName = text;
                        }
                        continue;
                    }
                    // 1.12 的 10 号在生物上是箭数(Integer)，不能把数字箭数当名称丢掉。
                    out.add(entry);
                    continue;
                }
                if (entryId == 3 && rawValue instanceof Boolean) {
                    continue;
                }
                if (entryId == 11 && rawValue instanceof Boolean) {
                    continue;
                }
                out.add(entry);
            }
        }
        if (customName != null && !customName.trim().isEmpty()) {
            this.legacyCustomNames.put(entityId, customName);
        } else {
            customName = this.legacyCustomNames.get(entityId);
        }
        final String display;
        if (customName != null && !customName.trim().isEmpty()) {
            // 服务端自定义名优先，原生生物也显示。
            display = customName;
        } else {
            // 只有当前客户端版本没有的高版本生物才补默认名称；
            // 猪、僵尸、末影人这类原生生物保持原版，不显示名字。
            if (!MobNames.needsLabel(type, this.dialect.protocolVersion())) {
                return out.toArray(new EntityMetadata[0]);
            }
            display = MobNames.displayName(type, effectiveLocale());
        }
        if (display == null || display.isEmpty()) {
            return out.toArray(new EntityMetadata[0]);
        }
        // 1.6.x 的 EntityLiving 把自定义名称放在 DataWatcher 10/11，
        // 不是基类 Entity 的 2/3；用错索引客户端完全不会渲染名字。
        out.add(new EntityMetadata(10, MetadataType.STRING, display));
        out.add(new EntityMetadata(11, MetadataType.BOOLEAN, true));
        return out.toArray(new EntityMetadata[0]);
    }

    private static String asPlainText(Object value) {
        if (value == null) {
            return "";
        }
        if (value instanceof com.github.steveice10.mc.protocol.data.message.Message message) {
            final String text = message.getFullText();
            return text == null ? "" : text;
        }
        return String.valueOf(value);
    }

    private String effectiveLocale() {
        if (this.cachedLocale != null && !this.cachedLocale.trim().isEmpty()) {
            return this.cachedLocale;
        }
        return this.server.getConfiguration().getLocale().getCode();
    }

    /** 客户端切换语言后，立即刷新已出现生物的名称标签。 */
    private void refreshNameTags() {
        if (this.dialect.protocolVersion() < 51) {
            return;
        }
        for (Integer entityId : new java.util.ArrayList<>(this.legacyMobTypes.keySet())) {
            if (isHiddenTracked(entityId)) {
                continue;
            }
            sendDisplayName(entityId, withDisplayName(entityId, new EntityMetadata[0]));
        }
    }

    private void onEntityProperties(ServerEntityPropertiesPacket packet) {
        if (!supportsUpdateAttributes()) {
            // 1.4.6–1.5.2 客户端没有 0x2C；PreNetty 无长度前缀，发未知 id 会直接解析错位。
            return;
        }
        if (isHiddenTracked(packet.getEntityId()) || !canReceiveLivingPacket(packet.getEntityId())) {
            return;
        }
        sendPacket(new EntityProperties164(packet.getEntityId(), packet.getAttributes(),
                this.dialect.protocolVersion() >= 74));
    }

    private void onServerHeldItem(ServerPlayerChangeHeldItemPacket packet) {
        if (!this.dialect.hasCarriedItem()) {
            // 1.4.2 及更早没有 0x10；发出去客户端会直接报 Bad packet id 16 断线。
            return;
        }
        sendPacket(new SetCarriedItem164(packet.getSlot(), this.dialect.heldItemWide()));
    }

    /**
     * 回应服务器列表探测。1.4+ 用 §1\0协议\0版本\0MOTD\0在线\0上限；
     * b1.7.3 及更早用 MOTD§在线§上限。只回 0xFF 后即关闭，不进登录流程。
     */
    private void respondPing(com.github.dirtpowered.betatorelease.legacy164.packet.data.LegacyPing164 ping) {
        final String motd = "\u00a7a\u00a7lLegacyBridge \u00a77| \u00a7f1.7.3-1.6.4";
        String response;
        if (ping.isModernPing()) {
            int proto = ping.protocolVersion();
            if (proto < 0) {
                proto = 78;
            }
            response = "\u00a71\u0000" + proto + "\u0000" + legacyVersionName(proto)
                    + "\u0000" + motd + "\u0000" + 0 + "\u0000" + 20;
        } else {
            response = motd + "\u00a7" + 0 + "\u00a7" + 20;
        }
        this.channel.writeAndFlush(new com.github.dirtpowered.betatorelease.legacy164.packet.data.DisconnectPacket164(response))
                .addListener(f -> this.channel.close());
    }

    private static String legacyVersionName(int protocol) {
        switch (protocol) {
            case 78: return "1.6.4";
            case 74: return "1.6.2";
            case 73: return "1.6.1";
            case 61: return "1.5.2";
            case 60: return "1.5.1";
            case 51: return "1.4.7";
            case 49: return "1.4.5";
            case 47: return "1.4.2";
            case 39: return "1.3.2";
            case 29: return "1.2.5";
            case 28: return "1.2.4";
            case 27: return "1.2.3";
            case 25: return "1.2.1";
            case 23: return "1.1";
            case 22: return "1.0";
            case 17: return "b1.8.1";
            case 14: return "b1.7.3";
            default: return "1.6.4";
        }
    }

    /**
     * 1.6.4 地图是「一列一个包」，现代 MapData 是整块矩形，这里按列拆包。
     * 先发 0x83 子类型 2（缩放），再逐列发子类型 0（颜色列）。
     */
    private void sendLegacyMap(com.github.steveice10.mc.protocol.packet.ingame.server.world.ServerMapDataPacket map) {
        final com.github.steveice10.mc.protocol.data.game.world.map.MapData data = map.getData();
        if (data == null) {
            return;
        }
        sendPacket(new com.github.dirtpowered.betatorelease.legacy164.packet.data.MapData164(
                map.getMapId(), new byte[]{2, map.getScale()}, this.dialect.mapLengthShort()));
        final int columns = data.getColumns();
        final int rows = data.getRows();
        final byte[] colors = data.getData();
        if (columns <= 0 || rows <= 0 || colors == null || colors.length < columns * rows) {
            return;
        }
        for (int col = 0; col < columns; col++) {
            final byte[] payload = new byte[3 + rows];
            payload[0] = 0;
            payload[1] = (byte) (data.getX() + col);
            payload[2] = (byte) data.getY();
            for (int row = 0; row < rows; row++) {
                payload[3 + row] = MapColorRemap.remap(colors[row * columns + col]);
            }
            sendPacket(new com.github.dirtpowered.betatorelease.legacy164.packet.data.MapData164(
                    map.getMapId(), payload, this.dialect.mapLengthShort()));
        }
    }

    /** 现代方块实体 NBT 的 id（minecraft:xxx）改成 1.6.4 认的短名，其余字段原样克隆。 */
    /** 1.6.1 客户端收到 0x82 时要求该坐标已经是 BlockSign，否则只打印
     * "Unable to locate sign" 并丢弃文本。区块串流里若该位置尚未生成方块实体，
     * 先补一个 0x35 把方块设为站立告示牌(63)，客户端会即时创建 TileEntitySign。 */
    /** 从缓存的 1.12.2 区块读取某坐标对应的 1.6.4 方块 id/数据值（客户端本地 y）。 */
    private RemappedBlock legacyBlockAtClientPos(int clientX, int clientY, int clientZ) {
        final int serverY = clientY - worldShift;
        final Column column = chunkCache.get(chunkKey(clientX >> 4, clientZ >> 4));
        if (column == null) {
            return null;
        }
        final Chunk[] sections = column.getChunks();
        final int sec = serverY >> 4;
        if (sections == null || sec < 0 || sec >= sections.length || sections[sec] == null
                || sections[sec].getBlocks() == null) {
            return null;
        }
        final BlockState state = sections[sec].getBlocks().get(clientX & 15, serverY & 15, clientZ & 15);
        if (state == null || state.getId() == 0) {
            return null;
        }
        return remapBlock(state.getId(), state.getData());
    }

    /**
     * 老客户端在区块加载时不会为 BlockContainer 自动创建 TileEntity（只收到方块 id 的话
     * 头颅不可见、信标无光束、刷怪笼无旋转生物）。先补一个同 id/meta 的 BlockChange，
     * 让客户端走 BlockContainer.onBlockAdded 建出对应 TileEntity，再发方块实体数据。
     */
    private void sendTileBlockEnsure(int clientX, int clientY, int clientZ, int fallbackId) {
        final RemappedBlock mapped = legacyBlockAtClientPos(clientX, clientY, clientZ);
        final int blockId = mapped != null ? mapped.blockId() : fallbackId;
        final int meta = mapped != null ? mapped.blockData() : (blockId == 144 ? 1 : 0);
        if (blockId <= 0) {
            return;
        }
        final boolean modernY = this.dialect.protocolVersion() >= 39;
        // 先发空气再发真实方块：如果客户端该位置已经是同 id/meta（区块已加载），
        // World.setBlock 会因 "id 与 meta 都没变" 直接 return，不会创建 TileEntity；
        // 先清成空气再重新放置，保证 BlockContainer.onBlockAdded 一定建出对应
        // TileEntitySkull / TileEntityBeacon / TileEntityMobSpawner 等。
        sendPacket(new BlockChange164(clientX, clientY, clientZ, 0, 0, modernY));
        sendPacket(new BlockChange164(clientX, clientY, clientZ, blockId, meta, modernY));
    }

    private void sendSignUpdate(UpdateSign164 sign) {
        // 保留服务端告示牌的朝向元数据：1.6.4 客户端只有单面文本，
        // 若强行写成站立牌 meta=0（朝南）而服务端 front_text 朝北，玩家从文字面
        // 编辑时会被现代服务端当成编辑背面（back_text）。从缓存的 1.12.2 区块里
        // 读取真实的告示牌方块 id/朝向，保证客户端渲染面与服务端正面一致。
        sendTileBlockEnsure(sign.getX(), sign.getY(), sign.getZ(), 63);
        sendPacket(sign);
    }

    private void sendTileNow(BlockPos key, TileSnapshot snap) {
        if (snap == null || !inWindow(key.y())) {
            return;
        }
        if (!this.loadedChunks.contains(chunkKey(key.x() >> 4, key.z() >> 4))) {
            return;
        }
        final int clientY = shiftY(key.y());
        if (snap.kind == 0) {
            sendSignUpdate(new UpdateSign164(key.x(), clientY, key.z(), snap.lines));
        } else if (snap.kind == 1) {
            sendTileBlockEnsure(key.x(), clientY, key.z(), 52);
            sendPacket(new com.github.dirtpowered.betatorelease.legacy164.packet.data.BlockEntityData12(
                    key.x(), clientY, key.z(), 1, snap.spawnerEntity, 0, 0));
        } else if (snap.kind == 2) {
            final int action = legacyTileAction(snap.type);
            if (action < 0) {
                return;
            }
            final int fallbackId = switch (snap.type) {
                case MOB_SPAWNER -> 52;
                case COMMAND_BLOCK -> 137;
                case BEACON -> 138;
                case SKULL -> 144;
                default -> 0;
            };
            sendTileBlockEnsure(key.x(), clientY, key.z(), fallbackId);
            // 1.6.4 ge 客户端只按 action 分派：1 仅刷怪笼、2 命令块、3 信标、4 头颅，其余忽略。
            sendPacket(new com.github.dirtpowered.betatorelease.legacy164.packet.data.BlockEntityData164(
                    key.x(), clientY, key.z(), action, legacyTileNbt(snap.nbt, snap.type, key.x(), clientY, key.z()), true));
        }
    }

    private static int legacyTileAction(com.github.steveice10.mc.protocol.data.game.world.block.UpdatedTileType type) {
        if (type == null) {
            return -1;
        }
        return switch (type) {
            case MOB_SPAWNER -> 1;
            case COMMAND_BLOCK -> 2;
            case BEACON -> 3;
            case SKULL -> 4;
            default -> -1;
        };
    }

    /** 区块已到达或窗口滚动后调用；未加载区块的方块实体留到 markChunkLoaded 再补发。 */
    private void sendOrQueueTile(BlockPos key) {
        sendTileNow(key, this.tileCache.get(key));
    }

    private void replayTiles() {
        for (Map.Entry<BlockPos, TileSnapshot> entry : this.tileCache.entrySet()) {
            sendTileNow(entry.getKey(), entry.getValue());
        }
    }

    private void markChunkLoaded(int chunkX, int chunkZ) {
        final long key = chunkKey(chunkX, chunkZ);
        this.loadedChunks.add(key);
        for (Map.Entry<BlockPos, TileSnapshot> entry : this.tileCache.entrySet()) {
            final BlockPos pos = entry.getKey();
            if ((pos.x() >> 4) == chunkX && (pos.z() >> 4) == chunkZ) {
                sendTileNow(pos, entry.getValue());
            }
        }
    }

    private static long chunkKey(int chunkX, int chunkZ) {
        return ((long) chunkX << 32) ^ (chunkZ & 0xffffffffL);
    }

    /**
     * 1.12 的刷怪笼 NBT 是 SpawnData.id="minecraft:zombie"；1.2 的 0x84 需要
     * 1.2.5 EntityList 里的数字 id（Pig=90、Zombie=54 等）。
     */
    private static int legacySpawnerEntityId(com.github.steveice10.opennbt.tag.builtin.CompoundTag nbt) {
        if (nbt == null) {
            return -1;
        }
        String id = null;
        final com.github.steveice10.opennbt.tag.builtin.Tag spawnData = nbt.get("SpawnData");
        if (spawnData instanceof com.github.steveice10.opennbt.tag.builtin.CompoundTag spawnCompound) {
            id = stringTagValue(spawnCompound.get("id"));
        }
        if (id == null) {
            id = stringTagValue(nbt.get("EntityId"));
        }
        if (id == null) {
            return -1;
        }
        if (id.startsWith("minecraft:")) {
            id = id.substring("minecraft:".length());
        }
        return switch (id) {
            case "item" -> 1;
            case "xp_orb" -> 2;
            case "painting" -> 9;
            case "arrow" -> 10;
            case "snowball" -> 11;
            case "fireball" -> 12;
            case "small_fireball" -> 13;
            case "ender_pearl" -> 14;
            case "eye_of_ender_signal" -> 15;
            case "potion" -> 16;
            case "xp_bottle" -> 17;
            case "tnt" -> 20;
            case "falling_block" -> 21;
            case "minecart" -> 40;
            case "boat" -> 41;
            case "creeper" -> 50;
            case "skeleton", "wither_skeleton", "stray" -> 51;
            case "spider" -> 52;
            case "giant" -> 53;
            case "zombie", "zombie_villager", "husk" -> 54;
            case "slime" -> 55;
            case "ghast" -> 56;
            case "zombie_pigman" -> 57;
            case "enderman" -> 58;
            case "cave_spider" -> 59;
            case "silverfish" -> 60;
            case "blaze" -> 61;
            case "lava_slime", "magma_cube" -> 62;
            case "ender_dragon" -> 63;
            case "pig" -> 90;
            case "sheep" -> 91;
            case "cow" -> 92;
            case "chicken" -> 93;
            case "squid" -> 94;
            case "wolf" -> 95;
            case "mooshroom" -> 96;
            case "snowman" -> 97;
            case "ocelot" -> 98;
            case "iron_golem" -> 99;
            case "villager" -> 120;
            // 高版本新增生物在 1.2.5 没有数字 id；回退到僵尸，避免刷怪笼不工作/客户端越界。
            default -> 54;
        };
    }

    private static String legacySpawnerEntityName(com.github.steveice10.opennbt.tag.builtin.CompoundTag nbt) {
        if (nbt == null) return "Zombie";
        String id = null;
        final com.github.steveice10.opennbt.tag.builtin.Tag spawnData = nbt.get("SpawnData");
        if (spawnData instanceof com.github.steveice10.opennbt.tag.builtin.CompoundTag spawnCompound) {
            id = stringTagValue(spawnCompound.get("id"));
        }
        if (id == null) id = stringTagValue(nbt.get("EntityId"));
        if (id == null || id.isEmpty()) return "Zombie";
        if (id.startsWith("minecraft:")) id = id.substring("minecraft:".length());
        // 1.6.4 nt EntityList 精确类名表；高版本新增生物回退 Zombie，否则渲染刷怪笼时 NPE/空。
        return switch (id) {
            case "item" -> "Item";
            case "xp_orb", "experience_orb" -> "XPOrb";
            case "leash_knot" -> "LeashKnot";
            case "painting" -> "Painting";
            case "arrow", "spectral_arrow", "tipped_arrow" -> "Arrow";
            case "snowball" -> "Snowball";
            case "fireball" -> "Fireball";
            case "small_fireball", "dragon_fireball" -> "SmallFireball";
            case "ender_pearl" -> "ThrownEnderpearl";
            case "eye_of_ender_signal", "eye_of_ender" -> "EyeOfEnderSignal";
            case "potion", "splash_potion", "lingering_potion" -> "ThrownPotion";
            case "xp_bottle", "experience_bottle" -> "ThrownExpBottle";
            case "item_frame" -> "ItemFrame";
            case "wither_skull", "wither_head_projectile" -> "WitherSkull";
            case "tnt", "primed_tnt" -> "PrimedTnt";
            case "falling_block" -> "FallingSand";
            case "fireworks_rocket" -> "FireworksRocketEntity";
            case "boat" -> "Boat";
            case "minecart", "minecart_rideable" -> "MinecartRideable";
            case "chest_minecart", "minecart_chest" -> "MinecartChest";
            case "furnace_minecart", "minecart_furnace" -> "MinecartFurnace";
            case "tnt_minecart", "minecart_tnt" -> "MinecartTNT";
            case "hopper_minecart", "minecart_hopper" -> "MinecartHopper";
            case "spawner_minecart", "minecart_spawner" -> "MinecartSpawner";
            case "creeper" -> "Creeper";
            case "skeleton", "stray", "wither_skeleton" -> "Skeleton";
            case "spider" -> "Spider";
            case "giant", "zombie_giant" -> "Giant";
            case "zombie", "husk", "zombie_villager", "drowned" -> "Zombie";
            case "slime" -> "Slime";
            case "ghast" -> "Ghast";
            case "zombie_pigman", "zombified_piglin" -> "PigZombie";
            case "enderman" -> "Enderman";
            case "cave_spider" -> "CaveSpider";
            case "silverfish" -> "Silverfish";
            case "blaze" -> "Blaze";
            case "lava_slime", "magma_cube" -> "LavaSlime";
            case "ender_dragon" -> "EnderDragon";
            case "wither_boss", "wither" -> "WitherBoss";
            case "bat" -> "Bat";
            case "witch" -> "Witch";
            case "pig" -> "Pig";
            case "sheep" -> "Sheep";
            case "cow" -> "Cow";
            case "chicken" -> "Chicken";
            case "squid" -> "Squid";
            case "wolf" -> "Wolf";
            case "mooshroom" -> "MushroomCow";
            case "snowman", "snow_golem" -> "SnowMan";
            case "ocelot", "cat" -> "Ozelot";
            case "iron_golem", "villager_golem" -> "VillagerGolem";
            case "horse" -> "EntityHorse";
            case "villager" -> "Villager";
            case "ender_crystal" -> "EnderCrystal";
            default -> "Zombie";
        };
    }

    private static String stringTagValue(com.github.steveice10.opennbt.tag.builtin.Tag tag) {
        if (tag instanceof com.github.steveice10.opennbt.tag.builtin.StringTag stringTag) {
            return stringTag.getValue();
        }
        return null;
    }

    private static com.github.steveice10.opennbt.tag.builtin.CompoundTag legacyTileNbt(
            com.github.steveice10.opennbt.tag.builtin.CompoundTag source,
            com.github.steveice10.mc.protocol.data.game.world.block.UpdatedTileType type,
            int clientX, int clientY, int clientZ) {
        final com.github.steveice10.opennbt.tag.builtin.CompoundTag copy =
                new com.github.steveice10.opennbt.tag.builtin.CompoundTag("");
        if (source != null) {
            for (com.github.steveice10.opennbt.tag.builtin.Tag tag : source) {
                copy.put(tag.clone());
            }
        }
        // 1.6.4 客户端 TileEntity.a(NBT) 会重新读取 x/y/z 覆盖实体坐标；
        // 现代服务端 NBT 带的是 1.12.2 上游坐标（y=164）或干脆缺省，不覆盖就会把
        // 头颅/信标/刷怪笼的 TileEntity 挪到窗口外（表现为头颅不可见、信标无光束）。
        copy.put(new com.github.steveice10.opennbt.tag.builtin.IntTag("x", clientX));
        copy.put(new com.github.steveice10.opennbt.tag.builtin.IntTag("y", clientY));
        copy.put(new com.github.steveice10.opennbt.tag.builtin.IntTag("z", clientZ));
        copy.put(new com.github.steveice10.opennbt.tag.builtin.StringTag("id", legacyTileId(type)));
        if (type == com.github.steveice10.mc.protocol.data.game.world.block.UpdatedTileType.MOB_SPAWNER) {
            // 1.6.x 的 TileEntityMobSpawner 只认 EntityId:"Pig" 这种短名；
            // 现代 1.12 的 SpawnData.id 是 "minecraft:pig"，必须补 EntityId，否则渲染刷怪笼时 NPE。
            final String entity = legacySpawnerEntityName(source);
            if (entity != null && !entity.isEmpty()) {
                copy.put(new com.github.steveice10.opennbt.tag.builtin.StringTag("EntityId", entity));
            } else if (!copy.contains("EntityId")) {
                copy.put(new com.github.steveice10.opennbt.tag.builtin.StringTag("EntityId", "Zombie"));
            }
            if (!copy.contains("Delay")) {
                copy.put(new com.github.steveice10.opennbt.tag.builtin.ShortTag("Delay", (short) 20));
            }
        }
        return copy;
    }

    private static String legacyTileId(com.github.steveice10.mc.protocol.data.game.world.block.UpdatedTileType type) {
        if (type == null) {
            return "Chest";
        }
        switch (type.name()) {
            case "MOB_SPAWNER":
                return "MobSpawner";
            case "COMMAND_BLOCK":
                return "Control";
            case "BEACON":
                return "Beacon";
            case "SKULL":
                return "Skull";
            case "FLOWER_POT":
                return "FlowerPot";
            case "BANNER":
                return "Banner";
            case "STRUCTURE_BLOCK":
                return "Structure";
            case "END_GATEWAY":
                return "Airportal";
            case "SHULKER_BOX":
                return "ShulkerBox";
            case "BED":
                return "Bed";
            case "SIGN":
                return "Sign";
            default:
                return "Chest";
        }
    }

    /** 线审计开关：-Dlegacybridge.audit=true 时把每个下行包的 (协议, id, 长度) 打到日志，供回归脚本核对。 */
    private static final boolean AUDIT = Boolean.getBoolean("legacybridge.audit");

    public void sendPacket(Object packet) {
        if (packet instanceof com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket out
                && !this.dialect.allows(out.getPacketId())) {
            // PreNetty 无长度前缀：低版本不认识该 id，必须整包丢弃，不能透传。
            Main.LOGGER.debug("[1.6.4] 世代 {} 跳过不支持的下行包 0x{}",
                    this.dialect.kind(), Integer.toHexString(out.getPacketId()));
            return;
        }
        if (AUDIT && packet instanceof com.github.dirtpowered.betatorelease.legacy164.codec.Legacy164OutboundPacket audited) {
            final io.netty.buffer.ByteBuf tmp = io.netty.buffer.Unpooled.buffer();
            try {
                audited.write(tmp);
                final byte[] dump = new byte[tmp.readableBytes()];
                tmp.getBytes(tmp.readerIndex(), dump);
                final StringBuilder hex = new StringBuilder(dump.length * 2);
                for (byte b : dump) {
                    hex.append(Character.forDigit((b >> 4) & 0xF, 16)).append(Character.forDigit(b & 0xF, 16));
                }
                Main.LOGGER.debug("AUDIT {} 0x{} {} {}", this.protocolVersion,
                        Integer.toHexString(audited.getPacketId()), dump.length, hex);
            } finally {
                tmp.release();
            }
        }
        this.channel.writeAndFlush(packet);
    }

    public ModernClient164 getModernClient() {
        return modernClient;
    }

    public void disconnect(String reason) {
        Main.LOGGER.info("[1.6.4] 断开 {}: {}", getAddress(), reason);
        if (Main.LOGGER.isDebugEnabled()) {
            new Exception("disconnect-caller").printStackTrace();
        }
        if (channel.isActive()) {
            channel.writeAndFlush(new com.github.dirtpowered.betatorelease.legacy164.packet.data.DisconnectPacket164(reason));
        }
        channel.close();
    }

    public SocketAddress getAddress() {
        return channel.remoteAddress();
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) {
        Main.LOGGER.debug("[1.6.4] legacy 通道关闭 {}", getAddress());
        modernClient.disconnect("客户端断开");
        ctx.close();
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
        Main.LOGGER.error("[1.6.4] 连接异常 [{}]", getAddress(), cause);
        ctx.close();
    }

    /** 方块实体快照：窗口滚动后按新窗口补发窗口内的那部分。 */
    private static final class TileSnapshot {
        private static final int SIGN = 0;
        private static final int SPAWNER12 = 1;
        private static final int TILE164 = 2;
        private final int kind;
        private String[] lines;
        private int spawnerEntity;
        private com.github.steveice10.opennbt.tag.builtin.CompoundTag nbt;
        private com.github.steveice10.mc.protocol.data.game.world.block.UpdatedTileType type;

        private TileSnapshot(int kind) {
            this.kind = kind;
        }

        static TileSnapshot sign(String[] lines) {
            final TileSnapshot s = new TileSnapshot(SIGN);
            s.lines = lines;
            return s;
        }

        static TileSnapshot spawner(int entityId) {
            final TileSnapshot s = new TileSnapshot(SPAWNER12);
            s.spawnerEntity = entityId;
            return s;
        }

        static TileSnapshot tile164(com.github.steveice10.opennbt.tag.builtin.CompoundTag nbt,
                                    com.github.steveice10.mc.protocol.data.game.world.block.UpdatedTileType type) {
            final TileSnapshot s = new TileSnapshot(TILE164);
            s.nbt = nbt;
            s.type = type;
            return s;
        }
    }

    /** 服务端方块坐标（不随窗口变化），用于方块实体缓存。 */
    private record BlockPos(int x, int y, int z) {
    }

    /**
     * 服务端视角的跟踪实体：保存原始服务端坐标与最新元数据，
     * 128 格窗口滚动后可以隐藏/重放，而不是让实体留在旧本地坐标。
     */
    private static final class TrackedEntity {
        private static final int MOB = 0;
        private static final int OBJECT = 1;
        private static final int PLAYER = 2;
        private static final int ORB = 3;
        private static final int GLOBAL = 4;
        private static final int PAINTING = 5;
        private static final int ITEM = 6;

        private final int id;
        private final int kind;
        private double x;
        private double y;
        private double z;
        private byte yaw;
        private byte pitch;
        private byte headYaw;
        private short vx;
        private short vy;
        private short vz;
        private MobType mobType;
        private ObjectType objectType;
        private int objectData;
        private UUID uuid;
        private int exp;
        private GlobalEntityType globalType;
        private PaintingType paintingType;
        private HangingDirection paintingDirection;
        private EntityMetadata[] metadata;
        private ItemStack itemStack;
        private boolean visible;

        private TrackedEntity(int id, int kind, double x, double y, double z) {
            this.id = id;
            this.kind = kind;
            this.x = x;
            this.y = y;
            this.z = z;
        }
    }

    /** 延迟到 metadata 才知道物品 id 的掉落物。 */
    private static final class PendingItemSpawn {
        private final int x;
        private int y;
        private final int z;
        private final byte yaw;
        private final byte pitch;

        private PendingItemSpawn(int x, int y, int z, byte yaw, byte pitch) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.yaw = yaw;
            this.pitch = pitch;
        }
    }
}

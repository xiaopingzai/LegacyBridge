/*
 * LegacyBridge：1.7 - 1.16.5 客户端的 256 高度世界窗口（上下翻带）。
 *
 * 1.18+ 服务端的世界是 -64..319（384 高，24 个区段）。<=1.16.4 的中间层只能表示 256 高，
 * 所以这里按玩家所在高度在两条带之间切换：
 *   LOW  带：shift = +64，覆盖世界 -64..191  -> 客户端 y 0..255
 *   HIGH 带：shift = -64，覆盖世界  64..319 -> 客户端 y 0..255
 * 往上走到世界 y>=165 切 HIGH，往下走到世界 y<=96 切回 LOW（中间滞回，避免反复切换）。
 * 切换时把缓存的每列原始区块（24 段，方块状态已映射成 1.16.2）与光照按新带重新切片重发，
 * 并给翻译核心发一条 PLUGIN_MESSAGE legacybridge:band 告知坐标整体平移量，由核心同步实体/方块实体缓存。
 */
package com.viaversion.viabackwards.protocol.v1_17to1_16_4.rewriter;

import com.viaversion.nbt.tag.CompoundTag;
import com.viaversion.nbt.tag.LongArrayTag;
import com.viaversion.nbt.tag.NumberTag;
import com.viaversion.nbt.tag.Tag;
import com.viaversion.viabackwards.ViaBackwards;
import com.viaversion.viabackwards.protocol.v1_17to1_16_4.Protocol1_17To1_16_4;
import com.viaversion.viaversion.api.connection.StorableObject;
import com.viaversion.viaversion.api.connection.UserConnection;
import com.viaversion.viaversion.api.data.entity.EntityTracker;
import com.viaversion.viaversion.api.minecraft.BlockPosition;
import com.viaversion.viaversion.api.minecraft.chunks.BaseChunk;
import com.viaversion.viaversion.api.minecraft.chunks.ChunkSection;
import com.viaversion.viaversion.api.minecraft.chunks.ChunkSectionImpl;
import com.viaversion.viaversion.api.minecraft.chunks.DataPalette;
import com.viaversion.viaversion.api.minecraft.chunks.DataPaletteImpl;
import com.viaversion.viaversion.api.minecraft.chunks.PaletteType;
import com.viaversion.viaversion.api.protocol.packet.PacketWrapper;
import com.viaversion.viaversion.api.type.Types;
import com.viaversion.viaversion.api.type.types.chunk.ChunkType1_16_2;
import com.viaversion.viaversion.protocols.v1_16_1to1_16_2.packet.ClientboundPackets1_16_2;
import com.viaversion.viaversion.protocols.v1_16_4to1_17.packet.ClientboundPackets1_17;
import com.viaversion.viaversion.util.CompactArrayUtil;
import com.viaversion.viaversion.util.MathUtil;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class YShift117 implements StorableObject {
    public static final int LOW = 64;
    public static final int HIGH = -64;
    private static final double SWITCH_UP_Y = 165.0D;
    private static final double SWITCH_DOWN_Y = 96.0D;
    public static final String BAND_CHANNEL = "legacybridge:band";

    private int shift = LOW;
    private boolean switching;
    private float lastYaw;
    private float lastPitch;
    private final Map<Long, CachedColumn> columns = new HashMap<>();
    private final Map<Long, CachedLight> lights = new HashMap<>();

    private YShift117() {
    }

    public static YShift117 get(UserConnection user) {
        YShift117 st = user.get(YShift117.class);
        if (st == null) {
            st = new YShift117();
            user.put(st);
        }
        return st;
    }

    /** 当前维度/玩家所处的坐标平移量：主世界（minY<0）为 +64 或 -64；下界/末地/1.17 服务端为 0。 */
    public static int shift(PacketWrapper wrapper) {
        return overworldShift(wrapper.user());
    }

    public static int overworldShift(UserConnection user) {
        EntityTracker tracker = user.getEntityTracker(Protocol1_17To1_16_4.class);
        if (tracker == null || tracker.currentMinY() >= 0) {
            return 0;
        }
        return get(user).shift;
    }

    /** 1.16.2 区块的起始区段下标（24 段原始区间 -> 16 段输出区间）。 */
    public static int startSection(UserConnection user, int shift) {
        EntityTracker tracker = user.getEntityTracker(Protocol1_17To1_16_4.class);
        if (tracker == null || tracker.currentMinY() >= 0) {
            return 0;
        }
        return (-shift + 64) >> 4;
    }

    public static BlockPosition shiftPos(BlockPosition pos, int shift) {
        return shift == 0 ? pos : new BlockPosition(pos.x(), pos.y() + shift, pos.z());
    }

    public static void rememberRotation(UserConnection user, float yaw, float pitch) {
        YShift117 st = get(user);
        st.lastYaw = yaw;
        st.lastPitch = pitch;
    }

    public static float lastYaw(UserConnection user) {
        return get(user).lastYaw;
    }

    public static float lastPitch(UserConnection user) {
        return get(user).lastPitch;
    }

    /** 维度切换 / 重新登录时清空翻带状态与缓存。 */
    public static void reset(UserConnection user) {
        YShift117 st = get(user);
        st.shift = LOW;
        st.switching = false;
        st.lastYaw = 0.0F;
        st.lastPitch = 0.0F;
        st.columns.clear();
        st.lights.clear();
    }

    // ===================== 缓存 =====================

    public static void cacheColumn(UserConnection user, CachedColumn col) {
        get(user).columns.put(key(col.x, col.z), col);
    }

    public static void cacheLight(UserConnection user, CachedLight light) {
        get(user).lights.put(key(light.x, light.z), light);
    }

    /**
     * 方块变化时同步更新缓存母本（母本按世界坐标 -64..319 的 24 段存放）。
     * 这样翻带重发时不会把刚挖掉/刚放下的方块还原成旧数据，另一条带里的改动切回来也能看到。
     */
    public static void setMasterBlock(UserConnection user, int serverX, int serverY, int serverZ, int stateId) {
        YShift117 st = get(user);
        CachedColumn col = st.columns.get(key(serverX >> 4, serverZ >> 4));
        if (col == null || col.sections == null) {
            return;
        }
        int sec = (serverY + 64) >> 4;
        if (serverY < -64 || serverY > 319 || sec < 0 || sec >= col.sections.length) {
            return;
        }
        ChunkSection s = col.sections[sec];
        if (s == null) {
            if (stateId == 0) {
                return;
            }
            ChunkSectionImpl ns = new ChunkSectionImpl(true, 16);
            DataPaletteImpl nb = new DataPaletteImpl(64);
            // 群系调色板必须是满的：空调色板在下游 slice/copy/idAt 时会抛 IndexOutOfBounds
            int fillBiome = 1;
            for (int bi = 0; bi < col.sections.length; bi++) {
                ChunkSection os = col.sections[bi];
                if (os != null) {
                    DataPalette op = os.palette(PaletteType.BIOMES);
                    if (op != null && op.size() > 0 && op.idAt(0) >= 0) {
                        fillBiome = op.idAt(0);
                        break;
                    }
                }
            }
            for (int bi = 0; bi < 64; bi++) {
                nb.setIdAt(bi, fillBiome);
            }
            ns.addPalette(PaletteType.BIOMES, nb);
            col.sections[sec] = ns;
            col.mask.set(sec);
            s = ns;
        }
        DataPalette blocks = s.palette(PaletteType.BLOCKS);
        if (blocks == null) {
            return;
        }
        blocks.setIdAt(serverX & 15, serverY & 15, serverZ & 15, stateId);
        int nonAir = 0;
        for (int i = 0; i < 4096; i++) {
            if (blocks.idAt(i) != 0) {
                nonAir++;
            }
        }
        s.setNonAirBlocksCount(nonAir);
    }

    private static long key(int x, int z) {
        return ((long) x << 32) ^ (z & 0xFFFFFFFFL);
    }

    public static final class CachedColumn {
        public final int x;
        public final int z;
        public final boolean fullChunk;
        public final BitSet mask;
        public final ChunkSection[] sections;
        public final int[] biomeData;
        public final CompoundTag heightMap;
        public final List<CompoundTag> blockEntities;

        public CachedColumn(int x, int z, boolean fullChunk, BitSet mask, ChunkSection[] sections,
                            int[] biomeData, CompoundTag heightMap, List<CompoundTag> blockEntities) {
            this.x = x;
            this.z = z;
            this.fullChunk = fullChunk;
            this.mask = mask;
            this.sections = sections;
            this.biomeData = biomeData;
            this.heightMap = heightMap;
            this.blockEntities = blockEntities;
        }
    }

    public static final class CachedLight {
        public final int x;
        public final int z;
        public final boolean trustEdges;
        public final long[] skyMask;
        public final long[] blockMask;
        public final long[] emptySkyMask;
        public final long[] emptyBlockMask;
        public final List<byte[]> skyArrays;
        public final List<byte[]> blockArrays;

        public CachedLight(int x, int z, boolean trustEdges, long[] skyMask, long[] blockMask,
                           long[] emptySkyMask, long[] emptyBlockMask, List<byte[]> skyArrays, List<byte[]> blockArrays) {
            this.x = x;
            this.z = z;
            this.trustEdges = trustEdges;
            this.skyMask = skyMask;
            this.blockMask = blockMask;
            this.emptySkyMask = emptySkyMask;
            this.emptyBlockMask = emptyBlockMask;
            this.skyArrays = skyArrays;
            this.blockArrays = blockArrays;
        }
    }

    /** 读取 1.17 光照包里的一个 pass（数组数量 + 数组）。 */
    public static List<byte[]> readLightArrays(PacketWrapper wrapper) {
        int count = wrapper.read(Types.VAR_INT);
        List<byte[]> out = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            out.add(wrapper.read(Types.BYTE_ARRAY_PRIMITIVE));
        }
        return out;
    }

    // ===================== 写出（切片） =====================

    /** 把原始 24 段列按带切出 16 段写进目标包装器。 */
    public static void writeColumn(PacketWrapper target, CachedColumn col, int shift, int start,
                                   EntityTracker tracker) {
        int secHeight = tracker.currentWorldSectionHeight();
        int minY = tracker.currentMinY();
        ChunkSection[] outSections = new ChunkSection[16];
        for (int i = 0; i < 16; i++) {
            int idx = start + i;
            outSections[i] = idx >= 0 && idx < col.sections.length ? copySection(col.sections[idx]) : null;
        }
        int bitmask = cutMask(col.mask, start);
        int[] biomes = null;
        if (col.biomeData != null) {
            biomes = new int[1024];
            int from = start * 64;
            for (int i = 0; i < 1024 && from + i < col.biomeData.length; i++) {
                biomes[i] = col.biomeData[from + i];
            }
        }
        CompoundTag hm = null;
        if (col.heightMap != null) {
            hm = col.heightMap.copy();
            int bitsPerEntry = MathUtil.ceilLog2((secHeight << 4) + 1);
            for (Tag tag : hm.values()) {
                if (!(tag instanceof LongArrayTag)) {
                    continue;
                }
                LongArrayTag la = (LongArrayTag) tag;
                int[] data = new int[256];
                CompactArrayUtil.iterateCompactArrayWithPadding(bitsPerEntry, data.length, la.getValue(),
                        (i, v) -> data[i] = MathUtil.clamp(v + minY + shift, 0, 255));
                la.setValue(CompactArrayUtil.createCompactArrayWithPadding(9, data.length, i -> data[i]));
            }
        }
        List<CompoundTag> bes = new ArrayList<>();
        boolean bedrock = ViaBackwards.getConfig().bedrockAtY0();
        for (CompoundTag be : col.blockEntities) {
            CompoundTag copy = be.copy();
            NumberTag yTag = copy.getNumberTag("y");
            if (yTag != null) {
                int y = yTag.asInt() + shift;
                if (y < 0 || y > 255 || (bedrock && y == 0)) {
                    continue;
                }
                copy.putInt("y", y);
            }
            bes.add(copy);
        }
        BaseChunk out = new BaseChunk(col.x, col.z, col.fullChunk, false, bitmask, outSections, biomes, hm, bes);
        target.write(ChunkType1_16_2.TYPE, out);
    }

    /**
     * 深拷贝一个区段。下游的 1.16.2 -> 1.12.2 各协议会直接在 ChunkSection 对象上重映射方块状态，
     * 若把缓存母本的区段直接交给它们，母本会被逐带重复降级映射（金块 -> 音符盒之类）。
     */
    private static ChunkSection copySection(ChunkSection sec) {
        if (sec == null) {
            return null;
        }
        DataPalette srcBlocks = sec.palette(PaletteType.BLOCKS);
        ChunkSectionImpl copy = new ChunkSectionImpl(true, srcBlocks == null ? 16 : srcBlocks.size());
        DataPalette dstBlocks = copy.palette(PaletteType.BLOCKS);
        if (srcBlocks != null) {
            for (int i = 0; i < 4096; i++) {
                dstBlocks.setIdAt(i, srcBlocks.idAt(i));
            }
        }
        DataPalette srcBiomes = sec.palette(PaletteType.BIOMES);
        DataPaletteImpl dstBiomes = new DataPaletteImpl(64);
        copy.addPalette(PaletteType.BIOMES, dstBiomes);
        if (srcBiomes != null && srcBiomes.size() > 0) {
            for (int i = 0; i < 64; i++) {
                dstBiomes.setIdAt(i, srcBiomes.idAt(i));
            }
        } else {
            for (int i = 0; i < 64; i++) {
                dstBiomes.setIdAt(i, 1);
            }
        }
        copy.setNonAirBlocksCount(sec.getNonAirBlocksCount());
        return copy;
    }

    /** 写光照包的后半段（4 个掩码 + 两个光照数组 pass），与原始 1.17->1.16.2 输出格式一致。 */
    public static void writeLightBody(PacketWrapper target, CachedLight light, int start) {
        target.write(Types.VAR_INT, cutLightMask(light.skyMask, start));
        target.write(Types.VAR_INT, cutLightMask(light.blockMask, start));
        target.write(Types.VAR_INT, cutLightMask(light.emptySkyMask, start));
        target.write(Types.VAR_INT, cutLightMask(light.emptyBlockMask, start));
        writeLightArrays(target, light.skyMask, light.skyArrays, start);
        writeLightArrays(target, light.blockMask, light.blockArrays, start);
    }

    private static void writeLightArrays(PacketWrapper target, long[] mask, List<byte[]> arrays, int start) {
        BitSet bits = BitSet.valueOf(mask);
        int idx = 0;
        for (int bit = bits.nextSetBit(0); bit >= 0; bit = bits.nextSetBit(bit + 1)) {
            if (idx >= arrays.size()) {
                break;
            }
            byte[] data = arrays.get(idx++);
            if (bit >= start && bit < start + 18) {
                target.write(Types.BYTE_ARRAY_PRIMITIVE, data.clone());
            }
        }
    }

    private static int cutMask(BitSet mask, int start) {
        int cut = 0;
        for (int i = 0; i < 16; i++) {
            if (mask.get(start + i)) {
                cut |= 1 << i;
            }
        }
        return cut;
    }

    private static int cutLightMask(long[] mask, int start) {
        int cut = 0;
        BitSet bits = BitSet.valueOf(mask);
        for (int i = 0; i < 18; i++) {
            if (bits.get(start + i)) {
                cut |= 1 << i;
            }
        }
        return cut;
    }

    // ===================== 翻带 =====================

    public static boolean maybeSwitch(PacketWrapper wrapper, double serverY, boolean syntheticTeleport,
                                      double x, double z, float yaw, float pitch) {
        UserConnection user = wrapper.user();
        EntityTracker tracker = user.getEntityTracker(Protocol1_17To1_16_4.class);
        if (tracker == null || tracker.currentMinY() >= 0) {
            return false;
        }
        YShift117 st = get(user);
        if (st.switching) {
            return false;
        }
        int target = st.shift;
        if (st.shift == LOW && serverY >= SWITCH_UP_Y) {
            target = HIGH;
        } else if (st.shift == HIGH && serverY <= SWITCH_DOWN_Y) {
            target = LOW;
        }
        if (target == st.shift) {
            return false;
        }
        int old = st.shift;
        st.shift = target;
        int delta = target - old;
        st.switching = true;
        try {
            resendAll(wrapper, st, tracker);
            sendBandMarker(wrapper, delta, syntheticTeleport);
            if (syntheticTeleport) {
                PacketWrapper tp = wrapper.create(ClientboundPackets1_16_2.PLAYER_POSITION);
                tp.write(Types.DOUBLE, x);
                tp.write(Types.DOUBLE, serverY);
                tp.write(Types.DOUBLE, z);
                tp.write(Types.FLOAT, yaw);
                tp.write(Types.FLOAT, pitch);
                tp.write(Types.BYTE, (byte) 0);
                tp.write(Types.VAR_INT, 0);
                tp.send(Protocol1_17To1_16_4.class);
            }
        } finally {
            st.switching = false;
        }
        return true;
    }

    private static void resendAll(PacketWrapper wrapper, YShift117 st, EntityTracker tracker) {
        int start = startSection(wrapper.user(), st.shift);
        for (CachedColumn col : new ArrayList<>(st.columns.values())) {
            PacketWrapper pw = wrapper.create(ClientboundPackets1_16_2.LEVEL_CHUNK);
            writeColumn(pw, col, st.shift, start, tracker);
            pw.send(Protocol1_17To1_16_4.class);
        }
        for (CachedLight light : new ArrayList<>(st.lights.values())) {
            PacketWrapper pw = wrapper.create(ClientboundPackets1_16_2.LIGHT_UPDATE);
            pw.write(Types.VAR_INT, light.x);
            pw.write(Types.VAR_INT, light.z);
            pw.write(Types.BOOLEAN, light.trustEdges);
            writeLightBody(pw, light, start);
            pw.send(Protocol1_17To1_16_4.class);
        }
    }

    private static void sendBandMarker(PacketWrapper wrapper, int delta, boolean synthetic) {
        PacketWrapper pm = wrapper.create(ClientboundPackets1_16_2.CUSTOM_PAYLOAD);
        pm.write(Types.STRING, BAND_CHANNEL);
        byte[] payload = new byte[5];
        payload[0] = (byte) (synthetic ? 1 : 0);
        payload[1] = (byte) (delta >> 24);
        payload[2] = (byte) (delta >> 16);
        payload[3] = (byte) (delta >> 8);
        payload[4] = (byte) delta;
        pm.write(Types.REMAINING_BYTES, payload);
        pm.send(Protocol1_17To1_16_4.class);
    }
}
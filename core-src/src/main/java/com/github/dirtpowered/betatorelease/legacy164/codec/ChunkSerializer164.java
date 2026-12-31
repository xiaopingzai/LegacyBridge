package com.github.dirtpowered.betatorelease.legacy164.codec;

import com.github.dirtpowered.betatorelease.Main;

import com.github.dirtpowered.betatorelease.data.remap.BlockMappings;
import com.github.steveice10.mc.protocol.data.game.chunk.Chunk;
import com.github.steveice10.mc.protocol.data.game.chunk.Column;
import com.github.steveice10.mc.protocol.data.game.chunk.NibbleArray3d;
import com.github.steveice10.mc.protocol.data.game.chunk.BlockStorage;
import com.github.steveice10.mc.protocol.data.game.world.block.BlockState;

import java.io.ByteArrayOutputStream;
import java.util.zip.Deflater;

/**
 * 把 packetlib 1.12.2 {@link Column} 序列化为 1.6.4 单区块包（LEVEL_CHUNK 0x33）所需的解压数据与头部字段。
 * <p>
 * 线格式参照 ViaLegacy {@code ChunkType.serialize}：每个 primary 置位区段依次输出
 * 方块 lsb(4096)、元数据半字节(2048)、方块光(2048)、天空光(2048，仅主世界)；
 * 末尾 fullChunk 时追加 256 字节 biome。整体再由 Deflater zlib 压缩。
 * 1.6.4 世界高度 128，只取区段 0–7；区段 8–15 丢弃。
 */
public final class ChunkSerializer164 {

    private static final int SECTION_BLOCKS = 16 * 16 * 16;
    private static final int SECTION_NIBBLE = SECTION_BLOCKS / 2;
    private static final int MAX_SECTIONS = 8;
    private static final boolean DUMP = Boolean.getBoolean("legacybridge.dump");
    private static final boolean PROBE = Boolean.getBoolean("legacybridge.probe");

    /**
     * 每个 Netty 线程复用同一个 Deflater：原来每发一个区块就 new Deflater()/end()，
     * 会反复申请和释放约 256KB 原生 zlib 内存，低配电脑上大量区块加载时 CPU 抖动明显。
     * 压缩级别用 1（最快），区块数据的体积差别很小，换来明显更低的 CPU 占用。
     */
    private static final ThreadLocal<Deflater> DEFLATERS = ThreadLocal.withInitial(() -> new Deflater(1));

    private ChunkSerializer164() {
    }

    /** 序列化结果：头部字段 + zlib 压缩后的区块体。 */
    public record SerializedChunk(int chunkX, int chunkZ, boolean fullChunk, boolean skylight,
                                  short primaryBitMask, short addBitMask, byte[] compressedData,
                                  byte[] rawData) {
    }

    public static SerializedChunk serialize(Column column) {
        return serialize(column, 0, false);
    }

    /**
     * 按 128 格垂直窗口切片序列化。
     *
     * @param firstSection 客户端 y=0 对应的 Column 区段下标（Column 的区段 0 是 ViaVersion 映射后的最底层）
     * @param includeEmpty true 时把 8 个区段全部写进 primaryBitMask（空区段写成空气），
     *                     用于窗口滚动后覆盖客户端旧区块，避免旧高度残留方块。
     */
    public static SerializedChunk serialize(Column column, int firstSection, boolean includeEmpty) {
        return serialize(column, firstSection, includeEmpty, true);
    }

    /**
     * @param skylight 是否写出天空光数组。1.2–1.6.1 的线格式没有 skyLightSent 标志位，
     *                 客户端按当前维度决定是否消费这 2048x区段字节（下界/末地不消费），
     *                 因此必须由调用方传入当前维度是否露天。
     */
    public static SerializedChunk serialize(Column column, int firstSection, boolean includeEmpty, boolean skylight) {
        return serialize(column, firstSection, includeEmpty, skylight, false);
    }

    /**
     * @param forceFullChunk 1.6.2/1.6.4 的 MAP_BULK_CHUNK 没有 fullChunk 标志位，客户端恒按
     *                       “完整区块 + 256 字节 biome”消费，必须强制补满 biome。
     */
    public static SerializedChunk serialize(Column column, int firstSection, boolean includeEmpty,
                                            boolean skylight, boolean forceFullChunk) {
        return serialize(column, firstSection, includeEmpty, skylight, forceFullChunk, 78);
    }

    public static SerializedChunk serialize(Column column, int firstSection, boolean includeEmpty,
                                            boolean skylight, boolean forceFullChunk, int protocolVersion) {
        final Chunk[] sections = column.getChunks();
        final boolean fullChunk = forceFullChunk || column.hasBiomeData();

        final byte[][] lsb = new byte[MAX_SECTIONS][];
        final byte[][] meta = new byte[MAX_SECTIONS][];
        final byte[][] blockLight = new byte[MAX_SECTIONS][];
        final byte[][] skyLight = new byte[MAX_SECTIONS][];
        int primary = 0;

        for (int s = 0; s < MAX_SECTIONS; s++) {
            final int src = firstSection + s;
            final Chunk chunk = sections != null && src >= 0 && src < sections.length ? sections[src] : null;
            if (chunk == null || chunk.isEmpty()) {
                if (!includeEmpty) {
                    continue;
                }
                primary |= 1 << s;
                lsb[s] = new byte[SECTION_BLOCKS];
                meta[s] = new byte[SECTION_NIBBLE];
                blockLight[s] = new byte[SECTION_NIBBLE];
                if (skylight) {
                    skyLight[s] = new byte[SECTION_NIBBLE];
                    java.util.Arrays.fill(skyLight[s], (byte) 0xFF);
                }
                continue;
            }
            primary |= 1 << s;

            final byte[] l = new byte[SECTION_BLOCKS];
            final byte[] m = new byte[SECTION_NIBBLE];
            final byte[] bl = new byte[SECTION_NIBBLE];
            final byte[] sl = skylight ? new byte[SECTION_NIBBLE] : null;

            final BlockStorage blocks = chunk.getBlocks();
            final NibbleArray3d bLight = chunk.getBlockLight();
            final NibbleArray3d sLight = chunk.getSkyLight();

            for (int y = 0; y < 16; y++) {
                for (int z = 0; z < 16; z++) {
                    for (int x = 0; x < 16; x++) {
                        final int idx = (y << 8) | (z << 4) | x;
                        final BlockState state = blocks.get(x, y, z);
                        final int modernId = state != null ? state.getId() : 0;
                        final int modernData = state != null ? state.getData() : 0;

                        final BlockMappings.RemappedBlock remap =
                                BlockMappings.getRemappedBlock164(modernId, modernData, protocolVersion);
                        l[idx] = (byte) (remap.blockId() & 255);
                        packNibble(m, idx, remap.blockData());
                        packNibble(bl, idx, bLight != null ? bLight.get(x, y, z) : 0);
                        if (sl != null) {
                            packNibble(sl, idx, sLight != null ? sLight.get(x, y, z) : 15);
                        }
                    }
                }
            }

            lsb[s] = l;
            meta[s] = m;
            blockLight[s] = bl;
            skyLight[s] = sl;
        }

        final ByteArrayOutputStream raw = new ByteArrayOutputStream(MAX_SECTIONS * (SECTION_BLOCKS + SECTION_NIBBLE * 3) + 256);
        for (int s = 0; s < MAX_SECTIONS; s++) {
            if ((primary & 1 << s) != 0) {
                raw.write(lsb[s], 0, lsb[s].length);
            }
        }
        for (int s = 0; s < MAX_SECTIONS; s++) {
            if ((primary & 1 << s) != 0) {
                raw.write(meta[s], 0, meta[s].length);
            }
        }
        for (int s = 0; s < MAX_SECTIONS; s++) {
            if ((primary & 1 << s) != 0) {
                raw.write(blockLight[s], 0, blockLight[s].length);
            }
        }
        if (skylight) {
            for (int s = 0; s < MAX_SECTIONS; s++) {
                if ((primary & 1 << s) != 0) {
                    raw.write(skyLight[s], 0, skyLight[s].length);
                }
            }
        }
        final byte[] biome = fullChunk ? column.getBiomeData() : null;
        if (fullChunk) {
            // 1.2.x 客户端 fullChunk 时固定 arraycopy 256 字节 biome，不足会越界/错位。
            final byte[] padded = new byte[256];
            java.util.Arrays.fill(padded, (byte) 1);
            if (biome != null) {
                System.arraycopy(biome, 0, padded, 0, Math.min(256, biome.length));
            }
            raw.write(padded, 0, 256);
        }

        if (PROBE && column.getX() == 0 && column.getZ() == 0) {
            Main.LOGGER.info("[PROBE] chunk(0,0) sections={}", sections == null ? -1 : sections.length);
            for (int s = 0; s < (sections == null ? 0 : sections.length); s++) {
                final Chunk c = sections[s];
                if (c == null || c.isEmpty()) {
                    continue;
                }
                int cnt = 0;
                for (int ly = 0; ly < 16 && cnt < 6; ly++) {
                    for (int z = 0; z < 16 && cnt < 6; z++) {
                        for (int x = 0; x < 16 && cnt < 6; x++) {
                            final BlockState st = c.getBlocks().get(x, ly, z);
                            if (st != null && st.getId() != 0) {
                                Main.LOGGER.info("[PROBE] sec={} pos=({},{},{}) id={} data={}",
                                        s, x, ly, z, st.getId(), st.getData());
                                cnt++;
                            }
                        }
                    }
                }
            }
        }

        final int sectionCount = Integer.bitCount(primary);
        final int expected = sectionCount * (4096 + 2048 + 2048)
                + (skylight ? sectionCount * 2048 : 0)
                + (fullChunk ? 256 : 0);
        if (DUMP && com.github.dirtpowered.betatorelease.Main.LOGGER.isDebugEnabled()) {
            com.github.dirtpowered.betatorelease.Main.LOGGER.debug(
                    "[1.6.4][区块诊断] X={} Z={} sections={} rawLen={} expected={} skylight={} biomeLen={}",
                    column.getX(), column.getZ(), sectionCount, raw.size(), expected, skylight,
                    biome == null ? -1 : Math.min(256, biome.length));
        }

        final byte[] rawBytes = raw.toByteArray();
        final byte[] compressed = deflate(rawBytes);
        return new SerializedChunk(column.getX(), column.getZ(), fullChunk, skylight,
                (short) primary, (short) 0, compressed, rawBytes);
    }

    /**
     * 1.3 – 1.5.2 的区块解压体（与 ViaLegacy ChunkType.serialize 一致）：
     * 先所有区段的方块 4096，再所有区段的元数据 2048，再所有区段的方块光 2048，
     * 再所有区段的天空光 2048，最后可选 256 字节生物群系。
     * add 数组仅在 add-bitmask 置位时追加，这里恒不置位，故不输出。
     */
    public static SerializedChunk serialize13(Column column) {
        return serialize13(column, false);
    }

    /** @param perSection 保留兼容参数；1.2.5–1.6.1 客户端实际均为按数组类型分组布局。 */
    public static SerializedChunk serialize13(Column column, boolean perSection) {
        return serialize13(column, perSection, false);
    }

    /** @param addLast 1.3.x 的 add 数组排在天空光之后（1.4+ 排在元数据之后）。 */
    public static SerializedChunk serialize13(Column column, boolean perSection, boolean addLast) {
        return serialize13(column, perSection, addLast, 0, false);
    }

    public static SerializedChunk serialize13(Column column, boolean perSection, boolean addLast,
                                             int firstSection, boolean includeEmpty) {
        return serialize13(column, perSection, addLast, firstSection, includeEmpty, true);
    }

    /**
     * 1.3.x–1.6.1 单区块解压体：所有区段 blocks → meta → blockLight →（skylight 时）skyLight
     * →（addMask 置位时）add →（fullChunk 时）256 字节 biome。
     * 1.3.2 {@code cn.java}、1.5.2 {@code dt/abw.java}、1.6.1 {@code ei.java} 已逐个反编译确认
     * 均为分组布局，不是按区段交错。
     *
     * @param skylight 当前维度是否有天空光（下界/末地客户端不消费天空光数组）
     */
    public static SerializedChunk serialize13(Column column, boolean perSection, boolean addLast,
                                             int firstSection, boolean includeEmpty, boolean skylight) {
        return serialize13(column, perSection, addLast, firstSection, includeEmpty, skylight, 78);
    }

    public static SerializedChunk serialize13(Column column, boolean perSection, boolean addLast,
                                             int firstSection, boolean includeEmpty, boolean skylight,
                                             int protocolVersion) {
        final Chunk[] sections = column.getChunks();
        final boolean fullChunk = column.hasBiomeData();
        final byte[][] lsb = new byte[MAX_SECTIONS][];
        final byte[][] meta = new byte[MAX_SECTIONS][];
        final byte[][] blockLight = new byte[MAX_SECTIONS][];
        final byte[][] skyLight = skylight ? new byte[MAX_SECTIONS][] : null;
        int primary = 0;

        for (int s = 0; s < MAX_SECTIONS; s++) {
            final int src = firstSection + s;
            final Chunk chunk = sections != null && src >= 0 && src < sections.length ? sections[src] : null;
            if (chunk == null || chunk.isEmpty()) {
                if (!includeEmpty) {
                    continue;
                }
                primary |= 1 << s;
                lsb[s] = new byte[SECTION_BLOCKS];
                meta[s] = new byte[SECTION_NIBBLE];
                blockLight[s] = new byte[SECTION_NIBBLE];
                if (skylight) {
                    skyLight[s] = new byte[SECTION_NIBBLE];
                    java.util.Arrays.fill(skyLight[s], (byte) 0xFF);
                }
                continue;
            }
            primary |= 1 << s;
            final byte[] l = new byte[SECTION_BLOCKS];
            final byte[] m = new byte[SECTION_NIBBLE];
            final byte[] bl = new byte[SECTION_NIBBLE];
            final byte[] sl = skylight ? new byte[SECTION_NIBBLE] : null;
            final BlockStorage blocks = chunk.getBlocks();
            final NibbleArray3d bLight = chunk.getBlockLight();
            for (int y = 0; y < 16; y++) {
                for (int z = 0; z < 16; z++) {
                    for (int x = 0; x < 16; x++) {
                        final int idx = (y << 8) | (z << 4) | x;
                        final BlockState state = blocks.get(x, y, z);
                        final int modernId = state != null ? state.getId() : 0;
                        final int modernData = state != null ? state.getData() : 0;
                        final BlockMappings.RemappedBlock remap =
                                BlockMappings.getRemappedBlock164(modernId, modernData, protocolVersion);
                        l[idx] = (byte) (remap.blockId() & 255);
                        packNibble(m, idx, remap.blockData());
                        packNibble(bl, idx, bLight != null ? bLight.get(x, y, z) : 0);
                        if (sl != null) {
                            // 26.x 区块 skylight 数组常为全 0（光照在独立引擎），低版本会全黑，这里按满天空光下发。
                            packNibble(sl, idx, 15);
                        }
                    }
                }
            }
            lsb[s] = l; meta[s] = m; blockLight[s] = bl;
            if (skylight) {
                skyLight[s] = sl;
            }
        }

        final ByteArrayOutputStream raw = new ByteArrayOutputStream();
        if (perSection) {
            // 旧错误格式保留兼容分支，但正确客户端布局在下面分组分支。
            for (int s = 0; s < MAX_SECTIONS; s++) {
                if ((primary & 1 << s) == 0) continue;
                raw.write(lsb[s], 0, lsb[s].length);
                raw.write(meta[s], 0, meta[s].length);
                raw.write(blockLight[s], 0, blockLight[s].length);
                if (skylight) raw.write(skyLight[s], 0, skyLight[s].length);
            }
        } else {
            for (int s = 0; s < MAX_SECTIONS; s++) if ((primary & 1 << s) != 0) raw.write(lsb[s], 0, lsb[s].length);
            for (int s = 0; s < MAX_SECTIONS; s++) if ((primary & 1 << s) != 0) raw.write(meta[s], 0, meta[s].length);
            for (int s = 0; s < MAX_SECTIONS; s++) if ((primary & 1 << s) != 0) raw.write(blockLight[s], 0, blockLight[s].length);
            if (skylight) {
                for (int s = 0; s < MAX_SECTIONS; s++) if ((primary & 1 << s) != 0) raw.write(skyLight[s], 0, skyLight[s].length);
            }
        }
        if (fullChunk) {
            // 1.3.2/1.5.2/1.6.1 客户端 fullChunk 时固定拷贝 256 字节 biome，必须补满。
            final byte[] padded = new byte[256];
            java.util.Arrays.fill(padded, (byte) 1);
            final byte[] biome = column.getBiomeData();
            if (biome != null) {
                System.arraycopy(biome, 0, padded, 0, Math.min(256, biome.length));
            }
            raw.write(padded, 0, 256);
        }
        final byte[] rawBytes = raw.toByteArray();
        return new SerializedChunk(column.getX(), column.getZ(), fullChunk, skylight,
                (short) primary, (short) 0, deflate(rawBytes), rawBytes);
    }

    /**
     * b1.8 – 1.1 的"整块区块"格式（无区段）：客户端 {@code aal.a(byte[]...)} 按
     * x → z → y 的顺序逐列拷贝，长度 = 16*128*16*5/2 = 81920：
     * 方块 32768 + 元数据半字节 16384 + 方块光 16384 + 天空光 16384。
     * 不含 biome/高度图。
     */
    public record OldChunk(int chunkX, int chunkZ, byte[] compressedData, byte[] rawData) {
    }

    public static OldChunk serializeWhole(Column column) {
        return serializeWhole(column, 0);
    }

    public static OldChunk serializeWhole(Column column, int firstSection) {
        return serializeWhole(column, firstSection, 78);
    }

    public static OldChunk serializeWhole(Column column, int firstSection, int protocolVersion) {
        final int blocks = 16 * 16 * 128;
        final byte[] lsb = new byte[blocks];
        final byte[] meta = new byte[blocks / 2];
        final byte[] blockLight = new byte[blocks / 2];
        final byte[] skyLight = new byte[blocks / 2];
        final Chunk[] sections = column.getChunks();
        int idx = 0;
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                for (int y = 0; y < 128; y++) {
                    final int sec = firstSection + (y >> 4);
                    final int ly = y & 15;
                    final Chunk chunk = sections != null && sec >= 0 && sec < sections.length ? sections[sec] : null;
                    int id = 0;
                    int data = 0;
                    int bl = 0;
                    int sl = 15;
                    if (chunk != null && !chunk.isEmpty()) {
                        final BlockStorage storage = chunk.getBlocks();
                        final BlockState state = storage != null ? storage.get(x, ly, z) : null;
                        final int modernId = state != null ? state.getId() : 0;
                        final int modernData = state != null ? state.getData() : 0;
                        final BlockMappings.RemappedBlock remap =
                                BlockMappings.getRemappedBlock164(modernId, modernData, protocolVersion);
                        id = remap.blockId() & 255;
                        data = remap.blockData() & 15;
                        final NibbleArray3d bLight = chunk.getBlockLight();
                        final NibbleArray3d sLight = chunk.getSkyLight();
                        bl = bLight != null ? bLight.get(x, ly, z) : 0;
                        sl = sLight != null ? sLight.get(x, ly, z) : 15;
                    }
                    // b1.8 方块表只到 96；1.0/1.1 到 122。超出范围会把 blocksList[id] 打成 null，
                    // 客户端渲染时 NPE 崩溃；未知/新方块一律降级为石头。
                    final int maxId = protocolVersion <= 17 ? 96 : 122;
                    if (id > maxId) {
                        id = 1;
                        data = 0;
                    }
                    lsb[idx] = (byte) id;
                    packNibble(meta, idx, data);
                    packNibble(blockLight, idx, bl);
                    packNibble(skyLight, idx, sl);
                    idx++;
                }
            }
        }
        final ByteArrayOutputStream raw = new ByteArrayOutputStream(blocks * 5 / 2);
        raw.write(lsb, 0, lsb.length);
        raw.write(meta, 0, meta.length);
        raw.write(blockLight, 0, blockLight.length);
        raw.write(skyLight, 0, skyLight.length);
        final byte[] rawBytes = raw.toByteArray();
        final int[] hist = new int[256];
        for (byte b : lsb) {
            hist[b & 255]++;
        }
        Main.LOGGER.debug("[1.1][旧区块] X={} Z={} rawLen={} id分布: air={} stone={} grass={} dirt={} water8={} water9={} sand={}",
                column.getX(), column.getZ(), rawBytes.length, hist[0], hist[1], hist[2], hist[3],
                hist[8], hist[9], hist[12]);
        return new OldChunk(column.getX(), column.getZ(), deflate(rawBytes), rawBytes);
    }

    private static void packNibble(byte[] array, int index, int value) {
        final int arrIndex = index >> 1;
        final int nibble = value & 0xF;
        if ((index & 1) == 0) {
            array[arrIndex] = (byte) ((array[arrIndex] & 0xF0) | nibble);
        } else {
            array[arrIndex] = (byte) ((array[arrIndex] & 0x0F) | (nibble << 4));
        }
    }

    public static byte[] deflate(byte[] data) {
        final Deflater deflater = DEFLATERS.get();
        deflater.reset();
        deflater.setInput(data);
        deflater.finish();
        // 区块数据通常压缩到原大小的 5%~20%，先用 16KB 小缓冲，不够再按需翻倍，
        // 避免每个区块固定分配 58KB 输出缓冲带来的 GC 压力。
        byte[] out = new byte[Math.max(1024, Math.min(16384, data.length + 64))];
        int total = 0;
        while (!deflater.finished()) {
            if (total == out.length) {
                out = java.util.Arrays.copyOf(out, out.length * 2);
            }
            final int n = deflater.deflate(out, total, out.length - total);
            total += n;
            if (n == 0) {
                if (total == out.length) {
                    continue;
                }
                break;
            }
        }
        return total == out.length ? out : java.util.Arrays.copyOf(out, total);
    }
}

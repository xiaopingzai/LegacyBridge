package com.github.dirtpowered.betatorelease.legacy164.codec;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * PreNetty（1.6.4 及更早）协议版本号登记表。
 *
 * <p>协议号取自 wiki.vg Protocol version numbers（Netty 重写前的独立编号体系）。
 * 握手首包 0x02 之后紧跟 1 字节协议版本号（b1.7.3 及更早 beta 握手无该字段，
 * 次字节是用户名长度的高字节 0x00，单独按 BETA 通道处理）。</p>
 *
 * <p>覆盖范围：Beta 1.8-pre1(15) 至 1.6.4(78) 的全部 PreNetty 协议号，
 * 既包括正式版，也包括 1.0/1.2/1.3/1.4/1.5/1.6 的开发快照协议号；
 * 快照统一按相邻正式版方言做归一化处理。b1.7.3(14) 走现有 beta 协议库链。</p>
 */
public final class LegacyProtocol {

    private LegacyProtocol() {
    }

    /** Beta 1.8-pre1 协议号（按 b1.8 方言处理）。 */
    public static final int B1_8_PRE1 = 15;
    /** Beta 1.8-pre2 协议号（按 b1.8 方言处理）。 */
    public static final int B1_8_PRE2 = 16;
    /** Beta 1.8 / 1.8.1 协议号。 */
    public static final int B1_8 = 17;

    /** b1.7.3：走原生 beta 协议库。 */
    public static final int B1_7_3 = 14;
    /** 1.6.4 协议版本号。 */
    public static final int V1_6_4 = 78;
    /** 1.6.3-pre 协议号（1.6 系最后一个预发布版，与 1.6.2/1.6.4 共用包表）。 */
    public static final int V1_6_3 = 77;
    /** 13w36a/b 快照协议号（沿用旧常量名，按 1.6.x 方言处理）。 */
    public static final int V1_6_3_PRE = 75;
    /** 13w37a/b 快照协议号（沿用旧常量名，按 1.6.x 方言处理）。 */
    public static final int V1_6_3_PRE2 = 76;
    /** 1.6.2 协议号。 */
    public static final int V1_6_2 = 74;
    /** 1.6.1 协议号。 */
    public static final int V1_6_1 = 73;
    /** 1.5.2 协议号。 */
    public static final int V1_5_2 = 61;
    /** 1.5 / 1.5.1 协议号。 */
    public static final int V1_5_1 = 60;
    /** 1.4.6 / 1.4.7 协议号。 */
    public static final int V1_4_7 = 51;
    /** 1.4.4 / 1.4.5 协议号。 */
    public static final int V1_4_5 = 49;
    /** 1.4.3-pre 协议号。 */
    public static final int V1_4_3_PRE = 48;
    /** 1.4.2 协议号。 */
    public static final int V1_4_2 = 47;
    /** 1.3.1 / 1.3.2 协议号。 */
    public static final int V1_3_2 = 39;
    /** 1.2.1 – 1.2.3 协议号（majar 用户常说的 1.2 小版本共用此号）。 */
    public static final int V1_2_1_3 = 28;
    /** 1.2.4 – 1.2.5 协议号。 */
    public static final int V1_2_4_5 = 29;
    /** 1.1 / 1.1.2 协议号。 */
    public static final int V1_1 = 23;
    /** 1.0.0 / 1.0.1 协议号。 */
    public static final int V1_0_1 = 22;
    /** 1.7.2 – 1.7.5 协议号（PreNetty，但由 ViaRewind-Legacy-Support 处理，本插件放行）。 */
    public static final int V1_7_2 = 4;
    /** 1.7.6 – 1.7.10 协议号（同上）。 */
    public static final int V1_7_10 = 5;
    /** Alpha 1.2.6 协议号。 */
    public static final int ALPHA_1_2_6 = 6;

    /**
     * 已登记但不提供翻译链路的协议号（仅用于识别，接入层回断开包）。
     * 目前为空：b1.8–1.6.4 全部协议号均已接入。
     */
    private static final Set<Integer> PRENETTY_RELEASE = Set.of();

    /** 协议号 → 显示版本名。 */
    private static final Map<Integer, String> VERSION_NAMES;

    static {
        Map<Integer, String> names = new HashMap<>();
        names.put(B1_7_3, "b1.7.3");
        names.put(B1_8_PRE1, "b1.8-pre1");
        names.put(B1_8_PRE2, "b1.8-pre2");
        names.put(B1_8, "b1.8-b1.8.1");
        names.put(18, "b1.9-pre1");
        names.put(19, "b1.9-pre2/3");
        names.put(20, "b1.9-pre4");
        names.put(21, "b1.9-pre5");
        names.put(V1_7_10, "1.7.10");
        names.put(V1_7_2, "1.7.2");
        names.put(V1_6_4, "1.6.4");
        names.put(V1_6_3, "1.6.3-pre");
        names.put(V1_6_3_PRE, "13w36a-b");
        names.put(V1_6_3_PRE2, "13w37a-b");
        names.put(V1_6_2, "1.6.2");
        names.put(V1_6_1, "1.6.1");
        names.put(V1_5_2, "1.5.2");
        names.put(V1_5_1, "1.5.1");
        names.put(V1_4_7, "1.4.7");
        names.put(V1_4_5, "1.4.5");
        names.put(V1_4_3_PRE, "1.4.3-pre");
        names.put(V1_4_2, "1.4.2");
        names.put(40, "12w32a");
        names.put(41, "12w34a");
        names.put(42, "12w34b-12w37a");
        names.put(43, "12w38a-12w39b");
        names.put(44, "12w40a");
        names.put(45, "12w40b");
        names.put(46, "12w41a-12w42a");
        names.put(50, "12w49a");
        names.put(52, "13w01a-b");
        names.put(53, "13w02a-b");
        names.put(54, "13w03a");
        names.put(55, "13w04a");
        names.put(56, "13w05a-b");
        names.put(57, "1.5-snapshot");
        names.put(58, "13w06a-13w07a");
        names.put(59, "13w09a-b");
        names.put(62, "13w16a");
        names.put(63, "13w16b");
        names.put(64, "13w17a");
        names.put(65, "13w18a-c");
        names.put(66, "13w19a");
        names.put(67, "13w21a-13w23a");
        names.put(68, "13w23b");
        names.put(69, "13w24a");
        names.put(70, "13w24b");
        names.put(71, "13w25a-c");
        names.put(72, "13w26a-1.6-pre");
        names.put(V1_3_2, "1.3.2");
        names.put(24, "12w03a-12w05b");
        names.put(25, "12w06a");
        names.put(26, "1.2-snapshot");
        names.put(27, "12w07a-b");
        names.put(V1_2_1_3, "1.2.1-1.2.3");
        names.put(V1_2_4_5, "1.2.4-1.2.5");
        names.put(30, "12w16a");
        names.put(31, "12w17a");
        names.put(32, "12w18a-12w19a");
        names.put(33, "12w21a-b");
        names.put(34, "12w22a");
        names.put(35, "12w23a-b");
        names.put(36, "12w24a");
        names.put(37, "12w25a-12w26a");
        names.put(38, "12w27a-12w30b");
        names.put(V1_1, "1.1");
        names.put(V1_0_1, "1.0.1");
        names.put(ALPHA_1_2_6, "Alpha 1.2.6");
        VERSION_NAMES = Collections.unmodifiableMap(names);
    }

    /** 接入层判定结果。 */
    public enum Flavor {
        /** 1.6.4 链路。 */
        R1_6_4,
        /** 1.6.1 / 1.6.2 / 1.6.3-pre：包表与 1.6.4 一致，复用 1.6.4 编解码链。 */
        R1_6_COMPAT,
        /** 1.5.0 / 1.5.2：字段按 1.5 方言。 */
        R1_5_COMPAT,
        /** 1.4.2 – 1.4.7：字段按 1.4 方言。 */
        R1_4_COMPAT,
        /** 1.3.1 / 1.3.2：无属性包，mob 头含 headYaw，bulk 无 skylight。 */
        R1_3_COMPAT,
        /** 1.2.1 – 1.2.5：Login 结构与区块头特殊，无 bulk chunk，mob 的 type 为 short。 */
        R1_2_COMPAT,
        /** 1.1：Login/Respawn 结构特殊。 */
        R1_1_COMPAT,
        /** 1.0.0 / 1.0.1：Login/Respawn 结构特殊，无能力包。 */
        R1_0_COMPAT,
        /** Beta 1.8 / 1.8.1：与 1.0 同代，但无能力包、经验包 4 字节。 */
        B1_8_COMPAT,
        /** 现有 beta 协议库通道（b1.7.3，握手无协议号字段）。 */
        BETA_CHANNEL,
        /** 未实现：Alpha 链路（待后续平行链路）。 */
        ALPHA_UNSUPPORTED,
        /** 未实现：未登记的 PreNetty release 版本。 */
        OLD_RELEASE_UNSUPPORTED,
        /** 1.7.2 – 1.7.10：同样是 PreNetty 握手，但交给 ViaRewind-Legacy-Support + Via 链处理。 */
        V1_7_PASSTHROUGH,
        /** 非 PreNetty 首包，放行现代链路。 */
        MODERN
    }

    /**
     * 按握手首包前两个字节分类。
     *
     * @param first  首字节（包 ID）
     * @param second 次字节（协议版本号，beta 为用户名长度高字节）；无第二字节传 -1
     */
    public static Flavor classify(int first, int second) {
        if (first != 0x02) {
            return Flavor.MODERN;
        }
        if (second == V1_6_4) {
            return Flavor.R1_6_4;
        }
        if (second == V1_7_10 || second == V1_7_2) {
            // 1.7.x 已有 ViaRewind-Legacy-Support 完整链路，本插件不得抢走。
            return Flavor.V1_7_PASSTHROUGH;
        }
        // 真正的 1.7.x 快照协议 79/80 也由 ViaRewind 系列处理。
        if (second == 79 || second == 80) {
            return Flavor.V1_7_PASSTHROUGH;
        }
        if (second >= 62 && second <= V1_6_3) {
            // 1.6 快照 62–72 + 正式版 1.6.1–1.6.3（73–77）
            return Flavor.R1_6_COMPAT;
        }
        if (second >= 52 && second <= V1_5_2) {
            // 1.5 快照 52–59 + 1.5/1.5.1(60) + 1.5.2(61)
            return Flavor.R1_5_COMPAT;
        }
        if (second >= 40 && second <= V1_4_7) {
            // 1.4 快照 40–46 + 1.4.2(47) + 1.4.3-pre(48) + 1.4.4/5(49) + 12w49a(50) + 1.4.6/7(51)
            return Flavor.R1_4_COMPAT;
        }
        if (second >= 30 && second <= V1_3_2) {
            // 1.3 快照 30–38 + 1.3.1/1.3.2(39)
            return Flavor.R1_3_COMPAT;
        }
        if (second >= 24 && second <= V1_2_4_5) {
            // 1.2 快照 24–27（无 26 的正式协议，但作为区间兼容）+ 1.2.1–1.2.5(28/29)
            return Flavor.R1_2_COMPAT;
        }
        if (second == V1_1) {
            return Flavor.R1_1_COMPAT;
        }
        if (second >= 18 && second <= V1_0_1) {
            // 1.0 快照 18–21 + 1.0.0/1.0.1(22)
            return Flavor.R1_0_COMPAT;
        }
        if (second >= B1_8_PRE1 && second <= B1_8) {
            // Beta 1.8-pre1(15) / pre2(16) / 1.8–1.8.1(17)
            return Flavor.B1_8_COMPAT;
        }
        if (second == 0x00) {
            // b1.7.3 握手：0x02 后直接是 UTF-16BE 用户名，长度高字节为 0x00。
            return Flavor.BETA_CHANNEL;
        }
        if (second == ALPHA_1_2_6) {
            return Flavor.ALPHA_UNSUPPORTED;
        }
        if (PRENETTY_RELEASE.contains(second)) {
            return Flavor.OLD_RELEASE_UNSUPPORTED;
        }
        // 其余 0x02 次字节保守归入现有 beta 通道，避免误杀未登记的 beta 子版本。
        return Flavor.BETA_CHANNEL;
    }

    /**
     * 首包为 0x01（1.0–1.2 的直连登录）时的判定：协议号在包内以 int 给出。
     *
     * @return 匹配的世代；非 1.0–1.2 返回 {@code null}
     */
    public static Flavor classifyLogin(int protocol) {
        if (protocol >= B1_8_PRE1 && protocol <= B1_8) {
            return Flavor.B1_8_COMPAT;
        }
        if (protocol >= 18 && protocol <= V1_0_1) {
            return Flavor.R1_0_COMPAT;
        }
        if (protocol == V1_1) {
            return Flavor.R1_1_COMPAT;
        }
        if (protocol >= 24 && protocol <= V1_2_4_5) {
            return Flavor.R1_2_COMPAT;
        }
        return null;
    }

    /**
     * 把开发快照协议号归一到同一世代相邻正式版的协议号。
     * 翻译链内部所有字段分支按归一后的协议号运行，避免快照号落在阈值空隙里。
     */
    public static int canonical(int protocol) {
        if (protocol == B1_8_PRE1 || protocol == B1_8_PRE2) {
            return B1_8;
        }
        if (protocol >= 18 && protocol <= 21) {
            return V1_0_1;
        }
        if (protocol >= 24 && protocol <= 27) {
            // 1.2 快照（12w03a–12w07b）采用 1.2.1–1.2.3 的字段布局。
            return V1_2_1_3;
        }
        if (protocol >= 30 && protocol <= 38) {
            return V1_3_2;
        }
        if (protocol >= 40 && protocol <= 46) {
            return V1_4_2;
        }
        if (protocol == 50) {
            // 12w49a 为 1.4.6/1.4.7 的快照，采用 51 的字段布局。
            return V1_4_7;
        }
        if (protocol >= 52 && protocol <= 59) {
            return V1_5_1;
        }
        if (protocol >= 62 && protocol <= 72) {
            return V1_6_1;
        }
        return protocol;
    }

    /** 是否属于 b1.8-pre1(15)–1.6.4(78) 的已知协议号区间（含快照号，26 为历史保留空号）。 */
    public static boolean isSupportedRange(int protocol) {
        return protocol >= B1_8_PRE1 && protocol <= V1_6_4;
    }

    /** 取协议号对应的显示版本名；未知返回 {@code "protocol " + 号}。 */
    public static String versionName(int protocol) {
        return VERSION_NAMES.getOrDefault(protocol, "protocol " + protocol);
    }

    /** 是否为已登记的 PreNetty release 协议号。 */
    public static boolean isPreNettyRelease(int protocol) {
        return PRENETTY_RELEASE.contains(protocol);
    }
}

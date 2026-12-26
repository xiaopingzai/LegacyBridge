package com.github.legacybridge.compat;

/** Java 8 版握手分类器，字段与核心 LegacyProtocol 对齐，仅用于主端口首包分流。 */
final class LegacyProtocol8 {
    static final int V1_6_4 = 78;
    static final int V1_6_3 = 77;
    static final int V1_6_3_PRE2 = 76;
    static final int V1_6_3_PRE = 75;
    static final int V1_6_2 = 74;
    static final int V1_6_1 = 73;
    static final int V1_5_2 = 61;
    static final int V1_5_1 = 60;
    static final int V1_4_7 = 51;
    static final int V1_4_5 = 49;
    static final int V1_4_3_PRE = 48;
    static final int V1_4_2 = 47;
    static final int V1_3_2 = 39;
    static final int V1_2_4_5 = 29;
    static final int V1_2_1_3 = 28;
    static final int V1_1 = 23;
    static final int V1_0_1 = 22;
    static final int B1_8 = 17;
    static final int ALPHA_1_2_6 = 6;
    static final int V1_7_10 = 5;
    static final int V1_7_2 = 4;

    enum Flavor {
        R1_6_4, R1_6_COMPAT, R1_5_COMPAT, R1_4_COMPAT, R1_3_COMPAT, R1_2_COMPAT,
        R1_1_COMPAT, R1_0_COMPAT, B1_8_COMPAT, BETA_CHANNEL, ALPHA_UNSUPPORTED,
        OLD_RELEASE_UNSUPPORTED, V1_7_PASSTHROUGH, MODERN
    }

    static Flavor classify(int first, int second) {
        if (first != 0x02) return Flavor.MODERN;
        if (second == V1_6_4) return Flavor.R1_6_4;
        if (second == V1_7_10 || second == V1_7_2) return Flavor.V1_7_PASSTHROUGH;
        if (second == 79 || second == 80) return Flavor.V1_7_PASSTHROUGH;
        if (second >= 62 && second <= V1_6_3) return Flavor.R1_6_COMPAT;
        if (second >= 52 && second <= V1_5_2) return Flavor.R1_5_COMPAT;
        if (second >= 40 && second <= V1_4_7) return Flavor.R1_4_COMPAT;
        if (second >= 30 && second <= V1_3_2) return Flavor.R1_3_COMPAT;
        if (second >= 24 && second <= V1_2_4_5) return Flavor.R1_2_COMPAT;
        if (second == V1_1) return Flavor.R1_1_COMPAT;
        if (second >= 18 && second <= V1_0_1) return Flavor.R1_0_COMPAT;
        if (second >= 15 && second <= B1_8) return Flavor.B1_8_COMPAT;
        if (second == 0x00) return Flavor.BETA_CHANNEL;
        if (second == ALPHA_1_2_6) return Flavor.ALPHA_UNSUPPORTED;
        return Flavor.BETA_CHANNEL;
    }

    static Flavor classifyLogin(int protocol) {
        if (protocol >= 15 && protocol <= B1_8) return Flavor.B1_8_COMPAT;
        if (protocol >= 18 && protocol <= V1_0_1) return Flavor.R1_0_COMPAT;
        if (protocol == V1_1) return Flavor.R1_1_COMPAT;
        if (protocol >= 24 && protocol <= V1_2_4_5) return Flavor.R1_2_COMPAT;
        return null;
    }

    /** 主端口 0x01 直连登录协议号是否属于已支持的 b1.7.3–1.6.4 范围（含快照）。 */
    static boolean isLegacyLoginProtocol(int protocol) {
        return classifyLogin(protocol) != null;
    }

    static String versionName(int protocol) {
        final String snapshot = snapshotName(protocol);
        if (snapshot != null) return snapshot;
        switch (protocol) {
            case 14: return "b1.7.3";
            case 17: return "b1.8-b1.8.1";
            case 22: return "1.0-1.0.1";
            case 23: return "1.1";
            case 28: return "1.2.1-1.2.3";
            case 29: return "1.2.4-1.2.5";
            case 39: return "1.3.1-1.3.2";
            case 47: return "1.4.2";
            case 48: return "1.4.3-pre";
            case 49: return "1.4.4-1.4.5";
            case 51: return "1.4.6-1.4.7";
            case 60: return "1.5-1.5.1";
            case 61: return "1.5.2";
            case 73: return "1.6.1";
            case 74: return "1.6.2";
            case V1_6_3_PRE: return "13w36a-b";
            case V1_6_3_PRE2: return "13w37a-b";
            case V1_6_3: return "1.6.3-pre";
            case V1_6_4: return "1.6.4";
            default: return "protocol " + protocol;
        }
    }

    private static String snapshotName(int protocol) {
        switch (protocol) {
            case 15: return "b1.8-pre1";
            case 16: return "b1.8-pre2";
            case 18: return "b1.9-pre1";
            case 19: return "b1.9-pre2/3";
            case 20: return "b1.9-pre4";
            case 21: return "b1.9-pre5";
            case 24: return "12w03a-12w05b";
            case 25: return "12w06a";
            case 26: return "1.2-snapshot";
            case 27: return "12w07a-b";
            case 30: return "12w16a";
            case 31: return "12w17a";
            case 32: return "12w18a-12w19a";
            case 33: return "12w21a-b";
            case 34: return "12w22a";
            case 35: return "12w23a-b";
            case 36: return "12w24a";
            case 37: return "12w25a-12w26a";
            case 38: return "12w27a-12w30b";
            case 40: return "12w32a";
            case 41: return "12w34a";
            case 42: return "12w34b-12w37a";
            case 43: return "12w38a-12w39b";
            case 44: return "12w40a";
            case 45: return "12w40b";
            case 46: return "12w41a-12w42a";
            case 50: return "12w49a";
            case 52: return "13w01a-b";
            case 53: return "13w02a-b";
            case 54: return "13w03a";
            case 55: return "13w04a";
            case 56: return "13w05a-b";
            case 57: return "1.5-snapshot";
            case 58: return "13w06a-13w07a";
            case 59: return "13w09a-b";
            case 62: return "13w16a";
            case 63: return "13w16b";
            case 64: return "13w17a";
            case 65: return "13w18a-c";
            case 66: return "13w19a";
            case 67: return "13w21a-13w23a";
            case 68: return "13w23b";
            case 69: return "13w24a";
            case 70: return "13w24b";
            case 71: return "13w25a-c";
            case 72: return "13w26a-1.6-pre";
            default: return null;
        }
    }
}

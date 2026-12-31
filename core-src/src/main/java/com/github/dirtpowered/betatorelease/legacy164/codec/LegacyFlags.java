package com.github.dirtpowered.betatorelease.legacy164.codec;

import io.netty.util.AttributeKey;

/** 会话级标记：区分"伪装成 b1.7.3 的 Alpha 1.2.6 客户端"。 */
public final class LegacyFlags {

    public static final AttributeKey<Boolean> ALPHA_CLIENT = AttributeKey.valueOf("legacybridge.alphaClient");

    private LegacyFlags() {
    }
}

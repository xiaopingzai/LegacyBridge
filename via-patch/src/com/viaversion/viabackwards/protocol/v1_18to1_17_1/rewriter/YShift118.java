/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.viaversion.viaversion.api.data.entity.EntityTracker
 *  com.viaversion.viaversion.api.minecraft.BlockPosition
 */
package com.viaversion.viabackwards.protocol.v1_18to1_17_1.rewriter;

import com.viaversion.viabackwards.protocol.v1_18to1_17_1.Protocol1_18To1_17_1;
import com.viaversion.viaversion.api.data.entity.EntityTracker;
import com.viaversion.viaversion.api.minecraft.BlockPosition;
import com.viaversion.viaversion.api.protocol.packet.PacketWrapper;
import com.viaversion.viaversion.api.protocol.packet.State;
import com.viaversion.viaversion.api.type.Types;
import com.viaversion.viaversion.protocols.v1_16_4to1_17.packet.ServerboundPackets1_17;
import com.viaversion.viaversion.protocols.v1_17_1to1_18.packet.ClientboundPackets1_18;

public final class YShift118 {
    private YShift118() {
    }

    public static int shift(PacketWrapper packetWrapper) {
        int n = packetWrapper.user().getProtocolInfo().getProtocolVersion();
        if (n < 755 || n > 756) {
            return 0;
        }
        EntityTracker entityTracker = packetWrapper.user().getEntityTracker(Protocol1_18To1_17_1.class);
        if (entityTracker == null) {
            return 0;
        }
        int n2 = entityTracker.currentMinY();
        return n2 < 0 ? -n2 : 0;
    }

    public static BlockPosition shiftPos(BlockPosition blockPosition, int n) {
        return n == 0 ? blockPosition : new BlockPosition(blockPosition.x(), blockPosition.y() + n, blockPosition.z());
    }

    public static void register(Protocol1_18To1_17_1 protocol1_18To1_17_1) {
        if (protocol1_18To1_17_1.hasRegisteredClientbound(State.PLAY, ClientboundPackets1_18.BLOCK_EVENT.getId())) {
            protocol1_18To1_17_1.appendClientbound(ClientboundPackets1_18.BLOCK_EVENT, packetWrapper -> {
                int n = YShift118.shift(packetWrapper);
                if (n == 0) {
                    return;
                }
                BlockPosition blockPosition = YShift118.shiftPos(packetWrapper.get(Types.BLOCK_POSITION1_14, 0), n);
                packetWrapper.set(Types.BLOCK_POSITION1_14, 0, blockPosition);
                if (blockPosition.y() < 0 || blockPosition.y() > 255) {
                    packetWrapper.cancel();
                }
            });
        } else {
            protocol1_18To1_17_1.registerClientbound(ClientboundPackets1_18.BLOCK_EVENT, packetWrapper -> {
                BlockPosition blockPosition = packetWrapper.read(Types.BLOCK_POSITION1_14);
                int n = YShift118.shift(packetWrapper);
                blockPosition = YShift118.shiftPos(blockPosition, n);
                packetWrapper.write(Types.BLOCK_POSITION1_14, blockPosition);
                if (n > 0 && (blockPosition.y() < 0 || blockPosition.y() > 255)) {
                    packetWrapper.cancel();
                }
            });
        }
        if (protocol1_18To1_17_1.hasRegisteredClientbound(State.PLAY, ClientboundPackets1_18.BLOCK_UPDATE.getId())) {
            protocol1_18To1_17_1.appendClientbound(ClientboundPackets1_18.BLOCK_UPDATE, packetWrapper -> {
                int n = YShift118.shift(packetWrapper);
                if (n == 0) {
                    return;
                }
                BlockPosition blockPosition = YShift118.shiftPos(packetWrapper.get(Types.BLOCK_POSITION1_14, 0), n);
                packetWrapper.set(Types.BLOCK_POSITION1_14, 0, blockPosition);
                if (blockPosition.y() < 0 || blockPosition.y() > 255) {
                    packetWrapper.cancel();
                }
            });
        } else {
            protocol1_18To1_17_1.registerClientbound(ClientboundPackets1_18.BLOCK_UPDATE, packetWrapper -> {
                BlockPosition blockPosition = packetWrapper.read(Types.BLOCK_POSITION1_14);
                int n = YShift118.shift(packetWrapper);
                blockPosition = YShift118.shiftPos(blockPosition, n);
                packetWrapper.write(Types.BLOCK_POSITION1_14, blockPosition);
                if (n > 0 && (blockPosition.y() < 0 || blockPosition.y() > 255)) {
                    packetWrapper.cancel();
                }
            });
        }
        if (protocol1_18To1_17_1.hasRegisteredClientbound(State.PLAY, ClientboundPackets1_18.BLOCK_BREAK_ACK.getId())) {
            protocol1_18To1_17_1.appendClientbound(ClientboundPackets1_18.BLOCK_BREAK_ACK, packetWrapper -> {
                int n = YShift118.shift(packetWrapper);
                if (n == 0) {
                    return;
                }
                BlockPosition blockPosition = YShift118.shiftPos(packetWrapper.get(Types.BLOCK_POSITION1_14, 0), n);
                packetWrapper.set(Types.BLOCK_POSITION1_14, 0, blockPosition);
                if (blockPosition.y() < 0 || blockPosition.y() > 255) {
                    packetWrapper.cancel();
                }
            });
        } else {
            protocol1_18To1_17_1.registerClientbound(ClientboundPackets1_18.BLOCK_BREAK_ACK, packetWrapper -> {
                BlockPosition blockPosition = packetWrapper.read(Types.BLOCK_POSITION1_14);
                int n = YShift118.shift(packetWrapper);
                blockPosition = YShift118.shiftPos(blockPosition, n);
                packetWrapper.write(Types.BLOCK_POSITION1_14, blockPosition);
                if (n > 0 && (blockPosition.y() < 0 || blockPosition.y() > 255)) {
                    packetWrapper.cancel();
                }
            });
        }
        if (protocol1_18To1_17_1.hasRegisteredClientbound(State.PLAY, ClientboundPackets1_18.SECTION_BLOCKS_UPDATE.getId())) {
            protocol1_18To1_17_1.appendClientbound(ClientboundPackets1_18.SECTION_BLOCKS_UPDATE, packetWrapper -> {
                int n = YShift118.shift(packetWrapper);
                if (n == 0) {
                    return;
                }
                long l = packetWrapper.get(Types.LONG, 0);
                int n2 = (int)(l << 44 >> 44);
                l = l & 0xFFFFFFFFFFF00000L | (long)(n2 += n >> 4) & 0xFFFFFL;
                packetWrapper.set(Types.LONG, 0, l);
                if (n2 < 0 || n2 > 15) {
                    packetWrapper.cancel();
                }
            });
        } else {
            protocol1_18To1_17_1.registerClientbound(ClientboundPackets1_18.SECTION_BLOCKS_UPDATE, packetWrapper -> {
                long l = packetWrapper.read(Types.LONG);
                int n = YShift118.shift(packetWrapper);
                if (n != 0) {
                    int n2 = (int)(l << 44 >> 44);
                    l = l & 0xFFFFFFFFFFF00000L | (long)(n2 += n >> 4) & 0xFFFFFL;
                    if (n2 < 0 || n2 > 15) {
                        packetWrapper.cancel();
                        return;
                    }
                }
                packetWrapper.write(Types.LONG, l);
            });
        }
        if (protocol1_18To1_17_1.hasRegisteredClientbound(State.PLAY, ClientboundPackets1_18.LEVEL_EVENT.getId())) {
            protocol1_18To1_17_1.appendClientbound(ClientboundPackets1_18.LEVEL_EVENT, packetWrapper -> {
                int n = YShift118.shift(packetWrapper);
                if (n == 0) {
                    return;
                }
                BlockPosition blockPosition = YShift118.shiftPos(packetWrapper.get(Types.BLOCK_POSITION1_14, 0), n);
                packetWrapper.set(Types.BLOCK_POSITION1_14, 0, blockPosition);
                if (blockPosition.y() < 0 || blockPosition.y() > 255) {
                    packetWrapper.cancel();
                }
            });
        } else {
            protocol1_18To1_17_1.registerClientbound(ClientboundPackets1_18.LEVEL_EVENT, packetWrapper -> {
                packetWrapper.passthrough(Types.INT);
                BlockPosition blockPosition = packetWrapper.read(Types.BLOCK_POSITION1_14);
                int n = YShift118.shift(packetWrapper);
                blockPosition = YShift118.shiftPos(blockPosition, n);
                packetWrapper.write(Types.BLOCK_POSITION1_14, blockPosition);
                if (n > 0 && (blockPosition.y() < 0 || blockPosition.y() > 255)) {
                    packetWrapper.cancel();
                }
            });
        }
        if (protocol1_18To1_17_1.hasRegisteredClientbound(State.PLAY, ClientboundPackets1_18.LEVEL_PARTICLES.getId())) {
            protocol1_18To1_17_1.appendClientbound(ClientboundPackets1_18.LEVEL_PARTICLES, packetWrapper -> {
                int n = YShift118.shift(packetWrapper);
                if (n == 0) {
                    return;
                }
                packetWrapper.set(Types.DOUBLE, 1, packetWrapper.get(Types.DOUBLE, 1) + (double)n);
            });
        } else {
            protocol1_18To1_17_1.registerClientbound(ClientboundPackets1_18.LEVEL_PARTICLES, packetWrapper -> {
                packetWrapper.passthrough(Types.INT);
                packetWrapper.passthrough(Types.BOOLEAN);
                double d = packetWrapper.read(Types.DOUBLE);
                double d2 = packetWrapper.read(Types.DOUBLE);
                double d3 = packetWrapper.read(Types.DOUBLE);
                packetWrapper.write(Types.DOUBLE, d);
                packetWrapper.write(Types.DOUBLE, d2 + (double)YShift118.shift(packetWrapper));
                packetWrapper.write(Types.DOUBLE, d3);
            });
        }
        if (protocol1_18To1_17_1.hasRegisteredClientbound(State.PLAY, ClientboundPackets1_18.ADD_ENTITY.getId())) {
            protocol1_18To1_17_1.appendClientbound(ClientboundPackets1_18.ADD_ENTITY, packetWrapper -> {
                int n = YShift118.shift(packetWrapper);
                if (n == 0) {
                    return;
                }
                if (packetWrapper.is(Types.DOUBLE, 1)) {
                    packetWrapper.set(Types.DOUBLE, 1, packetWrapper.get(Types.DOUBLE, 1) + (double)n);
                }
            });
        } else {
            protocol1_18To1_17_1.registerClientbound(ClientboundPackets1_18.ADD_ENTITY, packetWrapper -> {
                packetWrapper.passthrough(Types.VAR_INT);
                packetWrapper.passthrough(Types.UUID);
                packetWrapper.passthrough(Types.VAR_INT);
                double d = packetWrapper.read(Types.DOUBLE);
                double d2 = packetWrapper.read(Types.DOUBLE);
                double d3 = packetWrapper.read(Types.DOUBLE);
                packetWrapper.write(Types.DOUBLE, d);
                packetWrapper.write(Types.DOUBLE, d2 + (double)YShift118.shift(packetWrapper));
                packetWrapper.write(Types.DOUBLE, d3);
            });
        }
        if (protocol1_18To1_17_1.hasRegisteredClientbound(State.PLAY, ClientboundPackets1_18.ADD_MOB.getId())) {
            protocol1_18To1_17_1.appendClientbound(ClientboundPackets1_18.ADD_MOB, packetWrapper -> {
                int n = YShift118.shift(packetWrapper);
                if (n == 0) {
                    return;
                }
                if (packetWrapper.is(Types.DOUBLE, 1)) {
                    packetWrapper.set(Types.DOUBLE, 1, packetWrapper.get(Types.DOUBLE, 1) + (double)n);
                } else {
                    double d = packetWrapper.read(Types.DOUBLE);
                    double d2 = packetWrapper.read(Types.DOUBLE);
                    double d3 = packetWrapper.read(Types.DOUBLE);
                    packetWrapper.write(Types.DOUBLE, d);
                    packetWrapper.write(Types.DOUBLE, d2 + (double)n);
                    packetWrapper.write(Types.DOUBLE, d3);
                }
            });
        } else {
            protocol1_18To1_17_1.registerClientbound(ClientboundPackets1_18.ADD_MOB, packetWrapper -> {
                packetWrapper.passthrough(Types.VAR_INT);
                packetWrapper.passthrough(Types.UUID);
                packetWrapper.passthrough(Types.VAR_INT);
                double d = packetWrapper.read(Types.DOUBLE);
                double d2 = packetWrapper.read(Types.DOUBLE);
                double d3 = packetWrapper.read(Types.DOUBLE);
                packetWrapper.write(Types.DOUBLE, d);
                packetWrapper.write(Types.DOUBLE, d2 + (double)YShift118.shift(packetWrapper));
                packetWrapper.write(Types.DOUBLE, d3);
            });
        }
        if (protocol1_18To1_17_1.hasRegisteredClientbound(State.PLAY, ClientboundPackets1_18.SOUND.getId())) {
            protocol1_18To1_17_1.appendClientbound(ClientboundPackets1_18.SOUND, packetWrapper -> {
                int n = YShift118.shift(packetWrapper);
                if (n == 0) {
                    return;
                }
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
            protocol1_18To1_17_1.registerClientbound(ClientboundPackets1_18.SOUND, packetWrapper -> {
                int n = packetWrapper.read(Types.VAR_INT);
                int n2 = packetWrapper.read(Types.VAR_INT);
                int n3 = packetWrapper.read(Types.INT);
                int n4 = packetWrapper.read(Types.INT);
                int n5 = packetWrapper.read(Types.INT);
                float f = packetWrapper.read(Types.FLOAT).floatValue();
                float f2 = packetWrapper.read(Types.FLOAT).floatValue();
                packetWrapper.write(Types.VAR_INT, n);
                packetWrapper.write(Types.VAR_INT, n2);
                packetWrapper.write(Types.INT, n3);
                packetWrapper.write(Types.INT, n4 + YShift118.shift(packetWrapper) * 8);
                packetWrapper.write(Types.INT, n5);
                packetWrapper.write(Types.FLOAT, Float.valueOf(f));
                packetWrapper.write(Types.FLOAT, Float.valueOf(f2));
            });
        }
        protocol1_18To1_17_1.registerClientbound(ClientboundPackets1_18.ADD_EXPERIENCE_ORB, packetWrapper -> {
            packetWrapper.passthrough(Types.VAR_INT);
            double d = packetWrapper.read(Types.DOUBLE);
            double d2 = packetWrapper.read(Types.DOUBLE);
            double d3 = packetWrapper.read(Types.DOUBLE);
            packetWrapper.write(Types.DOUBLE, d);
            packetWrapper.write(Types.DOUBLE, d2 + (double)YShift118.shift(packetWrapper));
            packetWrapper.write(Types.DOUBLE, d3);
        });
        protocol1_18To1_17_1.registerClientbound(ClientboundPackets1_18.ADD_PAINTING, packetWrapper -> {
            packetWrapper.passthrough(Types.VAR_INT);
            packetWrapper.passthrough(Types.UUID);
            packetWrapper.passthrough(Types.VAR_INT);
            BlockPosition blockPosition = packetWrapper.read(Types.BLOCK_POSITION1_14);
            packetWrapper.write(Types.BLOCK_POSITION1_14, YShift118.shiftPos(blockPosition, YShift118.shift(packetWrapper)));
        });
        protocol1_18To1_17_1.registerClientbound(ClientboundPackets1_18.ADD_PLAYER, packetWrapper -> {
            packetWrapper.passthrough(Types.VAR_INT);
            packetWrapper.passthrough(Types.UUID);
            double d = packetWrapper.read(Types.DOUBLE);
            double d2 = packetWrapper.read(Types.DOUBLE);
            double d3 = packetWrapper.read(Types.DOUBLE);
            packetWrapper.write(Types.DOUBLE, d);
            packetWrapper.write(Types.DOUBLE, d2 + (double)YShift118.shift(packetWrapper));
            packetWrapper.write(Types.DOUBLE, d3);
        });
        protocol1_18To1_17_1.registerClientbound(ClientboundPackets1_18.TELEPORT_ENTITY, packetWrapper -> {
            packetWrapper.passthrough(Types.VAR_INT);
            double d = packetWrapper.read(Types.DOUBLE);
            double d2 = packetWrapper.read(Types.DOUBLE);
            double d3 = packetWrapper.read(Types.DOUBLE);
            packetWrapper.write(Types.DOUBLE, d);
            packetWrapper.write(Types.DOUBLE, d2 + (double)YShift118.shift(packetWrapper));
            packetWrapper.write(Types.DOUBLE, d3);
        });
        protocol1_18To1_17_1.registerClientbound(ClientboundPackets1_18.PLAYER_POSITION, packetWrapper -> {
            double d = packetWrapper.read(Types.DOUBLE);
            double d2 = packetWrapper.read(Types.DOUBLE);
            double d3 = packetWrapper.read(Types.DOUBLE);
            packetWrapper.write(Types.DOUBLE, d);
            packetWrapper.write(Types.DOUBLE, d2 + (double)YShift118.shift(packetWrapper));
            packetWrapper.write(Types.DOUBLE, d3);
        });
        protocol1_18To1_17_1.registerClientbound(ClientboundPackets1_18.MOVE_VEHICLE, packetWrapper -> {
            packetWrapper.passthrough(Types.VAR_INT);
            double d = packetWrapper.read(Types.DOUBLE);
            double d2 = packetWrapper.read(Types.DOUBLE);
            double d3 = packetWrapper.read(Types.DOUBLE);
            packetWrapper.write(Types.DOUBLE, d);
            packetWrapper.write(Types.DOUBLE, d2 + (double)YShift118.shift(packetWrapper));
            packetWrapper.write(Types.DOUBLE, d3);
        });
        protocol1_18To1_17_1.registerClientbound(ClientboundPackets1_18.EXPLODE, packetWrapper -> {
            float f = packetWrapper.read(Types.FLOAT).floatValue();
            float f2 = packetWrapper.read(Types.FLOAT).floatValue();
            float f3 = packetWrapper.read(Types.FLOAT).floatValue();
            float f4 = packetWrapper.read(Types.FLOAT).floatValue();
            packetWrapper.write(Types.FLOAT, Float.valueOf(f));
            packetWrapper.write(Types.FLOAT, Float.valueOf(f2 + (float)YShift118.shift(packetWrapper)));
            packetWrapper.write(Types.FLOAT, Float.valueOf(f3));
            packetWrapper.write(Types.FLOAT, Float.valueOf(f4));
        });
        protocol1_18To1_17_1.registerClientbound(ClientboundPackets1_18.SET_DEFAULT_SPAWN_POSITION, packetWrapper -> {
            BlockPosition blockPosition = packetWrapper.read(Types.BLOCK_POSITION1_14);
            packetWrapper.write(Types.BLOCK_POSITION1_14, YShift118.shiftPos(blockPosition, YShift118.shift(packetWrapper)));
        });
        protocol1_18To1_17_1.registerClientbound(ClientboundPackets1_18.BLOCK_DESTRUCTION, packetWrapper -> {
            packetWrapper.passthrough(Types.VAR_INT);
            BlockPosition blockPosition = packetWrapper.read(Types.BLOCK_POSITION1_14);
            int n = YShift118.shift(packetWrapper);
            blockPosition = YShift118.shiftPos(blockPosition, n);
            packetWrapper.write(Types.BLOCK_POSITION1_14, blockPosition);
            if (n > 0 && (blockPosition.y() < 0 || blockPosition.y() > 255)) {
                packetWrapper.cancel();
            }
        });
        protocol1_18To1_17_1.registerClientbound(ClientboundPackets1_18.OPEN_SIGN_EDITOR, packetWrapper -> {
            BlockPosition blockPosition = packetWrapper.read(Types.BLOCK_POSITION1_14);
            packetWrapper.write(Types.BLOCK_POSITION1_14, YShift118.shiftPos(blockPosition, YShift118.shift(packetWrapper)));
        });
        protocol1_18To1_17_1.registerServerbound(ServerboundPackets1_17.MOVE_PLAYER_POS, packetWrapper -> {
            double d = packetWrapper.read(Types.DOUBLE);
            double d2 = packetWrapper.read(Types.DOUBLE);
            double d3 = packetWrapper.read(Types.DOUBLE);
            boolean bl = packetWrapper.read(Types.BOOLEAN);
            int n = YShift118.shift(packetWrapper);
            packetWrapper.write(Types.DOUBLE, d);
            packetWrapper.write(Types.DOUBLE, d2 - (double)n);
            packetWrapper.write(Types.DOUBLE, d3);
            packetWrapper.write(Types.BOOLEAN, bl);
        });
        protocol1_18To1_17_1.registerServerbound(ServerboundPackets1_17.MOVE_PLAYER_POS_ROT, packetWrapper -> {
            double d = packetWrapper.read(Types.DOUBLE);
            double d2 = packetWrapper.read(Types.DOUBLE);
            double d3 = packetWrapper.read(Types.DOUBLE);
            float f = packetWrapper.read(Types.FLOAT).floatValue();
            float f2 = packetWrapper.read(Types.FLOAT).floatValue();
            boolean bl = packetWrapper.read(Types.BOOLEAN);
            int n = YShift118.shift(packetWrapper);
            packetWrapper.write(Types.DOUBLE, d);
            packetWrapper.write(Types.DOUBLE, d2 - (double)n);
            packetWrapper.write(Types.DOUBLE, d3);
            packetWrapper.write(Types.FLOAT, Float.valueOf(f));
            packetWrapper.write(Types.FLOAT, Float.valueOf(f2));
            packetWrapper.write(Types.BOOLEAN, bl);
        });
        protocol1_18To1_17_1.registerServerbound(ServerboundPackets1_17.MOVE_VEHICLE, packetWrapper -> {
            double d = packetWrapper.read(Types.DOUBLE);
            double d2 = packetWrapper.read(Types.DOUBLE);
            double d3 = packetWrapper.read(Types.DOUBLE);
            float f = packetWrapper.read(Types.FLOAT).floatValue();
            float f2 = packetWrapper.read(Types.FLOAT).floatValue();
            int n = YShift118.shift(packetWrapper);
            packetWrapper.write(Types.DOUBLE, d);
            packetWrapper.write(Types.DOUBLE, d2 - (double)n);
            packetWrapper.write(Types.DOUBLE, d3);
            packetWrapper.write(Types.FLOAT, Float.valueOf(f));
            packetWrapper.write(Types.FLOAT, Float.valueOf(f2));
        });
        protocol1_18To1_17_1.registerServerbound(ServerboundPackets1_17.PLAYER_ACTION, packetWrapper -> {
            int n = packetWrapper.read(Types.VAR_INT);
            BlockPosition blockPosition = packetWrapper.read(Types.BLOCK_POSITION1_14);
            short by = packetWrapper.read(Types.UNSIGNED_BYTE);
            int n2 = YShift118.shift(packetWrapper);
            packetWrapper.write(Types.VAR_INT, n);
            packetWrapper.write(Types.BLOCK_POSITION1_14, YShift118.shiftPos(blockPosition, -n2));
            packetWrapper.write(Types.UNSIGNED_BYTE, by);
        });
        protocol1_18To1_17_1.registerServerbound(ServerboundPackets1_17.USE_ITEM_ON, packetWrapper -> {
            int n = packetWrapper.read(Types.VAR_INT);
            BlockPosition blockPosition = packetWrapper.read(Types.BLOCK_POSITION1_14);
            int n2 = packetWrapper.read(Types.VAR_INT);
            float f = packetWrapper.read(Types.FLOAT).floatValue();
            float f2 = packetWrapper.read(Types.FLOAT).floatValue();
            float f3 = packetWrapper.read(Types.FLOAT).floatValue();
            boolean bl = packetWrapper.read(Types.BOOLEAN);
            int n3 = YShift118.shift(packetWrapper);
            packetWrapper.write(Types.VAR_INT, n);
            packetWrapper.write(Types.BLOCK_POSITION1_14, YShift118.shiftPos(blockPosition, -n3));
            packetWrapper.write(Types.VAR_INT, n2);
            packetWrapper.write(Types.FLOAT, Float.valueOf(f));
            packetWrapper.write(Types.FLOAT, Float.valueOf(f2));
            packetWrapper.write(Types.FLOAT, Float.valueOf(f3));
            packetWrapper.write(Types.BOOLEAN, bl);
        });
        protocol1_18To1_17_1.registerServerbound(ServerboundPackets1_17.SIGN_UPDATE, packetWrapper -> {
            BlockPosition blockPosition = packetWrapper.read(Types.BLOCK_POSITION1_14);
            String string = packetWrapper.read(Types.STRING);
            String string2 = packetWrapper.read(Types.STRING);
            String string3 = packetWrapper.read(Types.STRING);
            String string4 = packetWrapper.read(Types.STRING);
            int n = YShift118.shift(packetWrapper);
            packetWrapper.write(Types.BLOCK_POSITION1_14, YShift118.shiftPos(blockPosition, -n));
            packetWrapper.write(Types.STRING, string);
            packetWrapper.write(Types.STRING, string2);
            packetWrapper.write(Types.STRING, string3);
            packetWrapper.write(Types.STRING, string4);
        });
        protocol1_18To1_17_1.registerServerbound(ServerboundPackets1_17.BLOCK_ENTITY_TAG_QUERY, packetWrapper -> {
            BlockPosition blockPosition = packetWrapper.read(Types.BLOCK_POSITION1_14);
            int n = packetWrapper.read(Types.VAR_INT);
            int n2 = YShift118.shift(packetWrapper);
            packetWrapper.write(Types.BLOCK_POSITION1_14, YShift118.shiftPos(blockPosition, -n2));
            packetWrapper.write(Types.VAR_INT, n);
        });
        protocol1_18To1_17_1.registerServerbound(ServerboundPackets1_17.SET_JIGSAW_BLOCK, packetWrapper -> {
            BlockPosition blockPosition = packetWrapper.read(Types.BLOCK_POSITION1_14);
            int n = packetWrapper.read(Types.VAR_INT);
            boolean bl = packetWrapper.read(Types.BOOLEAN);
            int n2 = YShift118.shift(packetWrapper);
            packetWrapper.write(Types.BLOCK_POSITION1_14, YShift118.shiftPos(blockPosition, -n2));
            packetWrapper.write(Types.VAR_INT, n);
            packetWrapper.write(Types.BOOLEAN, bl);
        });
    }
}

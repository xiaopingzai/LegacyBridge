/*
 * LegacyBridge：1.17 / 1.17.1（协议 755/756）客户端负层坐标平移。
 *
 * 1.18+ 服务端主世界 minY=-64；1.18->1.17.1 的区块补丁只下发 16 个区段（世界 -64..191），
 * 1.17/1.17.1 客户端把它们摆在本地 y=0..255。因此对这两个版本的客户端，所有带世界 y
 * 坐标的包都必须 +64（下行）/ -64（上行）。下游 1.17->1.16.4 的 YShift117 会继续处理
 * <=1.16.5 的客户端，这里只针对 755/756，避免重复平移。
 */
package com.viaversion.viabackwards.protocol.v1_18to1_17_1.rewriter;

import com.viaversion.viaversion.api.data.entity.EntityTracker;
import com.viaversion.viaversion.api.minecraft.BlockPosition;
import com.viaversion.viaversion.api.protocol.packet.PacketWrapper;
import com.viaversion.viaversion.api.protocol.packet.State;
import com.viaversion.viaversion.api.type.Types;
import com.viaversion.viaversion.protocols.v1_16_4to1_17.packet.ServerboundPackets1_17;
import com.viaversion.viaversion.protocols.v1_17_1to1_18.packet.ClientboundPackets1_18;
import com.viaversion.viabackwards.protocol.v1_18to1_17_1.Protocol1_18To1_17_1;

public final class YShift118 {
    private YShift118() {
    }

    public static int shift(PacketWrapper wrapper) {
        int clientVersion = wrapper.user().getProtocolInfo().getProtocolVersion();
        if (clientVersion < 755 || clientVersion > 756) {
            return 0;
        }
        EntityTracker tracker = wrapper.user().getEntityTracker(Protocol1_18To1_17_1.class);
        if (tracker == null) {
            return 0;
        }
        int minY = tracker.currentMinY();
        return minY < 0 ? -minY : 0;
    }

    public static BlockPosition shiftPos(BlockPosition pos, int shift) {
        return shift == 0 ? pos : new BlockPosition(pos.x(), pos.y() + shift, pos.z());
    }

    public static void register(Protocol1_18To1_17_1 protocol) {
        // ================= 已由 SharedRegistrations / ViaBackwards 重写器注册的包：追加偏移；未注册时显式读写 ================
        if (protocol.hasRegisteredClientbound(State.PLAY, ClientboundPackets1_18.BLOCK_EVENT.getId())) {
            protocol.appendClientbound(ClientboundPackets1_18.BLOCK_EVENT, wrapper -> {
                int yShift = shift(wrapper);
                if (yShift == 0) return;
                BlockPosition pos = shiftPos(wrapper.get(Types.BLOCK_POSITION1_14, 0), yShift);
                wrapper.set(Types.BLOCK_POSITION1_14, 0, pos);
                if (pos.y() < 0 || pos.y() > 255) wrapper.cancel();
            });
        } else {
            protocol.registerClientbound(ClientboundPackets1_18.BLOCK_EVENT, wrapper -> {
                BlockPosition pos = wrapper.read(Types.BLOCK_POSITION1_14);
                int yShift = shift(wrapper);
                pos = shiftPos(pos, yShift);
                wrapper.write(Types.BLOCK_POSITION1_14, pos);
                if (yShift > 0 && (pos.y() < 0 || pos.y() > 255)) wrapper.cancel();
            });
        }
        if (protocol.hasRegisteredClientbound(State.PLAY, ClientboundPackets1_18.BLOCK_UPDATE.getId())) {
            protocol.appendClientbound(ClientboundPackets1_18.BLOCK_UPDATE, wrapper -> {
                int yShift = shift(wrapper);
                if (yShift == 0) return;
                BlockPosition pos = shiftPos(wrapper.get(Types.BLOCK_POSITION1_14, 0), yShift);
                wrapper.set(Types.BLOCK_POSITION1_14, 0, pos);
                if (pos.y() < 0 || pos.y() > 255) wrapper.cancel();
            });
        } else {
            protocol.registerClientbound(ClientboundPackets1_18.BLOCK_UPDATE, wrapper -> {
                BlockPosition pos = wrapper.read(Types.BLOCK_POSITION1_14);
                int yShift = shift(wrapper);
                pos = shiftPos(pos, yShift);
                wrapper.write(Types.BLOCK_POSITION1_14, pos);
                if (yShift > 0 && (pos.y() < 0 || pos.y() > 255)) wrapper.cancel();
            });
        }
        if (protocol.hasRegisteredClientbound(State.PLAY, ClientboundPackets1_18.BLOCK_BREAK_ACK.getId())) {
            protocol.appendClientbound(ClientboundPackets1_18.BLOCK_BREAK_ACK, wrapper -> {
                int yShift = shift(wrapper);
                if (yShift == 0) return;
                BlockPosition pos = shiftPos(wrapper.get(Types.BLOCK_POSITION1_14, 0), yShift);
                wrapper.set(Types.BLOCK_POSITION1_14, 0, pos);
                if (pos.y() < 0 || pos.y() > 255) wrapper.cancel();
            });
        } else {
            protocol.registerClientbound(ClientboundPackets1_18.BLOCK_BREAK_ACK, wrapper -> {
                BlockPosition pos = wrapper.read(Types.BLOCK_POSITION1_14);
                int yShift = shift(wrapper);
                pos = shiftPos(pos, yShift);
                wrapper.write(Types.BLOCK_POSITION1_14, pos);
                if (yShift > 0 && (pos.y() < 0 || pos.y() > 255)) wrapper.cancel();
            });
        }
        if (protocol.hasRegisteredClientbound(State.PLAY, ClientboundPackets1_18.SECTION_BLOCKS_UPDATE.getId())) {
            protocol.appendClientbound(ClientboundPackets1_18.SECTION_BLOCKS_UPDATE, wrapper -> {
                int yShift = shift(wrapper);
                if (yShift == 0) return;
                long chunkPos = wrapper.get(Types.LONG, 0);
                int chunkY = (int) (chunkPos << 44 >> 44);
                chunkY += yShift >> 4;
                chunkPos = chunkPos & 0xFFFFFFFFFFF00000L | (long) chunkY & 0xFFFFFL;
                wrapper.set(Types.LONG, 0, chunkPos);
                if (chunkY < 0 || chunkY > 15) wrapper.cancel();
            });
        } else {
            protocol.registerClientbound(ClientboundPackets1_18.SECTION_BLOCKS_UPDATE, wrapper -> {
                long chunkPos = wrapper.read(Types.LONG);
                int yShift = shift(wrapper);
                if (yShift != 0) {
                    int chunkY = (int) (chunkPos << 44 >> 44);
                    chunkY += yShift >> 4;
                    chunkPos = chunkPos & 0xFFFFFFFFFFF00000L | (long) chunkY & 0xFFFFFL;
                    if (chunkY < 0 || chunkY > 15) {
                        wrapper.cancel();
                        return;
                    }
                }
                wrapper.write(Types.LONG, chunkPos);
            });
        }
        if (protocol.hasRegisteredClientbound(State.PLAY, ClientboundPackets1_18.LEVEL_EVENT.getId())) {
            protocol.appendClientbound(ClientboundPackets1_18.LEVEL_EVENT, wrapper -> {
                int yShift = shift(wrapper);
                if (yShift == 0) return;
                BlockPosition pos = shiftPos(wrapper.get(Types.BLOCK_POSITION1_14, 0), yShift);
                wrapper.set(Types.BLOCK_POSITION1_14, 0, pos);
                if (pos.y() < 0 || pos.y() > 255) wrapper.cancel();
            });
        } else {
            protocol.registerClientbound(ClientboundPackets1_18.LEVEL_EVENT, wrapper -> {
                wrapper.passthrough(Types.INT);
                BlockPosition pos = wrapper.read(Types.BLOCK_POSITION1_14);
                int yShift = shift(wrapper);
                pos = shiftPos(pos, yShift);
                wrapper.write(Types.BLOCK_POSITION1_14, pos);
                if (yShift > 0 && (pos.y() < 0 || pos.y() > 255)) wrapper.cancel();
            });
        }
        if (protocol.hasRegisteredClientbound(State.PLAY, ClientboundPackets1_18.LEVEL_PARTICLES.getId())) {
            protocol.appendClientbound(ClientboundPackets1_18.LEVEL_PARTICLES, wrapper -> {
                int yShift = shift(wrapper);
                if (yShift == 0) return;
                wrapper.set(Types.DOUBLE, 1, wrapper.get(Types.DOUBLE, 1) + yShift);
            });
        } else {
            protocol.registerClientbound(ClientboundPackets1_18.LEVEL_PARTICLES, wrapper -> {
                wrapper.passthrough(Types.INT);
                wrapper.passthrough(Types.BOOLEAN);
                double x = wrapper.read(Types.DOUBLE);
                double y = wrapper.read(Types.DOUBLE);
                double z = wrapper.read(Types.DOUBLE);
                wrapper.write(Types.DOUBLE, x);
                wrapper.write(Types.DOUBLE, y + shift(wrapper));
                wrapper.write(Types.DOUBLE, z);
            });
        }
        if (protocol.hasRegisteredClientbound(State.PLAY, ClientboundPackets1_18.ADD_ENTITY.getId())) {
            protocol.appendClientbound(ClientboundPackets1_18.ADD_ENTITY, wrapper -> {
                int yShift = shift(wrapper);
                if (yShift == 0) return;
                if (wrapper.is(Types.DOUBLE, 1)) {
                    wrapper.set(Types.DOUBLE, 1, wrapper.get(Types.DOUBLE, 1) + yShift);
                }
            });
        } else {
            protocol.registerClientbound(ClientboundPackets1_18.ADD_ENTITY, wrapper -> {
                wrapper.passthrough(Types.VAR_INT);
                wrapper.passthrough(Types.UUID);
                wrapper.passthrough(Types.VAR_INT);
                double x = wrapper.read(Types.DOUBLE);
                double y = wrapper.read(Types.DOUBLE);
                double z = wrapper.read(Types.DOUBLE);
                wrapper.write(Types.DOUBLE, x);
                wrapper.write(Types.DOUBLE, y + shift(wrapper));
                wrapper.write(Types.DOUBLE, z);
            });
        }
        if (protocol.hasRegisteredClientbound(State.PLAY, ClientboundPackets1_18.ADD_MOB.getId())) {
            protocol.appendClientbound(ClientboundPackets1_18.ADD_MOB, wrapper -> {
                int yShift = shift(wrapper);
                if (yShift == 0) return;
                if (wrapper.is(Types.DOUBLE, 1)) {
                    wrapper.set(Types.DOUBLE, 1, wrapper.get(Types.DOUBLE, 1) + yShift);
                } else {
                    double x = wrapper.read(Types.DOUBLE);
                    double y = wrapper.read(Types.DOUBLE);
                    double z = wrapper.read(Types.DOUBLE);
                    wrapper.write(Types.DOUBLE, x);
                    wrapper.write(Types.DOUBLE, y + yShift);
                    wrapper.write(Types.DOUBLE, z);
                }
            });
        } else {
            protocol.registerClientbound(ClientboundPackets1_18.ADD_MOB, wrapper -> {
                wrapper.passthrough(Types.VAR_INT);
                wrapper.passthrough(Types.UUID);
                wrapper.passthrough(Types.VAR_INT);
                double x = wrapper.read(Types.DOUBLE);
                double y = wrapper.read(Types.DOUBLE);
                double z = wrapper.read(Types.DOUBLE);
                wrapper.write(Types.DOUBLE, x);
                wrapper.write(Types.DOUBLE, y + shift(wrapper));
                wrapper.write(Types.DOUBLE, z);
            });
        }
        if (protocol.hasRegisteredClientbound(State.PLAY, ClientboundPackets1_18.SOUND.getId())) {
            protocol.appendClientbound(ClientboundPackets1_18.SOUND, wrapper -> {
                int yShift = shift(wrapper);
                if (yShift == 0) return;
                int category = wrapper.read(Types.VAR_INT);
                int x = wrapper.read(Types.INT);
                int y = wrapper.read(Types.INT);
                int z = wrapper.read(Types.INT);
                float volume = wrapper.read(Types.FLOAT);
                float pitch = wrapper.read(Types.FLOAT);
                wrapper.write(Types.VAR_INT, category);
                wrapper.write(Types.INT, x);
                wrapper.write(Types.INT, y + yShift * 8);
                wrapper.write(Types.INT, z);
                wrapper.write(Types.FLOAT, volume);
                wrapper.write(Types.FLOAT, pitch);
            });
        } else {
            protocol.registerClientbound(ClientboundPackets1_18.SOUND, wrapper -> {
                int soundId = wrapper.read(Types.VAR_INT);
                int category = wrapper.read(Types.VAR_INT);
                int x = wrapper.read(Types.INT);
                int y = wrapper.read(Types.INT);
                int z = wrapper.read(Types.INT);
                float volume = wrapper.read(Types.FLOAT);
                float pitch = wrapper.read(Types.FLOAT);
                wrapper.write(Types.VAR_INT, soundId);
                wrapper.write(Types.VAR_INT, category);
                wrapper.write(Types.INT, x);
                wrapper.write(Types.INT, y + shift(wrapper) * 8);
                wrapper.write(Types.INT, z);
                wrapper.write(Types.FLOAT, volume);
                wrapper.write(Types.FLOAT, pitch);
            });
        }

        // ================= 未注册（直接透传）的包：显式读写需要平移的字段，其余输入字节自动续接 =================
        protocol.registerClientbound(ClientboundPackets1_18.ADD_EXPERIENCE_ORB, wrapper -> {
            wrapper.passthrough(Types.VAR_INT);
            double x = wrapper.read(Types.DOUBLE);
            double y = wrapper.read(Types.DOUBLE);
            double z = wrapper.read(Types.DOUBLE);
            wrapper.write(Types.DOUBLE, x);
            wrapper.write(Types.DOUBLE, y + shift(wrapper));
            wrapper.write(Types.DOUBLE, z);
        });
        protocol.registerClientbound(ClientboundPackets1_18.ADD_PAINTING, wrapper -> {
            wrapper.passthrough(Types.VAR_INT);
            wrapper.passthrough(Types.UUID);
            wrapper.passthrough(Types.VAR_INT);
            BlockPosition pos = wrapper.read(Types.BLOCK_POSITION1_14);
            wrapper.write(Types.BLOCK_POSITION1_14, shiftPos(pos, shift(wrapper)));
        });
        protocol.registerClientbound(ClientboundPackets1_18.ADD_PLAYER, wrapper -> {
            wrapper.passthrough(Types.VAR_INT);
            wrapper.passthrough(Types.UUID);
            double x = wrapper.read(Types.DOUBLE);
            double y = wrapper.read(Types.DOUBLE);
            double z = wrapper.read(Types.DOUBLE);
            wrapper.write(Types.DOUBLE, x);
            wrapper.write(Types.DOUBLE, y + shift(wrapper));
            wrapper.write(Types.DOUBLE, z);
        });
        protocol.registerClientbound(ClientboundPackets1_18.TELEPORT_ENTITY, wrapper -> {
            wrapper.passthrough(Types.VAR_INT);
            double x = wrapper.read(Types.DOUBLE);
            double y = wrapper.read(Types.DOUBLE);
            double z = wrapper.read(Types.DOUBLE);
            wrapper.write(Types.DOUBLE, x);
            wrapper.write(Types.DOUBLE, y + shift(wrapper));
            wrapper.write(Types.DOUBLE, z);
        });
        protocol.registerClientbound(ClientboundPackets1_18.PLAYER_POSITION, wrapper -> {
            double x = wrapper.read(Types.DOUBLE);
            double y = wrapper.read(Types.DOUBLE);
            double z = wrapper.read(Types.DOUBLE);
            wrapper.write(Types.DOUBLE, x);
            wrapper.write(Types.DOUBLE, y + shift(wrapper));
            wrapper.write(Types.DOUBLE, z);
        });
        protocol.registerClientbound(ClientboundPackets1_18.MOVE_VEHICLE, wrapper -> {
            wrapper.passthrough(Types.VAR_INT);
            double x = wrapper.read(Types.DOUBLE);
            double y = wrapper.read(Types.DOUBLE);
            double z = wrapper.read(Types.DOUBLE);
            wrapper.write(Types.DOUBLE, x);
            wrapper.write(Types.DOUBLE, y + shift(wrapper));
            wrapper.write(Types.DOUBLE, z);
        });
        protocol.registerClientbound(ClientboundPackets1_18.EXPLODE, wrapper -> {
            float x = wrapper.read(Types.FLOAT);
            float y = wrapper.read(Types.FLOAT);
            float z = wrapper.read(Types.FLOAT);
            float power = wrapper.read(Types.FLOAT);
            wrapper.write(Types.FLOAT, x);
            wrapper.write(Types.FLOAT, y + (float) shift(wrapper));
            wrapper.write(Types.FLOAT, z);
            wrapper.write(Types.FLOAT, power);
        });
        protocol.registerClientbound(ClientboundPackets1_18.SET_DEFAULT_SPAWN_POSITION, wrapper -> {
            BlockPosition pos = wrapper.read(Types.BLOCK_POSITION1_14);
            wrapper.write(Types.BLOCK_POSITION1_14, shiftPos(pos, shift(wrapper)));
        });
        protocol.registerClientbound(ClientboundPackets1_18.BLOCK_DESTRUCTION, wrapper -> {
            wrapper.passthrough(Types.VAR_INT);
            BlockPosition pos = wrapper.read(Types.BLOCK_POSITION1_14);
            int yShift = shift(wrapper);
            pos = shiftPos(pos, yShift);
            wrapper.write(Types.BLOCK_POSITION1_14, pos);
            if (yShift > 0 && (pos.y() < 0 || pos.y() > 255)) {
                wrapper.cancel();
            }
        });
        protocol.registerClientbound(ClientboundPackets1_18.OPEN_SIGN_EDITOR, wrapper -> {
            BlockPosition pos = wrapper.read(Types.BLOCK_POSITION1_14);
            wrapper.write(Types.BLOCK_POSITION1_14, shiftPos(pos, shift(wrapper)));
        });

        // ================= 上行（1.17.x 客户端坐标 → 1.18 服务端坐标） =================
        protocol.registerServerbound(ServerboundPackets1_17.MOVE_PLAYER_POS, wrapper -> {
            double x = wrapper.read(Types.DOUBLE);
            double y = wrapper.read(Types.DOUBLE);
            double z = wrapper.read(Types.DOUBLE);
            boolean onGround = wrapper.read(Types.BOOLEAN);
            int yShift = shift(wrapper);
            wrapper.write(Types.DOUBLE, x);
            wrapper.write(Types.DOUBLE, y - yShift);
            wrapper.write(Types.DOUBLE, z);
            wrapper.write(Types.BOOLEAN, onGround);
        });
        protocol.registerServerbound(ServerboundPackets1_17.MOVE_PLAYER_POS_ROT, wrapper -> {
            double x = wrapper.read(Types.DOUBLE);
            double y = wrapper.read(Types.DOUBLE);
            double z = wrapper.read(Types.DOUBLE);
            float yaw = wrapper.read(Types.FLOAT);
            float pitch = wrapper.read(Types.FLOAT);
            boolean onGround = wrapper.read(Types.BOOLEAN);
            int yShift = shift(wrapper);
            wrapper.write(Types.DOUBLE, x);
            wrapper.write(Types.DOUBLE, y - yShift);
            wrapper.write(Types.DOUBLE, z);
            wrapper.write(Types.FLOAT, yaw);
            wrapper.write(Types.FLOAT, pitch);
            wrapper.write(Types.BOOLEAN, onGround);
        });
        protocol.registerServerbound(ServerboundPackets1_17.MOVE_VEHICLE, wrapper -> {
            double x = wrapper.read(Types.DOUBLE);
            double y = wrapper.read(Types.DOUBLE);
            double z = wrapper.read(Types.DOUBLE);
            float yaw = wrapper.read(Types.FLOAT);
            float pitch = wrapper.read(Types.FLOAT);
            int yShift = shift(wrapper);
            wrapper.write(Types.DOUBLE, x);
            wrapper.write(Types.DOUBLE, y - yShift);
            wrapper.write(Types.DOUBLE, z);
            wrapper.write(Types.FLOAT, yaw);
            wrapper.write(Types.FLOAT, pitch);
        });
        protocol.registerServerbound(ServerboundPackets1_17.PLAYER_ACTION, wrapper -> {
            int status = wrapper.read(Types.VAR_INT);
            BlockPosition pos = wrapper.read(Types.BLOCK_POSITION1_14);
            byte face = wrapper.read(Types.BYTE);
            int yShift = shift(wrapper);
            wrapper.write(Types.VAR_INT, status);
            wrapper.write(Types.BLOCK_POSITION1_14, shiftPos(pos, -yShift));
            wrapper.write(Types.BYTE, face);
        });
        protocol.registerServerbound(ServerboundPackets1_17.USE_ITEM_ON, wrapper -> {
            int hand = wrapper.read(Types.VAR_INT);
            BlockPosition pos = wrapper.read(Types.BLOCK_POSITION1_14);
            int face = wrapper.read(Types.VAR_INT);
            float cx = wrapper.read(Types.FLOAT);
            float cy = wrapper.read(Types.FLOAT);
            float cz = wrapper.read(Types.FLOAT);
            boolean inside = wrapper.read(Types.BOOLEAN);
            int yShift = shift(wrapper);
            wrapper.write(Types.VAR_INT, hand);
            wrapper.write(Types.BLOCK_POSITION1_14, shiftPos(pos, -yShift));
            wrapper.write(Types.VAR_INT, face);
            wrapper.write(Types.FLOAT, cx);
            wrapper.write(Types.FLOAT, cy);
            wrapper.write(Types.FLOAT, cz);
            wrapper.write(Types.BOOLEAN, inside);
        });
        protocol.registerServerbound(ServerboundPackets1_17.SIGN_UPDATE, wrapper -> {
            BlockPosition pos = wrapper.read(Types.BLOCK_POSITION1_14);
            String l1 = wrapper.read(Types.STRING);
            String l2 = wrapper.read(Types.STRING);
            String l3 = wrapper.read(Types.STRING);
            String l4 = wrapper.read(Types.STRING);
            int yShift = shift(wrapper);
            wrapper.write(Types.BLOCK_POSITION1_14, shiftPos(pos, -yShift));
            wrapper.write(Types.STRING, l1);
            wrapper.write(Types.STRING, l2);
            wrapper.write(Types.STRING, l3);
            wrapper.write(Types.STRING, l4);
        });
        protocol.registerServerbound(ServerboundPackets1_17.BLOCK_ENTITY_TAG_QUERY, wrapper -> {
            BlockPosition pos = wrapper.read(Types.BLOCK_POSITION1_14);
            int transaction = wrapper.read(Types.VAR_INT);
            int yShift = shift(wrapper);
            wrapper.write(Types.BLOCK_POSITION1_14, shiftPos(pos, -yShift));
            wrapper.write(Types.VAR_INT, transaction);
        });
        protocol.registerServerbound(ServerboundPackets1_17.SET_JIGSAW_BLOCK, wrapper -> {
            BlockPosition pos = wrapper.read(Types.BLOCK_POSITION1_14);
            int levels = wrapper.read(Types.VAR_INT);
            boolean keepJigsaws = wrapper.read(Types.BOOLEAN);
            int yShift = shift(wrapper);
            wrapper.write(Types.BLOCK_POSITION1_14, shiftPos(pos, -yShift));
            wrapper.write(Types.VAR_INT, levels);
            wrapper.write(Types.BOOLEAN, keepJigsaws);
        });
    }
}

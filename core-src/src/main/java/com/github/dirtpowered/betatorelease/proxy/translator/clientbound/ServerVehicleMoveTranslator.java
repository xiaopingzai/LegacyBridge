package com.github.dirtpowered.betatorelease.proxy.translator.clientbound;

import com.github.dirtpowered.betaprotocollib.packet.Version_B1_7.data.V1_7_3EntityTeleportPacketData;
import com.github.dirtpowered.betatorelease.data.entity.EntityVehicle;
import com.github.dirtpowered.betatorelease.data.entity.model.Entity;
import com.github.dirtpowered.betatorelease.network.session.BetaPlayer;
import com.github.dirtpowered.betatorelease.network.session.Session;
import com.github.dirtpowered.betatorelease.proxy.translator.ModernToBetaHandler;
import com.github.dirtpowered.betatorelease.utils.Utils;
import com.github.steveice10.mc.protocol.packet.ingame.server.entity.ServerVehicleMovePacket;

/**
 * 现代服下发给“正在骑乘的玩家”的载具位置（26.x 的 Move Vehicle）。
 *
 * <p>b1.7.3 客户端没有客户端→服务端的载具转向包，骑乘时只上报自身位置（-999 哨兵值），
 * 船/矿车的位置完全依赖服务端对载具实体的传送包；客户端每帧把骑手位置同步到载具实体上
 * （反编译 b1.7.3 sn.java：l_() 把乘客放到载具坐标 + 高度）。此前这里为空实现，
 * 导致 b1.7.3 骑船/矿车时看不到移动。这里按 {@link ServerEntityTeleportTranslator} 同样的
 * 载具高度偏移把载具位置转成 b1.7.3 的实体传送包。</p>
 */
public class ServerVehicleMoveTranslator implements ModernToBetaHandler<ServerVehicleMovePacket> {

    @Override
    public void translate(ServerVehicleMovePacket packet, Session betaSession) {
        BetaPlayer player = betaSession.getBetaPlayer();
        if (player == null || !player.isInVehicle()) {
            return;
        }

        int vehicleId = player.getVehicleEntityId();
        Entity entity = betaSession.getEntityCache().getEntityById(vehicleId);

        double y = packet.getY();

        if (entity instanceof EntityVehicle vehicle) {
            // 与实体传送保持一致的偏移，避免载具陷进地面
            y += vehicle.isBoat() ? 0.66D : 0.32D;
        }

        if (entity != null) {
            entity.getResidual().reset();
        }

        betaSession.sendPacket(new V1_7_3EntityTeleportPacketData(
                vehicleId,
                Utils.toAbsolutePos(packet.getX()),
                Utils.toAbsolutePos(y),
                Utils.toAbsolutePos(packet.getZ()),
                Utils.toAbsoluteRotation(packet.getYaw()),
                Utils.toAbsoluteRotation(packet.getPitch())
        ));
    }
}

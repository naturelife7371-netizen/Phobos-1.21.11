package me.earth.earthhack.impl.modules.combat.criticals;

import me.earth.earthhack.api.cache.ModuleCache;
import me.earth.earthhack.impl.core.ducks.network.ICPacketUseEntity;
import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.combat.killaura.KillAura;
import me.earth.earthhack.impl.util.math.rotation.RotationUtil;
import me.earth.earthhack.impl.util.minecraft.MovementUtil;
import me.earth.earthhack.pingbypass.PingBypass;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.util.math.Vec3d;

/**
 *  Optional offsets:
 * <p>
 *  me.earth.earthhack.pingbypass.PingBypass.sendToActualServer();(new PlayerMoveC2SPacket.PositionAndOnGround(
 *      pos.x, pos.y + 0.05, pos.z, false, false));
 *  me.earth.earthhack.pingbypass.PingBypass.sendToActualServer();(new PlayerMoveC2SPacket.PositionAndOnGround(
 *      pos.x, pos.y, pos.z, false, false));
 *  me.earth.earthhack.pingbypass.PingBypass.sendToActualServer();(new PlayerMoveC2SPacket.PositionAndOnGround(
 *      pos.x, pos.y + 0.03, pos.z, false, false));
 *  me.earth.earthhack.pingbypass.PingBypass.sendToActualServer();(new PlayerMoveC2SPacket.PositionAndOnGround(
 *      pos.x, pos.y, pos.z, false, false))
 */
final class ListenerUseEntity extends
        ModuleListener<Criticals, PacketEvent.Send<PlayerInteractEntityC2SPacket>>
{
    private static final ModuleCache<KillAura> KILL_AURA =
            Caches.getModule(KillAura.class);

    public ListenerUseEntity(Criticals module)
    {
        super(module, PacketEvent.Send.class, PlayerInteractEntityC2SPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Send<PlayerInteractEntityC2SPacket> event)
    {

        if (isAttack(event.getPacket())
                && mc.player.isOnGround()
                && !mc.options.jumpKey.isPressed()
                && !(mc.player.isTouchingWater() || mc.player.isInLava())
                && module.timer.passed(module.delay.getValue())
                && !(module.movePause.getValue() && MovementUtil.isMoving()))
        {
            PlayerInteractEntityC2SPacket packet = event.getPacket();
            Entity entity = mc.world.getEntityById(
                ((ICPacketUseEntity) packet).getEntityID());
            if (!module.noDesync.getValue()
                    || entity instanceof LivingEntity)
            {
                Vec3d vec = RotationUtil.getRotationPlayer()
                                        .getEntityPos();

                Vec3d pos = KILL_AURA.returnIfPresent(
                                k -> k.criticalCallback(vec),
                                vec);

                switch (module.mode.getValue())
                {
                    case Packet:
                        PingBypass.sendToActualServer(
                            new PlayerMoveC2SPacket.PositionAndOnGround(
                                pos.x,
                                pos.y + 0.0625101,
                                pos.z,
                                false, false));
                        PingBypass.sendToActualServer(
                            new PlayerMoveC2SPacket.PositionAndOnGround(
                                pos.x,
                                pos.y,
                                pos.z,
                                false, false));
                        PingBypass.sendToActualServer(
                            new PlayerMoveC2SPacket.PositionAndOnGround(
                                pos.x,
                                pos.y + 1.1E-5,
                                pos.z,
                                false, false));
                        PingBypass.sendToActualServer(
                            new PlayerMoveC2SPacket.PositionAndOnGround(
                                pos.x,
                                pos.y,
                                pos.z,
                                false, false));
                        break;
                    case Bypass:
                        PingBypass.sendToActualServer(
                            new PlayerMoveC2SPacket.PositionAndOnGround(
                                pos.x,
                                pos.y + 0.062600301692775,
                                pos.z,
                                false, false));
                        PingBypass.sendToActualServer(
                            new PlayerMoveC2SPacket.PositionAndOnGround(
                                pos.x,
                                pos.y + 0.07260029960661,
                                pos.z,
                                false, false));
                        PingBypass.sendToActualServer(
                            new PlayerMoveC2SPacket.PositionAndOnGround(
                                pos.x,
                                pos.y,
                                pos.z,
                                false, false));
                        PingBypass.sendToActualServer(
                            new PlayerMoveC2SPacket.PositionAndOnGround(
                                pos.x,
                                pos.y,
                                pos.z,
                                false, false));
                        break;
                    case Jump:
                        mc.player.jump();
                        break;
                    case MiniJump:
                        mc.player.jump();
                        mc.player.setVelocity(mc.player.getVelocity().multiply(1.0, 0.5, 1.0));
                        break;
                    default:
                }

                module.timer.reset();
            }
        }
    }


    private static boolean isAttack(PlayerInteractEntityC2SPacket packet)
    {
        boolean[] attack = new boolean[1];
        packet.handle(new PlayerInteractEntityC2SPacket.Handler()
        {
            @Override
            public void interact(net.minecraft.util.Hand hand)
            {
            }

            @Override
            public void interactAt(net.minecraft.util.Hand hand,
                                   net.minecraft.util.math.Vec3d pos)
            {
            }

            @Override
            public void attack()
            {
                attack[0] = true;
            }
        });
        return attack[0];
    }
}

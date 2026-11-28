package me.earth.earthhack.impl.modules.combat.autocrystal.helpers;

import me.earth.earthhack.api.event.bus.SubscriberImpl;
import me.earth.earthhack.api.setting.Setting;
import me.earth.earthhack.api.util.interfaces.Globals;
import me.earth.earthhack.impl.managers.Managers;
import me.earth.earthhack.impl.modules.combat.autocrystal.AutoCrystal;
import me.earth.earthhack.impl.modules.combat.autocrystal.modes.ACRotate;
import me.earth.earthhack.impl.modules.combat.autocrystal.modes.SwingTime;
import me.earth.earthhack.impl.util.math.RayTraceUtil;
import me.earth.earthhack.impl.util.math.rotation.RotationUtil;
import me.earth.earthhack.impl.util.minecraft.InventoryUtil;
import me.earth.earthhack.impl.util.minecraft.Swing;
import me.earth.earthhack.impl.util.minecraft.blocks.BlockUtil;
import me.earth.earthhack.impl.util.minecraft.entity.EntityUtil;
import me.earth.earthhack.impl.util.network.PacketUtil;
import me.earth.earthhack.impl.util.thread.ThreadUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.hit.BlockHitResult;

import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class ServerTimeHelper extends SubscriberImpl implements Globals
{
    private static final ScheduledExecutorService THREAD;

    private final AutoCrystal module;
    private final Setting<ACRotate> rotate;
    private final Setting<SwingTime> placeSwing;
    private final Setting<Boolean> antiFeetPlace;
    private final Setting<Boolean> newVersion;
    private final Setting<Integer> buffer;

    static
    {
        THREAD = ThreadUtil.newDaemonScheduledExecutor("Server-Helper");
    }

    public ServerTimeHelper(AutoCrystal module,
                            Setting<ACRotate> rotate,
                            Setting<SwingTime> placeSwing,
                            Setting<Boolean> antiFeetPlace,
                            Setting<Boolean> newVersion,
                            Setting<Integer> buffer)
    {
        this.module = module;
        this.rotate = rotate;
        this.placeSwing = placeSwing;
        this.antiFeetPlace = antiFeetPlace;
        this.newVersion = newVersion;
        this.buffer = buffer;
    }

    public void onUseEntity(PlayerInteractEntityC2SPacket packet, Entity crystal)
    {
        // You can also check out ICPacketUseEntity to access the entity better
        PlayerEntity closest;
        if (isAttack(packet)
                && antiFeetPlace.getValue()
                && (rotate.getValue() == ACRotate.None || rotate.getValue() == ACRotate.Break)
                && crystal instanceof EndCrystalEntity
                && (closest = EntityUtil.getClosestEnemy()) != null
                && BlockUtil.isSemiSafe(closest, true, newVersion.getValue())
                && BlockUtil.isAtFeet(new java.util.ArrayList<net.minecraft.entity.player.PlayerEntity>(mc.world.getPlayers()), crystal.getBlockPos().down(), true, newVersion.getValue()))
        {
            int intoTick = Managers.TICK.getTickTimeAdjusted();
            int sleep = Managers.TICK.getServerTickLengthMS() + Managers.TICK.getSpawnTime() + buffer.getValue() - intoTick;
            place(crystal.getBlockPos().down(), sleep);
        }
    }

    private void place(BlockPos pos,
                       int sleep)
    {
        SwingTime time = placeSwing.getValue();
        THREAD.schedule(() -> mc.execute(() -> {
            if (mc.world == null || mc.player == null || mc.player.networkHandler == null)
            {
                return;
            }

            if (InventoryUtil.isHolding(Items.END_CRYSTAL))
            {
                Hand hand = InventoryUtil.getHand(Items.END_CRYSTAL);
                BlockHitResult ray = RotationUtil.rayTraceTo(pos, mc.world);
                if (ray == null)
                {
                    return;
                }

                boolean valid = ray.getType() == net.minecraft.util.hit.HitResult.Type.BLOCK
                        && pos.equals(ray.getBlockPos());
                Vec3d hitVec = valid
                        ? ray.getPos()
                        : new Vec3d(pos.getX() + 0.5,
                                    pos.getY() + 1.0,
                                    pos.getZ() + 0.5);
                Direction side = valid ? ray.getSide() : Direction.UP;
                float[] f = RayTraceUtil.hitVecToPlaceVec(pos, hitVec);
                if (time == SwingTime.Pre)
                {
                    Swing.Packet.swing(hand);
                    Swing.Client.swing(hand);
                }
                PacketUtil.doRotationUncancelled(hitVec);
                mc.player.networkHandler.sendPacket(
                        PacketUtil.placePacket(hand,
                                new net.minecraft.util.hit.BlockHitResult(
                                        new net.minecraft.util.math.Vec3d(
                                                pos.getX() + f[0],
                                                pos.getY() + f[1],
                                                pos.getZ() + f[2]),
                                        side, pos, false)));
                module.sequentialHelper.setExpecting(pos);

                if (time == SwingTime.Post)
                {
                    Swing.Packet.swing(hand);
                    Swing.Client.swing(hand);
                }
            }
        }), sleep, TimeUnit.MILLISECONDS);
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

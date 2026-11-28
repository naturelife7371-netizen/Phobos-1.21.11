package me.earth.earthhack.impl.modules.combat.antisurround;

import me.earth.earthhack.api.util.interfaces.Globals;
import me.earth.earthhack.impl.modules.combat.antisurround.util.AntiSurroundFunction;
import me.earth.earthhack.impl.modules.combat.autocrystal.util.MineSlots;
import me.earth.earthhack.impl.modules.combat.legswitch.LegSwitch;
import me.earth.earthhack.impl.util.math.RayTraceUtil;
import me.earth.earthhack.impl.util.math.rotation.RotationUtil;
import me.earth.earthhack.impl.util.minecraft.InventoryUtil;
import me.earth.earthhack.impl.util.network.PacketUtil;
import me.earth.earthhack.impl.util.thread.Locks;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.block.Blocks;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.util.math.Direction;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.Vec3d;

final class PreCrystalFunction implements AntiSurroundFunction, Globals
{
    private final AntiSurround module;

    public PreCrystalFunction(AntiSurround module)
    {
        this.module = module;
    }

    @Override
    public void accept(BlockPos pos,
                       BlockPos down,
                       BlockPos on,
                       Direction onFacing,
                       int obbySlot,
                       MineSlots slots,
                       int crystalSlot,
                       Entity blocking,
                       PlayerEntity found,
                       boolean execute)
    {
        if (blocking != null)
        {
            return;
        }

        // TODO: support Obby???
        BlockState state = mc.world.getBlockState(down);
        if (state.getBlock() != Blocks.OBSIDIAN
                && state.getBlock() != Blocks.BEDROCK)
        {
            return;
        }

        synchronized (module)
        {
            // check again, this time synchronized
            if (module.isActive()
                || AntiSurround.LEG_SWITCH
                               .returnIfPresent(LegSwitch::isActive, false))
            {
                return;
            }

            if (module.normal.getValue() || module.async.getValue())
            {
                module.semiActiveTime = System.nanoTime();
                module.semiActive.set(true);
                module.semiPos = down;
            }

            BlockHitResult ray = null;
            if (module.rotations != null)
            {
                ray = RotationUtil.rayTraceWithYP(down, mc.world,
                        module.rotations[0], module.rotations[1],
                        (b, p) -> p.equals(down));
            }

            if (ray == null)
            {
                module.rotations = RotationUtil.getRotations(
                        down.getX() + 0.5f,
                        down.getY() + 1,
                        down.getZ() + 0.5f,
                        RotationUtil.getRotationPlayer().getX(),
                        RotationUtil.getRotationPlayer().getY(),
                        RotationUtil.getRotationPlayer().getZ(),
                        mc.player.getEyeHeight(mc.player.getPose()));

                ray = RotationUtil.rayTraceWithYP(down, mc.world,
                        module.rotations[0], module.rotations[1],
                        (b, p) -> p.equals(down));

                if (ray == null)
                {
                    ray = new BlockHitResult(new Vec3d(0.5, 1.0, 0.5),
                             Direction.UP,
                             down,
                             false);
                }
            }

            BlockHitResult finalResult = ray;
            float[] f = RayTraceUtil.hitVecToPlaceVec(down, ray.getPos());
            Hand h = InventoryUtil.getHand(crystalSlot);
            Locks.acquire(Locks.PLACE_SWITCH_LOCK, () ->
            {
                int lastSlot = mc.player.getInventory().getSelectedSlot();
                module.cooldownBypass.getValue().switchTo(crystalSlot);
                // The pre-crystal path bypasses the normal placement rotation
                // flow, so look at the target block before sending the click.
                PacketUtil.doRotation(module.rotations);
                mc.player.networkHandler.sendPacket(
                    PacketUtil.placePacket(h,
                        new BlockHitResult(
                            new Vec3d(down.getX() + f[0],
                                      down.getY() + f[1],
                                      down.getZ() + f[2]),
                            finalResult.getSide(), down, false)));
                module.cooldownBypass.getValue().switchBack(
                    lastSlot, crystalSlot);
            });
        }
    }

}

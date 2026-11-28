package me.earth.earthhack.impl.util.math;

import me.earth.earthhack.api.util.interfaces.Globals;
import me.earth.earthhack.impl.util.math.position.PositionUtil;
import me.earth.earthhack.impl.util.math.raytrace.RayTracer;
import me.earth.earthhack.impl.util.math.rotation.RotationUtil;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Direction;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.Vec3d;

import java.util.Optional;

// TODO: better rayTrace for 2b2t. Find the part of the block we can see
public class RayTraceUtil implements Globals
{
    /**
     * Produces a float array of length 3 representing
     * the needed facingX, facingY and facingZ for a
     * CPacketPlayerTryUseItemOnBlock. A similar calculation
     * is made in {@link net.minecraft.client.multiplayer.PlayerControllerMP#processRightClickBlock(ClientPlayerEntity, ClientWorld, BlockPos, Direction, Vec3d, Hand)}.
     *
     * @param pos the pos.
     * @param hitVec the hitVec.
     * @return facingX, facingY and facingZ.
     */
    public static float[] hitVecToPlaceVec(BlockPos pos, Vec3d hitVec)
    {
        float x = (float)(hitVec.x - pos.getX());
        float y = (float)(hitVec.y - pos.getY());
        float z = (float)(hitVec.z - pos.getZ());

        return new float[]{x, y, z};
    }

    public static BlockHitResult getBlockHitResult(float yaw, float pitch)
    {
        return getBlockHitResult(yaw, pitch, (float) mc.player.getBlockInteractionRange());
    }

    public static BlockHitResult getBlockHitResultWithEntity(float yaw, float pitch, Entity from)
    {
        return getBlockHitResult(yaw, pitch,
                (float) mc.player.getBlockInteractionRange(), from);
    }

    /** Legacy name kept for callers ported from 1.12. */
    public static BlockHitResult getRayTraceResultWithEntity(float yaw,
                                                             float pitch,
                                                             Entity from)
    {
        return getBlockHitResultWithEntity(yaw, pitch, from);
    }


    public static BlockHitResult getBlockHitResult(float yaw, float pitch, float distance)
    {
        return getBlockHitResult(yaw, pitch, distance, mc.player);
    }

    public static BlockHitResult getBlockHitResult(float yaw, float pitch, float d, Entity from)
    {
        Vec3d vec3d     = PositionUtil.getEyePos(from);
        Vec3d lookVec   = RotationUtil.getVec3d(yaw, pitch);
        Vec3d rotations = vec3d.add(lookVec.x * d, lookVec.y * d, lookVec.z * d);
        return Optional.ofNullable(RayTracer.trace(mc.world,
                                                   mc.world,
                                                   vec3d,
                                                   rotations,
                                                   false,
                                                   false,
                                                   false))
                      .orElseGet(() -> BlockHitResult.createMissed(
                              new Vec3d(0.5, 1.0, 0.5),
                              Direction.UP,
                              BlockPos.ORIGIN));
    }

    public static boolean canBeSeen(double x, double y, double z, Entity by)
    {
        return canBeSeen(new Vec3d(x, y, z),
                         by.getX(), by.getY(), by.getZ(),
                         by.getEyeHeight(by.getPose()));
    }

    public static boolean canBeSeen(Vec3d toSee, Entity by)
    {
        return canBeSeen(toSee,
                         by.getX(), by.getY(), by.getZ(),
                         by.getEyeHeight(by.getPose()));
    }

    public static boolean canBeSeen(Vec3d toSee, double x, double y, double z, float eyeHeight)
    {
        Vec3d start = new Vec3d(x, y + eyeHeight, z);
        return RayTracer.trace(mc.world, start, toSee, false, true, false,
                (b, p) -> true) == null;
    }

    public static boolean canBeSeen(Entity toSee, LivingEntity by)
    {
        return canBeSeen(new Vec3d(toSee.getX(),
                                   toSee.getY()
                                       + toSee.getEyeHeight(toSee.getPose()),
                                   toSee.getZ()),
                         by.getX(), by.getY(), by.getZ(),
                         by.getEyeHeight(by.getPose()));
    }

    @SuppressWarnings("BooleanMethodIsAlwaysInverted")
    public static boolean raytracePlaceCheck(Entity entity, BlockPos pos)
    {
        return getFacing(entity, pos, false) != null;
    }

    public static Direction getFacing(Entity entity,
                                       BlockPos pos,
                                       boolean verticals)
    {
        for (Direction facing : Direction.values())
        {
            BlockHitResult result = RayTracer.trace(
             mc.world,
             mc.world,
             PositionUtil.getEyePos(entity),
             new Vec3d(
                pos.getX() + 0.5 + facing.getVector().getX() * 1.0 / 2.0,
                pos.getY() + 0.5 + facing.getVector().getY() * 1.0 / 2.0,
                pos.getZ() + 0.5 + facing.getVector().getZ() * 1.0 / 2.0),
             false,
             true,
             false);

            if (result != null
                    && result.getType() == net.minecraft.util.hit.HitResult.Type.BLOCK
                    && result.getBlockPos().equals(pos))
            {
                return facing;
            }
        }

        if (verticals)
        {
            if (pos.getY() > mc.player.getEyePos().y)
            {
                return Direction.DOWN;
            }

            return Direction.UP;
        }

        return null;
    }

}

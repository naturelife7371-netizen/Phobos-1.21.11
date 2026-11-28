package me.earth.earthhack.impl.util.math.raytrace;

import net.minecraft.block.BlockState;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * Performs the 1.12 {@code IBlockProperties.collisionRayTrace} operation by
 * raycasting the block's collision shape in 1.21.11.
 */
@FunctionalInterface
public interface CollisionFunction
{
    CollisionFunction DEFAULT = (state, world, pos, start, end) ->
            state.getCollisionShape(world, pos).raycast(start, end, pos);

    BlockHitResult collisionRayTrace(BlockState state,
                                     World worldIn,
                                     BlockPos pos,
                                     Vec3d start,
                                     Vec3d end);
}

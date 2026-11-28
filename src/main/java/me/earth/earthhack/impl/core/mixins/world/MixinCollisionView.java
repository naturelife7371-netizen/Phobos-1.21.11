package me.earth.earthhack.impl.core.mixins.world;

import me.earth.earthhack.impl.core.hook.CollisionViewHooks;
import me.earth.earthhack.impl.modules.player.blocktweaks.BlockTweaks;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.FallingBlockEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.CollisionView;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Port of the legacy {@code World.canPlace} hook. In 1.21.11 {@code canPlace}
 * is a default method on {@link CollisionView}, which is where the redirect
 * has to be installed. CollisionView is an interface, so this is an interface
 * mixin.
 */
@Mixin(CollisionView.class)
public interface MixinCollisionView
{
    @Redirect(
        method = "canPlace(Lnet/minecraft/block/BlockState;" +
                 "Lnet/minecraft/util/math/BlockPos;" +
                 "Lnet/minecraft/block/ShapeContext;)Z",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/CollisionView;" +
                     "doesNotIntersectEntities(Lnet/minecraft/entity/Entity;" +
                     "Lnet/minecraft/util/shape/VoxelShape;)Z"))
    default boolean checkNoEntityCollisionHook(CollisionView view,
                                               Entity entityIn,
                                               VoxelShape shape)
    {
        if (CollisionViewHooks.BLOCK_TWEAKS.returnIfPresent(
                BlockTweaks::isIgnoreFallingActive, false)
                && view instanceof World world)
        {
            Box bb = shape.getBoundingBox();
            for (Entity entity
                    : world.getOtherEntities(entityIn, bb, candidate -> true))
            {
                if (!entity.isRemoved()
                        && !(entity instanceof FallingBlockEntity)
                        && entity.intersectionChecked
                        && entity != entityIn
                        && (entityIn == null
                        || !entity.isConnectedThroughVehicle(entityIn)))
                {
                    return false;
                }
            }

            return true;
        }

        return view.doesNotIntersectEntities(entityIn, shape);
    }
}

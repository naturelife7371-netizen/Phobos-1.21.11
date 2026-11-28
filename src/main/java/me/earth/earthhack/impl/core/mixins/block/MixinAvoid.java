package me.earth.earthhack.impl.core.mixins.block;

import me.earth.earthhack.api.cache.ModuleCache;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.movement.avoid.Avoid;
import net.minecraft.block.AirBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.CactusBlock;
import net.minecraft.block.FireBlock;
import net.minecraft.block.FluidBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({
    Block.class,
    AirBlock.class,
    FireBlock.class,
    CactusBlock.class,
    FluidBlock.class
})
public abstract class MixinAvoid
{
    private static final ModuleCache<Avoid> AVOID =
        Caches.getModule(Avoid.class);

    /** Legacy getCollisionBoundingBox -> AbstractBlock.getCollisionShape. */
    @Inject(
        method = "getCollisionShape(Lnet/minecraft/block/BlockState;" +
                 "Lnet/minecraft/world/BlockView;" +
                 "Lnet/minecraft/util/math/BlockPos;" +
                 "Lnet/minecraft/block/ShapeContext;)Lnet/minecraft/util/shape/VoxelShape;",
        at = @At("HEAD"),
        cancellable = true)
    private void getCollisionShapeHook(BlockState state,
                                       BlockView worldIn,
                                       BlockPos pos,
                                       ShapeContext context,
                                       CallbackInfoReturnable<VoxelShape> cir)
    {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null)
        {
            return;
        }

        World world = mc.world;
        if (world != null
            && AVOID.isEnabled()
            && !(worldIn instanceof World && !((World) worldIn).isClient())
            && AVOID.get().check(pos, world))
        {
            cir.setReturnValue(VoxelShapes.fullCube());
        }
    }

}

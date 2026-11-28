package me.earth.earthhack.impl.core.mixins.block;

import me.earth.earthhack.api.cache.ModuleCache;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.player.liquids.LiquidInteract;
import me.earth.earthhack.impl.modules.render.xray.XRay;
import me.earth.earthhack.impl.modules.render.xray.mode.XrayMode;
import net.minecraft.block.BlockState;
import net.minecraft.block.FluidBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.fluid.Fluid;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FluidBlock.class)
public abstract class MixinBlockLiquid extends MixinBlock
{
    private static final ModuleCache<LiquidInteract>
        LIQUID_INTERACT = Caches.getModule(LiquidInteract.class);
    private static final ModuleCache<XRay>
        XRAY = Caches.getModule(XRay.class);

    /**
     * Legacy canCollideCheck -> getCollisionShape. Returning a full cube makes
     * liquids raytraceable so blocks can be placed against them.
     */
    @Inject(
        method = "getCollisionShape(Lnet/minecraft/block/BlockState;" +
                 "Lnet/minecraft/world/BlockView;" +
                 "Lnet/minecraft/util/math/BlockPos;" +
                 "Lnet/minecraft/block/ShapeContext;)Lnet/minecraft/util/shape/VoxelShape;",
        at = @At("HEAD"),
        cancellable = true)
    public void canCollideCheckHook(BlockState blockState,
                                    BlockView blockView,
                                    BlockPos pos,
                                    ShapeContext shapeContext,
                                    CallbackInfoReturnable<VoxelShape> info)
    {
        if (LIQUID_INTERACT.isEnabled())
        {
            info.setReturnValue(VoxelShapes.fullCube());
        }
    }

    /** Legacy shouldSideBeRendered -> isSideInvisible (inverted result). */
    @Inject(
        method = "isSideInvisible(Lnet/minecraft/block/BlockState;" +
                 "Lnet/minecraft/block/BlockState;" +
                 "Lnet/minecraft/util/math/Direction;)Z",
        at = @At("HEAD"),
        cancellable = true)
    public void shouldSideBeRenderedHook(BlockState state,
                                         BlockState neighborState,
                                         Direction facing,
                                         CallbackInfoReturnable<Boolean> info)
    {
        if (XRAY.isEnabled() && XRAY.get().getMode() == XrayMode.Opacity)
        {
            Fluid fluid = state.getFluidState().getFluid();
            info.setReturnValue(
                neighborState.getFluidState().getFluid() == fluid);
        }
    }

}

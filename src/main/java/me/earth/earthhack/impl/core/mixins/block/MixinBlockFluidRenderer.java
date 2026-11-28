package me.earth.earthhack.impl.core.mixins.block;

import me.earth.earthhack.api.cache.ModuleCache;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.render.xray.XRay;
import me.earth.earthhack.impl.modules.render.xray.mode.XrayMode;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.block.FluidRenderer;
import net.minecraft.fluid.FluidState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockRenderView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FluidRenderer.class)
public abstract class MixinBlockFluidRenderer
{
    private static final ModuleCache<XRay> XRAY = Caches.getModule(XRay.class);

    /** Legacy BlockFluidRenderer.renderFluid -> FluidRenderer.render. */
    @Inject(
        method = "render(Lnet/minecraft/world/BlockRenderView;" +
                 "Lnet/minecraft/util/math/BlockPos;" +
                 "Lnet/minecraft/client/render/VertexConsumer;" +
                 "Lnet/minecraft/block/BlockState;" +
                 "Lnet/minecraft/fluid/FluidState;)V",
        at = @At("HEAD"),
        cancellable = true)
    public void renderFluidHook(BlockRenderView blockAccess,
                                BlockPos blockPos,
                                VertexConsumer bufferBuilder,
                                BlockState blockState,
                                FluidState fluidState,
                                CallbackInfo info)
    {
        if (XRAY.isEnabled()
                && XRAY.get().getMode() == XrayMode.Simple
                && !XRAY.get().shouldRender(blockState.getBlock()))
        {
            info.cancel();
        }
    }

}

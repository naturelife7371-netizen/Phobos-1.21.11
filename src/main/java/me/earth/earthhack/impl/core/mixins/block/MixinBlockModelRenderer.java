package me.earth.earthhack.impl.core.mixins.block;

import me.earth.earthhack.api.cache.ModuleCache;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.render.xray.XRay;
import me.earth.earthhack.impl.modules.render.xray.mode.XrayMode;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.block.BlockModelRenderer;
import net.minecraft.client.render.model.BlockModelPart;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockRenderView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockModelRenderer.class)
public abstract class MixinBlockModelRenderer
{
    private static final ModuleCache<XRay> XRAY = Caches.getModule(XRay.class);

    /** Legacy renderModel -> BlockModelRenderer.render. */
    @Inject(
        method = "render(Lnet/minecraft/world/BlockRenderView;" +
                 "Ljava/util/List;Lnet/minecraft/block/BlockState;" +
                 "Lnet/minecraft/util/math/BlockPos;" +
                 "Lnet/minecraft/client/util/math/MatrixStack;" +
                 "Lnet/minecraft/client/render/VertexConsumer;ZI)V",
        at = @At("HEAD"),
        cancellable = true)
    public void renderModelHook(BlockRenderView blockAccess,
                                java.util.List<BlockModelPart> parts,
                                BlockState blockState,
                                BlockPos blockPos,
                                MatrixStack matrices,
                                VertexConsumer vertices,
                                boolean cull,
                                int seed,
                                CallbackInfo info)
    {
        if (XRAY.isEnabled()
                && XRAY.get().getMode() == XrayMode.Simple
                && !XRAY.get().shouldRender(blockState.getBlock()))
        {
            info.cancel();
        }
    }

    /** Legacy renderModelFlat boolean mutation -> cancel the flat pass. */
    @Inject(
        method = "renderFlat(Lnet/minecraft/world/BlockRenderView;" +
                 "Ljava/util/List;Lnet/minecraft/block/BlockState;" +
                 "Lnet/minecraft/util/math/BlockPos;" +
                 "Lnet/minecraft/client/util/math/MatrixStack;" +
                 "Lnet/minecraft/client/render/VertexConsumer;ZI)V",
        at = @At("HEAD"),
        cancellable = true)
    public void renderModelFlatHook(BlockRenderView blockAccess,
                                    java.util.List<BlockModelPart> parts,
                                    BlockState blockState,
                                    BlockPos blockPos,
                                    MatrixStack matrices,
                                    VertexConsumer vertices,
                                    boolean cull,
                                    int seed,
                                    CallbackInfo info)
    {
        if (XRAY.isEnabled() && XRAY.get().getMode() == XrayMode.Simple)
        {
            info.cancel();
        }
    }

    /** Legacy renderModelSmooth boolean mutation -> cancel the smooth pass. */
    @Inject(
        method = "renderSmooth(Lnet/minecraft/world/BlockRenderView;" +
                 "Ljava/util/List;Lnet/minecraft/block/BlockState;" +
                 "Lnet/minecraft/util/math/BlockPos;" +
                 "Lnet/minecraft/client/util/math/MatrixStack;" +
                 "Lnet/minecraft/client/render/VertexConsumer;ZI)V",
        at = @At("HEAD"),
        cancellable = true)
    public void renderModelSmoothHook(BlockRenderView blockAccess,
                                      java.util.List<BlockModelPart> parts,
                                      BlockState blockState,
                                      BlockPos blockPos,
                                      MatrixStack matrices,
                                      VertexConsumer vertices,
                                      boolean cull,
                                      int seed,
                                      CallbackInfo info)
    {
        if (XRAY.isEnabled() && XRAY.get().getMode() == XrayMode.Simple)
        {
            info.cancel();
        }
    }

}

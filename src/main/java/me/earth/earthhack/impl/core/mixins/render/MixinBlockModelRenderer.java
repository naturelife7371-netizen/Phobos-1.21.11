package me.earth.earthhack.impl.core.mixins.render;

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

import java.util.List;

/**
 * 1.21.11 port of the old BlockModelRenderer mixin.
 *
 * <p>renderModelSmooth/renderModelFlat with BufferBuilder and long rand became
 * renderSmooth/renderFlat with MatrixStack, VertexConsumer and int seed. The
 * old renderModel HEAD hook remains as the render HEAD hook; the XRay opacity
 * check now switches from renderFlat to renderSmooth before vanilla dispatch.</p>
 */
@Mixin(BlockModelRenderer.class)
public abstract class MixinBlockModelRenderer
{
    private static final ModuleCache<XRay> XRAY = Caches.getModule(XRay.class);

    @Inject(
        method = "render(Lnet/minecraft/world/BlockRenderView;" +
                 "Ljava/util/List;Lnet/minecraft/block/BlockState;" +
                 "Lnet/minecraft/util/math/BlockPos;" +
                 "Lnet/minecraft/client/util/math/MatrixStack;" +
                 "Lnet/minecraft/client/render/VertexConsumer;ZI)V",
        at = @At("HEAD"),
        cancellable = true)
    public void renderModelHook(BlockRenderView world,
                                List<BlockModelPart> parts,
                                BlockState state,
                                BlockPos pos,
                                MatrixStack matrices,
                                VertexConsumer vertexConsumer,
                                boolean cull,
                                int seed,
                                CallbackInfo ci)
    {
        if (XRAY.isEnabled() && XRAY.get().getMode() == XrayMode.Opacity)
        {
            BlockModelRenderer renderer = (BlockModelRenderer) (Object) this;
            renderer.renderSmooth(world,
                                  parts,
                                  state,
                                  pos,
                                  matrices,
                                  vertexConsumer,
                                  !XRAY.get().isValid(
                                      state.getBlock().getName().getString()),
                                  seed);
            ci.cancel();
        }
    }
}

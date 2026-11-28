package me.earth.earthhack.impl.core.mixins.render;

import me.earth.earthhack.api.cache.ModuleCache;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.render.norender.NoRender;
import net.minecraft.client.gui.hud.InGameOverlayRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The old first-person fire hook lived in ItemRenderer. In 1.21.11 the screen
 * overlay is drawn by InGameOverlayRenderer, so the registered marker mixin
 * now carries that cancellation instead of touching removed RenderSystem GL
 * state.
 */
@Mixin(InGameOverlayRenderer.class)
public abstract class MixinProfile
{
    private static final ModuleCache<NoRender> NO_RENDER =
            Caches.getModule(NoRender.class);

    @Inject(
        method = "renderFireOverlay(Lnet/minecraft/client/util/math/" +
                 "MatrixStack;Lnet/minecraft/client/render/" +
                 "VertexConsumerProvider;Lnet/minecraft/client/texture/Sprite;)V",
        at = @At("HEAD"),
        cancellable = true)
    private static void renderFireInFirstPersonHook(CallbackInfo ci)
    {
        if (NO_RENDER.returnIfPresent(NoRender::noFire, false))
        {
            ci.cancel();
        }
    }
}

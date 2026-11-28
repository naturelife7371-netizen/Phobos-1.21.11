package me.earth.earthhack.impl.core.mixins.render.entity;

import me.earth.earthhack.impl.core.ducks.render.entity.IRenderPlayer;

import me.earth.earthhack.api.cache.ModuleCache;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.render.nametags.Nametags;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntityRenderer.class)
public abstract class MixinRenderPlayer implements IRenderPlayer
{
    private static final ModuleCache<Nametags> NAMETAGS =
            Caches.getModule(Nametags.class);

    /**
     * Legacy renderEntityName was replaced by the render-state label
     * submission in 1.21.11. Nametags owns player labels, so suppress the
     * vanilla one at the same point.
     */
    @Inject(
        method = "renderLabelIfPresent(Lnet/minecraft/client/render/entity/" +
                 "state/PlayerEntityRenderState;" +
                 "Lnet/minecraft/client/util/math/MatrixStack;" +
                 "Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;" +
                 "Lnet/minecraft/client/render/state/CameraRenderState;)V",
        at = @At("HEAD"),
        cancellable = true)
    public void renderEntityNameHook(PlayerEntityRenderState state,
                                     MatrixStack matrices,
                                     OrderedRenderCommandQueue queue,
                                     CameraRenderState cameraState,
                                     CallbackInfo info)
    {
        if (NAMETAGS.isEnabled())
        {
            info.cancel();
        }
    }
}

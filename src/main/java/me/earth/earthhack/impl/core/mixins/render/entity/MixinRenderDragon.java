package me.earth.earthhack.impl.core.mixins.render.entity;

import me.earth.earthhack.impl.modules.render.esp.ESP;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.EnderDragonEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EnderDragonEntityRenderer.class)
public abstract class MixinRenderDragon
{
    /**
     * renderCrystalBeams is now the static renderCrystalBeam helper. It is
     * still called from the dragon render, so cancelling it keeps healing-beam
     * geometry out of ESP renders.
     */
    @Inject(
        method = "renderCrystalBeam(FFFFLnet/minecraft/client/util/math/" +
                 "MatrixStack;Lnet/minecraft/client/render/command/" +
                 "OrderedRenderCommandQueue;I)V",
        at = @At("HEAD"),
        cancellable = true)
    private static void renderCrystalBeamsHook(float x,
                                               float y,
                                               float z,
                                               float partialTicks,
                                               MatrixStack matrices,
                                               OrderedRenderCommandQueue queue,
                                               int light,
                                               CallbackInfo info)
    {
        if (ESP.isRendering)
        {
            info.cancel();
        }
    }
}

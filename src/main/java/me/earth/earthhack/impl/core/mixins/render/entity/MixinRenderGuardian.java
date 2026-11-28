package me.earth.earthhack.impl.core.mixins.render.entity;

import me.earth.earthhack.impl.modules.render.esp.ESP;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.GuardianEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuardianEntityRenderer.class)
public abstract class MixinRenderGuardian
{
    /**
     * Legacy doRender cancelled the whole guardian when the beam scale was
     * read. 1.21.11 builds the beam from render-state data and submits it in
     * renderBeam; suppress only that submission while ESP is drawing.
     */
    @Inject(
        method = "renderBeam(Lnet/minecraft/client/util/math/MatrixStack;" +
                 "Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;" +
                 "Lnet/minecraft/util/math/Vec3d;FFF)V",
        at = @At("HEAD"),
        cancellable = true)
    private static void renderBeamHook(MatrixStack matrices,
                                       OrderedRenderCommandQueue queue,
                                       Vec3d target,
                                       float beamTicks,
                                       float beamProgress,
                                       float partialTicks,
                                       CallbackInfo ci)
    {
        if (ESP.isRendering)
        {
            ci.cancel();
        }
    }
}

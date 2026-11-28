package me.earth.earthhack.impl.core.mixins.render;

import me.earth.earthhack.api.cache.ModuleCache;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.render.xray.XRay;
import me.earth.earthhack.impl.modules.render.xray.mode.XrayMode;
import net.minecraft.client.render.BufferBuilder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(BufferBuilder.class)
public abstract class MixinBufferBuilder
{
    private static final ModuleCache<XRay> XRAY = Caches.getModule(XRay.class);

    /**
     * Legacy putColorMultiplier wrote ABGR through IntBuffer.put. 1.21.11
     * writes vertex colours through BufferBuilder.color, so the same Opacity
     * override is applied to the packed ARGB overload.
     */
    @ModifyVariable(
        method = "color(I)Lnet/minecraft/client/render/VertexConsumer;",
        at = @At("HEAD"),
        argsOnly = true,
        index = 1)
    private int packedColorHook(int color)
    {
        int opacity = opacity(-1);
        if (opacity < 0)
        {
            return color;
        }

        return opacity << 24 | color & 0x00FFFFFF;
    }

    /** The four-component overload stores alpha as the last argument. */
    @ModifyVariable(
        method = "color(IIII)Lnet/minecraft/client/render/VertexConsumer;",
        at = @At("HEAD"),
        argsOnly = true,
        index = 4)
    private int alphaHook(int alpha)
    {
        return opacity(alpha);
    }

    private static int opacity(int fallback)
    {
        if (XRAY.isEnabled() && XRAY.get().getMode() == XrayMode.Opacity)
        {
            return XRAY.get().getOpacity();
        }

        return fallback;
    }
}

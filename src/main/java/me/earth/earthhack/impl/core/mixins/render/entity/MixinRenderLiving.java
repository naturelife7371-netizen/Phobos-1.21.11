package me.earth.earthhack.impl.core.mixins.render.entity;

import org.spongepowered.asm.mixin.Mixin;

/**
 * The legacy renderLeash hooks no longer exist in 1.21.11. Leash ESP
 * suppression and NoInterp leash positions were moved to
 * {@link me.earth.earthhack.impl.core.mixins.render.MixinRender}, where the
 * modern EntityRenderer render-state pipeline can be hooked.
 */
@Mixin(net.minecraft.client.render.entity.LivingEntityRenderer.class)
public abstract class MixinRenderLiving
{
}

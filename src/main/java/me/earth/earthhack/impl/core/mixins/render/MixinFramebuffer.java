package me.earth.earthhack.impl.core.mixins.render;

import net.minecraft.client.gl.Framebuffer;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Old Framebuffer had only a duck marker here. The duck's
 * getDepthStencilTexture() returns a legacy GL texture name which no longer
 * exists (Framebuffer now exposes GpuTexture/GpuTextureView attachments), so
 * the marker cannot be implemented in 1.21.11; see
 * PORT_MIXIN_RENDER_ENTITY.md.
 */
@Mixin(Framebuffer.class)
public abstract class MixinFramebuffer
{
}

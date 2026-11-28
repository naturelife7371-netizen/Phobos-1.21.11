package me.earth.earthhack.impl.core.mixins.render;

import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.PostEffectPass;
import net.minecraft.client.gl.PostEffectProcessor;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;
import java.util.Map;

/**
 * 1.21.11 port of the old ShaderGroup accessors.
 *
 * <p>ShaderGroup/Shader became PostEffectProcessor/PostEffectPass and the
 * shaders are no longer exposed as ShaderProgram objects. The out-of-scope
 * IShaderGroup duck still declares List&lt;ShaderProgram&gt;, so it cannot be
 * implemented here; see PORT_MIXIN_RENDER_ENTITY.md. These accessors expose the
 * behaviourally equivalent pass and framebuffer state.</p>
 */
@Mixin(PostEffectProcessor.class)
public abstract class MixinShaderGroup
{
    @Accessor("framebuffers")
    public abstract Map<Identifier, Framebuffer> getListFramebuffers();

    @Accessor("passes")
    public abstract List<PostEffectPass> getPasses();
}

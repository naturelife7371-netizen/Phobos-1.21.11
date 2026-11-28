package me.earth.earthhack.impl.util.render.image;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.textures.TextureFormat;
import net.minecraft.client.texture.GlTexture;

/**
 * Multisampled 2 dimensional texture for use as a framebuffer attachment.
 *
 * Allocation now goes through {@link RenderSystem#getDevice()} instead of the
 * removed GL32 entry points. The current texture is tracked for the bind/unbind
 * compatibility methods so no legacy texture binding state is required.
 */
public class MultisampledTexture extends Texture
{
    private static final ThreadLocal<GpuTextureView> BOUND = new ThreadLocal<>();

    private final int samples;
    private GpuTexture texture;
    private GpuTextureView view;

    public MultisampledTexture(int samples, int width, int height)
    {
        super(width, height);
        this.samples = samples;
        init();
    }

    @Override
    public void init()
    {
        texture = RenderSystem.getDevice().createTexture(
                () -> "earthhack-multisampled-texture",
                5, TextureFormat.RGBA8, width, height, 1, samples);
        view = RenderSystem.getDevice().createTextureView(texture);
        id = texture instanceof GlTexture glTexture ? glTexture.getGlId() : -1;
    }

    @Override
    public void bind()
    {
        BOUND.set(view);
    }

    @Override
    public void unbind()
    {
        BOUND.remove();
    }

    public GpuTexture getTexture()
    {
        return texture;
    }

    public GpuTextureView getView()
    {
        return view;
    }

    public static GpuTextureView bound()
    {
        return BOUND.get();
    }

    public int getSamples()
    {
        return samples;
    }
}

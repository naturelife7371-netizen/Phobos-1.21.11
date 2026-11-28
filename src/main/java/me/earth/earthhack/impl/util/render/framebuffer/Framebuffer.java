package me.earth.earthhack.impl.util.render.framebuffer;

import com.mojang.blaze3d.systems.RenderSystem;
import me.earth.earthhack.impl.util.render.GlObject;
import net.minecraft.client.gl.BufferManager;
import net.minecraft.client.gl.GlBackend;
import net.minecraft.client.texture.GlTexture;

/**
 * Common wrapper for the archived framebuffer helpers. Allocation is delegated
 * to the current render backend; raw GL names remain available through
 * {@link GlObject#getId()} for compatibility.
 */
public abstract class Framebuffer extends GlObject
{
    protected int width;
    protected int height;
    protected net.minecraft.client.gl.Framebuffer buffer;

    public Framebuffer(int width, int height)
    {
        this.width = width;
        this.height = height;
        setupFramebuffer(width, height);
        this.id = framebufferId();
    }

    protected abstract void setupFramebuffer(int width, int height);

    public boolean checkSetupFramebuffer()
    {
        return buffer != null
                && !buffer.getColorAttachment().isClosed();
    }

    public int getWidth()
    {
        return width;
    }

    public int getHeight()
    {
        return height;
    }

    public net.minecraft.client.gl.Framebuffer getBuffer()
    {
        return buffer;
    }

    protected final int framebufferId()
    {
        if (!(RenderSystem.getDevice() instanceof GlBackend backend)
                || buffer == null
                || !(buffer.getColorAttachment() instanceof GlTexture texture))
        {
            return -1;
        }
        BufferManager buffers = backend.getBufferManager();
        return texture.getOrCreateFramebuffer(buffers,
                buffer.getDepthAttachment());
    }

    protected final int textureId(com.mojang.blaze3d.textures.GpuTexture texture)
    {
        return texture instanceof GlTexture glTexture ? glTexture.getGlId() : -1;
    }
}

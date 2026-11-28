package me.earth.earthhack.impl.util.render.framebuffer;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTextureView;
import net.minecraft.client.gl.BufferManager;
import net.minecraft.client.gl.GlBackend;
import net.minecraft.client.gl.SimpleFramebuffer;
import net.minecraft.client.texture.GlTexture;

/**
 * Off-screen target backed by {@link SimpleFramebuffer}. The legacy GL names
 * are still exposed for compatibility with code that has not moved to the
 * RenderPass API yet, but all allocation and clearing happen through 1.21.11
 * render-system calls.
 */
public class TextureFramebuffer
{
    private SimpleFramebuffer framebuffer;
    private int width;
    private int height;
    private GpuTextureView previousColor;
    private GpuTextureView previousDepth;
    private boolean bound;

    public TextureFramebuffer(int width, int height)
    {
        createFrameBuffer(width, height);
        clear();
    }

    public void createFrameBuffer(int width, int height)
    {
        if (framebuffer != null)
        {
            framebuffer.delete();
        }
        this.width = width;
        this.height = height;
        this.framebuffer = new SimpleFramebuffer(
                "earthhack-texture-framebuffer", width, height, true);
    }

    public void clear()
    {
        if (framebuffer == null
                || framebuffer.getColorAttachment() == null
                || framebuffer.getColorAttachment().isClosed())
        {
            return;
        }
        RenderSystem.getDevice().createCommandEncoder()
                .clearColorAndDepthTextures(framebuffer.getColorAttachment(),
                        0, framebuffer.getDepthAttachment(), 1.0D);
    }

    public void clearDepth(double depth)
    {
        if (framebuffer == null
                || framebuffer.getDepthAttachment() == null
                || framebuffer.getDepthAttachment().isClosed())
        {
            return;
        }
        RenderSystem.getDevice().createCommandEncoder()
                .clearDepthTexture(framebuffer.getDepthAttachment(), depth);
    }

    public void clearStencil(int value)
    {
        // CommandEncoder no longer exposes a stencil clear value. The stencil
        // aspect is cleared with the depth attachment by the backend, so the
        // region clear is preserved and the legacy value is intentionally
        // ignored by the modern API.
        if (framebuffer == null
                || framebuffer.getColorAttachment() == null
                || framebuffer.getColorAttachment().isClosed())
        {
            return;
        }
        RenderSystem.getDevice().createCommandEncoder()
                .clearColorAndDepthTextures(framebuffer.getColorAttachment(), 0,
                        framebuffer.getDepthAttachment(), 1.0D,
                        0, 0, width, height);
    }

    /**
     * Installs this target as the current output. The override is global until
     * {@link #unbind()} is called.
     */
    public void bind()
    {
        // A second bind without an unbind must not overwrite the target that
        // has to be restored; doing so leaked this framebuffer into vanilla
        // draws after the pass had ended.
        if (bound)
        {
            return;
        }
        if (framebuffer == null
                || framebuffer.getColorAttachment() == null
                || framebuffer.getColorAttachment().isClosed())
        {
            return;
        }
        previousColor = RenderSystem.outputColorTextureOverride;
        previousDepth = RenderSystem.outputDepthTextureOverride;
        RenderSystem.outputColorTextureOverride =
                framebuffer.getColorAttachmentView();
        RenderSystem.outputDepthTextureOverride =
                framebuffer.getDepthAttachmentView();
        bound = true;
    }

    public void unbind()
    {
        if (!bound)
        {
            return;
        }
        RenderSystem.outputColorTextureOverride = previousColor;
        RenderSystem.outputDepthTextureOverride = previousDepth;
        previousColor = null;
        previousDepth = null;
        bound = false;
    }

    public void deleteFramebuffer()
    {
        unbind();
        if (framebuffer != null)
        {
            framebuffer.delete();
            framebuffer = null;
        }
    }

    public int getWidth()
    {
        return width;
    }

    public int getHeight()
    {
        return height;
    }

    public int getTexture()
    {
        if (framebuffer == null
                || !(framebuffer.getColorAttachment() instanceof GlTexture texture))
        {
            return -1;
        }
        return texture.getGlId();
    }

    public int getFBO()
    {
        if (framebuffer == null
                || !(RenderSystem.getDevice() instanceof GlBackend backend)
                || !(framebuffer.getColorAttachment() instanceof GlTexture texture))
        {
            return -1;
        }
        BufferManager buffers = backend.getBufferManager();
        return texture.getOrCreateFramebuffer(buffers,
                framebuffer.getDepthAttachment());
    }

    public SimpleFramebuffer getFramebuffer()
    {
        return framebuffer;
    }

    public GpuTextureView getColorAttachmentView()
    {
        return framebuffer == null ? null : framebuffer.getColorAttachmentView();
    }

    public GpuTextureView getDepthAttachmentView()
    {
        return framebuffer == null ? null : framebuffer.getDepthAttachmentView();
    }
}

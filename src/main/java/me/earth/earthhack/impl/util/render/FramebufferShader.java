package me.earth.earthhack.impl.util.render;

import com.mojang.blaze3d.textures.GpuTextureView;
import me.earth.earthhack.impl.core.ducks.entity.IEntityRenderer;
import me.earth.earthhack.impl.util.render.framebuffer.TextureFramebuffer;
import org.lwjgl.glfw.GLFW;

import java.awt.Color;

/**
 * Full-screen post effect base. The framebuffer is now a 1.21.11
 * {@link TextureFramebuffer}; the full-screen pass is emitted through the
 * translated RenderPipeline owned by {@link Shader}.
 */
public abstract class FramebufferShader extends Shader
{
    private static TextureFramebuffer framebuffer;
    protected static int lastScale;
    protected static int lastScaleWidth;
    protected static int lastScaleHeight;

    protected float red, green, blue, alpha = 1F;
    protected float radius = 2F;
    protected float quality = 1F;

    private boolean entityShadows;

    public FramebufferShader(final String fragmentShader)
    {
        super(fragmentShader);
    }

    public void startDraw(final float partialTicks)
    {
        if (RenderAdapter.worldEvent() != null)
        {
            RenderAdapter.matrices().push();
        }

        framebuffer = setupFrameBuffer(framebuffer);
        // The archive rendered the hand into the offscreen target; the port
        // previously drew it straight into the main framebuffer and then
        // composited stale target contents over the world.
        framebuffer.clear();
        framebuffer.bind();
        entityShadows = mc.options.getEntityShadows().getValue();
        mc.options.getEntityShadows().setValue(false);
        ((IEntityRenderer) mc.gameRenderer)
                .invokeSetupCameraTransform(partialTicks, 0);
    }

    public void stopDraw(final Color color, final float radius,
                         final float quality, Runnable... shaderOps)
    {
        // Original: mc.getFramebuffer().bindFramebuffer(true). The composite
        // has to land on the main target, never on the off-screen target.
        if (framebuffer != null)
        {
            framebuffer.unbind();
        }
        mc.options.getEntityShadows().setValue(entityShadows);

        red = color.getRed() / 255F;
        green = color.getGreen() / 255F;
        blue = color.getBlue() / 255F;
        alpha = color.getAlpha() / 255F;
        this.radius = radius;
        this.quality = quality;

        for (Runnable operation : shaderOps)
        {
            operation.run();
        }

        startShader();
        drawFramebuffer(framebuffer);
        stopShader();

        // The first unbind already restored the vanilla output target. A
        // second one restores null over a valid previous target and was
        // leaving the composite source bound for subsequent vanilla draws.

        if (RenderAdapter.worldEvent() != null)
        {
            RenderAdapter.matrices().pop();
        }
    }

    public TextureFramebuffer setupFrameBuffer(TextureFramebuffer frameBuffer)
    {
        int scale = RenderAdapter.window() == null
                ? mc.getWindow().getScaleFactor()
                : RenderAdapter.window().getScaleFactor();
        int width = RenderAdapter.window() == null
                ? mc.getWindow().getWidth()
                : RenderAdapter.window().getWidth();
        int height = RenderAdapter.window() == null
                ? mc.getWindow().getHeight()
                : RenderAdapter.window().getHeight();
        boolean active = RenderAdapter.window() == null
                || GLFW.glfwGetWindowAttrib(RenderAdapter.window().getHandle(),
                        GLFW.GLFW_FOCUSED) != GLFW.GLFW_FALSE
                || GLFW.glfwGetWindowAttrib(RenderAdapter.window().getHandle(),
                        GLFW.GLFW_VISIBLE) != GLFW.GLFW_FALSE;

        if (active)
        {
            if (frameBuffer != null)
            {
                if (lastScale != scale || lastScaleWidth != width
                        || lastScaleHeight != height)
                {
                    frameBuffer.deleteFramebuffer();
                    frameBuffer = new TextureFramebuffer(width, height);
                }
            }
            else
            {
                frameBuffer = new TextureFramebuffer(width, height);
            }
            lastScale = scale;
            lastScaleWidth = width;
            lastScaleHeight = height;
        }
        else if (frameBuffer == null)
        {
            frameBuffer = new TextureFramebuffer(width, height);
        }

        return frameBuffer;
    }

    public void drawFramebuffer(final TextureFramebuffer framebuffer)
    {
        if (framebuffer == null || mc.getFramebuffer() == null)
        {
            return;
        }
        GpuTextureView source = framebuffer.getColorAttachmentView();
        GpuTextureView target = mc.getFramebuffer().getColorAttachmentView();
        if (source == null || target == null)
        {
            return;
        }
        bindSampler("texture", source);
        bindSampler("sampler", source);
        shader().draw(target,
                mc.getWindow().getScaledWidth(),
                mc.getWindow().getScaledHeight());
    }
}

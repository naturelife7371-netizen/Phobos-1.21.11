package me.earth.earthhack.impl.util.render.shader;

import me.earth.earthhack.api.util.interfaces.Globals;
import me.earth.earthhack.impl.util.render.RenderAdapter;
import me.earth.earthhack.impl.util.render.framebuffer.TextureFramebuffer;
import me.earth.earthhack.impl.util.thread.SafeRunnable;
import org.lwjgl.glfw.GLFW;

/**
 * Allows rendering to a framebuffer with more ease than with the normal
 * Minecraft Framebuffer class. The vanilla framebuffer no longer exposes a
 * bindable GL name, so this wrapper owns a TextureFramebuffer instead.
 *
 * @author megyn
 */
public class FramebufferWrapper implements Globals
{
    private TextureFramebuffer framebuffer;
    protected static int lastScale;
    protected static int lastScaleWidth;
    protected static int lastScaleHeight;
    private boolean hasUpdated;

    public FramebufferWrapper()
    {
        updateFramebuffer();
    }

    /**
     * Clear framebuffer, check if scale has changed
     */
    public void updateFramebuffer()
    {
        hasUpdated = false;
        // If the display is not active or visible, this will loop and nuke performance.
        boolean active = GLFW.glfwGetWindowAttrib(mc.getWindow().getHandle(),
                GLFW.GLFW_FOCUSED) != GLFW.GLFW_FALSE
                || GLFW.glfwGetWindowAttrib(mc.getWindow().getHandle(),
                GLFW.GLFW_VISIBLE) != GLFW.GLFW_FALSE;
        if (active)
        {
            if (framebuffer != null)
            {
                framebuffer.clear();
                int factor = mc.getWindow().getScaleFactor();
                int factor2 = mc.getWindow().getScaledWidth();
                int factor3 = mc.getWindow().getScaledHeight();
                if (lastScale != factor
                        || lastScaleWidth != factor2
                        || lastScaleHeight != factor3)
                {
                    framebuffer.deleteFramebuffer();
                    framebuffer = new TextureFramebuffer(
                            mc.getWindow().getWidth(),
                            mc.getWindow().getHeight());
                    hasUpdated = true;
                }
                lastScale = factor;
                lastScaleWidth = factor2;
                lastScaleHeight = factor3;
            }
            else
            {
                framebuffer = new TextureFramebuffer(
                        mc.getWindow().getWidth(),
                        mc.getWindow().getHeight());
                hasUpdated = true;
            }
        }
        else if (framebuffer == null)
        {
            framebuffer = new TextureFramebuffer(
                    mc.getWindow().getWidth(),
                    mc.getWindow().getHeight());
            hasUpdated = true;
        }
    }

    /**
     * @param renderOp runnable containing render calls to be rendered on this framebuffer
     */
    public void renderToFramebuffer(SafeRunnable renderOp)
    {
        if (framebuffer == null || renderOp == null)
        {
            return;
        }
        framebuffer.bind();
        try
        {
            renderOp.run();
        }
        finally
        {
            framebuffer.unbind();
        }
    }

    public void renderFramebuffer(SafeRunnable... renderOp)
    {
        for (SafeRunnable runnable : renderOp)
        {
            if (runnable != null)
            {
                runnable.run();
            }
        }
        drawFramebuffer(framebuffer);
    }

    public void drawFramebuffer(final TextureFramebuffer framebuffer)
    {
        if (framebuffer == null)
        {
            return;
        }
        RenderAdapter.drawTextureView(framebuffer.getColorAttachmentView(),
                0, 0, RenderAdapter.scaledWidth(), RenderAdapter.scaledHeight());
    }

    public TextureFramebuffer getFramebuffer()
    {
        return framebuffer;
    }

    public boolean hasUpdated()
    {
        return hasUpdated;
    }
}

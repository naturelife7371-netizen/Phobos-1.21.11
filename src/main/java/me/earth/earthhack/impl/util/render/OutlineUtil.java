package me.earth.earthhack.impl.util.render;

import com.mojang.blaze3d.systems.RenderSystem;
import me.earth.earthhack.api.util.interfaces.Globals;
import net.minecraft.client.gl.Framebuffer;

/**
 * Compatibility state machine for the archived outline passes. The stencil
 * setup was done with fixed-function GL calls that no longer exist in the
 * 1.21.11 render graph; the pass state is kept here so callers retain the
 * same sequence while geometry is emitted through {@link RenderAdapter}.
 */
public final class OutlineUtil implements Globals
{
    private static boolean outlineActive;
    private static boolean stencilCompare;
    private static float lineWidth = 1.0F;

    private OutlineUtil() { }

    public static void renderOne()
    {
        outlineActive = true;
        stencilCompare = false;
        lineWidth = 3.0F;
        RenderAdapter.lineWidth(lineWidth);
        checkSetupFBO();
    }

    public static void renderTwo()
    {
        stencilCompare = false;
    }

    public static void renderThree()
    {
        stencilCompare = true;
        RenderAdapter.lineWidth(lineWidth);
    }

    public static void renderFour()
    {
        stencilCompare = true;
    }

    public static void renderFive()
    {
        stencilCompare = false;
        outlineActive = false;
        lineWidth = 1.0F;
        RenderAdapter.lineWidth(lineWidth);
    }

    /**
     * Verifies that the pass has a color output, which is the modern
     * equivalent of checking that the bound framebuffer is complete.
     */
    public static void checkSetupFBO()
    {
        if (RenderSystem.outputColorTextureOverride == null
                && mc.getFramebuffer().getColorAttachmentView() == null)
        {
            throw new IllegalStateException("No color attachment available");
        }
    }

    /**
     * Installs a vanilla framebuffer's attachments as the current output.
     * The Fabric world pass installs its own attachments, so non-Framebuffer
     * arguments leave the current target unchanged.
     */
    public static void setupFBO(Object framebuffer)
    {
        if (framebuffer instanceof Framebuffer buffer)
        {
            RenderSystem.outputColorTextureOverride =
                    buffer.getColorAttachmentView();
            RenderSystem.outputDepthTextureOverride =
                    buffer.getDepthAttachmentView();
        }
        checkSetupFBO();
    }

    public static boolean isOutlineActive()
    {
        return outlineActive;
    }

    public static boolean isStencilCompare()
    {
        return stencilCompare;
    }
}

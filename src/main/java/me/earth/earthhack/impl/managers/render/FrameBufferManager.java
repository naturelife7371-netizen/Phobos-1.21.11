package me.earth.earthhack.impl.managers.render;

import me.earth.earthhack.api.event.bus.EventListener;
import me.earth.earthhack.api.event.bus.SubscriberImpl;
import me.earth.earthhack.api.util.interfaces.Globals;
import me.earth.earthhack.impl.core.ducks.entity.IEntityRenderer;
import me.earth.earthhack.impl.event.events.render.Render3DEvent;
import me.earth.earthhack.impl.util.render.framebuffer.TextureFramebuffer;
import org.lwjgl.glfw.GLFW;

import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL20.GL_CURRENT_PROGRAM;
import static org.lwjgl.opengl.GL20.glUseProgram;
import static org.lwjgl.opengl.GL30.GL_FRAMEBUFFER;
import static org.lwjgl.opengl.GL30.glBindFramebuffer;

/**
 * @author megyn
 * Let's not make so many framebuffers!
 */
public class FrameBufferManager extends SubscriberImpl implements Globals
{
    private TextureFramebuffer blockBuffer;

    protected int lastScale;
    protected int lastScaleWidth;
    protected int lastScaleHeight;

    public FrameBufferManager()
    {
        // ALL ESPS DRAWN WITH A FRAME BUFFER SHOULD HAVE THE LOWEST PRIORITY AND RESET THE MODELVIEW MATRIX!!!!!!! for block esps the blockBuffer should always be the one rendered to.
        this.listeners.add(new EventListener<Render3DEvent>(Render3DEvent.class, Integer.MIN_VALUE)
        {
            @Override
            public void invoke(Render3DEvent event)
            {
                checkSetupFBO();
            }
        });
        // Legacy post-render listener: the original body was entirely
        // commented out in the archived source, so no GL state is restored.
        this.listeners.add(new EventListener<Render3DEvent>(Render3DEvent.class, Integer.MAX_VALUE)
        {
            @Override
            public void invoke(Render3DEvent event)
            {
            }
        });
    }

    private void checkSetupFBO()
    {
        int factor = mc.getWindow().getScaleFactor();
        int factor2 = mc.getWindow().getScaledWidth();
        int factor3 = mc.getWindow().getScaledHeight();
        if (lastScale != factor || lastScaleWidth != factor2
                || lastScaleHeight != factor3 || blockBuffer == null)
        {
            if (blockBuffer != null)
            {
                blockBuffer.deleteFramebuffer();
            }
            blockBuffer = new TextureFramebuffer(
                    mc.getWindow().getWidth(), mc.getWindow().getHeight());
        }
        blockBuffer.clear();

        lastScale = factor;
        lastScaleWidth = factor2;
        lastScaleHeight = factor3;
    }

    /**
     * The archived method overwrote the projection/modelview matrices with
     * GL calls. 1.21.11 uses matrix stacks; the event layer supplies those, so
     * only the framebuffer blit is kept here.
     */
    public void drawFramebuffer(final TextureFramebuffer framebuffer)
    {
        int currentProgram = glGetInteger(GL_CURRENT_PROGRAM);
        glBindTexture(GL_TEXTURE_2D, framebuffer.getTexture());
        glBegin(GL_QUADS);
        glTexCoord2d(0, 1);
        glVertex2d(0, 0);
        glTexCoord2d(0, 0);
        glVertex2d(0, mc.getWindow().getScaledHeight());
        glTexCoord2d(1, 0);
        glVertex2d(mc.getWindow().getScaledWidth(),
                mc.getWindow().getScaledHeight());
        glTexCoord2d(1, 1);
        glVertex2d(mc.getWindow().getScaledWidth(), 0);
        glEnd();
        glUseProgram(currentProgram);
    }

    public TextureFramebuffer getBlockBuffer()
    {
        return blockBuffer;
    }

    public void renderToBlockBuffer(float partialTicks, Runnable runnable)
    {
        blockBuffer.bind();
        ((IEntityRenderer) mc.gameRenderer)
                .invokeSetupCameraTransform(partialTicks, 0);
        try
        {
            runnable.run();
        }
        finally
        {
            glBindFramebuffer(GL_FRAMEBUFFER, 0);
        }
    }
}

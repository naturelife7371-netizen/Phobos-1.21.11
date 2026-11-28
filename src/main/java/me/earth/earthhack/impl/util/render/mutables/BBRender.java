package me.earth.earthhack.impl.util.render.mutables;

import me.earth.earthhack.impl.util.render.RenderAdapter;
import me.earth.earthhack.impl.util.render.RenderUtil;

import java.awt.Color;

/**
 * Mutable bounding-box renderer. GL state setup has been replaced with the
 * line and filled-box vertex layers owned by {@link RenderAdapter}.
 */
public class BBRender
{
    public static void renderBox(BB bb,
                                 Color color,
                                 Color outLineColor,
                                 float lineWidth)
    {
        RenderUtil.startRender();
        drawOutline(bb, lineWidth, outLineColor);
        RenderUtil.endRender();

        RenderUtil.startRender();
        drawBox(bb, color);
        RenderUtil.endRender();
    }

    public static void renderBox(BB bb,
                                 Color color,
                                 float lineWidth)
    {
        RenderUtil.startRender();
        drawOutline(bb, lineWidth, color);
        RenderUtil.endRender();

        RenderUtil.startRender();
        drawBox(bb, color.getRed() / 255.0f, color.getGreen() / 255.0f,
                color.getBlue() / 255.0f, 0.29f);
        RenderUtil.endRender();
    }

    public static void drawOutline(BB bb, float lineWidth, Color color)
    {
        RenderAdapter.lineWidth(lineWidth);
        color(color);
        fillOutline(bb);
        RenderAdapter.lineWidth(1.0F);
    }

    public static void drawBox(BB bb, Color color)
    {
        color(color);
        fillBox(bb);
    }

    public static void drawBox(BB bb,
                               float red, float green,
                               float blue, float alpha)
    {
        RenderUtil.color(red, green, blue, alpha);
        fillBox(bb);
    }

    public static void color(Color color)
    {
        RenderAdapter.color(color.getRGB());
    }

    public static void drawBox(BB bb)
    {
        fillBox(bb);
    }

    public static void fillBox(BB boundingBox)
    {
        if (boundingBox == null)
        {
            return;
        }
        RenderAdapter.boxQuads(RenderAdapter.filled(),
                RenderAdapter.matrixEntry(),
                boundingBox.getMinX(), boundingBox.getMinY(), boundingBox.getMinZ(),
                boundingBox.getMaxX(), boundingBox.getMaxY(), boundingBox.getMaxZ(),
                RenderAdapter.color());
    }

    public static void fillOutline(BB bb)
    {
        if (bb == null)
        {
            return;
        }
        RenderAdapter.boxLines(
                RenderAdapter.lines(RenderAdapter.lineWidth(), true),
                RenderAdapter.matrixEntry(),
                bb.getMinX(), bb.getMinY(), bb.getMinZ(),
                bb.getMaxX(), bb.getMaxY(), bb.getMaxZ(),
                RenderAdapter.color(), RenderAdapter.lineWidth());
    }
}

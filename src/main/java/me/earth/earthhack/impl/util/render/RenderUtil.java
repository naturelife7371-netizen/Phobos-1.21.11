package me.earth.earthhack.impl.util.render;

import me.earth.earthhack.api.util.interfaces.Globals;
import me.earth.earthhack.impl.util.math.Vec2d;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

import java.awt.Color;

/**
 * World and GUI rendering helpers ported to the Fabric 1.21.11 render context.
 * Geometry is emitted through {@link RenderAdapter}; no GL state is touched
 * here because the render event owns the active matrices and consumers.
 */
@SuppressWarnings("Duplicates")
public class RenderUtil implements Globals
{
    private static final Frustum FRUSTUM =
            new Frustum(new Matrix4f(), new Matrix4f());
    private static final ThreadLocal<Integer> RENDER_DEPTH =
            ThreadLocal.withInitial(() -> 0);

    public static void updateMatrices()
    {
        GLUProjection.getInstance().updateMatrices();
    }

    public static Entity getEntity()
    {
        return mc.getCameraEntity() == null ? mc.player : mc.getCameraEntity();
    }

    /**
     * Immediate geometry no longer needs client-side VBOs: vertices are
     * written straight into the active {@code VertexConsumerProvider}.
     */
    public static void genOpenGlBuffers()
    {
        // intentionally empty - the event supplies the buffers
    }

    public static void renderBox(double x, double y, double z)
    {
        fillBox(new Box(x, y, z, x + 1.0, y + 1.0, z + 1.0));
    }

    public static void startRenderBox()
    {
        startRender();
    }

    public static void endRenderBox()
    {
        endRender();
    }

    public static void doRenderBox(double x, double y, double z)
    {
        renderBox(x, y, z);
    }

    public static void renderBoxes(Vec3d[] vectors)
    {
        for (Vec3d vec : vectors)
        {
            renderBox(vec.x, vec.y, vec.z);
        }
    }

    public static void renderOutline(double x, double y, double z)
    {
        drawOutline(new Box(x, y, z, x + 1.0, y + 1.0, z + 1.0),
                RenderAdapter.lineWidth(), new Color(RenderAdapter.color(), true));
    }

    public static void renderBox(BlockPos pos, Color color, float height)
    {
        renderBox(pos, color, height, 76);
    }

    public static void renderBox(BlockPos pos,
                                 Color color,
                                 float height,
                                 int boxAlpha)
    {
        Box bb = Interpolation.interpolatePos(pos, height);
        drawOutline(bb, 1.5F, color);
        drawBox(bb, new Color(color.getRed(), color.getGreen(),
                color.getBlue(), boxAlpha));
    }

    public static void renderBox(Box bb,
                                 Color color,
                                 Color outLineColor,
                                 float lineWidth)
    {
        drawOutline(bb, lineWidth, outLineColor);
        drawBox(bb, color);
    }

    public static void drawBox(Box bb)
    {
        fillBox(bb);
    }

    public static void drawBox(Box bb, Color color)
    {
        RenderAdapter.color(toColor(color));
        fillBox(bb);
    }

    public static void drawOutline(Box bb, float lineWidth)
    {
        RenderAdapter.lineWidth(lineWidth);
        fillOutline(bb);
    }

    public static void drawOutline(Box bb, float lineWidth, Color color)
    {
        RenderAdapter.lineWidth(lineWidth);
        RenderAdapter.color(toColor(color));
        fillOutline(bb);
    }

    public static void fillOutline(Box bb)
    {
        if (bb == null)
        {
            return;
        }
        VertexConsumer consumer = RenderAdapter.lines(
                RenderAdapter.lineWidth(), true);
        MatrixStack.Entry entry = RenderAdapter.matrixEntry();
        if (consumer == null || entry == null)
        {
            return;
        }
        int color = RenderAdapter.color();
        float width = RenderAdapter.lineWidth();

        RenderAdapter.boxLines(consumer, entry, bb.minX, bb.minY, bb.minZ,
                bb.maxX, bb.maxY, bb.maxZ, color, width);
    }

    public static void fillBox(Box boundingBox)
    {
        if (boundingBox == null)
        {
            return;
        }
        VertexConsumer consumer = RenderAdapter.filled();
        MatrixStack.Entry entry = RenderAdapter.matrixEntry();
        if (consumer == null || entry == null)
        {
            return;
        }
        RenderAdapter.boxQuads(consumer, entry, boundingBox.minX,
                boundingBox.minY, boundingBox.minZ, boundingBox.maxX,
                boundingBox.maxY, boundingBox.maxZ, RenderAdapter.color());
    }

    public static void prepare(float x,
                               float y,
                               float x1,
                               float y1,
                               float lineWidth,
                               int color,
                               int color1,
                               int color2)
    {
        prepare(x, y, x1, y1, color2, color1);
        drawRect(x, y, x1, y1, lineWidth, color, color1);
    }

    public static void drawRect(float x, float y, float x1, float y1,
                                float lineWidth, int color, int color1)
    {
        RenderAdapter.guiLine(x, y, x, y1, color, lineWidth);
        RenderAdapter.guiLine(x, y1, x1, y1, color, lineWidth);
        RenderAdapter.guiLine(x1, y1, x1, y, color, lineWidth);
        RenderAdapter.guiLine(x1, y, x, y, color, lineWidth);
    }

    public static void prepare(float x,
                               float y,
                               float x1,
                               float y1,
                               float lineWidth,
                               int color,
                               int color1)
    {
        prepare(x, y, x1, y1, color);
        drawRect(x, y, x1, y1, lineWidth, color1, color1);
    }

    public static void prepare(float x, float y, float x1, float y1,
                               int color, int color1)
    {
        RenderAdapter.gradient(Math.round(x), Math.round(y),
                Math.round(x1), Math.round(y1), color, color1);
    }

    public static void prepare(float x, float y, float x1, float y1, int color)
    {
        RenderAdapter.fill(Math.round(x), Math.round(y),
                Math.round(x1), Math.round(y1), color);
    }

    public static void scissor(float x, float y, float x1, float y1)
    {
        DrawContext context = RenderAdapter.context();
        if (context == null)
        {
            return;
        }
        context.enableScissor(Math.round(x), Math.round(y),
                Math.round(x1), Math.round(y1));
    }

    public static void color(Color color)
    {
        RenderAdapter.color(toColor(color));
    }

    public static void color(int color)
    {
        RenderAdapter.color(color);
    }

    public static void color(float r, float g, float b, float a)
    {
        RenderAdapter.color(toColor(r, g, b, a));
    }

    public static void startRender()
    {
        RenderAdapter.matrices().push();
        RENDER_DEPTH.set(RENDER_DEPTH.get() + 1);
    }

    public static void endRender()
    {
        int depth = RENDER_DEPTH.get();
        if (depth <= 0)
        {
            return;
        }
        RenderAdapter.matrices().pop();
        RENDER_DEPTH.set(depth - 1);
    }

    public static void doPosition(Box bb)
    {
        if (bb == null)
        {
            return;
        }
        VertexConsumer consumer = RenderAdapter.lines(
                RenderAdapter.lineWidth(), true);
        MatrixStack.Entry entry = RenderAdapter.matrixEntry();
        if (consumer == null || entry == null)
        {
            return;
        }
        int color = RenderAdapter.color();
        float width = RenderAdapter.lineWidth();

        RenderAdapter.line(consumer, entry,
                bb.minX, bb.minY, bb.minZ, bb.maxX, bb.minY, bb.minZ, color, width);
        RenderAdapter.line(consumer, entry,
                bb.maxX, bb.minY, bb.minZ, bb.maxX, bb.minY, bb.maxZ, color, width);
        RenderAdapter.line(consumer, entry,
                bb.maxX, bb.minY, bb.maxZ, bb.minX, bb.minY, bb.maxZ, color, width);
        RenderAdapter.line(consumer, entry,
                bb.minX, bb.minY, bb.maxZ, bb.minX, bb.minY, bb.minZ, color, width);

        RenderAdapter.line(consumer, entry,
                bb.minX, bb.maxY, bb.minZ, bb.maxX, bb.maxY, bb.minZ, color, width);
        RenderAdapter.line(consumer, entry,
                bb.maxX, bb.maxY, bb.minZ, bb.maxX, bb.maxY, bb.maxZ, color, width);
        RenderAdapter.line(consumer, entry,
                bb.maxX, bb.maxY, bb.maxZ, bb.minX, bb.maxY, bb.maxZ, color, width);
        RenderAdapter.line(consumer, entry,
                bb.minX, bb.maxY, bb.maxZ, bb.minX, bb.maxY, bb.minZ, color, width);

        RenderAdapter.line(consumer, entry,
                bb.minX, bb.minY, bb.minZ, bb.minX, bb.maxY, bb.minZ, color, width);
        RenderAdapter.line(consumer, entry,
                bb.maxX, bb.minY, bb.minZ, bb.maxX, bb.maxY, bb.minZ, color, width);
        RenderAdapter.line(consumer, entry,
                bb.maxX, bb.minY, bb.maxZ, bb.maxX, bb.maxY, bb.maxZ, color, width);
        RenderAdapter.line(consumer, entry,
                bb.minX, bb.minY, bb.maxZ, bb.minX, bb.maxY, bb.maxZ, color, width);
    }

    public static boolean mouseWithinBounds(int mouseX, int mouseY,
                                            double x, double y,
                                            double width, double height)
    {
        return (mouseX >= x && mouseX <= (x + width))
                && (mouseY >= y && mouseY <= (y + height));
    }

    public static void drawNametag(String text, Box interpolated,
                                   double scale, int color)
    {
        drawNametag(text, interpolated, scale, color, true);
    }

    public static void drawNametag(String text, Box interpolated,
                                   double scale, int color, boolean rectangle)
    {
        double x = (interpolated.minX + interpolated.maxX) / 2.0;
        double y = interpolated.maxY;
        double z = (interpolated.minZ + interpolated.maxZ) / 2.0;
        drawNametag(text, x, y, z, scale, color, rectangle);
    }

    @SuppressWarnings("unused")
    public static void drawNametag(String text, double x, double y, double z,
                                   double scale, int color)
    {
        drawNametag(text, x, y, z, scale, color, true);
    }

    public static void drawNametag(String text, double x, double y, double z,
                                   double scale, int color, boolean rectangle)
    {
        DrawContext context = RenderAdapter.context();
        TextRenderer renderer = RenderAdapter.textRenderer();
        if (context == null || renderer == null)
        {
            return;
        }

        Entity entity = getEntity();
        double dist = entity == null ? 0.0
                : entity.getEntityPos().distanceTo(new Vec3d(
                        x + RenderAdapter.renderPosX(),
                        y + RenderAdapter.renderPosY(),
                        z + RenderAdapter.renderPosZ()));

        int textWidth = renderer.getWidth(text) / 2;
        double scaling = 0.0018 + scale * dist;
        if (dist <= 8.0)
        {
            scaling = 0.0245;
        }

        GLUProjection.Projection projection = GLUProjection.getInstance().project(
                x - RenderAdapter.renderPosX(),
                y - RenderAdapter.renderPosY(),
                z - RenderAdapter.renderPosZ(),
                GLUProjection.ClampMode.ORTHOGONAL, true);
        if (projection.isType(GLUProjection.Projection.Type.FAIL))
        {
            return;
        }

        float guiScale = Math.max(0.5F, (float) (scaling * 400.0));
        context.getMatrices().pushMatrix();
        context.getMatrices().translate((float) projection.getX(), (float) projection.getY());
        context.getMatrices().scale(guiScale, guiScale);

        if (rectangle)
        {
            context.fill(-textWidth - 1, -renderer.fontHeight - 1,
                    textWidth + 1, 1, 0x55000400);
            context.fill(-textWidth, -renderer.fontHeight,
                    textWidth, 0, 0x33000000);
        }
        context.drawTextWithShadow(renderer, text, -textWidth, -renderer.fontHeight, color);
        context.getMatrices().popMatrix();
    }

    public static void drawBlurredBlock(BlockPos pos)
    {
        blurBlock(Interpolation.interpolatePos(pos, 1.0F), 2.0F, 2.0F, 2.0F);
    }

    public static Vec2d to2D(double x, double y, double z)
    {
        GLUProjection.Projection projection = GLUProjection.getInstance().project(
                x, y, z, GLUProjection.ClampMode.ORTHOGONAL, true);
        return new Vec2d(projection.getX(), projection.getY());
    }

    public static void blurBlock(Box bb, float intensity,
                                 float blurWidth, float blurHeight)
    {
        if (bb == null)
        {
            return;
        }
        double[] bounds = projectedBounds(bb);
        if (bounds == null)
        {
            return;
        }
        Render2DUtil.blurArea((int) bounds[0], (int) bounds[1],
                (int) (bounds[2] - bounds[0]), (int) bounds[3] - (int) bounds[1],
                intensity, blurWidth, blurHeight);
    }

    private static double[] projectedBounds(Box bb)
    {
        double minX = Double.MAX_VALUE;
        double minY = Double.MAX_VALUE;
        double maxX = -Double.MAX_VALUE;
        double maxY = -Double.MAX_VALUE;
        double[] xs = {bb.minX, bb.maxX};
        double[] ys = {bb.minY, bb.maxY};
        double[] zs = {bb.minZ, bb.maxZ};
        for (double x : xs)
        {
            for (double y : ys)
            {
                for (double z : zs)
                {
                    GLUProjection.Projection projection =
                            GLUProjection.getInstance().project(
                                    x - RenderAdapter.renderPosX(),
                                    y - RenderAdapter.renderPosY(),
                                    z - RenderAdapter.renderPosZ(),
                                    GLUProjection.ClampMode.ORTHOGONAL, true);
                    if (projection.isType(GLUProjection.Projection.Type.FAIL))
                    {
                        continue;
                    }
                    minX = Math.min(minX, projection.getX());
                    minY = Math.min(minY, projection.getY());
                    maxX = Math.max(maxX, projection.getX());
                    maxY = Math.max(maxY, projection.getY());
                }
            }
        }
        return minX == Double.MAX_VALUE ? null
                : new double[]{minX, minY, maxX, maxY};
    }

    public static boolean isInFrustum(Box bb)
    {
        Entity renderEntity = getEntity();
        if (renderEntity == null)
        {
            return false;
        }
        Interpolation.setFrustum(FRUSTUM, renderEntity);
        return FRUSTUM.isVisible(bb);
    }

    private static int toColor(Color color)
    {
        return color.getRGB();
    }

    private static int toColor(float r, float g, float b, float a)
    {
        int red = Math.round(Math.max(0.0F, Math.min(1.0F, r)) * 255.0F);
        int green = Math.round(Math.max(0.0F, Math.min(1.0F, g)) * 255.0F);
        int blue = Math.round(Math.max(0.0F, Math.min(1.0F, b)) * 255.0F);
        int alpha = Math.round(Math.max(0.0F, Math.min(1.0F, a)) * 255.0F);
        return (alpha << 24) | (red << 16) | (green << 8) | blue;
    }
}

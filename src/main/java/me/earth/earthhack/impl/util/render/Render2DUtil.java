package me.earth.earthhack.impl.util.render;

import com.google.gson.JsonParser;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.serialization.JsonOps;
import me.earth.earthhack.api.util.interfaces.Globals;
import me.earth.earthhack.impl.util.math.StopWatch;
import me.earth.earthhack.impl.util.render.framebuffer.TextureFramebuffer;
import net.minecraft.client.gl.PostEffectPipeline;
import net.minecraft.client.gl.PostEffectProcessor;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.ProjectionMatrix2;
import net.minecraft.client.util.Window;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerModelPart;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.awt.Color;
import java.util.Locale;
import java.util.Set;

/**
 * GUI helpers rewritten against {@code DrawContext}. The archived blur shader
 * has been mapped to the 1.21.11 post-effect pipeline that uses the vanilla
 * screen-quad and box-blur shaders; uniforms keep the archived values.
 */
public class Render2DUtil implements Globals
{
    protected static final Identifier shader =
            Identifier.of("earthhack", "shaders/blur.json");
    protected static final Identifier DEFAULT_TEXTURE =
            Identifier.of("minecraft", "textures/gui/container/shulker_box.png");
    protected static final Identifier BLUR_TARGET =
            Identifier.of("earthhack", "blur_swap");
    protected static final StopWatch timer = new StopWatch();

    protected static PostEffectProcessor blurShader;
    protected static ProjectionMatrix2 blurProjection;
    protected static float zLevel;
    protected static int lastScale;
    protected static int lastScaleWidth;
    protected static int lastScaleHeight;

    private static float blurIntensity = 20.0F;
    private static float blurWidth = 1.0F;
    private static float blurHeight = 1.0F;

    public static Vec3d to2D(double x, double y, double z)
    {
        GLUProjection.Projection projection = GLUProjection.getInstance().project(
                x - RenderAdapter.renderPosX(),
                y - RenderAdapter.renderPosY(),
                z - RenderAdapter.renderPosZ(),
                GLUProjection.ClampMode.NONE, false);
        if (projection.isType(GLUProjection.Projection.Type.FAIL))
        {
            return null;
        }
        Window window = RenderAdapter.window();
        double height = window == null ? mc.getWindow().getHeight() : window.getHeight();
        return new Vec3d(projection.getX(), height - projection.getY(), projection.getZ());
    }

    public static void initFboAndShader()
    {
        closeBlur();
        Window window = RenderAdapter.window();
        int width = window == null ? mc.getWindow().getWidth() : window.getWidth();
        int height = window == null ? mc.getWindow().getHeight() : window.getHeight();
        try
        {
            blurProjection = new ProjectionMatrix2("earthhack_blur",
                    1000.0F, 3000.0F, false);
            PostEffectPipeline pipeline = parsePipeline(
                    blurIntensity, blurWidth, blurHeight);
            blurShader = PostEffectProcessor.parseEffect(pipeline,
                    mc.getTextureManager(),
                    Set.of(PostEffectProcessor.MAIN),
                    shader,
                    blurProjection);
            lastScale = window == null ? mc.getWindow().getScaleFactor()
                    : window.getScaleFactor();
            lastScaleWidth = width;
            lastScaleHeight = height;
        }
        catch (Exception e)
        {
            closeBlur();
            e.printStackTrace();
        }
    }

    public static void setShaderConfigs(float intensity,
                                        float blurWidth,
                                        float blurHeight)
    {
        boolean changed = blurIntensity != intensity
                || Render2DUtil.blurWidth != blurWidth
                || Render2DUtil.blurHeight != blurHeight;
        blurIntensity = intensity;
        Render2DUtil.blurWidth = blurWidth;
        Render2DUtil.blurHeight = blurHeight;
        if (changed && blurShader != null)
        {
            initFboAndShader();
        }
    }

    public static void drawBlurryRect(float x, float y,
                                      float x1, float y1,
                                      int intensity, int size)
    {
        drawRect(x, y, x1, y1, new Color(50, 50, 50, 50).getRGB());
        blurArea((int) x, (int) y, (int) x1 - (int) x,
                (int) y1 - (int) y, intensity, size, size);
    }

    /** Screen overload: the GUI owns its DrawContext and window. */
    public static void drawBlurryRect(DrawContext context, Window window,
                                      float x, float y,
                                      float x1, float y1,
                                      int intensity, int size)
    {
        if (context == null)
        {
            return;
        }
        context.fill(Math.round(x), Math.round(y),
                Math.round(x1), Math.round(y1),
                new Color(50, 50, 50, 50).getRGB());
        blurArea(window, (int) x, (int) y, (int) x1 - (int) x,
                (int) y1 - (int) y, intensity, size, size);
    }

    public static void drawRect(float startX, float startY,
                                float endX, float endY, int color)
    {
        RenderAdapter.fill(startX, startY, endX, endY, color);
    }

    public static void drawRectLegacy(float startX, float startY,
                                      float endX, float endY, int color)
    {
        drawRect(startX, startY, endX, endY, color);
    }

    public static void drawUnfilledCircle(float x, float y, float radius,
                                          int color, float width)
    {
        double previousX = x + Math.sin(0.0) * radius;
        double previousY = y + Math.cos(0.0) * radius;
        for (int i = 1; i <= 360; ++i)
        {
            double angle = i * Math.PI / 180.0;
            double currentX = x + Math.sin(angle) * radius;
            double currentY = y + Math.cos(angle) * radius;
            RenderAdapter.guiLine((float) previousX, (float) previousY,
                    (float) currentX, (float) currentY, color, width);
            previousX = currentX;
            previousY = currentY;
        }
    }

    public static void drawCircle(float x, float y, float radius, int color)
    {
        int minY = Math.round(y - radius);
        int maxY = Math.round(y + radius);
        for (int row = minY; row <= maxY; row++)
        {
            double dy = row - y;
            double span = Math.sqrt(Math.max(0.0, radius * radius - dy * dy));
            RenderAdapter.fill(Math.round((float) (x - span)), row,
                    Math.round((float) (x + span)), row + 1, color);
        }
    }

    public static void drawBorderedRect(float x, float y, float x2, float y2,
                                        float lineSize, int color,
                                        int borderColor)
    {
        drawRect(x, y, x2, y2, color);
        drawRect(x, y, x + lineSize, y2, borderColor);
        drawRect(x2 - lineSize, y, x2, y2, borderColor);
        drawRect(x, y2 - lineSize, x2, y2, borderColor);
        drawRect(x, y, x2, y + lineSize, borderColor);
    }

    public static void drawTexturedRect(int x, int y,
                                        int textureX, int textureY,
                                        int width, int height, int zLevel)
    {
        drawTexturedRect(DEFAULT_TEXTURE, x, y,
                textureX, textureY, width, height, zLevel);
    }

    public static void drawTexturedRect(Identifier texture,
                                        int x, int y,
                                        int textureX, int textureY,
                                        int width, int height, int zLevel)
    {
        Render2DUtil.zLevel = zLevel;
        RenderAdapter.drawTexture(texture, x, y,
                textureX * 0.00390625F, textureY * 0.00390625F,
                width, height, 256, 256);
    }

    public static void drawCompleteImage(float posX, float posY,
                                         float width, float height)
    {
        drawCompleteImage(DEFAULT_TEXTURE, posX, posY, width, height);
    }

    public static void drawCompleteImage(Identifier texture,
                                         float posX, float posY,
                                         float width, float height)
    {
        RenderAdapter.drawTexture(texture, Math.round(posX), Math.round(posY),
                0.0F, 0.0F, Math.round(width), Math.round(height),
                Math.round(width), Math.round(height));
    }

    public static void drawCheckMark(float x, float y, int width, int color)
    {
        RenderAdapter.guiLine(x + width - 6.25F, y + 2.75F,
                x + width - 11.5F, y + 10.25F, 0xFF000000, 3.0F);
        RenderAdapter.guiLine(x + width - 11.5F, y + 10.25F,
                x + width - 13.75F, y + 7.75F, 0xFF000000, 3.0F);

        RenderAdapter.guiLine(x + width - 6.5F, y + 3.0F,
                x + width - 11.5F, y + 10.0F, color, 1.5F);
        RenderAdapter.guiLine(x + width - 11.5F, y + 10.0F,
                x + width - 13.5F, y + 8.0F, color, 1.5F);
    }

    public static void drawLine(float x, float y, float x1, float y1,
                                float lineWidth, int color)
    {
        RenderAdapter.guiLine(x, y, x1, y1, color, lineWidth);
    }

    public static void drawCheckeredBackground(float x, float y,
                                               float x2, float y2)
    {
        drawRect(x, y, x2, y2, 0xFFFFFFFF);
        for (boolean offset = false; y < y2; y++)
        {
            for (float x1 = x + ((offset = !offset) ? 1 : 0);
                 x1 < x2; x1 += 2)
            {
                if (x1 > x2 - 1)
                {
                    continue;
                }
                drawRect(x1, y, x1 + 1, y + 1, 0xFF808080);
            }
        }
    }

    public static void drawGradientRect(float left, float top,
                                        float right, float bottom,
                                        boolean sideways,
                                        int startColor, int endColor)
    {
        if (sideways)
        {
            int steps = Math.max(1, Math.round(right - left));
            for (int i = 0; i < steps; i++)
            {
                float progress = (float) i / steps;
                int color = interpolateColor(startColor, endColor, progress);
                RenderAdapter.fill(left + i, top, left + i + 1, bottom, color);
            }
            return;
        }
        RenderAdapter.gradient(left, top, right, bottom, startColor, endColor);
    }

    public static void blurArea(int x, int y, int width, int height,
                                float intensity,
                                float blurWidth, float blurHeight)
    {
        blurArea(RenderAdapter.window(), x, y, width, height,
                intensity, blurWidth, blurHeight);
    }

    public static void blurArea(Window window, int x, int y, int width, int height,
                                float intensity,
                                float blurWidth, float blurHeight)
    {
        if (window == null || width <= 0 || height <= 0)
        {
            return;
        }
        int scale = window.getScaleFactor();
        if (lastScale != scale
                || lastScaleWidth != window.getWidth()
                || lastScaleHeight != window.getHeight()
                || blurShader == null)
        {
            initFboAndShader();
        }
        setShaderConfigs(intensity, blurWidth, blurHeight);
        if (blurShader == null || mc.getFramebuffer() == null)
        {
            return;
        }

        if (timer.passed(1000))
        {
            timer.reset();
        }

        int scissorX = Math.max(0, x * scale);
        int scissorY = Math.max(0, window.getHeight() - (y + height) * scale);
        int scissorWidth = Math.max(0, width * scale);
        int scissorHeight = Math.max(0, height * scale);
        if (scissorWidth == 0 || scissorHeight == 0)
        {
            return;
        }
        RenderSystem.enableScissorForRenderTypeDraws(
                scissorX, scissorY, scissorWidth, scissorHeight);
        try
        {
            blurShader.render(mc.getFramebuffer(),
                    net.minecraft.client.util.memory.ObjectAllocator.TRIVIAL);
        }
        finally
        {
            RenderSystem.disableScissorForRenderTypeDraws();
        }
    }

    public static float[] getOnScreen2DHitBox(Entity e, int width, int height)
    {
        float x = -1;
        float y = -1;
        float w = width + 1;
        float h = height + 1;

        final Vec3d pos = Interpolation.interpolateEntity(e);
        Box bb = e.getBoundingBox();

        if (e instanceof EndCrystalEntity)
        {
            bb = new Box(bb.minX + 0.3f, bb.minY + 0.2f,
                    bb.minZ + 0.3f, bb.maxX - 0.3f, bb.maxY, bb.maxZ - 0.3f);
        }

        if (e instanceof ItemEntity)
        {
            bb = new Box(bb.minX, bb.minY + 0.7f, bb.minZ,
                    bb.maxX, bb.maxY, bb.maxZ);
        }

        bb = bb.expand(0.15f, 0.1f, 0.15f);
        float entityWidth = e.getWidth();

        final Vec3d[] corners = {
                new Vec3d(bb.minX - bb.maxX + entityWidth / 2, 0,
                        bb.minZ - bb.maxZ + entityWidth / 2),
                new Vec3d(bb.maxX - bb.minX - entityWidth / 2, 0,
                        bb.minZ - bb.maxZ + entityWidth / 2),
                new Vec3d(bb.minX - bb.maxX + entityWidth / 2, 0,
                        bb.maxZ - bb.minZ - entityWidth / 2),
                new Vec3d(bb.maxX - bb.minX - entityWidth / 2, 0,
                        bb.maxZ - bb.minZ - entityWidth / 2),

                new Vec3d(bb.minX - bb.maxX + entityWidth / 2,
                        bb.maxY - bb.minY,
                        bb.minZ - bb.maxZ + entityWidth / 2),
                new Vec3d(bb.maxX - bb.minX - entityWidth / 2,
                        bb.maxY - bb.minY,
                        bb.minZ - bb.maxZ + entityWidth / 2),
                new Vec3d(bb.minX - bb.maxX + entityWidth / 2,
                        bb.maxY - bb.minY,
                        bb.maxZ - bb.minZ - entityWidth / 2),
                new Vec3d(bb.maxX - bb.minX - entityWidth / 2,
                        bb.maxY - bb.minY,
                        bb.maxZ - bb.minZ - entityWidth / 2)
        };

        for (Vec3d vec : corners)
        {
            GLUProjection.Projection projection =
                    GLUProjection.getInstance().project(
                            pos.x + vec.x, pos.y + vec.y, pos.z + vec.z,
                            GLUProjection.ClampMode.ORTHOGONAL, true);
            x = Math.max(x, (float) projection.getX());
            y = Math.max(y, (float) projection.getY());
            w = Math.min(w, (float) projection.getX());
            h = Math.min(h, (float) projection.getY());
        }

        if (x != -1 && y != -1 && w != width + 1 && h != height + 1)
        {
            return new float[]{x, y, w, h};
        }
        return null;
    }

    public static float[] getHitBoxCenter(Entity entity, int width, int height)
    {
        float[] hitbox = getOnScreen2DHitBox(entity, width, height);
        if (hitbox != null)
        {
            float midX = hitbox[2] + (hitbox[0] - hitbox[2]) / 2;
            float midY = hitbox[3] + (hitbox[1] - hitbox[3]) / 2;
            return new float[]{midX, midY};
        }
        return null;
    }

    public static void drawOutlineRect(float x, float y, float w, float h,
                                       float lineWidth, int c)
    {
        drawRect(x, y, x - lineWidth, h, c);
        drawRect(w + lineWidth, y, w, h, c);
        drawRect(x, y, w, y - lineWidth, c);
        drawRect(x, h + lineWidth, w, h, c);
    }

    public static void drawPlayerFace(PlayerListEntry info,
                                      int x, int y,
                                      int width, int height)
    {
        if (info == null || info.getSkinTextures() == null)
        {
            return;
        }
        Identifier skin = info.getSkinTextures().body().texturePath();
        RenderAdapter.drawTexture(skin, x, y, 8.0F, 8.0F,
                width, height, 64, 64);
        if (info.shouldShowHat())
        {
            RenderAdapter.drawTexture(skin, x, y, 40.0F, 8.0F,
                    8, 8, 64, 64);
        }
    }

    public static void drawFramebuffer(TextureFramebuffer framebuffer,
                                       int width, int height, boolean blend)
    {
        if (framebuffer == null)
        {
            return;
        }
        RenderAdapter.drawTextureView(framebuffer.getColorAttachmentView(),
                0, 0, width, height);
    }

    public static void drawFramebuffer(net.minecraft.client.gl.Framebuffer framebuffer,
                                       int width, int height, boolean blend)
    {
        Window window = RenderAdapter.window();
        if (framebuffer == null || window == null || width <= 0 || height <= 0)
        {
            return;
        }
        int scale = window.getScaleFactor();
        RenderSystem.enableScissorForRenderTypeDraws(0, 0,
                Math.max(0, width * scale), Math.max(0, height * scale));
        try
        {
            framebuffer.blitToScreen();
        }
        finally
        {
            RenderSystem.disableScissorForRenderTypeDraws();
        }
    }

    private static PostEffectPipeline parsePipeline(float radius,
                                                    float dirX,
                                                    float dirY)
    {
        String swap = BLUR_TARGET.toString();
        String main = PostEffectProcessor.MAIN.toString();
        String json = "{\"targets\":{\"" + swap + "\":{}},\"passes\":["
                + pass(main, swap, dirX, dirY, radius)
                + "," + pass(swap, main, dirY, dirX, radius) + "]}";
        return PostEffectPipeline.CODEC
                .parse(JsonOps.INSTANCE, JsonParser.parseString(json))
                .getOrThrow();
    }

    private static String pass(String input, String output,
                               float dirX, float dirY, float radius)
    {
        return "{\"vertex_shader\":\"minecraft:core/screenquad\","
                + "\"fragment_shader\":\"minecraft:post/box_blur\","
                + "\"inputs\":[{\"sampler_name\":\"In\",\"target\":\""
                + input + "\",\"bilinear\":true}],"
                + "\"output\":\"" + output + "\","
                + "\"uniforms\":{\"BlurConfig\":["
                + "{\"name\":\"BlurDir\",\"type\":\"vec2\",\"value\":["
                + format(dirX) + "," + format(dirY) + "]},"
                + "{\"name\":\"Radius\",\"type\":\"float\",\"value\":"
                + format(radius) + "}]}}";
    }

    private static String format(float value)
    {
        return String.format(Locale.ROOT, "%s", Float.toString(value));
    }

    private static int interpolateColor(int start, int end, float progress)
    {
        Color from = new Color(start, true);
        Color to = new Color(end, true);
        int red = Math.round(from.getRed() + (to.getRed() - from.getRed()) * progress);
        int green = Math.round(from.getGreen() + (to.getGreen() - from.getGreen()) * progress);
        int blue = Math.round(from.getBlue() + (to.getBlue() - from.getBlue()) * progress);
        int alpha = Math.round(from.getAlpha() + (to.getAlpha() - from.getAlpha()) * progress);
        return new Color(red, green, blue, alpha).getRGB();
    }

    private static void closeBlur()
    {
        if (blurShader != null)
        {
            blurShader.close();
            blurShader = null;
        }
        if (blurProjection != null)
        {
            blurProjection.close();
            blurProjection = null;
        }
    }
}

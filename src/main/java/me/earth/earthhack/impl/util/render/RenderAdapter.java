package me.earth.earthhack.impl.util.render;

import me.earth.earthhack.api.event.bus.EventListener;
import me.earth.earthhack.api.event.bus.instance.Bus;
import me.earth.earthhack.impl.event.events.render.Render2DEvent;
import me.earth.earthhack.impl.event.events.render.Render3DEvent;
import me.earth.earthhack.impl.util.render.TextureLoader;
import com.mojang.blaze3d.textures.GpuTextureView;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.util.Identifier;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.Window;
import net.minecraft.client.util.math.MatrixStack;

/**
 * Shared bridge between the archived render helpers and the Fabric 1.21.11
 * render context. The event layer only carries the contexts; this class keeps
 * the currently active contexts and emits vertices in the format expected by
 * {@link RenderLayers#lines()}, {@link RenderLayers#linesTranslucent()} and
 * {@link RenderLayers#debugFilledBox()}.
 */
public final class RenderAdapter
{
    private static final int BIND_PRIORITY = 10000;
    private static final int UNBIND_PRIORITY = -10000;

    private static final Identifier TEXTURE_VIEW =
            Identifier.of("earthhack", "render_adapter_texture_view");
    private static final ViewTexture VIEW_TEXTURE = new ViewTexture();
    private static boolean viewRegistered;

    private static final ThreadLocal<Render3DEvent> WORLD = new ThreadLocal<>();
    private static final ThreadLocal<Render2DEvent> GUI = new ThreadLocal<>();

    private static int color = 0xFFFFFFFF;
    private static float lineWidth = 1.0F;

    static
    {
        Bus.EVENT_BUS.register(new EventListener<Render3DEvent>(
                Render3DEvent.class, BIND_PRIORITY)
        {
            @Override
            public void invoke(Render3DEvent event)
            {
                bind(event);
            }
        });
        Bus.EVENT_BUS.register(new EventListener<Render3DEvent>(
                Render3DEvent.class, UNBIND_PRIORITY)
        {
            @Override
            public void invoke(Render3DEvent event)
            {
                unbindWorld();
            }
        });
        Bus.EVENT_BUS.register(new EventListener<Render2DEvent>(
                Render2DEvent.class, BIND_PRIORITY)
        {
            @Override
            public void invoke(Render2DEvent event)
            {
                bind(event);
            }
        });
        Bus.EVENT_BUS.register(new EventListener<Render2DEvent>(
                Render2DEvent.class, UNBIND_PRIORITY)
        {
            @Override
            public void invoke(Render2DEvent event)
            {
                unbindGui();
            }
        });
    }

    private RenderAdapter() { }

    public static void bind(Render3DEvent event)
    {
        WORLD.set(event);
    }

    public static void bind(Render2DEvent event)
    {
        GUI.set(event);
    }

    public static void bindWorld(Render3DEvent event)
    {
        bind(event);
    }

    public static void bindGui(Render2DEvent event)
    {
        bind(event);
    }

    public static void unbindWorld()
    {
        WORLD.remove();
    }

    public static void unbindGui()
    {
        GUI.remove();
    }

    public static Render3DEvent worldEvent()
    {
        return WORLD.get();
    }

    public static Render2DEvent guiEvent()
    {
        return GUI.get();
    }

    public static WorldRenderContext worldContext()
    {
        Render3DEvent event = worldEvent();
        return event == null ? null : event.context();
    }

    public static MatrixStack matrices()
    {
        Render3DEvent event = worldEvent();
        return event == null ? null : event.matrices();
    }

    public static MatrixStack.Entry matrixEntry()
    {
        MatrixStack stack = matrices();
        return stack == null ? null : stack.peek();
    }

    public static VertexConsumerProvider consumers()
    {
        Render3DEvent event = worldEvent();
        return event == null ? null : event.consumers();
    }

    public static Camera camera()
    {
        Render3DEvent event = worldEvent();
        return event == null ? null : event.camera();
    }

    public static float partialTicks()
    {
        Render3DEvent event = worldEvent();
        return event == null ? 0.0F : event.partialTicks();
    }

    public static DrawContext context()
    {
        Render2DEvent event = guiEvent();
        return event == null ? null : event.context();
    }

    public static TextRenderer textRenderer()
    {
        Render2DEvent event = guiEvent();
        return event == null ? null : event.textRenderer();
    }

    public static Window window()
    {
        Render2DEvent event = guiEvent();
        return event == null ? null : event.window();
    }

    public static float guiPartialTicks()
    {
        Render2DEvent event = guiEvent();
        return event == null ? 0.0F : event.partialTicks();
    }

    public static int scaledWidth()
    {
        Window window = window();
        if (window != null)
        {
            return window.getScaledWidth();
        }
        DrawContext context = context();
        return context == null ? MinecraftClient.getInstance().getWindow().getScaledWidth()
                : context.getScaledWindowWidth();
    }

    public static int scaledHeight()
    {
        Window window = window();
        if (window != null)
        {
            return window.getScaledHeight();
        }
        DrawContext context = context();
        return context == null ? MinecraftClient.getInstance().getWindow().getScaledHeight()
                : context.getScaledWindowHeight();
    }

    public static double renderPosX()
    {
        Camera camera = camera();
        return camera == null ? 0.0 : camera.getCameraPos().x;
    }

    public static double renderPosY()
    {
        Camera camera = camera();
        return camera == null ? 0.0 : camera.getCameraPos().y;
    }

    public static double renderPosZ()
    {
        Camera camera = camera();
        return camera == null ? 0.0 : camera.getCameraPos().z;
    }

    public static int color()
    {
        return color;
    }

    public static void color(int color)
    {
        RenderAdapter.color = color;
    }

    public static float lineWidth()
    {
        return lineWidth;
    }

    public static void lineWidth(float lineWidth)
    {
        RenderAdapter.lineWidth = lineWidth;
    }

    public static VertexConsumer lines(float width, boolean translucent)
    {
        VertexConsumerProvider consumers = consumers();
        if (consumers == null)
        {
            return null;
        }
        return consumers.getBuffer(translucent
                ? RenderLayers.linesTranslucent()
                : RenderLayers.lines());
    }

    public static VertexConsumer filled()
    {
        VertexConsumerProvider consumers = consumers();
        if (consumers == null)
        {
            return null;
        }
        return consumers.getBuffer(RenderLayers.debugFilledBox());
    }

    public static void line(VertexConsumer consumer,
                            MatrixStack.Entry entry,
                            double x1, double y1, double z1,
                            double x2, double y2, double z2,
                            int color, float width)
    {
        lineVertex(consumer, entry, x1, y1, z1, color, width);
        lineVertex(consumer, entry, x2, y2, z2, color, width);
    }

    public static void lineVertex(VertexConsumer consumer,
                                  MatrixStack.Entry entry,
                                  double x, double y, double z,
                                  int color, float width)
    {
        consumer.vertex(entry, (float) x, (float) y, (float) z)
                .color(color)
                .normal(0.0F, 1.0F, 0.0F)
                .lineWidth(width);
    }

    public static void quad(VertexConsumer consumer,
                            MatrixStack.Entry entry,
                            double x1, double y1, double z1,
                            double x2, double y2, double z2,
                            double x3, double y3, double z3,
                            double x4, double y4, double z4,
                            int color)
    {
        quadVertex(consumer, entry, x1, y1, z1, color);
        quadVertex(consumer, entry, x2, y2, z2, color);
        quadVertex(consumer, entry, x3, y3, z3, color);
        quadVertex(consumer, entry, x4, y4, z4, color);
    }

    public static void quadVertex(VertexConsumer consumer,
                                  MatrixStack.Entry entry,
                                  double x, double y, double z,
                                  int color)
    {
        consumer.vertex(entry, (float) x, (float) y, (float) z).color(color);
    }

    public static void boxLines(VertexConsumer consumer,
                                MatrixStack.Entry entry,
                                double minX, double minY, double minZ,
                                double maxX, double maxY, double maxZ,
                                int color, float width)
    {
        line(consumer, entry, minX, minY, minZ, maxX, minY, minZ, color, width);
        line(consumer, entry, maxX, minY, minZ, maxX, minY, maxZ, color, width);
        line(consumer, entry, maxX, minY, maxZ, minX, minY, maxZ, color, width);
        line(consumer, entry, minX, minY, maxZ, minX, minY, minZ, color, width);

        line(consumer, entry, minX, minY, minZ, minX, maxY, minZ, color, width);
        line(consumer, entry, maxX, minY, minZ, maxX, maxY, minZ, color, width);
        line(consumer, entry, maxX, minY, maxZ, maxX, maxY, maxZ, color, width);
        line(consumer, entry, minX, minY, maxZ, minX, maxY, maxZ, color, width);

        line(consumer, entry, minX, maxY, minZ, maxX, maxY, minZ, color, width);
        line(consumer, entry, maxX, maxY, minZ, maxX, maxY, maxZ, color, width);
        line(consumer, entry, maxX, maxY, maxZ, minX, maxY, maxZ, color, width);
        line(consumer, entry, minX, maxY, maxZ, minX, maxY, minZ, color, width);
    }

    public static void boxQuads(VertexConsumer consumer,
                                MatrixStack.Entry entry,
                                double minX, double minY, double minZ,
                                double maxX, double maxY, double maxZ,
                                int color)
    {
        quad(consumer, entry, minX, minY, minZ, maxX, minY, minZ,
                maxX, minY, maxZ, minX, minY, maxZ, color);
        quad(consumer, entry, minX, maxY, minZ, minX, maxY, maxZ,
                maxX, maxY, maxZ, maxX, maxY, minZ, color);
        quad(consumer, entry, minX, minY, minZ, minX, maxY, minZ,
                maxX, maxY, minZ, maxX, minY, minZ, color);
        quad(consumer, entry, maxX, minY, minZ, maxX, maxY, minZ,
                maxX, maxY, maxZ, maxX, minY, maxZ, color);
        quad(consumer, entry, minX, minY, maxZ, maxX, minY, maxZ,
                maxX, maxY, maxZ, minX, maxY, maxZ, color);
        quad(consumer, entry, minX, minY, minZ, minX, minY, maxZ,
                minX, maxY, maxZ, minX, maxY, minZ, color);
    }

    public static void fill(int x1, int y1, int x2, int y2, int color)
    {
        DrawContext context = context();
        if (context == null)
        {
            return;
        }
        context.fill(Math.min(x1, x2), Math.min(y1, y2),
                Math.max(x1, x2), Math.max(y1, y2), color);
    }

    public static void fill(float x1, float y1, float x2, float y2, int color)
    {
        fill(Math.round(x1), Math.round(y1), Math.round(x2), Math.round(y2), color);
    }

    public static void gradient(int x1, int y1, int x2, int y2,
                                int startColor, int endColor)
    {
        DrawContext context = context();
        if (context == null)
        {
            return;
        }
        context.fillGradient(Math.min(x1, x2), Math.min(y1, y2),
                Math.max(x1, x2), Math.max(y1, y2), startColor, endColor);
    }

    public static void gradient(float x1, float y1, float x2, float y2,
                                int startColor, int endColor)
    {
        gradient(Math.round(x1), Math.round(y1), Math.round(x2), Math.round(y2),
                startColor, endColor);
    }

    public static void drawTexture(Identifier texture,
                                   int x, int y,
                                   float u, float v,
                                   int width, int height,
                                   int textureWidth, int textureHeight)
    {
        drawTexture(context(), texture, x, y, u, v,
                width, height, textureWidth, textureHeight, 0xFFFFFFFF);
    }

    /** Explicit context + tint overload for screen-owned rendering. */
    public static void drawTexture(DrawContext context, Identifier texture,
                                   int x, int y,
                                   float u, float v,
                                   int width, int height,
                                   int textureWidth, int textureHeight,
                                   int color)
    {
        if (context == null)
        {
            return;
        }
        context.drawTexture(RenderPipelines.GUI_TEXTURED, texture,
                x, y, u, v, width, height, textureWidth, textureHeight, color);
    }

    /**
     * Draws a backend texture view with DrawContext. The view is wrapped in an
     * AbstractTexture registered once with the texture manager; no legacy GL
     * texture binding is involved.
     */
    public static void drawTextureView(GpuTextureView textureView,
                                       int x, int y,
                                       int width, int height)
    {
        DrawContext context = context();
        if (context == null || textureView == null)
        {
            return;
        }
        if (!viewRegistered)
        {
            MinecraftClient.getInstance().getTextureManager()
                    .registerTexture(TEXTURE_VIEW, VIEW_TEXTURE);
            viewRegistered = true;
        }
        VIEW_TEXTURE.set(textureView);
        context.drawTexture(RenderPipelines.GUI_TEXTURED, TEXTURE_VIEW,
                x, y, 0.0F, 0.0F, width, height, width, height);
    }

    public static VertexConsumer entity(Identifier texture)
    {
        // RenderLayers resolves the texture view when this batch is submitted.
        TextureLoader.ensure(texture);
        return consumers().getBuffer(RenderLayers.entityCutoutNoCull(texture));
    }

    public static void guiLine(float x1, float y1, float x2, float y2,
                               int color, float width)
    {
        DrawContext context = context();
        if (context == null)
        {
            return;
        }
        float dx = x2 - x1;
        float dy = y2 - y1;
        float length = (float) Math.sqrt(dx * dx + dy * dy);
        if (length <= 0.001F)
        {
            fill((int) x1, (int) y1, (int) x1 + 1, (int) y1 + 1, color);
            return;
        }
        int steps = Math.max(1, (int) Math.ceil(length / Math.max(0.5F, width)));
        float half = Math.max(0.5F, width) / 2.0F;
        for (int i = 0; i <= steps; i++)
        {
            float t = (float) i / steps;
            int px = Math.round(x1 + dx * t);
            int py = Math.round(y1 + dy * t);
            context.fill((int) (px - half), (int) (py - half),
                    (int) (px + half + 0.5F), (int) (py + half + 0.5F), color);
        }
    }

    public static void text(String text, float x, float y, int color,
                            boolean shadow)
    {
        DrawContext context = context();
        TextRenderer renderer = textRenderer();
        if (context == null || renderer == null)
        {
            return;
        }
        if (shadow)
        {
            context.drawTextWithShadow(renderer, text, Math.round(x), Math.round(y), color);
        }
        else
        {
            context.drawText(renderer, text, Math.round(x), Math.round(y), color, false);
        }
    }

    /**
     * Texture that exposes a backend view to DrawContext without owning it.
     */
    private static final class ViewTexture extends AbstractTexture
    {
        private void set(GpuTextureView textureView)
        {
            this.glTextureView = textureView;
        }
    }
}

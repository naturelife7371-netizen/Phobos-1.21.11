package me.earth.earthhack.client.gui.legacy;

import me.earth.earthhack.impl.managers.Managers;
import me.earth.earthhack.impl.util.render.RenderAdapter;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;

/**
 * 1.21.11 replacement for the archived Render2DUtil calls used by the ClickGUI.
 * Only the primitives the GUI needs are ported; the maths and colours are the
 * ones used by the 1.12.2 client.
 */
public final class LegacyRender2D {
    private static final Identifier LEFT_EAR =
            Identifier.of("earthhack", "textures/gui/left_ear.png");
    private static final Identifier RIGHT_EAR =
            Identifier.of("earthhack", "textures/gui/right_ear.png");

    private LegacyRender2D() { }

    public static boolean mouseWithinBounds(double mouseX, double mouseY,
                                             float x, float y, float width, float height) {
        return mouseX >= x && mouseX <= x + width
                && mouseY >= y && mouseY <= y + height;
    }

    public static int clampInt(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    public static float clampFloat(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }

    public static void rect(DrawContext context, float startX, float startY,
                            float endX, float endY, int color) {
        if (context == null || endX <= startX || endY <= startY) {
            return;
        }
        int x1 = Math.round(startX);
        int y1 = Math.round(startY);
        // The archive drew 0.5F borders with floating point quads. Rounding
        // both ends would erase them, so every non-empty span keeps 1 pixel.
        int x2 = Math.max(x1 + 1, Math.round(endX));
        int y2 = Math.max(y1 + 1, Math.round(endY));
        context.fill(x1, y1, x2, y2, color);
    }

    /** Archive ModulesFrame/DescriptionFrame cat ears, tinted by the GUI colour. */
    public static void catEars(DrawContext context, float x, float y, float width) {
        if (context == null || !LegacyClickGuiConfig.catEars()) {
            return;
        }
        int color = 0xFF000000 | (LegacyClickGuiConfig.accent() & 0xFFFFFF);
        RenderAdapter.drawTexture(context, LEFT_EAR,
                Math.round(x) - 8, Math.round(y) - 8,
                0F, 0F, 20, 20, 20, 20, color);
        RenderAdapter.drawTexture(context, RIGHT_EAR,
                Math.round(x + width) - 12, Math.round(y) - 8,
                0F, 0F, 20, 20, 20, 20, color);
    }

    public static void borderedRect(DrawContext context, float x, float y,
                                    float x2, float y2, float lineSize,
                                    int color, int borderColor) {
        rect(context, x, y, x2, y2, color);
        rect(context, x, y, x + lineSize, y2, borderColor);
        rect(context, x2 - lineSize, y, x2, y2, borderColor);
        rect(context, x, y2 - lineSize, x2, y2, borderColor);
        rect(context, x, y, x2, y + lineSize, borderColor);
    }

    public static void gradientRect(DrawContext context, float left, float top,
                                    float right, float bottom, boolean sideways,
                                    int startColor, int endColor) {
        if (context == null || right <= left || bottom <= top) {
            return;
        }
        if (!sideways) {
            context.fillGradient(Math.round(left), Math.round(top),
                    Math.round(right), Math.round(bottom), startColor, endColor);
            return;
        }
        int width = Math.max(1, Math.round(right - left));
        for (int i = 0; i < width; i++) {
            float factor = (float) i / width;
            int color = blend(startColor, endColor, factor);
            float x0 = left + i;
            context.fill(Math.round(x0), Math.round(top),
                    Math.round(x0 + 1), Math.round(bottom), color);
        }
    }

    public static int blend(int from, int to, float factor) {
        int a = channel(from >>> 24, to >>> 24, factor);
        int r = channel(from >>> 16 & 0xFF, to >>> 16 & 0xFF, factor);
        int g = channel(from >>> 8 & 0xFF, to >>> 8 & 0xFF, factor);
        int b = channel(from & 0xFF, to & 0xFF, factor);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    private static int channel(int from, int to, float factor) {
        return clampInt(Math.round(from + (to - from) * factor), 0, 255);
    }

    /** Java's Color.brighter(), kept for the ClickGUI accent rectangles. */
    public static int brighter(int argb) {
        int r = argb >>> 16 & 0xFF;
        int g = argb >>> 8 & 0xFF;
        int b = argb & 0xFF;
        int a = argb >>> 24;
        r = Math.min(255, Math.round(r * 1.2F));
        g = Math.min(255, Math.round(g * 1.2F));
        b = Math.min(255, Math.round(b * 1.2F));
        if (r == 0 && g == 0 && b == 0) {
            r = 50;
            g = 50;
            b = 50;
        }
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    public static int darker(int argb, int times) {
        int r = argb >>> 16 & 0xFF;
        int g = argb >>> 8 & 0xFF;
        int b = argb & 0xFF;
        int a = argb >>> 24;
        float factor = 1.0F;
        for (int i = 0; i < Math.max(1, times); i++) {
            factor *= 0.7F;
        }
        return (a << 24)
                | (Math.round(r * factor) << 16)
                | (Math.round(g * factor) << 8)
                | Math.round(b * factor);
    }

    /** GL line based check mark from the archive, drawn with screen-space rectangles. */
    public static void checkMark(DrawContext context, float x, float y,
                                 int width, int color) {
        if (context == null) {
            return;
        }
        float[] xs = {x + width - 6.25F, x + width - 11.5F, x + width - 13.75F};
        float[] ys = {y + 2.75F, y + 10.25F, y + 7.75F};
        line(context, xs[0], ys[0], xs[1], ys[1], 3F, 0xFF000000);
        line(context, xs[1], ys[1], xs[2], ys[2], 3F, 0xFF000000);
        line(context, xs[0] - 0.25F, ys[0] + 0.25F, xs[1], ys[1] - 0.25F, 1.5F, color);
        line(context, xs[1], ys[1] - 0.25F, xs[2] - 0.25F, ys[2] + 0.25F, 1.5F, color);
    }

    private static void line(DrawContext context, float x0, float y0,
                             float x1, float y1, float thickness, int color) {
        int steps = Math.max(1, Math.round(Math.max(Math.abs(x1 - x0), Math.abs(y1 - y0))));
        int half = Math.max(1, Math.round(thickness / 2F));
        for (int i = 0; i <= steps; i++) {
            float factor = (float) i / steps;
            float px = x0 + (x1 - x0) * factor;
            float py = y0 + (y1 - y0) * factor;
            rect(context, px - half, py - half, px + half, py + half, color);
        }
    }

    public static void checkeredBackground(DrawContext context,
                                            float x, float y, float x2, float y2) {
        rect(context, x, y, x2, y2, 0xFFFFFFFF);
        boolean offset = false;
        for (float row = y; row < y2; row++) {
            offset = !offset;
            for (float column = x + (offset ? 1 : 0); column < x2; column += 2) {
                if (column > x2 - 1) {
                    continue;
                }
                rect(context, column, row, column + 1, row + 1, 0xFF808080);
            }
        }
    }

    public static void text(DrawContext context, TextRenderer renderer,
                            String value, float x, float y, int color) {
        if (context == null || value == null) {
            return;
        }
        // The archive used Managers.TEXT everywhere, so the custom font and
        // its metrics are preserved instead of the vanilla TextRenderer.
        Managers.TEXT.drawStringWithShadow(context, value, x, y, color);
    }

    public static int textWidth(TextRenderer renderer, String value) {
        return value == null ? 0 : Managers.TEXT.getStringWidth(value);
    }

    public static int textHeight(TextRenderer renderer) {
        return Managers.TEXT.getStringHeightI();
    }
}

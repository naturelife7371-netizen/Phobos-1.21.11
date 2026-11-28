package me.earth.earthhack.impl.managers.render;

import me.earth.earthhack.api.cache.ModuleCache;
import me.earth.earthhack.api.util.interfaces.Globals;
import me.earth.earthhack.impl.gui.font.CustomFontRenderer;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.client.customfont.FontMod;
import me.earth.earthhack.impl.util.render.RenderAdapter;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.render.state.GuiRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Style;
import net.minecraft.text.StringVisitable;

import java.awt.Font;
import java.util.List;
import java.util.stream.Collectors;

@SuppressWarnings({"UnusedReturnValue", "unused"})
public class TextRenderer implements Globals
{
    private final ModuleCache<FontMod> fontMod =
            Caches.getModule(FontMod.class);

    private CustomFontRenderer renderer =
            new CustomFontRenderer(new Font("Arial", Font.PLAIN, 17), true, true);

    private DrawContext fallback;

    /**
     * 1.21.11 text drawing goes through DrawContext instead of the global
     * GlStateManager/FontRenderer state used by the archived release.
     */
    private DrawContext context()
    {
        if (RenderAdapter.guiEvent() != null)
        {
            DrawContext context = RenderAdapter.context();
            if (context != null)
            {
                return context;
            }
        }

        if (fallback == null)
        {
            fallback = new DrawContext(mc, new GuiRenderState(),
                    mc.getWindow().getScaledWidth(),
                    mc.getWindow().getScaledHeight());
        }
        return fallback;
    }

    public float drawStringWithShadow(String text, float x, float y, int color)
    {
        return drawStringWithShadow(context(), text, x, y, color);
    }

    /** Draws into a screen-owned DrawContext, keeping the custom font path. */
    public float drawStringWithShadow(DrawContext context, String text,
                                      float x, float y, int color)
    {
        if (fontMod.isEnabled())
        {
            return renderer.drawStringWithShadow(context, text, x, y, color);
        }

        context.drawTextWithShadow(mc.textRenderer, text,
                Math.round(x), Math.round(y), color);
        return mc.textRenderer.getWidth(text);
    }

    public float drawString(String text, float x, float y, int color)
    {
        return drawString(text, x, y, color, false);
    }

    public float drawString(String text,
                            float x,
                            float y,
                            int color,
                            boolean dropShadow)
    {
        if (fontMod.isEnabled())
        {
            if (dropShadow)
            {
                return renderer.drawStringWithShadow(context(), text, x, y, color);
            }
            return renderer.drawString(context(), text, x, y, color);
        }

        context().drawText(mc.textRenderer, text, (int) x, (int) y,
                color, dropShadow);
        return mc.textRenderer.getWidth(text);
    }

    public void drawStringScaled(String text, float x, float y, int color,
                                 boolean dropShadow, float scale)
    {
        if (RenderAdapter.worldEvent() != null)
        {
            MatrixStack matrices = RenderAdapter.matrices();
            matrices.push();
            matrices.scale(scale, scale, scale);
            try
            {
                drawString(text, x / scale, y / scale, color, dropShadow);
            }
            finally
            {
                matrices.pop();
            }
            return;
        }

        var matrices = context().getMatrices();
        matrices.pushMatrix();
        matrices.scale(scale, scale);
        try
        {
            drawString(text, x / scale, y / scale, color, dropShadow);
        }
        finally
        {
            matrices.popMatrix();
        }
    }

    public int getStringWidth(String text)
    {
        if (fontMod.isEnabled())
        {
            return renderer.getStringWidth(text);
        }
        return mc.textRenderer.getWidth(text);
    }

    public float getStringWidthScaled(String text, float scale)
    {
        if (fontMod.isEnabled())
        {
            return renderer.getStringWidth(text) * scale;
        }
        return mc.textRenderer.getWidth(text) * scale;
    }

    public int getStringHeightI()
    {
        if (fontMod.isEnabled())
        {
            return renderer.getHeight();
        }
        return mc.textRenderer.fontHeight;
    }

    // this is here to not break compatibility with plugins that still use it
    public float getStringHeight()
    {
        if (fontMod.isEnabled())
        {
            return renderer.getHeight();
        }
        return mc.textRenderer.fontHeight;
    }

    public float getStringHeightI(float scale)
    {
        if (fontMod.isEnabled())
        {
            return renderer.getHeight() * scale;
        }
        return mc.textRenderer.fontHeight * scale;
    }

    public void setFontRenderer(Font font, boolean antiAlias, boolean metrics)
    {
        renderer = new CustomFontRenderer(font, antiAlias, metrics);
    }

    public List<String> listFormattedStringToWidth(String str, int wrapWidth)
    {
        if (fontMod.isEnabled())
        {
            return renderer.wrapWords(str, wrapWidth);
        }

        return mc.textRenderer.getTextHandler()
                .wrapLines(str, wrapWidth, Style.EMPTY).stream()
                .map(StringVisitable::getString)
                .collect(Collectors.toList());
    }

}

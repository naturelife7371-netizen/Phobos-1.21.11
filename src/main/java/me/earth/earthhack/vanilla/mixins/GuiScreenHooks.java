package me.earth.earthhack.vanilla.mixins;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.tooltip.TooltipComponent;

/**
 * Shared tooltip capture state for the HandledScreen and DrawContext mixins.
 * Mixin rejects non-private static methods declared directly in a mixin, so the
 * common helper lives outside the mixin classes.
 */
public final class GuiScreenHooks
{
    public static int toolTipX;
    public static int toolTipY;
    public static boolean capturingToolTip;

    private GuiScreenHooks()
    {
    }

    public static void drawHoveringText(TooltipComponent component,
                                        DrawContext context,
                                        TextRenderer textRenderer,
                                        int x,
                                        int y)
    {
        if (capturingToolTip && toolTipY == -1)
        {
            toolTipY = y + 1;
            toolTipX = x;
        }

        component.drawText(context, textRenderer, x, y);
    }
}

package me.earth.earthhack.vanilla;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.tooltip.TooltipComponent;

/**
 * Shared tooltip capture state for the HandledScreen and DrawContext mixins.
 * Lives outside the declared mixin package because Mixin forbids direct
 * references to classes inside a configured mixin package.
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

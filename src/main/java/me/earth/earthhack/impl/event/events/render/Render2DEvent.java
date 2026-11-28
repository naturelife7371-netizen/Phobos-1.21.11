package me.earth.earthhack.impl.event.events.render;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.Window;

public class Render2DEvent
{
    private final DrawContext context;
    private final TextRenderer textRenderer;
    private final Window window;
    private final float partialTicks;

    public Render2DEvent(DrawContext context, TextRenderer textRenderer, Window window, float partialTicks)
    {
        this.context = context;
        this.textRenderer = textRenderer;
        this.window = window;
        this.partialTicks = partialTicks;
    }

    public DrawContext context()
    {
        return context;
    }

    public DrawContext getContext()
    {
        return context;
    }

    public TextRenderer textRenderer()
    {
        return textRenderer;
    }

    public TextRenderer getTextRenderer()
    {
        return textRenderer;
    }

    public Window window()
    {
        return window;
    }

    public Window getWindow()
    {
        return window;
    }

    public float partialTicks()
    {
        return partialTicks;
    }

    public float getPartialTicks()
    {
        return partialTicks;
    }

    public Window getResolution()
    {
        return MinecraftClient.getInstance().getWindow();
    }

}

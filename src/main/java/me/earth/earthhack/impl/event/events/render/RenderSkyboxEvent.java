package me.earth.earthhack.impl.event.events.render;

import net.fabricmc.fabric.api.client.rendering.v1.world.WorldTerrainRenderContext;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.WorldRenderer;

/**
 * Fired just before terrain is drawn, while the vanilla sky has already been
 * recorded. Modules may shade the sky here without painting over the world.
 */
public class RenderSkyboxEvent
{
    private final WorldTerrainRenderContext context;
    private final float partialTicks;

    public RenderSkyboxEvent(WorldTerrainRenderContext context,
                             float partialTicks)
    {
        this.context = context;
        this.partialTicks = partialTicks;
    }

    public WorldTerrainRenderContext context()
    {
        return context;
    }

    public GameRenderer gameRenderer()
    {
        return context.gameRenderer();
    }

    public WorldRenderer worldRenderer()
    {
        return context.worldRenderer();
    }

    public Camera camera()
    {
        return context.gameRenderer().getCamera();
    }

    public float partialTicks()
    {
        return partialTicks;
    }
}

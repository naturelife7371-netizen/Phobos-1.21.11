package me.earth.earthhack.impl.event.events.render;

import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;

public class Render3DEvent
{
    private final WorldRenderContext context;
    private final float partialTicks;

    public Render3DEvent(WorldRenderContext context)
    {
        this(context, context.gameRenderer().getCamera().getLastTickProgress());
    }

    public Render3DEvent(WorldRenderContext context, float partialTicks)
    {
        this.context = context;
        this.partialTicks = partialTicks;
    }

    public WorldRenderContext context()
    {
        return context;
    }

    public WorldRenderContext getContext()
    {
        return context;
    }

    public MatrixStack matrices()
    {
        return context.matrices();
    }

    public MatrixStack getMatrices()
    {
        return matrices();
    }

    public VertexConsumerProvider consumers()
    {
        return context.consumers();
    }

    public VertexConsumerProvider getConsumers()
    {
        return consumers();
    }

    public Camera camera()
    {
        return context.gameRenderer().getCamera();
    }

    public Camera getCamera()
    {
        return camera();
    }

    public ClientWorld world()
    {
        return MinecraftClient.getInstance().world;
    }

    public ClientWorld getWorld()
    {
        return world();
    }

    public float partialTicks()
    {
        return partialTicks;
    }

    public float getPartialTicks()
    {
        return partialTicks;
    }

}

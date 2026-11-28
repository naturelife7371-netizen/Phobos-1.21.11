package me.earth.earthhack.impl.util.render.entity;

import me.earth.earthhack.impl.util.render.RenderAdapter;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;

// This allows us to save on memory when using modules that don't need to use
// normal or texture vertices like chams. The removed GL state calls are no
// longer required: the render event owns the MatrixStack and the active
// VertexConsumerProvider / pipeline.
//
// RenderLivingBase and LayerRenderer no longer exist in Yarn; the renderer is
// now a standalone hook driven by the render event instead of being registered
// with the vanilla entity renderer.
public class RenderPlayerCustom
{
    private IRenderable modelRenderer;
    private final List<Object> renderers = new ArrayList<>();

    protected RenderPlayerCustom(Object renderManager, CustomModelRenderer renderer)
    {
        // The render manager is supplied by the event layer in 1.21.11.
    }

    public void setModelRenderer(IRenderable modelRenderer)
    {
        this.modelRenderer = modelRenderer;
    }

    public void doRender(PlayerEntity entity, double x, double y, double z,
                         float entityYaw, float partialTicks)
    {
        MatrixStack matrices = RenderAdapter.worldEvent() == null
                ? null : RenderAdapter.matrices();
        if (matrices != null)
        {
            matrices.push();
        }
        try
        {
            if (modelRenderer != null)
            {
                modelRenderer.render(partialTicks);
            }
            for (Object renderer : renderers)
            {
                // Feature renderers are invoked by the event layer; the legacy
                // LayerRenderer#doRenderLayer entry point no longer exists.
            }
        }
        finally
        {
            if (matrices != null)
            {
                matrices.pop();
            }
        }
    }

    // Custom models in this compatibility renderer never bind a texture.
    protected Identifier getEntityTexture(PlayerEntity entity)
    {
        return null;
    }

    protected boolean setBrightness(PlayerEntity entitylivingbaseIn,
                                    float partialTicks,
                                    boolean combineTextures)
    {
        return false;
    }

    public void unsetBrightness() { }
}

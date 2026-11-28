package me.earth.earthhack.impl.util.render.entity;

import me.earth.earthhack.impl.util.render.TextureLoader;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.state.EntityRenderState;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public abstract class CustomModelBase extends EntityModel<EntityRenderState>
{
    private final List<CustomModelRenderer> customRenderers;

    public CustomModelBase(List<CustomModelRenderer> customRenderers)
    {
        super(new ModelPart(List.of(), Map.of()),
                id -> {
                    TextureLoader.ensure(id);
                    return RenderLayers.entityCutoutNoCull(id);
                });
        this.customRenderers = new ArrayList<>(customRenderers);
    }

    public List<CustomModelRenderer> getCustomRenderers()
    {
        return customRenderers;
    }

    public void renderCustom(float scale)
    {
        for (CustomModelRenderer renderer : customRenderers)
        {
            renderer.renderWithScale(scale);
        }
    }

}

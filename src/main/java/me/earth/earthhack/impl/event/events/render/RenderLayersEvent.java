package me.earth.earthhack.impl.event.events.render;

import me.earth.earthhack.api.event.events.Stage;
import me.earth.earthhack.api.event.events.StageEvent;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.entity.LivingEntity;

import java.util.List;

public class RenderLayersEvent extends StageEvent
{

    private final EntityRenderer<?, ?> render;
    private final LivingEntity entity;
    private final List<FeatureRenderer<?, ?>> layers;

    public RenderLayersEvent(EntityRenderer<?, ?> render,
                             LivingEntity entity,
                             List<FeatureRenderer<?, ?>> layers,
                             Stage stage)
    {
        super(stage);
        this.render = render;
        this.entity = entity;
        this.layers = layers;
    }

    public EntityRenderer<?, ?> getRender()
    {
        return render;
    }

    public LivingEntity getEntity()
    {
        return entity;
    }

    public List<FeatureRenderer<?, ?>> getLayers()
    {
        return layers;
    }
}

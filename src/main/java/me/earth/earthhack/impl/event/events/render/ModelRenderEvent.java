package me.earth.earthhack.impl.event.events.render;

import me.earth.earthhack.api.event.events.Event;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.entity.LivingEntity;

public class ModelRenderEvent extends Event
{
    private final LivingEntityRenderer<?, ?, ?> renderLiving;
    private final LivingEntity entity;
    private final EntityModel model;
    private final float limbSwing;
    private final float limbSwingAmount;
    private final float ageInTicks;
    private final float netHeadYaw;
    private final float headPitch;
    private final float scale;

    private ModelRenderEvent(LivingEntityRenderer<?, ?, ?> renderLiving,
                             LivingEntity entity,
                             EntityModel model, float limbSwing,
                             float limbSwingAmount, float ageInTicks,
                             float netHeadYaw, float headPitch, float scale)
    {
        this.renderLiving = renderLiving;
        this.entity       = entity;
        this.model        = model;
        this.limbSwing = limbSwing;
        this.limbSwingAmount = limbSwingAmount;
        this.ageInTicks = ageInTicks;
        this.netHeadYaw = netHeadYaw;
        this.headPitch = headPitch;
        this.scale = scale;
    }

    public LivingEntityRenderer<?, ?, ?> getRenderLiving()
    {
        return renderLiving;
    }

    public LivingEntity getEntity()
    {
        return entity;
    }

    public EntityModel getModel()
    {
        return model;
    }

    public float getLimbSwing()
    {
        return limbSwing;
    }

    public float getLimbSwingAmount()
    {
        return limbSwingAmount;
    }

    public float getAgeInTicks()
    {
        return ageInTicks;
    }

    public float getNetHeadYaw()
    {
        return netHeadYaw;
    }

    public float getHeadPitch()
    {
        return headPitch;
    }

    public float getScale()
    {
        return scale;
    }

    public static class Pre extends ModelRenderEvent
    {
        public Pre(LivingEntityRenderer<?, ?, ?> renderLiving,
                      LivingEntity entity,
                      EntityModel model,
                      float limbSwing,
                      float limbSwingAmount,
                      float ageInTicks,
                      float netHeadYaw,
                      float headPitch,
                      float scale)
        {
            super(renderLiving, entity, model, limbSwing, limbSwingAmount,
                  ageInTicks, netHeadYaw, headPitch, scale);
        }
    }

    public static class Post extends ModelRenderEvent
    {
        public Post(LivingEntityRenderer<?, ?, ?> renderLiving,
                   LivingEntity entity,
                   EntityModel model,
                   float limbSwing,
                   float limbSwingAmount,
                   float ageInTicks,
                   float netHeadYaw,
                   float headPitch,
                   float scale)
        {
            super(renderLiving, entity, model, limbSwing, limbSwingAmount,
                  ageInTicks, netHeadYaw, headPitch, scale);
        }
    }

}

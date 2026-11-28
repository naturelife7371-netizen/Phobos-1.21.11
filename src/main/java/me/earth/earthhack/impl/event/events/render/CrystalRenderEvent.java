package me.earth.earthhack.impl.event.events.render;

import me.earth.earthhack.api.event.events.Event;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.EndCrystalEntityRenderer;
import net.minecraft.entity.Entity;

public class CrystalRenderEvent extends Event
{

    private final EndCrystalEntityRenderer render;
    private final Entity entity;
    private final EntityModel model;

    private CrystalRenderEvent(EndCrystalEntityRenderer render,
                               Entity entity,
                               EntityModel model)
    {
        this.render = render;
        this.entity = entity;
        this.model  = model;
    }

    public EndCrystalEntityRenderer getRender()
    {
        return render;
    }

    public Entity getEntity()
    {
        return entity;
    }

    public EntityModel getModel()
    {
        return model;
    }

    public static class Pre extends CrystalRenderEvent
    {
        private final float limbSwing;
        private final float limbSwingAmount;
        private final float ageInTicks;
        private final float netHeadYaw;
        private final float headPitch;
        private final float scale;

        public Pre(EndCrystalEntityRenderer render,
                   Entity entity,
                   EntityModel model,
                   float limbSwing,
                   float limbSwingAmount,
                   float ageInTicks,
                   float netHeadYaw,
                   float headPitch,
                   float scale)
        {
            super(render, entity, model);
            this.limbSwing       = limbSwing;
            this.limbSwingAmount = limbSwingAmount;
            this.ageInTicks      = ageInTicks;
            this.netHeadYaw      = netHeadYaw;
            this.headPitch       = headPitch;
            this.scale           = scale;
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
    }

    public static class Post extends CrystalRenderEvent
    {
        private final float limbSwing;
        private final float limbSwingAmount;
        private final float ageInTicks;
        private final float netHeadYaw;
        private final float headPitch;
        private final float scale;

        public Post(EndCrystalEntityRenderer render,
                    Entity entity,
                    EntityModel model,
                    float limbSwing,
                    float limbSwingAmount,
                    float ageInTicks,
                    float netHeadYaw,
                    float headPitch,
                    float scale)
        {
            super(render, entity, model);
            this.limbSwing       = limbSwing;
            this.limbSwingAmount = limbSwingAmount;
            this.ageInTicks      = ageInTicks;
            this.netHeadYaw      = netHeadYaw;
            this.headPitch       = headPitch;
            this.scale           = scale;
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
    }

}

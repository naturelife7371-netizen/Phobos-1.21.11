package me.earth.earthhack.impl.modules.render.skeleton;

import me.earth.earthhack.impl.event.events.render.ModelRenderEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.entity.player.PlayerEntity;

final class ListenerModel extends ModuleListener<Skeleton, ModelRenderEvent.Post>
{
    public ListenerModel(Skeleton module)
    {
        super(module, ModelRenderEvent.Post.class);
    }

    @Override
    public void invoke(ModelRenderEvent.Post event)
    {
        if (event.getEntity() instanceof PlayerEntity)
        {
            PlayerEntity player = (PlayerEntity) event.getEntity();
            if (event.getModel() instanceof BipedEntityModel)
            {
                BipedEntityModel<?> model = (BipedEntityModel<?>) event.getModel();
                float[][] rotations = new float[5][3];

                rotations[0] = getRotations(model.head);
                rotations[1] = getRotations(model.rightArm);
                rotations[2] = getRotations(model.leftArm);
                rotations[3] = getRotations(model.rightLeg);
                rotations[4] = getRotations(model.leftLeg);

                module.rotations.put(player, rotations);
            }
        }
    }

    private float[] getRotations(ModelPart model)
    {
        return new float[]
                {
                        model.pitch,
                        model.yaw,
                        model.roll
                };
    }

}

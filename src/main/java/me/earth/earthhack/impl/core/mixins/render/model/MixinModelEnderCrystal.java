package me.earth.earthhack.impl.core.mixins.render.model;

import me.earth.earthhack.api.event.bus.instance.Bus;
import me.earth.earthhack.api.event.events.Stage;
import me.earth.earthhack.impl.core.hook.EnderCrystalModelHooks;
import me.earth.earthhack.impl.event.events.render.RenderCrystalCubeEvent;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ModelPart.class)
public abstract class MixinModelEnderCrystal
{
    private static final float MODEL_SCALE = 0.0625F;

    @Redirect(
        method = "render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumer;III)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/model/ModelPart;render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumer;III)V"))
    private void renderPartHook(ModelPart model,
                                MatrixStack matrices,
                                VertexConsumer consumer,
                                int light, int overlay, int tint)
    {
        RenderCrystalCubeEvent.Model type = EnderCrystalModelHooks.PARTS.get(model);
        if (type == null)
        {
            model.render(matrices, consumer, light, overlay, tint);
            return;
        }

        RenderCrystalCubeEvent pre = new RenderCrystalCubeEvent(
            MODEL_SCALE, model, type, Stage.PRE);
        Bus.EVENT_BUS.post(pre);
        if (!pre.isCancelled())
        {
            float factor = pre.getScale() / MODEL_SCALE;
            if (factor != 1.0F)
            {
                matrices.push();
                matrices.scale(factor, factor, factor);
            }
            RenderCrystalCubeEvent targeted = new RenderCrystalCubeEvent(
                pre.getScale(), pre.getModel(), type, Stage.PRE);
            ModelPart part = targeted.getModel();
            part.render(matrices, consumer, light, overlay, tint);
            if (factor != 1.0F)
            {
                matrices.pop();
            }
        }
        Bus.EVENT_BUS.post(new RenderCrystalCubeEvent(
            MODEL_SCALE, model, type, Stage.POST));
    }
}

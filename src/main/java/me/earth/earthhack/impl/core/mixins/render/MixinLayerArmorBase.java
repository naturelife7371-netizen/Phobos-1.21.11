package me.earth.earthhack.impl.core.mixins.render;

import me.earth.earthhack.api.cache.ModuleCache;
import me.earth.earthhack.api.event.bus.instance.Bus;
import me.earth.earthhack.impl.core.util.RenderManagerHooks;
import me.earth.earthhack.impl.event.events.render.RenderArmorEvent;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.render.ModelRenderBridge;
import me.earth.earthhack.impl.modules.render.chams.Chams;
import me.earth.earthhack.impl.modules.render.norender.NoRender;
import net.minecraft.client.model.Model;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.equipment.EquipmentModel;
import net.minecraft.client.render.entity.feature.ArmorFeatureRenderer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.equipment.EquipmentRenderer;
import net.minecraft.client.render.entity.state.BipedEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryKey;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.awt.Color;

/**
 * 1.21.11 bridge for armor rendering. The old {@code ModelBase.render} call is
 * now a queued {@link EquipmentRenderer#render} submission, so the Pre/Post
 * events and chams replacement wrap that submission.
 */
@Mixin(ArmorFeatureRenderer.class)
public abstract class MixinLayerArmorBase
{
    private static final String RENDER_ARMOR =
        "renderArmor(Lnet/minecraft/client/util/math/MatrixStack;" +
        "Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;" +
        "Lnet/minecraft/item/ItemStack;" +
        "Lnet/minecraft/entity/EquipmentSlot;I" +
        "Lnet/minecraft/client/render/entity/state/BipedEntityRenderState;)V";

    private static final String EQUIPMENT_RENDER_CALL =
        "Lnet/minecraft/client/render/entity/equipment/EquipmentRenderer;" +
        "render(Lnet/minecraft/client/render/entity/equipment/" +
        "EquipmentModel$LayerType;" +
        "Lnet/minecraft/registry/RegistryKey;" +
        "Lnet/minecraft/client/model/Model;" +
        "Ljava/lang/Object;" +
        "Lnet/minecraft/item/ItemStack;" +
        "Lnet/minecraft/client/util/math/MatrixStack;" +
        "Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;II)V";

    private static final ModuleCache<Chams> CHAMS =
            Caches.getModule(Chams.class);
    private static final ModuleCache<NoRender> NO_RENDER =
            Caches.getModule(NoRender.class);

    /** Archive HEAD cancellation for hidden armor slots. */
    @Inject(method = RENDER_ARMOR, at = @At("HEAD"), cancellable = true)
    private void renderArmorLayer(MatrixStack matrices,
                                  OrderedRenderCommandQueue queue,
                                  ItemStack stack,
                                  EquipmentSlot slot,
                                  int light,
                                  BipedEntityRenderState state,
                                  CallbackInfo ci)
    {
        if (NO_RENDER.returnIfPresent(
                m -> !m.isValidArmorPiece(slot), false))
        {
            ci.cancel();
        }
    }

    /**
     * Archive ModelBase.render redirect: Pre, optional chams substitution,
     * vanilla equipment submission, then Post.
     */
    @SuppressWarnings({"rawtypes", "unchecked"})
    @Redirect(
        method = RENDER_ARMOR,
        at = @At(value = "INVOKE", target = EQUIPMENT_RENDER_CALL))
    private void renderArmorHook(EquipmentRenderer renderer,
                                 EquipmentModel.LayerType layer,
                                 RegistryKey asset,
                                 Model model,
                                 Object renderState,
                                 ItemStack stack,
                                 MatrixStack matrices,
                                 OrderedRenderCommandQueue queue,
                                 int light,
                                 int overlay)
    {
        BipedEntityRenderState bipedState =
                renderState instanceof BipedEntityRenderState b
                        ? b
                        : null;
        Entity entity = RenderManagerHooks.entityFor(bipedState);
        EntityModel<?> contextModel = model instanceof EntityModel<?> m
                ? m
                : null;
        float limbSwing = bipedState == null
                ? 0.0F
                : bipedState.limbSwingAnimationProgress;
        float limbSwingAmount = bipedState == null
                ? 0.0F
                : bipedState.limbSwingAmplitude;
        float ageInTicks = bipedState == null ? 0.0F : bipedState.age;
        float netHeadYaw = bipedState == null
                ? 0.0F
                : bipedState.relativeHeadYaw;
        float headPitch = bipedState == null ? 0.0F : bipedState.pitch;
        float scale = bipedState == null
                ? 0.0625F
                : bipedState.baseScale * bipedState.ageScale;

        RenderArmorEvent.Pre pre = new RenderArmorEvent.Pre(
                entity, contextModel, limbSwing, limbSwingAmount, ageInTicks,
                netHeadYaw, headPitch, scale);
        Bus.EVENT_BUS.post(pre);
        if (!pre.isCancelled())
        {
            if (entity != null && contextModel != null && CHAMS.isEnabled()
                    && CHAMS.get().shouldArmorChams()
                    && ModelRenderBridge.isAvailable())
            {
                Color color = CHAMS.get().getArmorVisibleColor(entity);
                ModelRenderBridge.render(contextModel, color.getRGB(),
                                         true, false);
            }
            else
            {
                renderer.render(layer, asset, model, renderState, stack,
                                matrices, queue, light, overlay);
            }
        }

        Bus.EVENT_BUS.post(new RenderArmorEvent.Post(
                entity, contextModel, limbSwing, limbSwingAmount, ageInTicks,
                netHeadYaw, headPitch, scale));
    }
}

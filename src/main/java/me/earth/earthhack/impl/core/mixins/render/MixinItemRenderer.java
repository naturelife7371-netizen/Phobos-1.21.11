package me.earth.earthhack.impl.core.mixins.render;

import me.earth.earthhack.api.cache.ModuleCache;
import me.earth.earthhack.api.event.bus.instance.Bus;
import me.earth.earthhack.api.event.events.Stage;
import me.earth.earthhack.impl.event.events.render.RenderItemInFirstPersonEvent;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.render.ModelRenderBridge;
import me.earth.earthhack.impl.modules.render.handchams.HandChams;
import me.earth.earthhack.impl.modules.render.handchams.modes.ChamsMode;
import me.earth.earthhack.impl.modules.render.viewmodel.ViewModel;
import me.earth.earthhack.impl.util.render.RenderAdapter;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.awt.Color;
import java.util.IdentityHashMap;
import java.util.Map;

/**
 * 1.21.11 bridge for the active first-person item hook. The commented-out
 * mrsHook remains inactive; see EVENT_BRIDGE_PLAN.md.
 */
@Mixin(HeldItemRenderer.class)
public abstract class MixinItemRenderer
{
    private static final String INNER_RENDER =
        "renderFirstPersonItem(Lnet/minecraft/client/network/" +
        "AbstractClientPlayerEntity;FFLnet/minecraft/util/Hand;" +
        "FLnet/minecraft/item/ItemStack;F" +
        "Lnet/minecraft/client/util/math/MatrixStack;" +
        "Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;I)V";

    private static final String ITEM_RENDER_CALL =
        "Lnet/minecraft/client/render/item/HeldItemRenderer;" +
        "renderItem(Lnet/minecraft/entity/LivingEntity;" +
        "Lnet/minecraft/item/ItemStack;" +
        "Lnet/minecraft/item/ItemDisplayContext;" +
        "Lnet/minecraft/client/util/math/MatrixStack;" +
        "Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;I)V";

    private static final String RENDER_ARM =
        "renderArm(Lnet/minecraft/client/util/math/MatrixStack;" +
        "Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;" +
        "ILnet/minecraft/util/Arm;)V";

    private static final ModuleCache<ViewModel> VIEW_MODEL =
            Caches.getModule(ViewModel.class);
    private static final ModuleCache<HandChams> HAND_CHAMS =
            Caches.getModule(HandChams.class);

    private static final ThreadLocal<AbstractClientPlayerEntity> PLAYER =
            new ThreadLocal<>();

    @Shadow
    private void renderFirstPersonItem(AbstractClientPlayerEntity player,
                                       float equipProgress,
                                       float swingProgress,
                                       Hand hand,
                                       float itemSwingProgress,
                                       ItemStack stack,
                                       float x,
                                       MatrixStack matrices,
                                       OrderedRenderCommandQueue queue,
                                       int light) { }

    @Shadow
    private void swingArm(float swingProgress,
                          MatrixStack matrices,
                          int light,
                          Arm arm) { }

    @Shadow
    private void applySwingOffset(MatrixStack matrices,
                                  Arm arm,
                                  float swingProgress) { }

    @Inject(method = INNER_RENDER, at = @At("HEAD"))
    private void capturePlayer(AbstractClientPlayerEntity player,
                               float equipProgress,
                               float swingProgress,
                               Hand hand,
                               float itemSwingProgress,
                               ItemStack stack,
                               float x,
                               MatrixStack matrices,
                               OrderedRenderCommandQueue queue,
                               int light,
                               CallbackInfo ci)
    {
        PLAYER.set(player);
    }

    @Inject(method = INNER_RENDER, at = @At("TAIL"))
    private void clearPlayer(CallbackInfo ci)
    {
        PLAYER.remove();
    }

    /** Archive x/y offsets were applied to the inner render call. */
    @Redirect(
        method = "renderItem(FLnet/minecraft/client/util/math/MatrixStack;" +
                 "Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;" +
                 "Lnet/minecraft/client/network/ClientPlayerEntity;I)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/render/item/HeldItemRenderer;" +
                     INNER_RENDER))
    public void viewModelHook(HeldItemRenderer renderer,
                              AbstractClientPlayerEntity player,
                              float equipProgress,
                              float swingProgress,
                              Hand hand,
                              float itemSwingProgress,
                              ItemStack stack,
                              float x,
                              MatrixStack matrices,
                              OrderedRenderCommandQueue queue,
                              int light)
    {
        float xOffset = VIEW_MODEL.returnIfPresent(m -> m.getX(hand), 0.0F);
        float yOffset = VIEW_MODEL.returnIfPresent(m -> m.getY(hand), 0.0F);
        ((MixinItemRenderer) (Object) renderer).renderFirstPersonItem(player,
                equipProgress, swingProgress, hand,
                itemSwingProgress + xOffset, stack, x + yOffset,
                matrices, queue, light);
    }

    /** Archive scale/rotation applied immediately after the matrix push. */
    @Redirect(
        method = INNER_RENDER,
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/util/math/MatrixStack;push()V"))
    public void pushMatrixHook(MatrixStack matrices)
    {
        matrices.push();
        if (!VIEW_MODEL.isEnabled())
        {
            return;
        }

        float[] scale = VIEW_MODEL.returnIfPresent(
                ViewModel::getScale, ViewModel.DEFAULT_SCALE);
        float[] translation = VIEW_MODEL.returnIfPresent(
                ViewModel::getTranslation, ViewModel.DEFAULT_TRANSLATION);
        matrices.scale(scale[0], scale[1], scale[2]);
        if (translation[1] != 0.0F || translation[2] != 0.0F
                || translation[3] != 0.0F)
        {
            matrices.multiply(new Quaternionf().setAngleAxis(
                    (float) Math.toRadians(translation[0]),
                    translation[1], translation[2], translation[3]));
        }
    }

    /** Active captainHook; cancellation suppresses only the current item. */
    @Redirect(
        method = INNER_RENDER,
        at = @At(value = "INVOKE", target = ITEM_RENDER_CALL))
    public void captainHook(HeldItemRenderer renderer,
                            LivingEntity entity,
                            ItemStack stack,
                            ItemDisplayContext transform,
                            MatrixStack matrices,
                            OrderedRenderCommandQueue queue,
                            int light)
    {
        LivingEntity renderEntity = entity == null ? PLAYER.get() : entity;
        boolean leftHanded = transform == ItemDisplayContext.FIRST_PERSON_LEFT_HAND
                || transform == ItemDisplayContext.THIRD_PERSON_LEFT_HAND;
        RenderItemInFirstPersonEvent pre =
                new RenderItemInFirstPersonEvent(renderEntity, stack,
                        transform, leftHanded, Stage.PRE);
        Bus.EVENT_BUS.post(pre);
        if (!pre.isCancelled())
        {
            renderer.renderItem(renderEntity, pre.getStack(),
                    pre.getTransformType(), matrices, queue, light);
        }
        Bus.EVENT_BUS.post(new RenderItemInFirstPersonEvent(renderEntity,
                stack, transform, leftHanded, Stage.POST));
    }

    /** No-Sway replaces the removed rotateArm hook. */
    @Redirect(
        method = "swingArm(FLnet/minecraft/client/util/math/MatrixStack;" +
                 "ILnet/minecraft/util/Arm;)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/render/item/HeldItemRenderer;" +
                     "applySwingOffset(Lnet/minecraft/client/util/math/" +
                     "MatrixStack;Lnet/minecraft/util/Arm;F)V"))
    public void noSwayHook(HeldItemRenderer renderer,
                           MatrixStack matrices,
                           Arm arm,
                           float swingProgress)
    {
        if (VIEW_MODEL.returnIfPresent(m -> m.noSway.getValue(), false))
        {
            return;
        }
        ((MixinItemRenderer) (Object) renderer)
                .applySwingOffset(matrices, arm, swingProgress);
    }

    @Redirect(
        method = RENDER_ARM,
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/render/entity/PlayerEntityRenderer;" +
                     "renderRightArm(Lnet/minecraft/client/util/math/MatrixStack;" +
                     "Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;" +
                     "ILnet/minecraft/util/Identifier;Z)V"))
    public void renderRightArmHook(PlayerEntityRenderer renderer,
                                   MatrixStack matrices,
                                   OrderedRenderCommandQueue queue,
                                   int light,
                                   Identifier texture,
                                   boolean sleeve)
    {
        renderer.renderRightArm(matrices, queue, light, texture, sleeve);
        renderHandChams(renderer, matrices, light, Arm.RIGHT);
    }

    @Redirect(
        method = RENDER_ARM,
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/render/entity/PlayerEntityRenderer;" +
                     "renderLeftArm(Lnet/minecraft/client/util/math/MatrixStack;" +
                     "Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;" +
                     "ILnet/minecraft/util/Identifier;Z)V"))
    public void renderLeftArmHook(PlayerEntityRenderer renderer,
                                  MatrixStack matrices,
                                  OrderedRenderCommandQueue queue,
                                  int light,
                                  Identifier texture,
                                  boolean sleeve)
    {
        renderer.renderLeftArm(matrices, queue, light, texture, sleeve);
        renderHandChams(renderer, matrices, light, Arm.LEFT);
    }

    private static void renderHandChams(PlayerEntityRenderer renderer,
                                        MatrixStack matrices,
                                        int light,
                                        Arm arm)
    {
        if (!HAND_CHAMS.isEnabled())
        {
            return;
        }

        VertexConsumerProvider provider = ModelRenderBridge.consumers();
        if (provider == null
                || !(renderer.getModel() instanceof PlayerEntityModel model))
        {
            return;
        }

        net.minecraft.client.model.ModelPart targetPart =
                arm == Arm.RIGHT ? model.rightArm : model.leftArm;
        net.minecraft.client.model.ModelPart sleevePart =
                arm == Arm.RIGHT ? model.rightSleeve : model.leftSleeve;
        Map<net.minecraft.client.model.ModelPart, Boolean> visibility =
                isolateArm(model, targetPart, sleevePart);

        try
        {
            if (HAND_CHAMS.get().mode.getValue() == ChamsMode.Gradient)
            {
                renderGradientChams(model, matrices, provider);
                return;
            }

            Color normal = HAND_CHAMS.get().color.getValue();
            Color wire = HAND_CHAMS.get().wireFrameColor.getValue();
            if (HAND_CHAMS.get().chams.getValue())
            {
                model.render(matrices,
                        provider.getBuffer(RenderLayers.entityTranslucent(
                                ModelRenderBridge.SOLID_TEXTURE)),
                        LightmapTextureManager.pack(15, 15),
                        OverlayTexture.DEFAULT_UV, normal.getRGB());
            }
            if (HAND_CHAMS.get().wireframe.getValue())
            {
                wireframe(matrices, provider, wire.getRGB(),
                        targetPart, sleevePart);
            }
        }
        finally
        {
            restoreVisibility(visibility);
        }
    }

    private static Map<net.minecraft.client.model.ModelPart, Boolean>
            isolateArm(PlayerEntityModel model,
                       net.minecraft.client.model.ModelPart targetPart,
                       net.minecraft.client.model.ModelPart sleevePart)
    {
        Map<net.minecraft.client.model.ModelPart, Boolean> visibility =
                new IdentityHashMap<>();
        for (net.minecraft.client.model.ModelPart part
                : model.getRootPart().traverse())
        {
            visibility.put(part, part.visible);
            part.visible = false;
        }
        model.getRootPart().visible = true;
        targetPart.visible = true;
        sleevePart.visible = true;
        return visibility;
    }

    private static void restoreVisibility(
            Map<net.minecraft.client.model.ModelPart, Boolean> visibility)
    {
        for (Map.Entry<net.minecraft.client.model.ModelPart, Boolean> e
                : visibility.entrySet())
        {
            e.getKey().visible = e.getValue();
        }
    }

    /**
     * Legacy Gradient mode scrolled a rainbow texture under a fixed
     * translucent purple tint twice. 1.21.11 no longer exposes that texture
     * matrix in the first-person arm render, so the two translucent overlays
     * are retained with alternating tints.
     */
    private static void renderGradientChams(PlayerEntityModel model,
                                            MatrixStack matrices,
                                            VertexConsumerProvider provider)
    {
        VertexConsumer consumer =
                provider.getBuffer(RenderLayers.entityTranslucent(
                        ModelRenderBridge.SOLID_TEXTURE));
        int first = new Color(97, 48, 155, 128).getRGB();
        int second = new Color(155, 48, 97, 128).getRGB();
        model.render(matrices, consumer,
                LightmapTextureManager.pack(15, 15),
                OverlayTexture.DEFAULT_UV, first);
        model.render(matrices, consumer,
                LightmapTextureManager.pack(15, 15),
                OverlayTexture.DEFAULT_UV, second);
    }

    private static void wireframe(MatrixStack matrices,
                                  VertexConsumerProvider provider,
                                  int color,
                                  net.minecraft.client.model.ModelPart... parts)
    {
        VertexConsumer consumer =
                provider.getBuffer(RenderLayers.linesTranslucent());
        MatrixStack.Entry entry = matrices.peek();
        for (net.minecraft.client.model.ModelPart part : parts)
        {
            part.forEachCuboid(matrices, (e, name, index, cuboid) ->
            {
                for (net.minecraft.client.model.ModelPart.Quad quad
                        : cuboid.sides)
                {
                    net.minecraft.client.model.ModelPart.Vertex[] vertices =
                            quad.vertices();
                    for (int i = 0; i < vertices.length; i++)
                    {
                        net.minecraft.client.model.ModelPart.Vertex from =
                                vertices[i];
                        net.minecraft.client.model.ModelPart.Vertex to =
                                vertices[(i + 1) % vertices.length];
                        RenderAdapter.line(consumer, entry,
                                from.worldX(), from.worldY(), from.worldZ(),
                                to.worldX(), to.worldY(), to.worldZ(),
                                color, 1.5F);
                    }
                }
            });
        }
    }
}

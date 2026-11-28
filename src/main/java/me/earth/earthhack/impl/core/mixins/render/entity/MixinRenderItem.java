package me.earth.earthhack.impl.core.mixins.render.entity;

import me.earth.earthhack.api.cache.ModuleCache;
import me.earth.earthhack.impl.core.ducks.render.IRenderItem;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.render.ModelRenderBridge;
import me.earth.earthhack.impl.modules.render.itemchams.ItemChams;
import me.earth.earthhack.impl.modules.render.rainbowenchant.RainbowEnchant;
import me.earth.earthhack.impl.util.render.TextureLoader;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.render.item.ItemRenderState;
import net.minecraft.client.render.model.BakedGeometry;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 1.21.11 port of the old RenderItem mixin.
 *
 * <p>Legacy renderEffect bound a glint texture with TextureManager and called
 * renderModel with an int tint. 1.21.11 submits quads through
 * {@code ItemRenderer.renderItem} with a {@link RenderLayer} and an int[] tint,
 * so the texture swap is performed on the layer and the old tint array is
 * populated with {@link ItemRenderer#NO_TINT}.</p>
 */
@Mixin(ItemRenderer.class)
public abstract class MixinRenderItem implements IRenderItem
{
    private static final Identifier RESOURCE =
            Identifier.of("textures/rainbow.png");
    private static final ModuleCache<RainbowEnchant> ENCHANT =
            Caches.getModule(RainbowEnchant.class);
    private static final ModuleCache<ItemChams> ITEM_CHAMS =
            Caches.getModule(ItemChams.class);

    private static final ThreadLocal<Boolean> NOT_RENDERING_EFFECTS =
            ThreadLocal.withInitial(() -> false);

    @Override
    public void setNotRenderingEffectsInGUI(boolean render)
    {
        NOT_RENDERING_EFFECTS.set(render);
    }

    @Override
    public void invokeRenderModel(BakedGeometry model, ItemStack stack)
    {
        VertexConsumerProvider provider = ModelRenderBridge.consumers();
        if (model == null || provider == null)
        {
            return;
        }

        TextureLoader.ensure(RESOURCE);
        TextureLoader.ensure(Identifier.ofVanilla(
                "textures/misc/enchanted_item_glint.png"));
        RenderLayer layer = ITEM_CHAMS.isEnabled()
            ? RenderLayers.entityCutoutNoCull(RESOURCE)
            : RenderLayers.entityCutoutNoCull(
                Identifier.ofVanilla("textures/misc/enchanted_item_glint.png"));
        ItemRenderer.renderItem(ItemDisplayContext.GUI,
                                ModelRenderBridge.matrices(),
                                provider,
                                LightmapTextureManager.MAX_LIGHT_COORDINATE,
                                OverlayTexture.DEFAULT_UV,
                                new int[]{ItemRenderer.NO_TINT},
                                model.getAllQuads(),
                                layer,
                                ItemRenderState.Glint.NONE);
    }

    @Redirect(
        method = "renderItem(Lnet/minecraft/item/ItemDisplayContext;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;II[ILjava/util/List;Lnet/minecraft/client/render/RenderLayer;Lnet/minecraft/client/render/item/ItemRenderState$Glint;)V",
        at = @At(value = "INVOKE",
                 target = "Lnet/minecraft/client/render/item/ItemRenderer;" +
                          "getItemGlintConsumer(" +
                          "Lnet/minecraft/client/render/VertexConsumerProvider;" +
                          "Lnet/minecraft/client/render/RenderLayer;ZZ)" +
                          "Lnet/minecraft/client/render/VertexConsumer;",
                 ordinal = 0))
    private static net.minecraft.client.render.VertexConsumer bindHook(
            VertexConsumerProvider provider,
            RenderLayer layer,
            boolean glint,
            boolean translucent)
    {
        TextureLoader.ensure(RESOURCE);
        RenderLayer chosen = ENCHANT.isEnabled()
            ? RenderLayers.entityCutoutNoCull(RESOURCE)
            : layer;
        return ItemRenderer.getItemGlintConsumer(
            provider, chosen, glint, translucent);
    }
}

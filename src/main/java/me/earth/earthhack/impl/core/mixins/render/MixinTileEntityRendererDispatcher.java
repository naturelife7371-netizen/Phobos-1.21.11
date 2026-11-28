package me.earth.earthhack.impl.core.mixins.render;

import me.earth.earthhack.api.cache.ModuleCache;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.render.ambience.Ambience;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.util.math.ColorHelper;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.awt.Color;

/**
 * The original class was an empty BlockEntityRenderManager marker. The owned
 * file is reused for the Ambience lightmap hook because 1.21.11 replaced the
 * mutable lightmapColors[] array with a std140 UBO built from
 * ColorHelper.toRgbVector(int) in LightmapTextureManager.update(float).
 */
@Mixin(LightmapTextureManager.class)
public abstract class MixinTileEntityRendererDispatcher
{
    private static final ModuleCache<Ambience> AMBIENCE =
        Caches.getModule(Ambience.class);

    @Redirect(
        method = "update(F)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/util/math/ColorHelper;" +
                     "toRgbVector(I)Lorg/joml/Vector3f;"))
    private Vector3f ambienceLightmapHook(int packedColor)
    {
        Vector3f vanilla = ColorHelper.toRgbVector(packedColor);
        if (!AMBIENCE.isEnabled())
        {
            return vanilla;
        }

        Color ambientColor = AMBIENCE.get().getColor();
        float modifier = ambientColor.getAlpha() / 255.0f;
        float inverse = 1.0f - modifier;
        // MathUtil.mix in the source project keeps the first vector's z value;
        // reproduce that quirk so the ambient lightmap tint is unchanged.
        return new Vector3f(vanilla.x * inverse + ambientColor.getRed() / 255.0f * modifier,
                            vanilla.y * inverse + ambientColor.getGreen() / 255.0f * modifier,
                            vanilla.z);
    }
}

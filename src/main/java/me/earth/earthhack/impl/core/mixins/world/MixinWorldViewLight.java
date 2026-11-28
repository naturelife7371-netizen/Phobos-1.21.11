package me.earth.earthhack.impl.core.mixins.world;

import me.earth.earthhack.impl.core.hook.WorldViewLightHooks;
import me.earth.earthhack.impl.modules.render.norender.NoRender;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockRenderView;
import net.minecraft.world.LightType;
import net.minecraft.world.WorldView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Port of the legacy {@code World.checkLightFor(LightType,BlockPos)} /
 * NoRender.noSkyLight hook.
 *
 * <p>1.21.11 has no sky-only propagation check ({@code checkLightFor} is gone).
 * The closest faithful client-visible equivalent is to strip the sky component
 * from the combined light read in {@link WorldView#getLightLevel(BlockPos,int)},
 * returning block light only. Propagation itself is untouched.</p>
 *
 * <p>WorldView is an interface in 1.21.11, so this is an interface mixin.</p>
 */
@Mixin(WorldView.class)
public interface MixinWorldViewLight
{
    @Inject(
        method = "getLightLevel(Lnet/minecraft/util/math/BlockPos;I)I",
        at = @At("RETURN"),
        cancellable = true)
    default void getLightLevelHook(BlockPos pos,
                                   int ambientDarkness,
                                   CallbackInfoReturnable<Integer> cir)
    {
        if (WorldViewLightHooks.NO_RENDER.returnIfPresent(
                NoRender::noSkyLight, false))
        {
            cir.setReturnValue(
                ((BlockRenderView) (Object) this)
                    .getLightLevel(LightType.BLOCK, pos));
        }
    }
}

package me.earth.earthhack.vanilla.mixins;

import me.earth.earthhack.impl.util.render.RenderUtil;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class MixinActiveRenderInfo
{
    @Inject(
        method = "update(Lnet/minecraft/world/World;Lnet/minecraft/entity/Entity;ZZF)V",
        at = @At("HEAD"))
    private static void updateRenderInfo(World world,
                                         Entity entity,
                                         boolean b1,
                                         boolean b2,
                                         float tickDelta,
                                         CallbackInfo ci)
    {
        RenderUtil.updateMatrices();
    }

}

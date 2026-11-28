package me.earth.earthhack.impl.core.mixins.entity;

import me.earth.earthhack.impl.core.ducks.entity.IEntity;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class MixinEntityTracker {
    @Inject(method = "updateTrackedPosition(DDD)V", at = @At("HEAD"))
    public void updateServerPositionHook(double x,
                                          double y,
                                          double z,
                                          CallbackInfo ci)
    {
        Vec3d oldPos = ((Entity) (Object) this).getTrackedPosition().getPos();
        ((IEntity) (Object) this).setOldServerPos(
            Math.round(oldPos.x * 4096.0),
            Math.round(oldPos.y * 4096.0),
            Math.round(oldPos.z * 4096.0));
    }

}

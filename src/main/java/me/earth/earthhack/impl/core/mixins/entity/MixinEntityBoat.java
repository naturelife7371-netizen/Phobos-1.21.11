package me.earth.earthhack.impl.core.mixins.entity;

import me.earth.earthhack.api.cache.ModuleCache;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.movement.boatfly.BoatFly;
import net.minecraft.entity.vehicle.AbstractBoatEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 1.21.11 port of the old EntityBoat.updateMotion / hasNoGravity redirect.
 * Gravity is now applied through Entity.getFinalGravity from
 * AbstractBoatEntity.updateVelocity, so zeroing that value is the equivalent
 * of making the boat weightless for BoatFly's glide mode.
 */
@Mixin(AbstractBoatEntity.class)
public abstract class MixinEntityBoat extends MixinEntity
{
    private static final ModuleCache<BoatFly> BOAT_FLY =
        Caches.getModule(BoatFly.class);

    @Redirect(
        method = "updateVelocity",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/Entity;getFinalGravity()D"))
    private double updateVelocityHook(AbstractBoatEntity boat)
    {
        if (BOAT_FLY.isEnabled()
            && BOAT_FLY.returnIfPresent(BoatFly::getGlideSpeed, 0.0001) == 0.0)
        {
            return 0.0;
        }
        return boat.getFinalGravity();
    }
}

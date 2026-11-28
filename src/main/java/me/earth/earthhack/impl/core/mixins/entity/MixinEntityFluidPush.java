package me.earth.earthhack.impl.core.mixins.entity;

import me.earth.earthhack.api.event.bus.instance.Bus;
import me.earth.earthhack.impl.event.events.movement.WaterPushEvent;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Port of the legacy {@code World.handleMaterialAcceleration} /
 * {@code Entity.isPushedByWater()} hook.
 *
 * <p>In 1.21.11 fluid acceleration lives on {@link Entity}, in
 * {@code updateMovementInFluid(TagKey,double)}, which consults
 * {@code isPushedByFluids()} directly (verified in bytecode).</p>
 */
@Mixin(Entity.class)
public abstract class MixinEntityFluidPush
{
    @Redirect(
        method = "updateMovementInFluid(Lnet/minecraft/registry/tag/TagKey;D)Z",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/Entity;isPushedByFluids()Z"))
    public boolean isPushedByFluidsHook(Entity entity)
    {
        WaterPushEvent event = new WaterPushEvent(entity);
        Bus.EVENT_BUS.post(event);

        return entity.isPushedByFluids() && !event.isCancelled();
    }
}

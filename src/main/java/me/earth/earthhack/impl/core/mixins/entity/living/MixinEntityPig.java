package me.earth.earthhack.impl.core.mixins.entity.living;

import me.earth.earthhack.api.event.bus.instance.Bus;
import me.earth.earthhack.impl.event.events.misc.AIEvent;
import me.earth.earthhack.impl.event.events.movement.ControlEvent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.PigEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PigEntity.class)
public abstract class MixinEntityPig extends AnimalEntity
{
    public MixinEntityPig(World world)
    {
        super(EntityType.PIG, world);
    }

    @Inject(
        method = "getControllingPassenger",
        at = @At("HEAD"),
        cancellable = true)
    public void canBeSteeredHook(CallbackInfoReturnable<LivingEntity> info)
    {
        ControlEvent event = new ControlEvent();
        Bus.EVENT_BUS.post(event);

        if (event.isCancelled())
        {
            Entity passenger = this.getFirstPassenger();
            if (passenger instanceof LivingEntity living)
            {
                info.setReturnValue(living);
            }
        }
    }

    @Redirect(
        method = "travelControlled(Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/util/math/Vec3d;)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/LivingEntity;travel(Lnet/minecraft/util/math/Vec3d;)V"))
    public void travelHook(LivingEntity entity, Vec3d input)
    {
        AIEvent event = new AIEvent();
        Bus.EVENT_BUS.post(event);

        super.travel(new Vec3d(input.x,
                               input.y,
                               event.isCancelled() ? 0.0 : input.z));
    }

}

package me.earth.earthhack.impl.core.mixins.entity.living;

import me.earth.earthhack.api.event.bus.instance.Bus;
import me.earth.earthhack.impl.event.events.movement.ControlEvent;
import me.earth.earthhack.impl.event.events.movement.HorseEvent;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.passive.AbstractHorseEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 1.21.11 port of the old horse steering/jump hooks.
 *
 * <p>getHorseJumpStrength/canBeSteered/isHorseSaddled became
 * jump(float, Vec3d), getControllingPassenger() and hasSaddleEquipped().</p>
 */
@Mixin(AbstractHorseEntity.class)
public abstract class MixinAbstractHorse extends MixinEntityLivingBase
{
    @ModifyVariable(
        method = "jump(FLnet/minecraft/util/math/Vec3d;)V",
        at = @At("HEAD"),
        index = 1,
        argsOnly = true)
    public float getHorseJumpStrengthHook(float strength)
    {
        HorseEvent event = new HorseEvent();
        Bus.EVENT_BUS.post(event);
        if (event.getJumpHeight() != 0.0D)
        {
            return (float) event.getJumpHeight();
        }
        return strength;
    }

    @Inject(
        method = "getControllingPassenger",
        at = @At("HEAD"),
        cancellable = true)
    public void canBeSteeredHook(CallbackInfoReturnable<LivingEntity> info)
    {
        ControlEvent event = new ControlEvent();
        Bus.EVENT_BUS.post(event);

        if (event.isCancelled() && (Object) this instanceof AbstractHorseEntity)
        {
            LivingEntity passenger =
                ((AbstractHorseEntity) (Object) this).getFirstPassenger() instanceof LivingEntity living
                    ? living
                    : null;
            if (passenger != null)
            {
                info.setReturnValue(passenger);
            }
        }
    }
}

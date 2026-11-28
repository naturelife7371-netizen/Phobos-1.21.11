package me.earth.earthhack.impl.core.mixins.entity.living;

import me.earth.earthhack.api.event.bus.instance.Bus;
import me.earth.earthhack.impl.event.events.movement.ControlEvent;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.AbstractHorseEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/* hasSaddleEquipped moved to MobEntity in 1.21.11. Guard the hook so only
 * horses are affected, preserving the old AbstractHorseEntity behaviour. */
@Mixin(MobEntity.class)
public abstract class MixinHorseSaddle
{
    @Inject(
        method = "hasSaddleEquipped",
        at = @At("HEAD"),
        cancellable = true)
    public void isHorseSaddledHook(CallbackInfoReturnable<Boolean> info)
    {
        if (!((Object) this instanceof AbstractHorseEntity))
        {
            return;
        }

        ControlEvent event = new ControlEvent();
        Bus.EVENT_BUS.post(event);

        if (event.isCancelled())
        {
            info.setReturnValue(true);
        }
    }
}

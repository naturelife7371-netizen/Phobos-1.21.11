package me.earth.earthhack.impl.core.mixins.entity.living;

import me.earth.earthhack.api.event.bus.instance.Bus;
import me.earth.earthhack.impl.event.events.movement.ControlEvent;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.passive.AbstractHorseEntity;
import net.minecraft.entity.passive.LlamaEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** canBeSteered is now the inherited getControllingPassenger in 1.21.11. */
@Mixin(AbstractHorseEntity.class)
public abstract class MixinEntityLlama extends MixinEntityLivingBase
{
    @Inject(
        method = "getControllingPassenger",
        at = @At("HEAD"),
        cancellable = true)
    public void canBeSteeredHook(CallbackInfoReturnable<LivingEntity> info)
    {
        ControlEvent event = new ControlEvent();
        Bus.EVENT_BUS.post(event);

        if (event.isCancelled()
            && (Object) this instanceof LlamaEntity llama
            && llama.getFirstPassenger() instanceof LivingEntity living)
        {
            info.setReturnValue(living);
        }
    }
}

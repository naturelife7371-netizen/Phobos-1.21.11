package me.earth.earthhack.impl.core.mixins.entity;

import me.earth.earthhack.api.event.bus.instance.Bus;
import me.earth.earthhack.impl.event.events.movement.SprintEvent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/* setSprinting is declared on Entity in 1.21.11. Guard the hook so only
 * players receive the original SprintEvent behaviour. */
@Mixin(Entity.class)
public abstract class MixinEntitySprint
{
    @Inject(method = "setSprinting", at = @At("HEAD"), cancellable = true)
    public void attackTargetEntityWithCurrentItemHook(boolean sprinting,
                                                      CallbackInfo ci)
    {
        if (!((Object) this instanceof PlayerEntity))
        {
            return;
        }

        SprintEvent event = new SprintEvent(sprinting);
        Bus.EVENT_BUS.post(event);
        if (event.isCancelled())
        {
            ci.cancel();
        }
    }
}

package me.earth.earthhack.impl.core.mixins.util;

import me.earth.earthhack.api.event.bus.instance.Bus;
import me.earth.earthhack.api.event.events.Event;
import me.earth.earthhack.impl.event.events.movement.MovementInputEvent;
import me.earth.earthhack.impl.util.minecraft.MovementInput;
import net.minecraft.client.input.Input;
import net.minecraft.client.input.KeyboardInput;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.math.Vec2f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardInput.class)
public abstract class MixinMovementInputFromOptions
{
    @Inject(method = "tick", at = @At("RETURN"))
    public void tickHook(CallbackInfo ci)
    {
        Input base = (Input) (Object) this;
        PlayerInput input = base.playerInput;
        MovementInput wrapper = new MovementInput();
        wrapper.forwardKeyDown = input.forward();
        wrapper.backKeyDown = input.backward();
        wrapper.leftKeyDown = input.left();
        wrapper.rightKeyDown = input.right();
        wrapper.jump = input.jump();
        wrapper.sneak = input.sneak();
        wrapper.sprint = input.sprint();
        wrapper.moveForward = (input.forward() ? 1.0F : 0.0F)
                - (input.backward() ? 1.0F : 0.0F);
        wrapper.moveStrafe = (input.left() ? 1.0F : 0.0F)
                - (input.right() ? 1.0F : 0.0F);

        Event event = new MovementInputEvent(wrapper, true);
        Bus.EVENT_BUS.post(event);
        if (event.isCancelled())
        {
            wrapper.sneak = false;
        }

        base.playerInput = new PlayerInput(
                wrapper.forwardKeyDown,
                wrapper.backKeyDown,
                wrapper.leftKeyDown,
                wrapper.rightKeyDown,
                wrapper.jump,
                wrapper.sneak,
                wrapper.sprint);
        // Do not normalize here: modules such as NoSlowDown scale these
        // values above 1.0, and normalize() would erase that multiplier.
        ((IInput) base).setMovementVector(
                new Vec2f(wrapper.moveStrafe, wrapper.moveForward));
    }

}

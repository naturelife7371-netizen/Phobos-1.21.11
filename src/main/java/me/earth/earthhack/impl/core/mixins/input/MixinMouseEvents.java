package me.earth.earthhack.impl.core.mixins.input;

import me.earth.earthhack.api.event.bus.instance.Bus;
import me.earth.earthhack.impl.event.events.keyboard.MouseEvent;
import net.minecraft.client.Mouse;
import net.minecraft.client.input.MouseInput;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Restores the legacy MouseEvent bridge. 1.8 posted it from runTickMouse;
 * 1.21.11 receives the same physical press/release in Mouse.onMouseButton.
 */
@Mixin(Mouse.class)
public abstract class MixinMouseEvents
{
    @Inject(
            method = "onMouseButton(JLnet/minecraft/client/input/MouseInput;I)V",
            at = @At("HEAD"))
    private void onMouseButtonHook(long window,
                                   MouseInput input,
                                   int action,
                                   CallbackInfo ci)
    {
        Bus.EVENT_BUS.post(new MouseEvent(
                input.button(), action == GLFW.GLFW_PRESS));
    }
}

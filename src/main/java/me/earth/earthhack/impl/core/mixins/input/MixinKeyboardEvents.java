package me.earth.earthhack.impl.core.mixins.input;

import me.earth.earthhack.api.event.bus.instance.Bus;
import me.earth.earthhack.client.gui.ClickGuiScreen;
import me.earth.earthhack.client.gui.SettingScreen;
import me.earth.earthhack.impl.event.events.keyboard.KeyboardEvent;
import net.minecraft.client.Keyboard;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Restores the legacy runTickKeyboard KeyboardEvent bridge. 1.21.11 splits key
 * and character input into two GLFW callbacks; key/state timing is preserved by
 * posting from onKey, while the character is carried from the preceding
 * onChar callback. KeyboardEvent.Post remains posted from MinecraftClient.tick.
 */
@Mixin(Keyboard.class)
public abstract class MixinKeyboardEvents
{
    @Unique
    private static char lastCharacter = 0;

    @Inject(
            method = "onKey(JILnet/minecraft/client/input/KeyInput;)V",
            at = @At("HEAD"))
    private void onKeyHook(long window,
                           int action,
                           KeyInput input,
                           CallbackInfo ci)
    {
        // A key pressed while a GUI is waiting for a bind belongs to that GUI.
        // Posting the legacy event first would let KeyBoardManager toggle the
        // module on the same key, which can replace the screen before the
        // vanilla callback writes the bind.
        // OS key repeat is not a new physical press; posting it would toggle
        // toggle-mode modules several times from one held key.
        if (action == GLFW.GLFW_REPEAT) {
            return;
        }
        Screen screen = MinecraftClient.getInstance().currentScreen;
        if ((screen instanceof SettingScreen
                && ((SettingScreen) screen).isListeningForInput())
                || (screen instanceof ClickGuiScreen
                && ((ClickGuiScreen) screen).isListeningForInput())) {
            return;
        }
        boolean state = action == GLFW.GLFW_PRESS;
        Bus.EVENT_BUS.post(new KeyboardEvent(state, input.key(), lastCharacter));
    }

    @Inject(
            method = "onChar(JLnet/minecraft/client/input/CharInput;)V",
            at = @At("HEAD"))
    private void onCharHook(long window, CharInput input, CallbackInfo ci)
    {
        lastCharacter = input.isValidChar() ? (char) input.codepoint() : 0;
    }
}

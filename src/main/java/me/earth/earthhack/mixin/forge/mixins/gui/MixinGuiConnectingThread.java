package me.earth.earthhack.mixin.forge.mixins.gui;

import me.earth.earthhack.pingbypass.PingBypass;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Arrays;

@Mixin(targets = "net.minecraft.client.gui.screen.multiplayer.ConnectScreen$1")
public abstract class MixinGuiConnectingThread
{
    @Redirect(
        method = "method_36879(Lnet/minecraft/client/MinecraftClient;Ljava/lang/String;)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/text/Text;translatable(Ljava/lang/String;[Ljava/lang/Object;)Lnet/minecraft/text/MutableText;"))
    private static MutableText onDisplayGuiScreen(String translationKey,
                                                  Object... args)
    {
        PingBypass.disconnect(Text.literal(
            "PingBypass disconnected: " + Arrays.toString(args)));
        return Text.translatable(translationKey, args);
    }
}

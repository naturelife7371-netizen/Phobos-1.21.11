package me.earth.earthhack.impl.core.mixins.util;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ChatInputSuggestor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChatInputSuggestor.class)
public abstract class MixinTabCompleter
{
    /** Legacy requestCompletions -> 1.21.11 refresh(). */
    @Inject(method = "refresh", at = @At("HEAD"), cancellable = true)
    public void requestCompletionsHook(CallbackInfo ci)
    {
        if (MinecraftClient.getInstance().player == null)
        {
            ci.cancel();
        }
    }
    
}

package me.earth.earthhack.vanilla.mixins;

import me.earth.earthhack.impl.Earthhack;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftClient.class)
public class MixinMinecraft {
    @Inject(
        method = "onFinishedLoading(Lnet/minecraft/client/MinecraftClient$LoadingContext;)V",
        at = @At("RETURN"))
    private void initHook(CallbackInfo ci)
    {
        Earthhack.init();
        Earthhack.postInit();
    }

}

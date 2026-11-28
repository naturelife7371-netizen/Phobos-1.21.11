package me.earth.earthhack.impl.core.mixins;

import net.minecraft.client.main.Main;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Main.class)
public abstract class MixinMain {
    @Redirect(
        method = "main([Ljava/lang/String;)V",
        at = @At(
            value = "INVOKE",
            target = "Ljava/lang/System;currentTimeMillis()J",
            remap = false))
    private static long getSystemTimeHook() {
        if (Boolean.parseBoolean(
            System.getProperty("earthhack.no.random.dev", "false"))) {
            return 1L;
        }

        return System.currentTimeMillis();
    }

}

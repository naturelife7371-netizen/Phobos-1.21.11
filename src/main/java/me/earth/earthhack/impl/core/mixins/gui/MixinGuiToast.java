package me.earth.earthhack.impl.core.mixins.gui;

import me.earth.earthhack.api.cache.ModuleCache;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.render.norender.NoRender;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.toast.ToastManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ToastManager.class)
public abstract class MixinGuiToast
{
    private static final ModuleCache<NoRender> NO_RENDER =
        Caches.getModule(NoRender.class);

    @Inject(
        method = "draw(Lnet/minecraft/client/gui/DrawContext;)V",
        at = @At("HEAD"),
        cancellable = true)
    public void drawToastHook(DrawContext context, CallbackInfo info)
    {
        if (NO_RENDER.returnIfPresent(NoRender::noAdvancements, false))
        {
            info.cancel();
        }
    }

}

package me.earth.earthhack.impl.core.mixins.gui;

import me.earth.earthhack.api.cache.ModuleCache;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.render.norender.NoRender;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.BossBarHud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BossBarHud.class)
public abstract class MixinGuiBossOverlay {

    private static final ModuleCache<NoRender> NO_RENDER =
            Caches.getModule(NoRender.class);

    /** Legacy renderBossHealth -> BossBarHud.render. */
    @Inject(
        method = "render(Lnet/minecraft/client/gui/DrawContext;)V",
        at = @At("HEAD"),
        cancellable = true)
    public void renderHook(DrawContext context, CallbackInfo ci)
    {
        NoRender noRender = NO_RENDER.get();
        if (noRender != null && noRender.boss.getValue())
        {
            ci.cancel();
        }
    }

}

package me.earth.earthhack.impl.core.mixins.gui;

import me.earth.earthhack.api.event.bus.instance.Bus;
import me.earth.earthhack.impl.event.events.render.Render2DEvent;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.SubtitlesHud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SubtitlesHud.class)
public abstract class MixinGuiSubtitleOverlay
{

    @Inject(
        method = "render",
        at = @At(value = "HEAD"))
    public void renderSubtitlesHook(DrawContext context, CallbackInfo info)
    {
        MinecraftClient client = MinecraftClient.getInstance();
        Bus.EVENT_BUS.post(new Render2DEvent(
                context,
                client.textRenderer,
                client.getWindow(),
                client.getRenderTickCounter().getTickProgress(true)));
    }

}

package me.earth.earthhack.vanilla.mixins.draw;

import me.earth.earthhack.impl.core.ducks.util.IHoverEvent;
import me.earth.earthhack.vanilla.mixins.GuiScreenHooks;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.tooltip.TooltipComponent;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(DrawContext.class)
public abstract class MixinDrawContext
{
    @Redirect(
        method = "drawTooltipImmediately(Lnet/minecraft/client/font/TextRenderer;Ljava/util/List;IILnet/minecraft/client/gui/tooltip/TooltipPositioner;Lnet/minecraft/util/Identifier;)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/tooltip/TooltipComponent;drawText(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/font/TextRenderer;II)V"))
    private void drawHoveringTextHook(TooltipComponent component,
                                             DrawContext context,
                                             TextRenderer textRenderer,
                                             int x,
                                             int y)
    {
        GuiScreenHooks.drawHoveringText(component,
                                        context,
                                        textRenderer,
                                        x,
                                        y);
    }

    /**
     * Legacy GuiScreen.drawTooltip(Text,int,int). 1.21.11 renders text
     * tooltips through DrawContext; keep the custom hover-event handling and
     * cancel the vanilla tooltip when there is an un-offset SHOW_TEXT event.
     */
    @Inject(
        method = "drawTooltip(Lnet/minecraft/client/font/TextRenderer;" +
                 "Lnet/minecraft/text/Text;II)V",
        at = @At("HEAD"),
        cancellable = true)
    private void handleComponentHoverHook(TextRenderer textRenderer,
                                          Text component,
                                          int x,
                                          int y,
                                          CallbackInfo info)
    {
        if (component != null)
        {
            HoverEvent event = component.getStyle().getHoverEvent();
            if (event != null
                    && event.getAction() == HoverEvent.Action.SHOW_TEXT
                    && !((IHoverEvent) (Object) event).hasOffset())
            {
                ((DrawContext) (Object) this).drawTooltip(
                    textRenderer,
                    List.of(((HoverEvent.ShowText) event).value()),
                    x,
                    y);
                info.cancel();
            }
        }
    }

}

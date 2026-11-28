package me.earth.earthhack.vanilla.mixins;

import me.earth.earthhack.api.event.bus.instance.Bus;
import me.earth.earthhack.vanilla.GuiScreenHooks;
import me.earth.earthhack.impl.core.ducks.gui.IGuiContainer;
import me.earth.earthhack.impl.event.events.render.ToolTipEvent;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

@Mixin(HandledScreen.class)
public abstract class MixinGuiScreen
{
    @Inject(
        method = "drawMouseoverTooltip(Lnet/minecraft/client/gui/DrawContext;II)V",
        at = @At("HEAD"))
    private void drawHoveringTextHookHead(DrawContext context,
                                          int x,
                                          int y,
                                          CallbackInfo ci)
    {
        GuiScreenHooks.toolTipX = -1;
        GuiScreenHooks.toolTipY = -1;
        GuiScreenHooks.capturingToolTip = true;
    }

    @Inject(
        method = "drawMouseoverTooltip(Lnet/minecraft/client/gui/DrawContext;II)V",
        at = @At("TAIL"),
        locals = LocalCapture.CAPTURE_FAILHARD)
    private void drawHoveringTextHook(DrawContext context,
                                      int x,
                                      int y,
                                      CallbackInfo ci,
                                      ItemStack stack)
    {
        GuiScreenHooks.capturingToolTip = false;
        if (GuiScreenHooks.toolTipY == -1 || !(this instanceof IGuiContainer))
        {
            return;
        }

        Slot slot = ((IGuiContainer) this).getHoveredSlot();
        if (slot != null)
        {
            Bus.EVENT_BUS.post(new ToolTipEvent.Post(slot.getStack(),
                                                     GuiScreenHooks.toolTipX,
                                                     GuiScreenHooks.toolTipY));
        }
    }

}

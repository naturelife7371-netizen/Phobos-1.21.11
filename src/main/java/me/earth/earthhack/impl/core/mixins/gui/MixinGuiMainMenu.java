package me.earth.earthhack.impl.core.mixins.gui;

import me.earth.earthhack.impl.Earthhack;
import me.earth.earthhack.impl.commands.gui.EarthhackButton;
import me.earth.earthhack.pingbypass.PingBypass;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public abstract class MixinGuiMainMenu extends Screen
{
    private EarthhackButton earthhackButton;

    protected MixinGuiMainMenu()
    {
        super(Text.literal(""));
    }

    @Inject(
        method = "init",
        at = @At(
            value = "INVOKE",
            target = "Ljava/util/List;add(Ljava/lang/Object;)Z",
            ordinal = 2,
            shift = At.Shift.AFTER,
            remap = false))
    public void buttonHook(CallbackInfo info)
    {
        int x = 2; int y = 0; int w = 2;
        String quitText = Text.translatable("menu.quit").getString();

        for (Element element : this.children())
        {
            if (element instanceof ButtonWidget button
                    && button.getMessage().getString().equals(quitText))
            {
                x = button.getX();
                y = button.getY();
                w = button.getWidth();
                break;
            }
        }

        earthhackButton = this.addDrawableChild(
                new EarthhackButton(2500, x + w + 4, y));
    }

    /* Legacy actionPerformed/confirmClicked hooks were replaced by
       SimpleButton.onPress -> onClick(parent,id) in 1.21.11. EarthhackButton
       already opens CommandGui directly. */

    @Inject(
        method = "render(Lnet/minecraft/client/gui/DrawContext;IIF)V",
        at = @At("HEAD"))
    public void onDrawScreen(DrawContext context,
                             int mouseX,
                             int mouseY,
                             float partialTicks,
                             CallbackInfo ci)
    {
        if (PingBypass.isServer())
        {
            context.drawTextWithShadow(this.textRenderer,
                                       Text.literal("PingBypass-Server-"
                                                    + Earthhack.VERSION),
                                       2,
                                       2,
                                       0xFFFFFFFF);
        }
    }
}

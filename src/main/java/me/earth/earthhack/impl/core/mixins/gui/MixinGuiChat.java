package me.earth.earthhack.impl.core.mixins.gui;

import me.earth.earthhack.impl.core.ducks.gui.IGuiChat;
import me.earth.earthhack.impl.core.ducks.gui.IGuiNewChat;
import me.earth.earthhack.impl.managers.Managers;
import me.earth.earthhack.pingbypass.input.Mouse;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.gui.screen.ChatInputSuggestor;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ChatScreen.class)
public abstract class MixinGuiChat extends MixinGuiScreen implements IGuiChat
{
    @Shadow
    protected TextFieldWidget chatField;

    @Override
    public void accessSetText(String text, boolean shouldOverwrite)
    {
        if (shouldOverwrite)
        {
            this.chatField.setText(text);
        }
        else
        {
            this.chatField.write(text);
        }
    }

    @Inject(
        method = "render(Lnet/minecraft/client/gui/DrawContext;IIF)V",
        at = @At("HEAD"))
    public void drawScreenHook(DrawContext context,
                               int mouseX,
                               int mouseY,
                               float partialTicks,
                               CallbackInfo callbackInfo)
    {
        Managers.COMMANDS.renderCommandGui(
                chatField.getText(),
                chatField.getX(),
                chatField.getY());
    }

    /**
     * Legacy redirect of ChatInputSuggestor#refresh in keyTyped. 1.21.11
     * routes tab completion through ChatInputSuggestor#keyPressed instead, so
     * intercept that call and keep the old cancel-or-refresh semantics.
     */
    @Redirect(
        method = "keyPressed(Lnet/minecraft/client/input/KeyInput;)Z",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screen/ChatInputSuggestor;" +
                     "keyPressed(Lnet/minecraft/client/input/KeyInput;)Z"))
    protected boolean completerHook(ChatInputSuggestor completer,
                                    KeyInput input)
    {
        if (input.isTab())
        {
            if (Managers.COMMANDS.onTabComplete(chatField))
            {
                completer.refresh();
            }
            // Tab was handled by us: keep the vanilla suggestor from consuming
            // it again, exactly like the old refresh() redirect did.
            return true;
        }

        return completer.keyPressed(input);
    }

    @Inject(
        method = "mouseClicked(Lnet/minecraft/client/gui/Click;Z)Z",
        at = @At("HEAD"),
        cancellable = true)
    protected void mouseClickedHook(Click click,
                                    boolean doubled,
                                    CallbackInfoReturnable<Boolean> info)
    {
        int mouseButton = click.button();
        if (mouseButton == 1 || mouseButton == 2)
        {
            Text tc = ((IGuiNewChat) this.client.inGameHud.getChatHud())
                                  .getChatComponent(Mouse.getX(), Mouse.getY());
            if (this.handleClick(tc, mouseButton))
            {
                info.setReturnValue(true);
            }
        }
    }

    /* Not required anymore after the new parsing for commands.
    @Inject(
        method = "keyTyped",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/widget/TextFieldWidget;" +
                      "textboxKeyTyped(CI)Z",
            shift = At.Shift.BEFORE),
        cancellable = true)
    public void keyTypedHook(char typedChar, int keyCode, CallbackInfo info)
    {
        if (chatField.getText().startsWith(Commands.getPrefix())
                && typedChar == ' '
                && chatField.getText()
                             .charAt(chatField.getText().length() - 1) == ' ')
        {
            info.cancel();
        }
    }*/

}

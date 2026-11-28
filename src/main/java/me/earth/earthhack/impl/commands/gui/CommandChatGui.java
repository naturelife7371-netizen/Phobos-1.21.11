package me.earth.earthhack.impl.commands.gui;

import me.earth.earthhack.api.util.interfaces.Globals;
import me.earth.earthhack.impl.managers.Managers;
import me.earth.earthhack.impl.modules.client.commands.Commands;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.util.InputUtil;

public class CommandChatGui extends ChatScreen implements Globals
{
    public CommandChatGui()
    {
        super("", false);
    }

    @Override
    public boolean keyPressed(KeyInput input)
    {
        int keyCode = input.getKeycode();
        if (keyCode == InputUtil.GLFW_KEY_ESCAPE)
        {
            return false;
        }
        else if (keyCode == InputUtil.GLFW_KEY_ENTER
                || keyCode == InputUtil.GLFW_KEY_KP_ENTER)
        {
            String s = this.chatField.getText().trim();

            if (!s.isEmpty())
            {
                this.sendMessage(s, true);
            }

            return true;
        }

        return super.keyPressed(input);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta)
    {
        if (!this.chatField.getText().startsWith(Commands.getPrefix()))
        {
            this.chatField.setText(Commands.getPrefix()
                                        + chatField.getText());
        }

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    @SuppressWarnings("NullableProblems")
    public void sendMessage(String msg, boolean addToChat)
    {
        mc.inGameHud.getChatHud().addToMessageHistory(msg);
        this.setText(Commands.getPrefix());
        Managers.COMMANDS.applyCommand(msg);
    }

    public void setText(String text)
    {
        this.chatField.setText(text);
    }

    public void setFocused(boolean focused)
    {
        this.chatField.setFocused(focused);
    }

}

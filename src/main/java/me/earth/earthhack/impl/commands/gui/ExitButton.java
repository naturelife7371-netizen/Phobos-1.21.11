package me.earth.earthhack.impl.commands.gui;

import me.earth.earthhack.impl.gui.buttons.SimpleButton;
import net.minecraft.client.gui.screen.Screen;

public class ExitButton extends SimpleButton
{
    public ExitButton(int buttonID, int xPos, int yPos)
    {
        super(buttonID, xPos, yPos, 0, 80, 0, 100);
    }

    @Override
    public void onClick(Screen parent, int id)
    {
        if (parent instanceof CommandGui)
        {
            ((CommandGui) parent).onExit();
        }
    }

}

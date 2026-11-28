package me.earth.earthhack.impl.core.ducks.gui.util;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.List;

public interface IGuiDisconnected
{
    Screen getParentScreen();

    String getReason();

    Text getMessage();

    List<String> getMultilineMessage();
}

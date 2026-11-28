package me.earth.earthhack.impl.core.ducks.gui;

import net.minecraft.text.Text;

public interface IChatLine
{
    String getTimeStamp();

    void setComponent(Text component);
}

package me.earth.earthhack.impl.core.ducks.util;

/**
 * Duck interface for {@link net.minecraft.screen.ScreenHandler}.
 */
public interface IContainer
{

    void setTransactionID(short id);

    short getTransactionID();

}

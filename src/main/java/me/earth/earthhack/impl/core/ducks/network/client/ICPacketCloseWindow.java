package me.earth.earthhack.impl.core.ducks.network.client;

public interface ICPacketCloseWindow
{
    /** {@code windowId} was renamed to {@code syncId} in modern Yarn. */
    int getWindowId();
}

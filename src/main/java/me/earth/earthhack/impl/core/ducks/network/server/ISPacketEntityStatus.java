package me.earth.earthhack.impl.core.ducks.network.server;

public interface ISPacketEntityStatus
{
    int getEntityId();

    /** {@code logicOpcode} was renamed to {@code status}. */
    byte getLogicOpcode();
}

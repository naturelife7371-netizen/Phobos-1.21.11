package me.earth.earthhack.impl.core.ducks.network;

import net.minecraft.network.state.NetworkState;

/**
 * Replaces the old STATES_BY_CLASS lookup. 1.21.11 stores a single
 * {@link NetworkState} on each encoder handler instead of a class-to-state map.
 */
public interface IEnumConnectionState
{
    NetworkState<?> getState();
}

package me.earth.earthhack.impl.util.network;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.state.NetworkState;
import net.minecraft.network.state.PlayStateFactories;
import net.minecraft.registry.DynamicRegistryManager;

@SuppressWarnings("rawtypes")
public interface CustomPacket
{
    int getId() throws Exception;

    /**
     * In 1.12.2 this was the {@link net.minecraft.network.EnumConnectionState}
     * the packet belonged to. Yarn 1.21.11 replaced the enum with
     * {@link NetworkState} instances; custom payload packets are part of the
     * play state, so return the clientbound play state here. Implementors that
     * are serverbound override this with the serverbound play state.
     */
    default NetworkState getState()
    {
        return PlayStateFactories.S2C.bind(
            RegistryByteBuf.makeFactory(DynamicRegistryManager.EMPTY));
    }

}

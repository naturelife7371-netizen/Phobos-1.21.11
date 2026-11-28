package me.earth.earthhack.impl.core.ducks.network.client;

import net.minecraft.network.packet.CustomPayload;

public interface ICPacketCustomPayload
{
    /**
     * The raw PacketByteBuf data field was replaced by a typed
     * {@link CustomPayload} record component.
     */
    void setData(CustomPayload payload);
}

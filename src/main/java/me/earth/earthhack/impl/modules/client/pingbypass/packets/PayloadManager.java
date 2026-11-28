package me.earth.earthhack.impl.modules.client.pingbypass.packets;

import me.earth.earthhack.pingbypass.protocol.PbCustomPayload;

import me.earth.earthhack.impl.Earthhack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.s2c.common.CustomPayloadS2CPacket;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class PayloadManager
{
    private final Map<Short, PayloadReader> readers = new ConcurrentHashMap<>();

    public void onPacket(CustomPayloadS2CPacket packet)
    {
        PacketByteBuf buffer = PbCustomPayload.getBuffer(packet);

        short id;
        try
        {
            id = buffer.readShort();
        }
        catch (Exception e)
        {
            Earthhack.getLogger().error("Could not read id from PayloadPacket.");
            return;
        }

        PayloadReader reader = readers.get(id);
        if (reader == null)
        {
            Earthhack.getLogger().error("Couldn't find PayloadReader for ID: " + id);
            return;
        }

        try
        {
            reader.read(buffer);
        }
        catch (Throwable e)
        {
            e.printStackTrace();
        }
    }

    public void register(short id, PayloadReader reader)
    {
        readers.compute(id, (i, v) -> v == null ? reader : v.compose(reader));
    }

}

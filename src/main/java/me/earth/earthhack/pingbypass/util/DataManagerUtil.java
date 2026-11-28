package me.earth.earthhack.pingbypass.util;

import net.minecraft.entity.data.DataTracker;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.RegistryByteBuf;

import java.util.List;

// TODO: this is from the old PingBypass, check that this is not bullshit, maybe it can be done better?
public class DataManagerUtil
{
    public static void writeDataEntries(PacketByteBuf buffer,
                                        List<DataTracker.SerializedEntry<?>> entries)
    {
        if (entries != null)
        {
            for (DataTracker.SerializedEntry<?> dataentry : entries)
            {
                dataentry.write(new RegistryByteBuf(
                    buffer, PbPacketUtil.registryManager()));
            }
        }

        buffer.writeByte(255);
    }

}

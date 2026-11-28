package me.earth.earthhack.impl.modules.client.pingbypass.packets;

import net.minecraft.network.PacketByteBuf;

public interface PayloadReader
{
    void read(PacketByteBuf buffer);

    default PayloadReader compose(PayloadReader reader)
    {
        return buffer ->
        {
            this.read(buffer);
            buffer.resetReaderIndex();
            reader.read(buffer);
        };
    }

}

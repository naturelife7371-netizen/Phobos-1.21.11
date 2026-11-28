package me.earth.earthhack.pingbypass.protocol.c2s;

import me.earth.earthhack.pingbypass.protocol.C2SPacket;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.PacketByteBuf;

/**
 * Packet which contains serializes a String.
 */
public class AbstractC2SStringPacket extends C2SPacket {
    protected String string;

    public AbstractC2SStringPacket(int id) {
        super(id);
    }

    public AbstractC2SStringPacket(int id, String string) {
        super(id);
        this.string = string;
    }

    @Override
    public void readInnerBuffer(PacketByteBuf buffer) {
        this.string = buffer.readString(Short.MAX_VALUE);
    }

    @Override
    public void writeInnerBuffer(PacketByteBuf buffer) {
        buffer.writeString(this.string);
    }

    @Override
    public void execute(ClientConnection networkManager) {

    }

    public String getString() {
        return string;
    }

}

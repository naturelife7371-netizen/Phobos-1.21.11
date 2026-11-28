package me.earth.earthhack.pingbypass.protocol.c2s;

import me.earth.earthhack.pingbypass.protocol.C2SPacket;
import me.earth.earthhack.pingbypass.protocol.ProtocolIds;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.PacketByteBuf;

public class C2SJoinPacket extends C2SPacket {
    private String ip;

    public C2SJoinPacket() {
        super(ProtocolIds.C2S_JOIN);
    }

    public C2SJoinPacket(String ip) {
        super(ProtocolIds.C2S_JOIN);
        this.ip = ip;
    }

    @Override
    public void readInnerBuffer(PacketByteBuf buffer) {
        this.ip = buffer.readString(Short.MAX_VALUE);
    }

    @Override
    public void writeInnerBuffer(PacketByteBuf buffer) {
        buffer.writeString(this.ip);
    }

    @Override
    public void execute(ClientConnection networkManager) {

    }

}

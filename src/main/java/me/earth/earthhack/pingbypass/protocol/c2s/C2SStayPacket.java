package me.earth.earthhack.pingbypass.protocol.c2s;

import me.earth.earthhack.pingbypass.PingBypass;
import me.earth.earthhack.pingbypass.protocol.C2SPacket;
import me.earth.earthhack.pingbypass.protocol.ProtocolIds;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.s2c.common.DisconnectS2CPacket;
import net.minecraft.text.Text;

import java.io.IOException;

public class C2SStayPacket extends C2SPacket {
    public C2SStayPacket() {
        super(ProtocolIds.C2S_STAY);
    }

    @Override
    public void readInnerBuffer(PacketByteBuf buf) throws IOException {

    }

    @Override
    public void writeInnerBuffer(PacketByteBuf buf) throws IOException {

    }

    @Override
    @SuppressWarnings("unchecked")
    public void execute(ClientConnection networkManager) throws IOException {
        ClientConnection manager = PingBypass.getNetworkManager();
        if (manager != null) {
            PingBypass.setStay(true);
            Text reason = Text.literal("Quitting, PingBypass will stay connected.");
            manager.send(new DisconnectS2CPacket(reason), o -> manager.disconnect(reason));
        }
    }

}

package me.earth.earthhack.pingbypass.protocol.c2s;

import me.earth.earthhack.api.event.bus.instance.Bus;
import me.earth.earthhack.api.util.interfaces.Globals;
import me.earth.earthhack.impl.event.events.keyboard.KeyboardEvent;
import me.earth.earthhack.pingbypass.protocol.C2SPacket;
import me.earth.earthhack.pingbypass.protocol.ProtocolIds;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.PacketByteBuf;

import java.io.IOException;

public class C2SPostKeyPacket extends C2SPacket implements Globals {
    public C2SPostKeyPacket() {
        super(ProtocolIds.C2S_POST_KEYBOARD);
    }

    @Override
    public void readInnerBuffer(PacketByteBuf buf) throws IOException {

    }

    @Override
    public void writeInnerBuffer(PacketByteBuf buf) throws IOException {

    }

    @Override
    public void execute(ClientConnection networkManager) throws IOException {
        mc.execute(() -> Bus.EVENT_BUS.post(new KeyboardEvent.Post()));
    }

}

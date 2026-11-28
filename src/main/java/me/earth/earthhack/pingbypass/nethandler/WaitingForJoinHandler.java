package me.earth.earthhack.pingbypass.nethandler;

import me.earth.earthhack.pingbypass.protocol.PbCustomPayload;

import me.earth.earthhack.api.util.interfaces.Globals;
import me.earth.earthhack.pingbypass.protocol.ProtocolFactory;
import me.earth.earthhack.pingbypass.protocol.ProtocolFactoryImpl;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.c2s.play.ChatMessageC2SPacket;
import net.minecraft.network.packet.c2s.common.CustomPayloadC2SPacket;
import net.minecraft.network.packet.c2s.common.KeepAliveC2SPacket;
import net.minecraft.network.packet.s2c.common.KeepAliveS2CPacket;

public class WaitingForJoinHandler extends BaseNetHandler
    implements IPbNetHandler, Globals {
    private final ProtocolFactory factory = new ProtocolFactoryImpl();

    public WaitingForJoinHandler(ClientConnection manager) {
        super(manager, 100_000);
    }

    /*@Override
    public void update() {
        ClientWorld world = mc.world;
        ClientPlayerEntity player = mc.player;
        if (world != null && player != null) {
            // TODO: this is wonky
            networkManager.sendPacket(new S2CPositionPacket(player.posX, player.posY, player.posZ, player.rotationYaw, player.rotationPitch, player.onGround));
            networkManager.setNetHandler(new PbNetHandler(networkManager));
            WorldSender.sendWorld(world, networkManager);
        }
    }*/

    @Override
    public void processKeepAlive(KeepAliveC2SPacket packetIn) {
        timer.reset();
        networkManager.send(new KeepAliveS2CPacket(0));
    }

    @Override
    public void processChatMessage(ChatMessageC2SPacket packetIn) {

    }

    @Override
    public void processCustomPayload(CustomPayloadC2SPacket packetIn) {
        if ("PingBypass".equalsIgnoreCase(PbCustomPayload.getChannelName(packetIn))) {
            PacketByteBuf buffer = PbCustomPayload.getBuffer(packetIn);
            try {
                factory.handle(buffer, networkManager);
            } finally {
                buffer.release();
            }
        } else {
            // Ignored channels still own a buffer created by the codec.
            PbCustomPayload.getBuffer(packetIn).release();
        }
    }

}

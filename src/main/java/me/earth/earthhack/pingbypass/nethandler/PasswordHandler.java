package me.earth.earthhack.pingbypass.nethandler;

import me.earth.earthhack.pingbypass.protocol.PbCustomPayload;

import me.earth.earthhack.impl.core.ducks.network.IC00Handshake;
import me.earth.earthhack.pingbypass.PingBypass;
import me.earth.earthhack.pingbypass.protocol.PbPacket;
import me.earth.earthhack.pingbypass.protocol.ProtocolFactory;
import me.earth.earthhack.pingbypass.protocol.ProtocolFactoryImpl;
import me.earth.earthhack.pingbypass.protocol.c2s.C2SPasswordPacket;
import me.earth.earthhack.pingbypass.protocol.s2c.S2CPasswordPacket;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.c2s.common.CustomPayloadC2SPacket;
import net.minecraft.network.listener.TickablePacketListener;
import net.minecraft.text.Text;

import java.io.IOException;
import java.util.Random;
import java.util.concurrent.atomic.AtomicBoolean;

public class PasswordHandler extends BaseNetHandler
    implements IPbNetHandler, TickablePacketListener {
    private final ProtocolFactory factory = new ProtocolFactoryImpl();
    private final AtomicBoolean connected = new AtomicBoolean();
    private final IC00Handshake handshake;

    public PasswordHandler(ClientConnection networkManager, IC00Handshake handshake) {
        super(networkManager);
        this.handshake = handshake;
    }

    @Override
    public void update() {
        if (!connected.get()) {
            networkManager.send(new S2CPasswordPacket());
        }

        super.update();
    }

    @Override
    public void onCustomPayload(CustomPayloadC2SPacket packetIn) {
        PacketByteBuf buffer = PbCustomPayload.getBuffer(packetIn);
        try {
            synchronized (connected) {
                if ("PingBypass".equalsIgnoreCase(PbCustomPayload.getChannelName(packetIn))
                    && !connected.getAndSet(true)) {
                    try {
                        PbPacket<?> packet = factory.convert(buffer);
                        String password = PingBypass.CONFIG.getPassword();
                        if (password == null || password.isEmpty()) {
                            throw new IllegalStateException("PingBypass requires a password!");
                        }

                        if (packet instanceof C2SPasswordPacket) {
                            if (password.equals(((C2SPasswordPacket) packet).getString())) {
                                PbNetHandler.onLogin(networkManager, handshake);
                                return;
                            }

                            Thread.sleep(1 + new Random().nextInt(10)); // timing attacks idk
                            this.disconnect(Text.literal("Wrong password!"));
                        } else {
                            this.disconnect(Text.literal("Unexpected PingBypass packet: " + packet.getClass()));
                        }
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                        Thread.currentThread().interrupt();
                        this.disconnect(Text.literal(e.getMessage()));
                    } catch (IOException e) {
                        this.disconnect(Text.literal(e.getMessage()));
                    }
                }
            }
        } finally {
            // Includes ignored channels and payloads arriving after the first
            // one: the decoder always created a buffer owned by this payload.
            buffer.release();
        }
    }

}

package me.earth.earthhack.pingbypass.nethandler;

import me.earth.earthhack.impl.core.ducks.network.IC00Handshake;
import me.earth.earthhack.pingbypass.PingBypass;
import net.minecraft.network.state.LoginStates;
import net.minecraft.network.state.QueryStates;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.DisconnectionInfo;
import net.minecraft.network.listener.ServerHandshakePacketListener;
import net.minecraft.network.packet.c2s.handshake.ConnectionIntent;
import net.minecraft.network.packet.c2s.handshake.HandshakeC2SPacket;
import net.minecraft.SharedConstants;
import net.minecraft.network.packet.s2c.login.LoginDisconnectS2CPacket;
import net.minecraft.text.Text;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * {@link net.minecraft.server.network.ServerHandshakeNetworkHandler} for PingBypass.
 */
@SuppressWarnings("NullableProblems")
public class HandshakeHandler implements ServerHandshakePacketListener
{
    private static final Logger LOGGER = LogManager.getLogger(HandshakeHandler.class);

    private final ClientConnection networkManager;

    public HandshakeHandler(ClientConnection netManager)
    {
        this.networkManager = netManager;
    }

    @Override
    public void onHandshake(HandshakeC2SPacket packetIn)
    {
        boolean play = false;
        switch (packetIn.intendedState())
        {
            case LOGIN:
            case TRANSFER:
                play = packetIn.intendedState() == ConnectionIntent.TRANSFER;
                LOGGER.debug("Received LOGIN Handshake");
                this.networkManager.transitionOutbound(LoginStates.S2C);
                int expected = SharedConstants.getProtocolVersion();
                if (packetIn.protocolVersion() > expected)
                {
                    Text itextcomponent = Text.translatable("multiplayer.disconnect.outdated_server", "1.12.2");
                    this.networkManager.send(new LoginDisconnectS2CPacket(itextcomponent));
                    this.networkManager.disconnect(itextcomponent);
                }
                else if (packetIn.protocolVersion() < expected)
                {
                    Text itextcomponent = Text.translatable("multiplayer.disconnect.outdated_client", "1.12.2");
                    this.networkManager.send(new LoginDisconnectS2CPacket(itextcomponent));
                    this.networkManager.disconnect(itextcomponent);
                }
                else
                {
                    if (PingBypass.isConnected())
                    {
                        Text itextcomponent = Text.literal("This PingBypass server is already in use!");
                        this.networkManager.send(new LoginDisconnectS2CPacket(itextcomponent));
                        this.networkManager.disconnect(itextcomponent);
                    }
                    else
                    {
                        LoginHandler handler = new LoginHandler(
                            this.networkManager,
                            play ? new HandshakeInfo(packetIn) : null);
                        this.networkManager.transitionInbound(LoginStates.C2S, handler);
                    }
                }

                break;
            case STATUS:
                LOGGER.debug("Received STATUS Handshake");
                this.networkManager.transitionOutbound(QueryStates.S2C);
                this.networkManager.transitionInbound(QueryStates.C2S,
                    new StatusHandler(this.networkManager));
                break;
            default:
                throw new UnsupportedOperationException("Invalid intention " + packetIn.intendedState());
        }
    }

    @Override
    public boolean isConnectionOpen()
    {
        return this.networkManager.isOpen();
    }

    /**
     * Invoked when disconnecting, the parameter is a ChatComponent describing the reason for termination
     */
    @Override
    public void onDisconnected(DisconnectionInfo info)
    {

    }

    /** Adapts the immutable handshake packet to the legacy duck interface. */
    private static final class HandshakeInfo implements IC00Handshake {
        private final HandshakeC2SPacket packet;

        private HandshakeInfo(HandshakeC2SPacket packet) {
            this.packet = packet;
        }

        @Override
        public void cancelFML(boolean cancel) {
        }

        @Override
        public void setIP(String ip) {
        }

        @Override
        public void setPort(int port) {
        }

        @Override
        public String getIp() {
            return this.packet.address();
        }

        @Override
        public int getPort() {
            return this.packet.port();
        }
    }

}

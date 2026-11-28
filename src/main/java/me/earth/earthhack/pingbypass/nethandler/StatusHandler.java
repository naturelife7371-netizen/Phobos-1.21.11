package me.earth.earthhack.pingbypass.nethandler;

import me.earth.earthhack.pingbypass.PingBypass;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.DisconnectionInfo;
import net.minecraft.network.listener.ServerQueryPacketListener;
import net.minecraft.network.packet.c2s.query.QueryPingC2SPacket;
import net.minecraft.network.packet.c2s.query.QueryRequestC2SPacket;
import net.minecraft.network.packet.s2c.query.PingResultS2CPacket;
import net.minecraft.network.packet.s2c.query.QueryResponseS2CPacket;
import net.minecraft.text.Text;

@SuppressWarnings("NullableProblems")
public class StatusHandler implements ServerQueryPacketListener
{
    private static final Text EXIT_MESSAGE = Text.literal("Status request has been handled.");
    private final ClientConnection networkManager;
    private boolean handled;

    public StatusHandler(ClientConnection netManager)
    {
        this.networkManager = netManager;
    }

    @Override
    public boolean isConnectionOpen()
    {
        return this.networkManager.isOpen();
    }

    /**
     * Invoked when disconnecting, the parameter is a ChatComponent d
     */
    @Override
    public void onDisconnected(DisconnectionInfo info)
    {
    }

    @Override
    public void onRequest(QueryRequestC2SPacket packetIn)
    {
        if (this.handled)
        {
            this.networkManager.disconnect(EXIT_MESSAGE);
        }
        else
        {
            this.handled = true;
            this.networkManager.send(new QueryResponseS2CPacket(PingBypass.INFO.getResponse()));
        }
    }

    @Override
    public void onQueryPing(QueryPingC2SPacket packetIn)
    {
        this.networkManager.send(new PingResultS2CPacket(packetIn.getStartTime()));
        this.networkManager.disconnect(EXIT_MESSAGE);
    }

}

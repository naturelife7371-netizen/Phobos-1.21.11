package me.earth.earthhack.pingbypass.nethandler;

import me.earth.earthhack.impl.util.math.StopWatch;
import me.earth.earthhack.pingbypass.PingBypass;
import me.earth.earthhack.impl.util.network.ServerUtil;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.DisconnectionInfo;
import net.minecraft.network.NetworkPhase;
import net.minecraft.network.NetworkSide;
import net.minecraft.network.packet.s2c.common.DisconnectS2CPacket;
import net.minecraft.network.listener.TickablePacketListener;
import net.minecraft.text.Text;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class BaseNetHandler implements TickablePacketListener {
    private static final Logger LOGGER = LogManager.getLogger(BaseNetHandler.class);
    protected final StopWatch timer = new StopWatch().reset();
    protected final ClientConnection networkManager;
    private final long timeout;

    public BaseNetHandler(ClientConnection networkManager)
    {
        this(networkManager, 30_000);
    }

    public BaseNetHandler(ClientConnection networkManager, long timeout)
    {
        this.networkManager = networkManager;
        this.timeout = timeout;
    }

    public void update()
    {
        if (timer.passed(timeout))
        {
            this.disconnect(Text.literal("Timed out!"));
        }
    }

    @Override
    public void tick()
    {
        this.update();
    }

    @Override
    public NetworkSide getSide()
    {
        return NetworkSide.SERVERBOUND;
    }

    @Override
    public NetworkPhase getPhase()
    {
        return NetworkPhase.PLAY;
    }

    @Override
    public boolean isConnectionOpen()
    {
        return this.networkManager.isOpen();
    }

    @Override
    public void onDisconnected(DisconnectionInfo info)
    {
        LOGGER.info("Quitting: " + info.reason().getString());
        if (!PingBypass.isStaying()) {
            ServerUtil.disconnectFromMC("PingBypass Client has disconnected.");
        }

        PingBypass.setConnected(false);
        PingBypass.setStay(false);
    }

    @SuppressWarnings("unchecked")
    public void disconnect(Text reason)
    {
        try
        {
            LOGGER.info("Disconnecting {}: {}",
                        this.getConnectionInfo(), reason.getString());
            if (this instanceof LoginHandler) {
                this.networkManager.send(
                    new net.minecraft.network.packet.s2c.login.LoginDisconnectS2CPacket(reason));
                networkManager.disconnect(reason);
            } else {
                this.networkManager.send(
                    new DisconnectS2CPacket(reason),
                    o -> networkManager.disconnect(reason));
            }
        }
        catch (Exception exception)
        {
            LOGGER.error("Error whilst disconnecting player", exception);
        }
    }

    public String getConnectionInfo()
    {
        return "";
    }

}

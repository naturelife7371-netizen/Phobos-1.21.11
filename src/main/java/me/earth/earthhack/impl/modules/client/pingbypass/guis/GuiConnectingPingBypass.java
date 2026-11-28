package me.earth.earthhack.impl.modules.client.pingbypass.guis;

import me.earth.earthhack.api.cache.ModuleCache;
import me.earth.earthhack.api.cache.SettingCache;
import me.earth.earthhack.api.setting.settings.StringSetting;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.client.pingbypass.PingBypassModule;
import me.earth.earthhack.impl.util.text.IdleUtil;
import net.minecraft.SharedConstants;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.DisconnectedScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.network.ClientLoginNetworkHandler;
import net.minecraft.client.network.CookieStorage;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.client.world.ClientChunkLoadProgress;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.NetworkingBackend;
import net.minecraft.network.packet.c2s.handshake.ConnectionIntent;
import net.minecraft.network.packet.c2s.handshake.HandshakeC2SPacket;
import net.minecraft.network.packet.c2s.login.LoginHelloC2SPacket;
import net.minecraft.text.Text;
import net.minecraft.util.profiler.MultiValueDebugSampleLogImpl;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.UnknownHostException;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * ConnectScreen for pingbypass.
 */
public class GuiConnectingPingBypass extends Screen
{
    private static final AtomicInteger CONNECTION_ID = new AtomicInteger(0);
    private static final Logger LOGGER = LogManager.getLogger();

    private static final SettingCache<String, StringSetting, PingBypassModule> IP =
     Caches.getSetting(PingBypassModule.class, StringSetting.class, "IP", "Proxy-IP");
    private static final ModuleCache<PingBypassModule> PINGBYPASS =
     Caches.getModule(PingBypassModule.class);

    private ClientConnection networkManager;
    private boolean cancel;
    private final Screen previousGuiScreen;
    private final MinecraftClient mc;

    public GuiConnectingPingBypass(Screen parent, MinecraftClient mcIn,
                                   ServerInfo serverDataIn)
    {
        super(Text.literal("Connecting..."));
        this.mc = mcIn;
        this.previousGuiScreen = parent;
        mcIn.joinWorld(null);
        ServerAddress serveraddress = ServerAddress.parse(serverDataIn.address);
        this.connect(
            IP.getValue(),
            PINGBYPASS.returnIfPresent(PingBypassModule::getPort, 25565),
            serveraddress.getAddress(),
            serveraddress.getPort(),
            serverDataIn);
    }

    public GuiConnectingPingBypass(Screen parent, MinecraftClient mcIn,
                                   String ip, int port)
    {
        super(Text.literal("Connecting..."));
        this.mc = mcIn;
        this.previousGuiScreen = parent;
        mcIn.joinWorld(null);
        ServerInfo serverData = new ServerInfo(
            "PingBypass", ip + ":" + port, ServerInfo.ServerType.OTHER);
        this.connect(
            IP.getValue(),
            PINGBYPASS.returnIfPresent(PingBypassModule::getPort, 25565),
            ip,
            port,
            serverData);
    }

    /**
     * Connects to the given server via PingBypass.
     *
     * @param proxyIP the pingbypass ip.
     * @param proxyPort the pingbypass port.
     * @param actualIP ip of the server we want to connect to.
     * @param actualPort port of the server we want to connect to.
     */
    private void connect(final String proxyIP, final int proxyPort,
                         final String actualIP, final int actualPort,
                         final ServerInfo serverData)
    {
        LOGGER.info("Connecting to PingBypass: {}, {}", proxyIP, proxyPort);
        (new Thread("Server Connector #" + CONNECTION_ID.incrementAndGet())
        {
            public void run()
            {
                InetAddress inetaddress = null;

                try
                {
                    if (cancel)
                    {
                        return;
                    }

                    inetaddress = InetAddress.getByName(proxyIP);
                    networkManager = ClientConnection.connect(
                        new InetSocketAddress(inetaddress, proxyPort),
                        NetworkingBackend.remote(mc.options.shouldUseNativeTransport()),
                        new MultiValueDebugSampleLogImpl(0));
                    networkManager.setInitialPacketListener(
                        new ClientLoginNetworkHandler(
                            networkManager, mc, serverData, previousGuiScreen,
                            true, Duration.ZERO, status -> {},
                            new ClientChunkLoadProgress(),
                            new CookieStorage(Map.of(), Map.of(), false)));

                    boolean old = PINGBYPASS.returnIfPresent(PingBypassModule::isOld, false);
                    // TRANSFER replaces the old magic PLAY handshake state.
                    ConnectionIntent intent = old
                        || (actualIP.equalsIgnoreCase(proxyIP) && actualPort == proxyPort)
                        ? ConnectionIntent.LOGIN : ConnectionIntent.TRANSFER;
                    networkManager.send(new HandshakeC2SPacket(
                        SharedConstants.getProtocolVersion(), actualIP, actualPort, intent));

                    var session = mc.getSession();
                    networkManager.send(new LoginHelloC2SPacket(
                        session.getUsername(), session.getUuidOrNull()));
                }
                catch (UnknownHostException e)
                {
                    if (cancel)
                    {
                        return;
                    }

                    LOGGER.error("Couldn't connect to PingBypass", e);
                    mc.execute(() ->
                        mc.setScreen(new DisconnectedScreen(
                            previousGuiScreen,
                            Text.translatable("connect.failed"),
                            Text.translatable("disconnect.genericReason", "Unknown host"))));
                }
                catch (Exception exception)
                {
                    if (cancel)
                    {
                        return;
                    }

                    LOGGER.error("Couldn't connect to PingBypass", exception);
                    String s = exception.toString();

                    if (inetaddress != null)
                    {
                        String s1 = inetaddress + ":" + proxyPort;
                        s = s.replace(s1, "");
                    }

                    String finalS = s;
                    mc.execute(() ->
                        mc.setScreen(new DisconnectedScreen(
                            previousGuiScreen,
                            Text.translatable("connect.failed"),
                            Text.translatable("disconnect.genericReason", finalS))));
                }
            }
        }).start();
    }

    @Override
    public void tick()
    {
        if (this.networkManager != null)
        {
            if (this.networkManager.isOpen())
            {
                this.networkManager.tick();
            }
            else
            {
                this.networkManager.handleDisconnection();
            }
        }
    }

    @Override
    protected void init()
    {
        this.addDrawableChild(ButtonWidget
            .builder(Text.translatable("gui.cancel"), button -> this.actionPerformed())
            .dimensions(this.width / 2 - 100, this.height / 4 + 120 + 12, 200, 20)
            .build());
    }

    private void actionPerformed()
    {
        this.cancel = true;

        if (this.networkManager != null)
        {
            this.networkManager.disconnect(Text.literal("Aborted"));
        }

        this.mc.setScreen(this.previousGuiScreen);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float partialTicks)
    {
        // Screen.render() already renders the background in 1.21.11.
        String message = this.networkManager == null
            ? "Authentication" : "Loading PingBypass";
        String dots = IdleUtil.getDots();
        context.drawCenteredTextWithShadow(
            this.textRenderer, message + dots,
            this.width / 2 + dots.length(), this.height / 2 - 50, 16777215);
        super.render(context, mouseX, mouseY, partialTicks);
    }
}

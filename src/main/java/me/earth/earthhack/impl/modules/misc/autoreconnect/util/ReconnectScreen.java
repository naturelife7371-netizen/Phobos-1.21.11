package me.earth.earthhack.impl.modules.misc.autoreconnect.util;

import me.earth.earthhack.api.cache.ModuleCache;
import me.earth.earthhack.impl.core.ducks.gui.util.IGuiDisconnected;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.client.pingbypass.PingBypassModule;
import me.earth.earthhack.impl.modules.client.pingbypass.guis.GuiConnectingPingBypass;
import me.earth.earthhack.impl.util.math.MathUtil;
import me.earth.earthhack.impl.util.math.StopWatch;
import me.earth.earthhack.impl.util.text.TextColor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.DisconnectedScreen;
import net.minecraft.client.gui.screen.multiplayer.ConnectScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.network.CookieStorage;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.text.Text;

import java.util.Map;

public class ReconnectScreen extends DisconnectedScreen
{
    private static final ModuleCache<PingBypassModule> PINGBYPASS =
            Caches.getModule(PingBypassModule.class);
    private static final MinecraftClient mc = MinecraftClient.getInstance();

    /** Timer measuring handling the delay. */
    private final StopWatch timer = new StopWatch();
    /** Accessor for the parentGui to get Screen, Reason and Message from. */
    private final IGuiDisconnected parent;
    /** The ServerInfo we reconnect to. */
    private final ServerInfo data;
    /** The delay until we reconnect. */
    private final int delay;
    /** A button to turn reconnecting on and off. */
    private ButtonWidget reconnectButton;
    /** Marks if no data is available. */
    private boolean noData;
    /** Marks if we should reconnect. */
    private boolean reconnect;
    /** Marks the time we stopped the timer */
    private long time;

    public ReconnectScreen(IGuiDisconnected parent,
                           ServerInfo serverData,
                           int delay)
    {
        super(parent.getParentScreen(),
                Text.literal(parent.getReason()),
                parent.getMessage());
        this.parent    = parent;
        this.data      = serverData;
        this.delay     = delay;
        this.reconnect = true;
        this.time = System.currentTimeMillis();
        timer.reset();
    }

    @Override
    protected void init()
    {
        super.init();
        this.clearChildren();
        int textHeight = ((IGuiDisconnected) this).getMultilineMessage().size()
                * textRenderer.fontHeight;
        int y = Math.min(height / 2 + textHeight / 2 + textRenderer.fontHeight,
                height - 30);

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal((data == null ? TextColor.RED : TextColor.WHITE)
                        + "Reconnect"),
                button -> connect())
                .dimensions(width / 2 - 100, y, 200, 20)
                .build());

        reconnectButton = this.addDrawableChild(ButtonWidget.builder(
                Text.literal(getButtonString()),
                button ->
                {
                    reconnect = !reconnect;
                    this.time = timer.getTime();
                    reconnectButton.setMessage(
                            Text.literal(getButtonString()));
                })
                .dimensions(width / 2 - 100, y + 23, 200, 20)
                .build());

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal(I18n.translate("gui.toMenu")),
                button -> mc.setScreen(new MultiplayerScreen(null)))
                .dimensions(width / 2 - 100, y + 46, 200, 20)
                .build());
    }

    @Override
    public void tick()
    {
        if (!reconnect)
        {
            timer.setTime(System.currentTimeMillis() - time);
        }

        if (noData)
        {
            if (timer.passed(3000))
            {
                mc.setScreen(new MultiplayerScreen(null));
            }
        }
        else if (timer.passed(delay) && reconnect)
        {
            connect();
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY,
                       float deltaTicks)
    {
        super.render(context, mouseX, mouseY, deltaTicks);
        String text = getReconnectString();
        context.drawTextWithShadow(textRenderer, text,
                (int) (width / 2.0f - textRenderer.getWidth(text) / 2.0f),
                16,
                0xffffffff);
    }

    private void connect()
    {
        ServerInfo serverData = data == null ? mc.getCurrentServerEntry() : data;
        if (serverData != null)
        {
            if (PINGBYPASS.isEnabled())
            {
                mc.setScreen(new GuiConnectingPingBypass(
                        parent.getParentScreen(), mc, serverData));
            }
            else
            {
                ConnectScreen.connect(parent.getParentScreen(), mc,
                        ServerAddress.parse(serverData.address), serverData,
                        false,
                        new CookieStorage(Map.of(), Map.of(), false));
            }
        }
        else
        {
            noData = true;
            timer.reset();
        }
    }

    private String getButtonString()
    {
        return "AutoReconnect: "
                + (reconnect ? TextColor.GREEN + "On" : TextColor.RED + "Off");
    }

    private String getReconnectString()
    {
        float time = MathUtil.round((delay -
                (reconnect ? timer.getTime() : this.time)) / 1000.0f, 1);
        return  noData
                    ? (TextColor.RED + "No ServerInfo found!")
                    : ("Reconnecting in " + (time <= 0 ? "0.0" : time) + "s.");
    }

}

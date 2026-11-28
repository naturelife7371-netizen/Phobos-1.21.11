package me.earth.earthhack.impl.modules.misc.autolog.util;

import me.earth.earthhack.api.cache.ModuleCache;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.client.pingbypass.PingBypassModule;
import me.earth.earthhack.impl.modules.client.pingbypass.guis.GuiConnectingPingBypass;
import me.earth.earthhack.impl.modules.misc.autolog.AutoLog;
import me.earth.earthhack.impl.util.text.TextColor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.multiplayer.ConnectScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.network.CookieStorage;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.text.Text;

import java.util.Map;

public class LogScreen extends Screen
{
    private static final ModuleCache<PingBypassModule> PINGBYPASS =
            Caches.getModule(PingBypassModule.class);
    private static final MinecraftClient mc = MinecraftClient.getInstance();

    private final AutoLog autoLog;
    private final ServerInfo data;
    private final String message;
    private ButtonWidget autoLogButton;
    private final int textHeight;

    public LogScreen(AutoLog autoLog, String message, ServerInfo data)
    {
        super(Text.literal("Disconnected"));
        this.autoLog = autoLog;
        this.message = message;
        this.data = data;
        this.textHeight = mc.textRenderer.fontHeight;
    }

    @Override
    public boolean keyPressed(KeyInput input)
    {
        return false;
    }

    @Override
    protected void init()
    {
        int y = Math.min(height / 2 + textHeight / 2 + textHeight,
                height - 30);

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal((data == null ? TextColor.RED : TextColor.WHITE)
                        + "Reconnect"),
                button -> reconnect())
                .dimensions(width / 2 - 100, y, 200, 20)
                .build());

        autoLogButton = this.addDrawableChild(ButtonWidget.builder(
                Text.literal(getButtonString()),
                button ->
                {
                    autoLog.toggle();
                    autoLogButton.setMessage(Text.literal(getButtonString()));
                })
                .dimensions(width / 2 - 100, y + 23, 200, 20)
                .build());

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Back to server list"),
                button -> mc.setScreen(new MultiplayerScreen(null)))
                .dimensions(width / 2 - 100, y + 46, 200, 20)
                .build());
    }

    private void reconnect()
    {
        if (data == null)
        {
            return;
        }

        if (PINGBYPASS.isEnabled())
        {
            mc.setScreen(new GuiConnectingPingBypass(
                    new TitleScreen(), mc, data));
        }
        else
        {
            ConnectScreen.connect(new TitleScreen(), mc,
                    ServerAddress.parse(data.address), data, false,
                    new CookieStorage(Map.of(), Map.of(), false));
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY,
                       float deltaTicks)
    {
        // Screen.render() already renders the background in 1.21.11.
        context.drawCenteredTextWithShadow(textRenderer,
                Text.literal(message),
                width / 2,
                height / 2 - textHeight / 2 - textHeight * 2,
                0xffffffff);
        super.render(context, mouseX, mouseY, deltaTicks);
    }

    private String getButtonString()
    {
        return "AutoLog: " + (autoLog.isEnabled()
                ? TextColor.GREEN + "On"
                : TextColor.RED + "Off");
    }

}

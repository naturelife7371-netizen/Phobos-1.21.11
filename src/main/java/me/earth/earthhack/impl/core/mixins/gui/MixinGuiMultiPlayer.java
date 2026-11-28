package me.earth.earthhack.impl.core.mixins.gui;

import me.earth.earthhack.api.cache.ModuleCache;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.client.autoconfig.AutoConfig;
import me.earth.earthhack.impl.modules.client.pingbypass.PingBypassModule;
import me.earth.earthhack.impl.modules.client.pingbypass.guis.GuiAddPingBypass;
import me.earth.earthhack.impl.modules.client.pingbypass.guis.GuiConnectingPingBypass;
import me.earth.earthhack.impl.util.text.TextColor;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MultiplayerScreen.class)
public abstract class MixinGuiMultiPlayer extends Screen
{
    private static final ModuleCache<PingBypassModule> PINGBYPASS =
            Caches.getModule(PingBypassModule.class);
    private static final ModuleCache<AutoConfig> CONFIG =
            Caches.getModule(AutoConfig.class);

    private ButtonWidget pingBypassButton;

    protected MixinGuiMultiPlayer()
    {
        super(Text.literal(""));
    }

    /** Legacy createButtons -> 1.21.11 init. */
    @Inject(method = "init", at = @At("HEAD"))
    public void createButtonsHook(CallbackInfo info)
    {
        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("PingBypass Options"),
                button -> this.client.setScreen(new GuiAddPingBypass(this)))
            .position(width - 24, 5)
            .size(100, 20)
            .build());

        pingBypassButton = this.addDrawableChild(ButtonWidget.builder(
                Text.literal(getDisplayString()),
                button -> {
                    PINGBYPASS.toggle();
                    button.setMessage(Text.literal(getDisplayString()));
                })
            .position(width - 126, 5)
            .size(100, 20)
            .build());
    }

    /* Legacy actionPerformed/confirmClicked hooks are obsolete: button
       callbacks are supplied directly in init(), and GuiAddPingBypass handles
       its own Done/Cancel actions. */

    /** Legacy connectToServer -> MultiplayerScreen.connect. */
    @Inject(
        method = "connect(Lnet/minecraft/client/network/ServerInfo;)V",
        at = @At("HEAD"),
        cancellable = true)
    public void connectToServerHook(ServerInfo data, CallbackInfo info)
    {
        if (CONFIG.isEnabled())
        {
            CONFIG.get().onConnect(data.address);
        }

        if (PINGBYPASS.isEnabled())
        {
            this.client.setScreen(
                    new GuiConnectingPingBypass(this, this.client, data));
            info.cancel();
        }
    }

    private String getDisplayString()
    {
        return "PingBypass: " + (PINGBYPASS.isEnabled()
                ? TextColor.GREEN + "On"
                : TextColor.RED + "Off");
    }
}

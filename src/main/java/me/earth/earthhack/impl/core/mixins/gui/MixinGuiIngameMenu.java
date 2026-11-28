package me.earth.earthhack.impl.core.mixins.gui;

import me.earth.earthhack.api.cache.ModuleCache;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.client.pingbypass.PingBypassModule;
import me.earth.earthhack.pingbypass.protocol.c2s.C2SStayPacket;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameMenuScreen.class)
public abstract class MixinGuiIngameMenu extends Screen
{
    private static final ModuleCache<PingBypassModule> PING_BYPASS =
        Caches.getModule(PingBypassModule.class);

    private ButtonWidget disconnectButton;

    protected MixinGuiIngameMenu()
    {
        super(Text.literal(""));
    }

    @Inject(method = "init", at = @At("RETURN"))
    public void initGuiHook(CallbackInfo ci)
    {
        if (PING_BYPASS.isEnabled() && !PING_BYPASS.get().isOld())
        {
            // TODO: i think other mods might add another button here too. Add that button dynamically?
            this.disconnectButton = this.addDrawableChild(
                    ButtonWidget.builder(
                            Text.literal("Disconnect from PingBypass"),
                            button -> this.disconnect())
                        .position(this.width / 2 - 100, this.height / 4 + 152)
                        .size(200, 20)
                        .build());
        }
    }

    private void disconnect()
    {
        if (this.client.player != null
                && PING_BYPASS.isEnabled()
                && !PING_BYPASS.get().isOld())
        {
            this.client.player.networkHandler.sendPacket(new C2SStayPacket());
            boolean flag = this.client.isIntegratedServerRunning();
            boolean flag1 = this.client.isRealmsEnabled();
            this.disconnectButton.active = false;
            this.client.world.disconnect(Text.literal("disconnect.quit.toMenu"));
            this.client.joinWorld(null);

            if (flag)
            {
                this.client.setScreen(new TitleScreen());
            }
            else if (flag1)
            {
                // RealmsBridge was removed; the closest available hook is the
                // multiplayer menu used for every other remote disconnect.
                this.client.setScreen(new MultiplayerScreen(new TitleScreen()));
            }
            else
            {
                this.client.setScreen(new MultiplayerScreen(new TitleScreen()));
            }
        }
    }
}

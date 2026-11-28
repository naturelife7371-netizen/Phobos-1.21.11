package me.earth.earthhack.fabric;

import me.earth.earthhack.api.module.Module;
import me.earth.earthhack.client.gui.ClickGuiScreen;
import me.earth.earthhack.client.gui.SettingScreen;
import me.earth.earthhack.impl.Earthhack;
import me.earth.earthhack.impl.managers.Managers;
import me.earth.earthhack.impl.modules.client.clickgui.ClickGui;
import me.earth.earthhack.tweaker.launch.DevArguments;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.util.Window;
import org.lwjgl.glfw.GLFW;

/** Fabric 1.21.11 client entrypoint for the clean 1.12.2 port. */
public final class EarthHackClient implements ClientModInitializer {
    private static boolean previousGuiKey;

    @Override
    public void onInitializeClient() {
        DevArguments.registerDefaults();
        DevArguments.getInstance().loadArguments();
        Earthhack.preInit();
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.world == null) {
                return;
            }
            Window window = client.getWindow();
            boolean guiKey = InputUtil.isKeyPressed(window, GLFW.GLFW_KEY_RIGHT_SHIFT);
            Module clickGui = null;
            for (Module module : Managers.MODULES.getRegistered()) {
                if (module instanceof ClickGui) {
                    clickGui = module;
                    break;
                }
            }

            // A key pressed while a GUI is waiting for a BIND belongs to that
            // GUI. Toggling ClickGui here used to close the screen before the
            // vanilla keyPressed callback could write the bind.
            Screen screen = client.currentScreen;
            boolean listening = (screen instanceof SettingScreen
                    && ((SettingScreen) screen).isListeningForInput())
                    || (screen instanceof ClickGuiScreen
                    && ((ClickGuiScreen) screen).isListeningForInput());

            // Right Shift is only a fallback for configs where ClickGui has no
            // bind; a configured bind is handled by KeyBoardManager, so it is
            // not toggled twice.
            if (guiKey && !previousGuiKey && clickGui != null
                    && clickGui.key() < 0 && !listening) {
                clickGui.toggle();
            }
            previousGuiKey = guiKey;
            // All configured binds are handled once by KeyBoardManager via the
            // KeyboardEvent mixin. Polling them here as well toggled a module
            // twice for a single key press (open then immediately close).
        });
    }
}

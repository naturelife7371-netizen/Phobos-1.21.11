package me.earth.earthhack.fabric;

import me.earth.earthhack.api.module.Module;
import me.earth.earthhack.impl.Earthhack;
import me.earth.earthhack.impl.managers.Managers;
import me.earth.earthhack.impl.modules.client.clickgui.ClickGui;
import me.earth.earthhack.tweaker.launch.DevArguments;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.util.Window;
import org.lwjgl.glfw.GLFW;

import java.util.HashMap;
import java.util.Map;

/** Fabric 1.21.11 client entrypoint for the clean 1.12.2 port. */
public final class EarthHackClient implements ClientModInitializer {
    private static boolean previousGuiKey;
    private static final Map<Integer, Boolean> PREVIOUS = new HashMap<>();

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

            // Right Shift is only a fallback for configs where ClickGui has no
            // bind; a configured bind is handled by the loop below so it is not
            // toggled twice.
            if (guiKey && !previousGuiKey && clickGui != null && clickGui.key() < 0) {
                clickGui.toggle();
            }
            previousGuiKey = guiKey;

            for (Module module : Managers.MODULES.getRegistered()) {
                int key = module.key();
                if (key < 0) {
                    continue;
                }
                boolean down = InputUtil.isKeyPressed(window, key);
                if (down && !Boolean.TRUE.equals(PREVIOUS.get(key))) {
                    module.toggle();
                }
                PREVIOUS.put(key, down);
            }
        });
    }
}

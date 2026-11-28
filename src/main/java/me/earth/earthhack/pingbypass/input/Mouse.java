package me.earth.earthhack.pingbypass.input;

import me.earth.earthhack.pingbypass.PingBypass;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Mouse access used by the PingBypass protocol. LWJGL2 input was replaced by
 * GLFW in 1.21.11, so button state and cursor coordinates are read from the
 * Minecraft window. The PingBypass state map overrides the real button state
 * while connected to a PingBypass server.
 */
public class Mouse {
    private static final Map<Integer, Boolean> STATES = new ConcurrentHashMap<>();

    public static boolean isButtonDown(int button) {
        if (PingBypass.isConnected()) {
            return STATES.getOrDefault(button, false);
        }

        MinecraftClient client = MinecraftClient.getInstance();
        return client != null && client.getWindow() != null
                && GLFW.glfwGetMouseButton(client.getWindow().getHandle(), button)
                    == GLFW.GLFW_PRESS;
    }

    public static void setButtonDown(int button, boolean down) {
        STATES.put(button, down);
    }

    public static int getX() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.getWindow() == null) {
            return 0;
        }

        double[] x = new double[1];
        GLFW.glfwGetCursorPos(client.getWindow().getHandle(), x, null);
        return (int) x[0];
    }

    public static int getY() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.getWindow() == null) {
            return 0;
        }

        double[] y = new double[1];
        GLFW.glfwGetCursorPos(client.getWindow().getHandle(), null, y);
        return (int) y[0];
    }

    public static int getDWheel() {
        // GLFW delivers scroll as a callback with an offset; there is no
        // polling equivalent for the LWJGL2 getDWheel() call.
        return 0;
    }

    public static void setGrabbed(boolean grabbed) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client != null && client.getWindow() != null) {
            InputUtil.setCursorParameters(client.getWindow(),
                grabbed ? GLFW.GLFW_CURSOR_DISABLED : GLFW.GLFW_CURSOR_NORMAL,
                0.0, 0.0);
        }
    }

    public static void clear() {
        STATES.clear();
    }

}

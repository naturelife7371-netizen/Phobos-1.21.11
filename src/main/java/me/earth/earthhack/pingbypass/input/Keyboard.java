package me.earth.earthhack.pingbypass.input;

import me.earth.earthhack.pingbypass.PingBypass;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Keyboard access used by the PingBypass protocol.
 *
 * <p>The LWJGL2 keyboard of 1.12.2 does not exist in 1.21.11. Key codes, key
 * names and the current key state are provided by the already ported helper
 * in {@code api.util.bind}, which uses GLFW codes and {@link
 * net.minecraft.client.util.InputUtil}. The PingBypass state map still
 * overrides real keyboard state while connected to a PingBypass server.</p>
 */
public class Keyboard {
    private static final Map<Integer, Boolean> STATES = new ConcurrentHashMap<>();

    public static int getKeyboardSize() {
        return me.earth.earthhack.api.util.bind.Keyboard.getKeyboardSize();
    }

    public static String getKeyName(int key) {
        return me.earth.earthhack.api.util.bind.Keyboard.getKeyName(key);
    }

    public static int getRControl() {
        return me.earth.earthhack.api.util.bind.Keyboard.getRControl();
    }

    public static int getLControl() {
        return me.earth.earthhack.api.util.bind.Keyboard.getLControl();
    }

    public static int getLMenu() {
        return me.earth.earthhack.api.util.bind.Keyboard.getLMenu();
    }

    public static int getEscape() {
        return me.earth.earthhack.api.util.bind.Keyboard.getEscape();
    }

    public static int getSpace() {
        return me.earth.earthhack.api.util.bind.Keyboard.getSpace();
    }

    public static int getDelete() {
        return me.earth.earthhack.api.util.bind.Keyboard.getDelete();
    }

    public static int getNone() {
        return me.earth.earthhack.api.util.bind.Keyboard.getNone();
    }

    public static int getKeyV() {
        return me.earth.earthhack.api.util.bind.Keyboard.getKeyV();
    }

    public static void enableRepeatEvents(boolean enable) {
        me.earth.earthhack.api.util.bind.Keyboard.enableRepeatEvents(enable);
    }

    public static boolean getEventKeyState() {
        return me.earth.earthhack.api.util.bind.Keyboard.getEventKeyState();
    }

    public static int getEventKey() {
        return me.earth.earthhack.api.util.bind.Keyboard.getEventKey();
    }

    public static char getEventCharacter() {
        return me.earth.earthhack.api.util.bind.Keyboard.getEventCharacter();
    }

    public static int getKeyIndex(String string) {
        return me.earth.earthhack.api.util.bind.Keyboard.getKeyIndex(string);
    }

    public static int getKeyM() {
        return me.earth.earthhack.api.util.bind.Keyboard.getKeyM();
    }

    public static boolean isKeyDown(int code) {
        if (PingBypass.isConnected()) {
            return STATES.getOrDefault(code, false);
        }

        return me.earth.earthhack.api.util.bind.Keyboard.isKeyDown(code);
    }

}

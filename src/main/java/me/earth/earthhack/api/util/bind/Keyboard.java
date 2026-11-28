package me.earth.earthhack.api.util.bind;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

import java.lang.reflect.Field;

/**
 * 1.21.11 replacement for the LWJGL2 keyboard helper used by the archived
 * 1.12.2 Bind and BindSetting. Key codes are GLFW codes, matching the codes
 * delivered by GLFW callbacks and by the restored ClickGUI.
 */
public class Keyboard {
    private static final Field[] FIELDS = keyFields();

    private static Field[] keyFields() {
        java.util.List<Field> fields = new java.util.ArrayList<>();
        for (Field field : GLFW.class.getFields()) {
            String name = field.getName();
            // GLFW_KEY_LAST is an alias of GLFW_KEY_MENU, not a key itself.
            if (name.startsWith("GLFW_KEY_")
                    && !"GLFW_KEY_UNKNOWN".equals(name)
                    && !"GLFW_KEY_LAST".equals(name)) {
                fields.add(field);
            }
        }
        return fields.toArray(new Field[0]);
    }

    public static int getKeyboardSize() {
        return GLFW.GLFW_KEY_LAST + 1;
    }

    public static String getKeyName(int key) {
        if (key < 0) {
            return "NONE";
        }

        // GLFW's printable names are not unique (KP_1 and 1 are both "1") and
        // are not parsable for keys such as SPACE or MINUS. Binds are saved and
        // loaded through this name, so always use the GLFW constant name.
        for (Field field : FIELDS) {
            try {
                if (field.getInt(null) == key) {
                    return field.getName().substring("GLFW_KEY_".length());
                }
            } catch (IllegalAccessException ignored) {
                // keep looking
            }
        }
        return "KEY_" + key;
    }

    public static int getRControl() {
        return GLFW.GLFW_KEY_RIGHT_CONTROL;
    }

    public static int getLControl() {
        return GLFW.GLFW_KEY_LEFT_CONTROL;
    }

    public static int getLMenu() {
        return GLFW.GLFW_KEY_LEFT_ALT;
    }

    public static int getEscape() {
        return GLFW.GLFW_KEY_ESCAPE;
    }

    public static int getSpace() {
        return GLFW.GLFW_KEY_SPACE;
    }

    public static int getDelete() {
        return GLFW.GLFW_KEY_DELETE;
    }

    public static int getNone() {
        return -1;
    }

    public static int getKeyV() {
        return GLFW.GLFW_KEY_V;
    }

    public static void enableRepeatEvents(boolean enable) {
        // GLFW repeat behaviour is configured through the window hints; the
        // archived LWJGL2 method has no 1.21.11 equivalent.
    }

    public static boolean getEventKeyState() {
        return false;
    }

    public static int getEventKey() {
        return -1;
    }

    public static char getEventCharacter() {
        return 0;
    }

    public static int getKeyIndex(String string) {
        if (string == null || string.isEmpty()) {
            return -1;
        }
        String name = string.toUpperCase(java.util.Locale.ROOT)
                .replace(' ', '_').replace('-', '_');
        if ("NONE".equals(name)) {
            return -1;
        }
        if (name.startsWith("KEY_")) {
            try {
                return Integer.parseInt(name.substring(4));
            } catch (NumberFormatException ignored) {
                // fall through to named lookup
            }
        }
        for (Field field : FIELDS) {
            if (field.getName().substring("GLFW_KEY_".length()).equals(name)) {
                try {
                    return field.getInt(null);
                } catch (IllegalAccessException ignored) {
                    return -1;
                }
            }
        }
        InputUtil.Key key = InputUtil.fromTranslationKey("key.keyboard." + string.toLowerCase(java.util.Locale.ROOT));
        if (key != InputUtil.UNKNOWN_KEY) {
            return key.getCode();
        }
        return -1;
    }

    public static int getKeyM() {
        return GLFW.GLFW_KEY_M;
    }

    public static boolean isKeyDown(int code) {
        MinecraftClient client = MinecraftClient.getInstance();
        return client != null && client.getWindow() != null
                && InputUtil.isKeyPressed(client.getWindow(), code);
    }

}

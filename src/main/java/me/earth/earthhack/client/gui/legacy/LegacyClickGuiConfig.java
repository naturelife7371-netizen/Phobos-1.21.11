package me.earth.earthhack.client.gui.legacy;

import me.earth.earthhack.api.module.Module;
import me.earth.earthhack.api.setting.Setting;
import me.earth.earthhack.impl.managers.Managers;
import me.earth.earthhack.impl.modules.client.clickgui.ClickGui;

import java.awt.Color;
import java.util.Locale;

/**
 * The ClickGui module's settings, read by name so the port keeps working while
 * the module shells are filled in. Defaults are the exact 1.12.2 defaults from
 * impl/modules/client/clickgui/ClickGui.java.
 */
public final class LegacyClickGuiConfig {
    private static Setting<?> find(String name) {
        // The active ClickGui module owns the settings being displayed:
        // Config-Gui and PB-Gui override the colour of the main GUI.
        Module current = ClickGui.CLICK_GUI.get();
        if (current != null) {
            for (Setting<?> setting : current.settings()) {
                if (setting.name().equalsIgnoreCase(name)) {
                    return setting;
                }
            }
        }
        for (Module module : Managers.MODULES.getRegistered()) {
            if (!"ClickGui".equalsIgnoreCase(module.name())) {
                continue;
            }
            for (Setting<?> setting : module.settings()) {
                if (setting.name().equalsIgnoreCase(name)) {
                    return setting;
                }
            }
        }
        return null;
    }

    private static boolean bool(String name, boolean fallback) {
        Setting<?> setting = find(name);
        if (setting == null) {
            return fallback;
        }
        Object value = setting.value();
        if (value instanceof Boolean) {
            return (Boolean) value;
        }
        return Boolean.parseBoolean(String.valueOf(value));
    }

    private static int integer(String name, int fallback) {
        Setting<?> setting = find(name);
        if (setting == null) {
            return fallback;
        }
        Object value = setting.value();
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        try {
            return Integer.parseInt(String.valueOf(value));
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    private static String string(String name, String fallback) {
        Setting<?> setting = find(name);
        if (setting == null) {
            return fallback;
        }
        Object value = setting.value();
        return value == null ? fallback : String.valueOf(value);
    }

    public static int color() {
        Setting<?> setting = find("Color");
        if (setting != null) {
            Object value = setting.value();
            if (value instanceof Color) {
                return ((Color) value).getRGB();
            }
            if (value instanceof Number) {
                return ((Number) value).intValue();
            }
            if (value != null) {
                try {
                    return (int) Long.parseLong(String.valueOf(value), 16);
                } catch (NumberFormatException ignored) {
                    // fall through
                }
            }
        }
        return new Color(0, 80, 255).getRGB();
    }

    public static boolean catEars() { return bool("CatEars", false); }
    public static boolean blur() { return bool("Blur", false); }
    public static int blurAmount() { return integer("Blur-Amount", 8); }
    public static int blurSize() { return integer("Blur-Size", 3); }
    public static String open() { return string("Open", "+"); }
    public static String close() { return string("Close", "-"); }
    public static boolean white() { return bool("White-Settings", true); }
    public static boolean description() { return bool("Description", true); }
    public static boolean showBind() { return bool("Show-Bind", true); }
    public static boolean size() { return bool("Category-Size", true); }
    public static int descriptionWidth() { return integer("Description-Width", 240); }
    public static boolean descNameValue() { return bool("Desc-NameValue", true); }
    /** Additive Fabric-only setting; the archive had no separate settings screen. */
    public static boolean settingScreen() { return bool("Setting-Screen", false); }

    public static int accent() { return color(); }
    public static int accentBrighter() { return LegacyRender2D.brighter(color()); }

    public static String compactBind(int keyCode) {
        if (keyCode < 0) {
            return "NONE";
        }
        String name = org.lwjgl.glfw.GLFW.glfwGetKeyName(keyCode, 0);
        String label = name == null || name.isEmpty() ? "KEY_" + keyCode : name;
        label = label.toUpperCase(Locale.ROOT);
        // The 1.12.2 GUI showed at most three characters of the lowered bind.
        return label.length() <= 3 ? label : label.substring(0, 3);
    }

    private LegacyClickGuiConfig() { }
}

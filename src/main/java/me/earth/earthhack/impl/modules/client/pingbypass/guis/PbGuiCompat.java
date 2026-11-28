package me.earth.earthhack.impl.modules.client.pingbypass.guis;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.input.MouseInput;
import net.minecraft.client.util.InputUtil;

/** Small compatibility layer for the legacy 1.12.2 GUI calls used by PingBypass. */
public final class PbGuiCompat {
    private PbGuiCompat() {
    }

    public static String filterAllowedCharacters(String text) {
        StringBuilder builder = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); ++i) {
            char c = text.charAt(i);
            if (c != 167 && c >= 32 && c != 127) {
                builder.append(c);
            }
        }
        return builder.toString();
    }

    public static String trimStringToWidth(TextRenderer renderer, String text, int width) {
        return renderer.trimToWidth(text, width);
    }

    public static String trimStringToWidth(TextRenderer renderer, String text, int width,
                                           boolean reverse) {
        return renderer.trimToWidth(text, width, reverse);
    }

    public static int getStringWidth(TextRenderer renderer, String text) {
        return renderer.getWidth(text);
    }

    public static int getFontHeight(TextRenderer renderer) {
        return renderer.fontHeight;
    }

    public static void drawRect(DrawContext context, int x1, int y1, int x2, int y2,
                                int color) {
        int left = Math.min(x1, x2);
        int top = Math.min(y1, y2);
        int right = Math.max(x1, x2);
        int bottom = Math.max(y1, y2);
        context.fill(left, top, right, bottom, color);
    }

    public static int drawStringWithShadow(DrawContext context, TextRenderer renderer,
                                           String text, float x, float y, int color) {
        context.drawTextWithShadow(renderer, text, (int) x, (int) y, color);
        return (int) (x + renderer.getWidth(text));
    }

    public static void setClipboardString(String text) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client != null) {
            client.keyboard.setClipboard(text);
        }
    }

    public static String getClipboardString() {
        MinecraftClient client = MinecraftClient.getInstance();
        return client == null ? "" : client.keyboard.getClipboard();
    }

    public static boolean isCtrlKeyDown() {
        MinecraftClient client = MinecraftClient.getInstance();
        return client != null && client.getWindow() != null
            && (InputUtil.isKeyPressed(client.getWindow(), InputUtil.GLFW_KEY_LEFT_CONTROL)
                || InputUtil.isKeyPressed(client.getWindow(), InputUtil.GLFW_KEY_RIGHT_CONTROL));
    }

    public static boolean isShiftKeyDown() {
        MinecraftClient client = MinecraftClient.getInstance();
        return client != null && client.getWindow() != null
            && (InputUtil.isKeyPressed(client.getWindow(), InputUtil.GLFW_KEY_LEFT_SHIFT)
                || InputUtil.isKeyPressed(client.getWindow(), InputUtil.GLFW_KEY_RIGHT_SHIFT));
    }

    public static boolean isKeyComboCtrlA(int keyCode) {
        return keyCode == InputUtil.GLFW_KEY_A && isCtrlKeyDown() && !isShiftKeyDown()
            && !InputUtil.isKeyPressed(MinecraftClient.getInstance().getWindow(),
                                       InputUtil.GLFW_KEY_LEFT_ALT);
    }

    public static boolean isKeyComboCtrlC(int keyCode) {
        return keyCode == InputUtil.GLFW_KEY_C && isCtrlKeyDown() && !isShiftKeyDown();
    }

    public static boolean isKeyComboCtrlV(int keyCode) {
        return keyCode == InputUtil.GLFW_KEY_V && isCtrlKeyDown() && !isShiftKeyDown();
    }

    public static boolean isKeyComboCtrlX(int keyCode) {
        return keyCode == InputUtil.GLFW_KEY_X && isCtrlKeyDown() && !isShiftKeyDown();
    }

    /** Converts a GLFW key code into the legacy key code used by the old GUI code. */
    public static int toLegacyKey(int key) {
        if (key == InputUtil.GLFW_KEY_BACKSPACE) return 14;
        if (key == InputUtil.GLFW_KEY_TAB) return 15;
        if (key == InputUtil.GLFW_KEY_ENTER || key == InputUtil.GLFW_KEY_KP_ENTER) return 28;
        if (key == InputUtil.GLFW_KEY_LEFT_SHIFT || key == InputUtil.GLFW_KEY_RIGHT_SHIFT) return 42;
        if (key == InputUtil.GLFW_KEY_LEFT_CONTROL || key == InputUtil.GLFW_KEY_RIGHT_CONTROL) return 29;
        if (key == InputUtil.GLFW_KEY_ESCAPE) return 1;
        if (key == InputUtil.GLFW_KEY_DELETE) return 211;
        if (key == InputUtil.GLFW_KEY_END) return 207;
        if (key == InputUtil.GLFW_KEY_HOME) return 199;
        if (key == InputUtil.GLFW_KEY_LEFT) return 203;
        if (key == InputUtil.GLFW_KEY_RIGHT) return 205;
        return key;
    }

    public static Click click(double x, double y, int button) {
        return new Click(x, y, new MouseInput(button, 0));
    }
}

package me.earth.earthhack.client.gui.legacy;

import me.earth.earthhack.api.setting.settings.StringSetting;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import org.lwjgl.glfw.GLFW;

import java.awt.Toolkit;
import java.awt.datatransfer.DataFlavor;

/** Port of click/component/impl/StringComponent. */
public final class LegacyStringComponent
        extends LegacySettingComponent<String, StringSetting> {
    public boolean isListening;
    private String currentString = "";
    private boolean idling;
    private long idleTimer = System.currentTimeMillis();

    public LegacyStringComponent(StringSetting setting, float posX,
                                 float posY, float offsetX, float offsetY,
                                 float width, float height) {
        super(setting.name(), posX, posY, offsetX, offsetY, width, height, setting);
    }

    @Override
    public void drawScreen(DrawContext context, TextRenderer renderer,
                           int mouseX, int mouseY, float partialTicks) {
        super.drawScreen(context, renderer, mouseX, mouseY, partialTicks);
        boolean hovered = LegacyRender2D.mouseWithinBounds(mouseX, mouseY,
                getFinishedX() + 5, getFinishedY() + 1,
                getWidth() - 10, getHeight() - 2);
        LegacyRender2D.borderedRect(context,
                getFinishedX() + 4.5F, getFinishedY() + 1.0F,
                getFinishedX() + getWidth() - 4.5F,
                getFinishedY() + getHeight() - 0.5F,
                0.5F, hovered ? 0x66333333 : 0, 0xFF000000);
        String value = setting.isPassword() ? setting.censor()
                : isListening ? currentString : setting.value();
        if (isListening) {
            value += getIdleSign();
        }
        LegacyRender2D.text(context, renderer, value,
                getFinishedX() + 6.5F,
                getFinishedY() + getHeight() - LegacyRender2D.textHeight(renderer) - 1F,
                getState() ? 0xFFFFFFFF : 0xFFAAAAAA);
    }

    @Override
    public void keyTyped(KeyInput input) {
        super.keyTyped(input);
        if (!isListening) {
            return;
        }
        int key = input.getKeycode();
        if (key == GLFW.GLFW_KEY_ESCAPE) {
            setListening(false);
            return;
        }
        if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
            enterString();
            setListening(false);
        } else if (key == GLFW.GLFW_KEY_BACKSPACE) {
            setString(removeLastChar(currentString));
        } else if (key == GLFW.GLFW_KEY_V && input.hasCtrlOrCmd()) {
            try {
                setString(currentString
                        + Toolkit.getDefaultToolkit().getSystemClipboard()
                        .getData(DataFlavor.stringFlavor));
            } catch (Exception ignored) {
                // clipboard unavailable, keep current text
            }
        }
    }

    @Override
    public void charTyped(CharInput input) {
        super.charTyped(input);
        if (isListening && input.isValidChar()) {
            setString(currentString + input.asString());
        }
    }

    @Override
    public void mouseClicked(Click click) {
        super.mouseClicked(click);
        boolean hovered = LegacyRender2D.mouseWithinBounds(click.x(), click.y(),
                getFinishedX() + 5, getFinishedY() + 1,
                getWidth() - 10, getHeight() - 2);
        if (hovered && click.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            toggle();
        }
    }

    public String getIdleSign() {
        long now = System.currentTimeMillis();
        if (now - idleTimer >= 500) {
            idling = !idling;
            idleTimer = now;
        }
        return idling ? "_" : "";
    }

    private void enterString() {
        if (currentString.isEmpty()) {
            setting.value(setting.getInitial());
        } else {
            setting.value(currentString);
        }
        setString("");
    }

    public StringSetting getStringSetting() { return setting; }

    public void toggle() {
        isListening = !isListening;
    }

    public boolean getState() {
        return !isListening;
    }

    public void setListening(boolean listening) {
        isListening = listening;
        if (!listening) {
            currentString = "";
        }
    }

    public void setString(String newString) {
        currentString = newString == null ? "" : newString;
    }

    public static String removeLastChar(String value) {
        if (value == null || value.isEmpty()) {
            return "";
        }
        return value.substring(0, value.length() - 1);
    }
}

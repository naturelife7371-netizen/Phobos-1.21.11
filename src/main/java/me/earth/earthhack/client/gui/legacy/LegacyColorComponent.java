package me.earth.earthhack.client.gui.legacy;

import me.earth.earthhack.api.setting.settings.ColorSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.awt.Color;
import java.awt.Toolkit;
import java.awt.datatransfer.DataFlavor;

/** Port of click/component/impl/ColorComponent (HSB picker, alpha, rainbow). */
public final class LegacyColorComponent
        extends LegacySettingComponent<Color, ColorSetting> {
    private boolean colorExtended;
    private boolean colorSelectorDragging;
    private boolean alphaSelectorDragging;
    private boolean hueSelectorDragging;
    private float hue;
    private float saturation;
    private float brightness;
    private float alpha;
    private boolean slidingSpeed;
    private boolean slidingSaturation;
    private boolean slidingBrightness;

    public LegacyColorComponent(ColorSetting setting, float posX,
                                float posY, float offsetX, float offsetY,
                                float width, float height) {
        super(setting.name(), posX, posY, offsetX, offsetY, width, height, setting);
        float[] hsb = Color.RGBtoHSB(setting.getRed(), setting.getGreen(),
                setting.getBlue(), null);
        this.hue = hsb[0];
        this.saturation = hsb[1];
        this.brightness = hsb[2];
        this.alpha = setting.getAlpha() / 255.F;
    }

    private boolean isMainColor() {
        return getLabel().equalsIgnoreCase("Color");
    }

    @Override
    public void drawScreen(DrawContext context, TextRenderer renderer,
                           int mouseX, int mouseY, float partialTicks) {
        super.drawScreen(context, renderer, mouseX, mouseY, partialTicks);
        LegacyRender2D.text(context, renderer, getLabel(),
                getFinishedX() + 5, getFinishedY() + 7
                        - (LegacyRender2D.textHeight(renderer) >> 1), 0xFFFFFFFF);
        LegacyRender2D.borderedRect(context,
                getFinishedX() + getWidth() - 20, getFinishedY() + 4,
                getFinishedX() + getWidth() - 5, getFinishedY() + 11,
                0.5F, getColorSetting().getRGB(), 0xFF000000);

        setHeight(colorExtended
                ? ((isMainColor() ? 134 : 154) + (getColorSetting().isRainbow() ? 56 : 0))
                : 14);
        if (colorExtended) {
            float expandedX = getFinishedX() + 1;
            float expandedY = getFinishedY() + 14;
            float pickerLeft = expandedX + 6;
            float pickerTop = expandedY + 1;
            float pickerRight = pickerLeft + (getWidth() - 20);
            float pickerBottom = pickerTop + (getHeight()
                    - ((isMainColor() ? 52 : 68) + (getColorSetting().isRainbow() ? 56 : 0)));
            int whiteOverlay = new Color(255, 255, 255, 180).getRGB();

            int colorMouseX = Math.round(LegacyRender2D.clampFloat(mouseX, pickerLeft, pickerRight));
            int colorMouseY = Math.round(LegacyRender2D.clampFloat(mouseY, pickerTop, pickerBottom));

            LegacyRender2D.rect(context, pickerLeft - 0.5F, pickerTop - 0.5F,
                    pickerRight + 0.5F, pickerBottom + 0.5F, 0xFF000000);
            drawColorPickerRect(context, pickerLeft, pickerTop, pickerRight, pickerBottom);

            float selectorX = saturation * (pickerRight - pickerLeft);
            float selectorY = (1 - brightness) * (pickerBottom - pickerTop);
            if (colorSelectorDragging) {
                float width = pickerRight - pickerLeft;
                float xDiff = colorMouseX - pickerLeft;
                saturation = xDiff / width;
                selectorX = xDiff;
                float height = pickerBottom - pickerTop;
                float yDiff = colorMouseY - pickerTop;
                brightness = 1 - (yDiff / height);
                selectorY = yDiff;
                updateColor(Color.HSBtoRGB(hue, saturation, brightness));
            }
            drawSelector(context, pickerLeft + selectorX - 0.5F, pickerTop + selectorY - 0.5F,
                    pickerLeft + selectorX + 0.5F, pickerTop + selectorY + 0.5F,
                    whiteOverlay);

            float hueLeft = pickerRight + 2;
            float hueRight = hueLeft + 4;
            int hueMouseY = Math.round(LegacyRender2D.clampFloat(mouseY, pickerTop, pickerBottom));
            float hueHeight = pickerBottom - pickerTop;
            float hueSelectorY = (1 - hue) * hueHeight;
            if (hueSelectorDragging) {
                float yDiff = hueMouseY - pickerTop;
                hue = 1 - (yDiff / hueHeight);
                hueSelectorY = yDiff;
                updateColor(Color.HSBtoRGB(hue, saturation, brightness));
            }
            LegacyRender2D.rect(context, hueLeft - 0.5F, pickerTop - 0.5F,
                    hueRight + 0.5F, pickerBottom + 0.5F, 0xFF000000);
            int segments = 5;
            float segmentHeight = hueHeight / segments;
            float segmentY = pickerTop;
            for (int i = 0; i < segments; i++) {
                LegacyRender2D.gradientRect(context, hueLeft, segmentY, hueRight,
                        segmentY + segmentHeight, false,
                        Color.HSBtoRGB(1 - 0.2F * i, 1.F, 1.F),
                        Color.HSBtoRGB(1 - 0.2F * (i + 1), 1.F, 1.F));
                segmentY += segmentHeight;
            }
            drawSelector(context, hueLeft - 0.5F, pickerTop + hueSelectorY - 0.5F,
                    hueRight + 0.5F, pickerTop + hueSelectorY + 0.5F, whiteOverlay);

            float alphaTop = pickerBottom + 2;
            float alphaBottom = alphaTop + 4;
            int rgb = Color.HSBtoRGB(hue, saturation, brightness);
            int r = rgb >> 16 & 0xFF;
            int g = rgb >> 8 & 0xFF;
            int b = rgb & 0xFF;
            float alphaWidth = pickerRight - pickerLeft;
            float alphaSelectorX = alpha * alphaWidth;
            if (alphaSelectorDragging) {
                float xDiff = colorMouseX - pickerLeft;
                alpha = xDiff / alphaWidth;
                alphaSelectorX = xDiff;
                updateColor(new Color(r, g, b, (int) (alpha * 255)).getRGB());
            }
            LegacyRender2D.rect(context, pickerLeft - 0.5F, alphaTop - 0.5F,
                    pickerRight + 0.5F, alphaBottom + 0.5F, 0xFF000000);
            LegacyRender2D.checkeredBackground(context, pickerLeft, alphaTop,
                    pickerRight, alphaBottom);
            LegacyRender2D.gradientRect(context, pickerLeft, alphaTop, pickerRight,
                    alphaBottom, true, new Color(r, g, b, 0).getRGB(),
                    new Color(r, g, b, 255).getRGB());
            drawSelector(context, pickerLeft + alphaSelectorX - 0.5F, alphaTop,
                    pickerLeft + alphaSelectorX + 0.5F, alphaBottom, whiteOverlay);

            float buttonHalf = (getWidth() - 16) / 2;
            drawButton(context, pickerLeft, alphaBottom + 2,
                    pickerLeft + buttonHalf, alphaBottom + 14, "Copy", renderer);
            drawButton(context, hueRight - buttonHalf, alphaBottom + 2,
                    hueRight, alphaBottom + 14, "Paste", renderer);

            if (!isMainColor()) {
                boolean hoveredSync = LegacyRender2D.mouseWithinBounds(mouseX, mouseY,
                        hueRight - 12, alphaBottom + 16, 12, 12);
                LegacyRender2D.text(context, renderer, "Sync", pickerLeft,
                        alphaBottom + 17, getColorSetting().isSync() ? 0xFFFFFFFF : 0xFFAAAAAA);
                drawCheckBox(context, hueRight - 12, alphaBottom + 16,
                        hueRight, alphaBottom + 28, hoveredSync,
                        getColorSetting().isSync());
                if (getColorSetting().isSync()) {
                    LegacyRender2D.checkMark(context, hueRight - 6, alphaBottom + 16, 10, 0xFFFFFFFF);
                }
            }

            float rainbowOffset = alphaBottom + (isMainColor() ? 16 : 30);
            boolean hoveredRainbow = LegacyRender2D.mouseWithinBounds(mouseX, mouseY,
                    hueRight - 12, rainbowOffset, 12, 12);
            LegacyRender2D.text(context, renderer, "Rainbow", pickerLeft,
                    alphaBottom + (isMainColor() ? 17 : 31),
                    getColorSetting().isRainbow() ? 0xFFFFFFFF : 0xFFAAAAAA);
            drawCheckBox(context, hueRight - 12, rainbowOffset,
                    hueRight, rainbowOffset + 12, hoveredRainbow,
                    getColorSetting().isRainbow());
            if (getColorSetting().isRainbow()) {
                LegacyRender2D.checkMark(context, hueRight - 6,
                        rainbowOffset, 10, 0xFFFFFFFF);
                float smallWidth = hueRight - pickerLeft;
                float lengthSpeed = (float) Math.floor(
                        (getColorSetting().getRainbowSpeed() / 200.F) * smallWidth);
                float lengthSaturation = (float) Math.floor(
                        (getColorSetting().getRainbowSaturation() / 100.F) * smallWidth);
                float lengthBrightness = (float) Math.floor(
                        (getColorSetting().getRainbowBrightness() / 100.F) * smallWidth);
                float offset = alphaBottom + (isMainColor() ? 17 : 31);

                boolean hoveredStatic = LegacyRender2D.mouseWithinBounds(mouseX, mouseY,
                        hueRight - 12, rainbowOffset + 14, 12, 12);
                LegacyRender2D.text(context, renderer, "Static", pickerLeft,
                        offset + 14,
                        getColorSetting().isStaticRainbow() ? 0xFFFFFFFF : 0xFFAAAAAA);
                drawCheckBox(context, hueRight - 12, rainbowOffset + 14,
                        hueRight, rainbowOffset + 26, hoveredStatic,
                        getColorSetting().isStaticRainbow());
                if (getColorSetting().isStaticRainbow()) {
                    LegacyRender2D.checkMark(context, hueRight - 6,
                            rainbowOffset + 14, 10, 0xFFFFFFFF);
                }

                boolean hoveredSpeed = LegacyRender2D.mouseWithinBounds(mouseX, mouseY,
                        pickerLeft, offset + 28, smallWidth, 12);
                boolean hoveredSaturation = LegacyRender2D.mouseWithinBounds(mouseX, mouseY,
                        pickerLeft, offset + 42, smallWidth, 12);
                boolean hoveredBrightness = LegacyRender2D.mouseWithinBounds(mouseX, mouseY,
                        pickerLeft, offset + 56, smallWidth, 12);
                LegacyRender2D.text(context, renderer,
                        "Speed: " + getColorSetting().getRainbowSpeed(),
                        pickerLeft, offset + 28, 0xFFFFFFFF);
                LegacyRender2D.text(context, renderer,
                        "Saturation: " + getColorSetting().getRainbowSaturation(),
                        pickerLeft, offset + 42, 0xFFFFFFFF);
                LegacyRender2D.text(context, renderer,
                        "Brightness: " + getColorSetting().getRainbowBrightness(),
                        pickerLeft, offset + 56, 0xFFFFFFFF);
                LegacyRender2D.borderedRect(context, pickerLeft, offset + 36.5F,
                        pickerLeft + lengthSpeed, offset + 38.5F, 0.5F,
                        hoveredSpeed ? LegacyClickGuiConfig.accentBrighter() : LegacyClickGuiConfig.accent(),
                        0xFF000000);
                if (slidingSpeed) {
                    getColorSetting().setRainbowSpeed(round(
                            (mouseX - pickerLeft) * 200.F / smallWidth, 2, 0, 200));
                }
                LegacyRender2D.borderedRect(context, pickerLeft, offset + 50.5F,
                        pickerLeft + lengthSaturation, offset + 52.5F, 0.5F,
                        hoveredSaturation ? LegacyClickGuiConfig.accentBrighter() : LegacyClickGuiConfig.accent(),
                        0xFF000000);
                if (slidingSaturation) {
                    getColorSetting().setRainbowSaturation(round(
                            (mouseX - pickerLeft) * 100.F / smallWidth, 2, 0, 100));
                }
                LegacyRender2D.borderedRect(context, pickerLeft, offset + 64.5F,
                        pickerLeft + lengthBrightness, offset + 66.5F, 0.5F,
                        hoveredBrightness ? LegacyClickGuiConfig.accentBrighter() : LegacyClickGuiConfig.accent(),
                        0xFF000000);
                if (slidingBrightness) {
                    getColorSetting().setRainbowBrightness(round(
                            (mouseX - pickerLeft) * 100.F / smallWidth, 2, 0, 100));
                }
            }
        }

        if (getColorSetting().isSync() || getColorSetting().isRainbow()) {
            float[] hsb = Color.RGBtoHSB(getColorSetting().getRed(),
                    getColorSetting().getGreen(), getColorSetting().getBlue(), null);
            if (hue != hsb[0] || saturation != hsb[1] || brightness != hsb[2]
                    || alpha != getColorSetting().getAlpha() / 255.F) {
                hue = hsb[0];
                saturation = hsb[1];
                brightness = hsb[2];
                alpha = getColorSetting().getAlpha() / 255.F;
            }
        }
    }

    @Override
    public void mouseClicked(Click click) {
        super.mouseClicked(click);
        if (click.button() != GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            return;
        }
        int mouseX = (int) click.x();
        int mouseY = (int) click.y();
        boolean hovered = LegacyRender2D.mouseWithinBounds(mouseX, mouseY,
                getFinishedX() + getWidth() - 20, getFinishedY() + 4, 15, 7);
        if (colorExtended) {
            float pickerLeft = getFinishedX() + 7;
            float pickerTop = getFinishedY() + 15;
            float pickerRight = pickerLeft + (getWidth() - 20);
            float pickerBottom = pickerTop + (getHeight()
                    - ((isMainColor() ? 52 : 68) + (getColorSetting().isRainbow() ? 56 : 0)));
            float alphaTop = pickerBottom + 2;
            float alphaBottom = alphaTop + 4;
            float hueLeft = pickerRight + 2;
            float hueRight = hueLeft + 4;
            float buttonHalf = (getWidth() - 16) / 2;

            boolean hoveredCopy = LegacyRender2D.mouseWithinBounds(mouseX, mouseY,
                    pickerLeft, alphaBottom + 2, buttonHalf, 12);
            boolean hoveredPaste = LegacyRender2D.mouseWithinBounds(mouseX, mouseY,
                    hueRight - buttonHalf, alphaBottom + 2, buttonHalf, 12);
            boolean hoveredSync = LegacyRender2D.mouseWithinBounds(mouseX, mouseY,
                    hueRight - 12, alphaBottom + 16, 12, 12);
            float rainbowOffset = alphaBottom + (isMainColor() ? 16 : 30);
            boolean hoveredRainbow = LegacyRender2D.mouseWithinBounds(mouseX, mouseY,
                    hueRight - 12, rainbowOffset, 12, 12);
            float smallWidth = hueRight - pickerLeft;
            float offset = alphaBottom + (isMainColor() ? 17 : 31);
            boolean hoveredStatic = LegacyRender2D.mouseWithinBounds(mouseX, mouseY,
                    hueRight - 12, rainbowOffset + 14, 12, 12);
            boolean hoveredSpeed = LegacyRender2D.mouseWithinBounds(mouseX, mouseY,
                    pickerLeft, offset + 28, smallWidth, 12);
            boolean hoveredSaturation = LegacyRender2D.mouseWithinBounds(mouseX, mouseY,
                    pickerLeft, offset + 42, smallWidth, 12);
            boolean hoveredBrightness = LegacyRender2D.mouseWithinBounds(mouseX, mouseY,
                    pickerLeft, offset + 56, smallWidth, 12);

            if (hoveredRainbow) {
                getColorSetting().setRainbow(!getColorSetting().isRainbow());
            }
            if (!isMainColor() && hoveredSync) {
                getColorSetting().setSync(!getColorSetting().isSync());
            }
            if (hoveredCopy) {
                String value = Integer.toHexString(getColorSetting().getRGB());
                copyToClipboard(value);
                chat("Color Copied: " + value + "!");
            }
            if (hoveredPaste) {
                String clipboard = getClipBoard();
                if (clipboard != null && setFromHex(clipboard)) {
                    float[] hsb = Color.RGBtoHSB(getColorSetting().getRed(),
                            getColorSetting().getGreen(), getColorSetting().getBlue(), null);
                    hue = hsb[0];
                    saturation = hsb[1];
                    brightness = hsb[2];
                    alpha = getColorSetting().getAlpha() / 255.F;
                    chat("Color Pasted: " + clipboard + "!");
                } else {
                    chat("Invalid Color!");
                }
            }

            if (!getColorSetting().isSync()
                    && !(getColorSetting().isRainbow() && !getColorSetting().isStaticRainbow())
                    && !hoveredRainbow && !hoveredSync) {
                float offsetY = (isMainColor() ? 16 : 32)
                        + (getColorSetting().isRainbow() ? 56 : 0);
                if (LegacyRender2D.mouseWithinBounds(mouseX, mouseY, pickerLeft,
                        pickerTop - offsetY, getWidth() - 20, getHeight() - 36)) {
                    colorSelectorDragging = true;
                }
                if (LegacyRender2D.mouseWithinBounds(mouseX, mouseY, hueLeft,
                        pickerTop - offsetY, 4, getHeight() - 36)) {
                    hueSelectorDragging = true;
                }
            }
            if (!hoveredRainbow && !hoveredSync && LegacyRender2D.mouseWithinBounds(
                    mouseX, mouseY, pickerLeft, alphaTop, getWidth() - 20, 4)) {
                alphaSelectorDragging = true;
            }
            if (getColorSetting().isRainbow()) {
                if (hoveredStatic) {
                    getColorSetting().setStaticRainbow(!getColorSetting().isStaticRainbow());
                }
                slidingSpeed = hoveredSpeed;
                slidingSaturation = hoveredSaturation;
                slidingBrightness = hoveredBrightness;
            }
        }
        if (hovered) {
            colorExtended = !colorExtended;
        }
    }

    @Override
    public void mouseReleased(Click click) {
        super.mouseReleased(click);
        if (click.button() != GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            return;
        }
        colorSelectorDragging = false;
        alphaSelectorDragging = false;
        hueSelectorDragging = false;
        slidingSpeed = false;
        slidingSaturation = false;
        slidingBrightness = false;
    }

    private boolean setFromHex(String string) {
        try {
            getColorSetting().value(new Color((int) Long.parseLong(string, 16), true));
            return true;
        } catch (NumberFormatException exception) {
            return false;
        }
    }

    private void updateColor(int hex) {
        getColorSetting().value(new Color(hex >> 16 & 0xFF, hex >> 8 & 0xFF,
                hex & 0xFF, (int) (alpha * 255)));
    }

    private void drawColorPickerRect(DrawContext context, float left, float top,
                                     float right, float bottom) {
        LegacyRender2D.gradientRect(context, left, top, right, bottom, true,
                0xFFFFFFFF, Color.HSBtoRGB(hue, 1.F, 1.F));
        LegacyRender2D.gradientRect(context, left, top, right, bottom, false,
                0x00000000, 0xFF000000);
    }

    private void drawSelector(DrawContext context, float left, float top,
                              float right, float bottom, int overlay) {
        LegacyRender2D.rect(context, left - 1, top - 1, left, bottom + 1, 0xFF000000);
        LegacyRender2D.rect(context, right, top - 1, right + 1, bottom + 1, 0xFF000000);
        LegacyRender2D.rect(context, left, top - 1, right, top, 0xFF000000);
        LegacyRender2D.rect(context, left, bottom, right, bottom + 1, 0xFF000000);
        LegacyRender2D.rect(context, left, top, right, bottom, overlay);
    }

    private void drawCheckBox(DrawContext context, float left, float top,
                              float right, float bottom, boolean hovered, boolean enabled) {
        int fill = enabled
                ? (hovered ? LegacyClickGuiConfig.accentBrighter() : LegacyClickGuiConfig.accent())
                : (hovered ? 0x66333333 : 0);
        LegacyRender2D.borderedRect(context, left, top, right, bottom,
                0.5F, fill, 0xFF000000);
    }

    private void drawButton(DrawContext context, float left, float top,
                            float right, float bottom, String label,
                            TextRenderer renderer) {
        int accent = LegacyClickGuiConfig.accent();
        LegacyRender2D.gradientRect(context, left, top, right, bottom, false,
                accent, LegacyRender2D.darker(accent, 2));
        LegacyRender2D.borderedRect(context, left, top, right, bottom,
                0.5F, 0, 0xFF000000);
        LegacyRender2D.text(context, renderer, label,
                left + (right - left) / 2F - (LegacyRender2D.textWidth(renderer, label) >> 1),
                top + 4 - (LegacyRender2D.textHeight(renderer) >> 1), 0xFFFFFFFF);
    }

    private static float round(float value, int places, float min, float max) {
        float factor = (float) Math.pow(10, places);
        return LegacyRender2D.clampFloat(Math.round(value * factor) / factor, min, max);
    }

    private static void copyToClipboard(String value) {
        try {
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(
                    new java.awt.datatransfer.StringSelection(value), null);
        } catch (Exception ignored) {
            // headless environments have no clipboard
        }
    }

    private static String getClipBoard() {
        try {
            return (String) Toolkit.getDefaultToolkit().getSystemClipboard()
                    .getData(DataFlavor.stringFlavor);
        } catch (Exception ignored) {
            return null;
        }
    }

    private static void chat(String message) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null) {
            client.player.sendMessage(Text.literal(message), false);
        }
    }

    public ColorSetting getColorSetting() {
        return setting;
    }

    public boolean isColorExtended() { return colorExtended; }
    public void setColorExtended(boolean extended) { this.colorExtended = extended; }

    public void setHue(float hue) { this.hue = hue; }
    public void setSaturation(float saturation) { this.saturation = saturation; }
    public void setBrightness(float brightness) { this.brightness = brightness; }
    public void setAlpha(float alpha) { this.alpha = alpha; }
}

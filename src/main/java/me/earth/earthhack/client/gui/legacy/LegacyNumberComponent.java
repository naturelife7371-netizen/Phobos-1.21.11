package me.earth.earthhack.client.gui.legacy;

import me.earth.earthhack.api.setting.settings.NumberSetting;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import org.lwjgl.glfw.GLFW;

/** Port of click/component/impl/NumberComponent. */
public final class LegacyNumberComponent
        extends LegacySettingComponent<Number, NumberSetting<Number>> {
    private boolean sliding;

    @SuppressWarnings("unchecked")
    public LegacyNumberComponent(NumberSetting<?> numberSetting,
                                 float posX, float posY, float offsetX,
                                 float offsetY, float width, float height) {
        super(numberSetting.name(), posX, posY, offsetX, offsetY, width, height,
                (NumberSetting<Number>) numberSetting);
    }

    @Override
    public void drawScreen(DrawContext context, TextRenderer renderer,
                           int mouseX, int mouseY, float partialTicks) {
        super.drawScreen(context, renderer, mouseX, mouseY, partialTicks);
        boolean hovered = LegacyRender2D.mouseWithinBounds(mouseX, mouseY,
                getFinishedX(), getFinishedY(), getWidth(), getHeight());
        int textY = Math.round(getFinishedY() + getHeight() / 2F
                - (LegacyRender2D.textHeight(renderer) >> 1));
        String prefix = getLabel() + ": ";
        LegacyRender2D.text(context, renderer, prefix,
                getFinishedX() + 5, textY, 0xFFFFFFFF);
        LegacyRender2D.text(context, renderer, String.valueOf(getNumberSetting().value()),
                getFinishedX() + 5 + LegacyRender2D.textWidth(renderer, prefix),
                textY, 0xFF808080);

        Number value = getNumberSetting().value();
        float min = getNumberSetting().getMin().floatValue();
        float max = getNumberSetting().getMax().floatValue();
        float length = max == min ? 0 : (float) Math.floor(
                (value.floatValue() - min) / (max - min) * (getWidth() - 10));
        LegacyRender2D.borderedRect(context,
                getFinishedX() + 5, getFinishedY() + getHeight() - 2.5F,
                getFinishedX() + 5 + length, getFinishedY() + getHeight() - 0.5F,
                0.5F, hovered ? LegacyClickGuiConfig.accentBrighter() : LegacyClickGuiConfig.accent(),
                0xFF000000);
        if (sliding) {
            double raw = (mouseX - (getFinishedX() + 5))
                    * (getNumberSetting().getMax().doubleValue() - min)
                    / (getWidth() - 10) + min;
            getNumberSetting().value(getNumberSetting().numberToValue(round(raw, 2)));
        }
    }

    @Override
    public void mouseClicked(Click click) {
        super.mouseClicked(click);
        boolean hovered = LegacyRender2D.mouseWithinBounds(click.x(), click.y(),
                getFinishedX(), getFinishedY(), getWidth(), getHeight());
        if (hovered && click.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            sliding = true;
        }
    }

    @Override
    public void mouseReleased(Click click) {
        super.mouseReleased(click);
        sliding = false;
    }

    public NumberSetting<Number> getNumberSetting() {
        return setting;
    }

    public boolean isSliding() { return sliding; }
    public void setSliding(boolean sliding) { this.sliding = sliding; }

    private static double round(double value, int places) {
        double factor = Math.pow(10, places);
        return Math.round(value * factor) / factor;
    }
}

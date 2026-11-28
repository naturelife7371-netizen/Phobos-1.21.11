package me.earth.earthhack.client.gui.legacy;

import me.earth.earthhack.api.setting.settings.BooleanSetting;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import org.lwjgl.glfw.GLFW;

/** Port of click/component/impl/BooleanComponent. */
public final class LegacyBooleanComponent
        extends LegacySettingComponent<Boolean, BooleanSetting> {
    public LegacyBooleanComponent(BooleanSetting setting, float posX,
                                  float posY, float offsetX, float offsetY,
                                  float width, float height) {
        super(setting.name(), posX, posY, offsetX, offsetY, width, height, setting);
    }

    @Override
    public void drawScreen(DrawContext context, TextRenderer renderer,
                           int mouseX, int mouseY, float partialTicks) {
        super.drawScreen(context, renderer, mouseX, mouseY, partialTicks);
        boolean hovered = LegacyRender2D.mouseWithinBounds(mouseX, mouseY,
                getFinishedX() + getWidth() - 17, getFinishedY() + 1,
                12, getHeight() - 2);
        LegacyRender2D.text(context, renderer, getLabel(),
                getFinishedX() + 5,
                getFinishedY() + getHeight() / 2F - (LegacyRender2D.textHeight(renderer) >> 1),
                getBooleanSetting().value() ? 0xFFFFFFFF : 0xFFAAAAAA);
        int fill = getBooleanSetting().value()
                ? (hovered ? LegacyClickGuiConfig.accentBrighter() : LegacyClickGuiConfig.accent())
                : (hovered ? 0x66333333 : 0);
        LegacyRender2D.borderedRect(context,
                getFinishedX() + getWidth() - 17, getFinishedY() + 1,
                getFinishedX() + getWidth() - 5, getFinishedY() + getHeight() - 1,
                0.5F, fill, 0xFF000000);
        if (getBooleanSetting().value()) {
            LegacyRender2D.checkMark(context,
                    getFinishedX() + getWidth() - 11, getFinishedY() + 1,
                    10, 0xFFFFFFFF);
        }
    }

    @Override
    public void mouseClicked(Click click) {
        super.mouseClicked(click);
        boolean hovered = LegacyRender2D.mouseWithinBounds(click.x(), click.y(),
                getFinishedX() + getWidth() - 17, getFinishedY() + 1,
                12, getHeight() - 2);
        if (hovered && click.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            getBooleanSetting().value(!getBooleanSetting().value());
        }
    }

    public BooleanSetting getBooleanSetting() {
        return setting;
    }
}

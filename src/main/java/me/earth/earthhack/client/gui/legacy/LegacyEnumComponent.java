package me.earth.earthhack.client.gui.legacy;

import me.earth.earthhack.api.setting.settings.EnumSetting;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import org.lwjgl.glfw.GLFW;

/** Port of click/component/impl/EnumComponent. */
public final class LegacyEnumComponent<E extends Enum<E>>
        extends LegacySettingComponent<E, EnumSetting<E>> {
    public LegacyEnumComponent(EnumSetting<E> setting, float posX,
                               float posY, float offsetX, float offsetY,
                               float width, float height) {
        super(setting.name(), posX, posY, offsetX, offsetY, width, height, setting);
    }

    @Override
    public void drawScreen(DrawContext context, TextRenderer renderer,
                           int mouseX, int mouseY, float partialTicks) {
        super.drawScreen(context, renderer, mouseX, mouseY, partialTicks);
        E value = getEnumSetting().value();
        String suffix = value == null ? "null" : value.name();
        String prefix = getLabel() + ": ";
        int y = Math.round(getFinishedY() + getHeight() / 2F
                - (LegacyRender2D.textHeight(renderer) >> 1));
        LegacyRender2D.text(context, renderer, prefix, getFinishedX() + 5, y, 0xFFFFFFFF);
        LegacyRender2D.text(context, renderer, suffix,
                getFinishedX() + 5 + LegacyRender2D.textWidth(renderer, prefix),
                y, 0xFF808080);
    }

    @Override
    public void mouseClicked(Click click) {
        super.mouseClicked(click);
        boolean hovered = LegacyRender2D.mouseWithinBounds(click.x(), click.y(),
                getFinishedX() + 5, getFinishedY() + 1,
                getWidth() - 10, getHeight() - 2);
        if (!hovered) {
            return;
        }
        if (click.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            getEnumSetting().value(next());
        } else if (click.button() == GLFW.GLFW_MOUSE_BUTTON_MIDDLE) {
            getEnumSetting().value(previous());
        }
    }

    public EnumSetting<E> getEnumSetting() {
        return setting;
    }

    private E next() {
        E[] values = constants();
        if (values.length == 0) {
            return setting.value();
        }
        return values[(indexOf(setting.value()) + 1) % values.length];
    }

    private E previous() {
        E[] values = constants();
        if (values.length == 0) {
            return setting.value();
        }
        return values[(indexOf(setting.value()) - 1 + values.length) % values.length];
    }

    @SuppressWarnings("unchecked")
    private E[] constants() {
        E base = setting.getInitial() != null ? setting.getInitial() : setting.value();
        if (base == null) {
            return (E[]) new Enum<?>[0];
        }
        return (E[]) base.getDeclaringClass().getEnumConstants();
    }

    private int indexOf(E value) {
        E[] values = constants();
        for (int i = 0; i < values.length; i++) {
            if (values[i] == value) {
                return i;
            }
        }
        return 0;
    }
}

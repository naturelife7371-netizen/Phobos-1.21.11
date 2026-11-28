package me.earth.earthhack.client.gui.legacy;

import me.earth.earthhack.api.setting.settings.ListSetting;
import me.earth.earthhack.api.util.interfaces.Nameable;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import org.lwjgl.glfw.GLFW;

import java.util.List;

/** Port of click/component/impl/ListComponent. */
public final class LegacyListComponent<M extends Nameable>
        extends LegacySettingComponent<M, ListSetting<M>> {
    public LegacyListComponent(ListSetting<M> setting, float posX,
                               float posY, float offsetX, float offsetY,
                               float width, float height) {
        super(setting.name(), posX, posY, offsetX, offsetY, width, height, setting);
    }

    @Override
    public void drawScreen(DrawContext context, TextRenderer renderer,
                           int mouseX, int mouseY, float partialTicks) {
        super.drawScreen(context, renderer, mouseX, mouseY, partialTicks);
        String prefix = getLabel() + ": ";
        int y = Math.round(getFinishedY() + getHeight() / 2F
                - (LegacyRender2D.textHeight(renderer) >> 1));
        M value = setting.value();
        String suffix = value == null ? "null" : value.getName();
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
        List<M> values = setting.getValues();
        if (values == null || values.isEmpty()) {
            return;
        }
        int index = values.indexOf(setting.value());
        if (index == -1) {
            index = 0;
        }
        if (click.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            index = (index + 1) % values.size();
        } else if (click.button() == GLFW.GLFW_MOUSE_BUTTON_MIDDLE) {
            index = (index - 1 + values.size()) % values.size();
        } else {
            return;
        }
        setting.value(values.get(index));
    }

    public ListSetting<M> getListSetting() { return setting; }
}

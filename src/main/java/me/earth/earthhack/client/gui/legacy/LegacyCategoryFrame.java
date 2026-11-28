package me.earth.earthhack.client.gui.legacy;

import me.earth.earthhack.api.module.Category;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;

/** Left frame of the three-frame ClickGUI: one row per module category. */
public final class LegacyCategoryFrame extends LegacyFrame {
    private final Category[] categories = Category.values();
    private int selected;
    private int hovered = -1;

    public LegacyCategoryFrame(float posX, float posY, float width, float height) {
        super("CATEGORIES", posX, posY, width, height);
        setExtended(true);
    }

    public int selected() {
        return LegacyRender2D.clampInt(selected, 0, categories.length - 1);
    }

    public Category selectedCategory() {
        return categories[selected()];
    }

    public void selected(int index) {
        selected = LegacyRender2D.clampInt(index, 0, categories.length - 1);
    }

    public void updateHover(double mouseX, double mouseY) {
        hovered = inBody(mouseX, mouseY) ? rowAt(mouseX, mouseY) : -1;
    }

    public int rowAtMouse(double mouseX, double mouseY) {
        return inBody(mouseX, mouseY) ? rowAt(mouseX, mouseY) : -1;
    }

    public boolean inBody(double mouseX, double mouseY) {
        return isExtended() && LegacyRender2D.mouseWithinBounds(mouseX, mouseY,
                getPosX(), getPosY() + getHeight(), getWidth(),
                categories.length * 14F - getScrollY());
    }

    private int rowAt(double mouseX, double mouseY) {
        int row = (int) ((mouseY - getPosY() - getHeight() + getScrollY()) / 14F);
        return row >= 0 && row < categories.length ? row : -1;
    }

    public void scroll(int wheel, double mouseX, double mouseY) {
        if (wheel == 0 || !inBody(mouseX, mouseY)) {
            return;
        }
        int max = Math.max(0, categories.length * 14 - visibleHeight());
        setScrollY(LegacyRender2D.clampInt(getScrollY() + wheel * 14, 0, max));
    }

    private int visibleHeight() {
        return Math.max(14, screenHeight - (int) getPosY() - (int) getHeight());
    }

    @Override
    public void drawScreen(DrawContext context, TextRenderer renderer,
                           int mouseX, int mouseY, float partialTicks) {
        super.drawScreen(context, renderer, mouseX, mouseY, partialTicks);
        LegacyRender2D.rect(context, getPosX(), getPosY(),
                getPosX() + getWidth(), getPosY() + getHeight(),
                LegacyClickGuiConfig.accent());
        LegacyRender2D.borderedRect(context, getPosX(), getPosY(),
                getPosX() + getWidth(), getPosY() + getHeight(),
                0.5F, 0, 0xFF000000);
        LegacyRender2D.text(context, renderer, getLabel(), getPosX() + 3,
                getPosY() + getHeight() / 2F - (LegacyRender2D.textHeight(renderer) >> 1),
                0xFFFFFFFF);
        if (!isExtended()) {
            return;
        }
        int x0 = Math.round(getPosX());
        int x1 = Math.round(getPosX() + getWidth());
        int top = Math.round(getPosY() + getHeight());
        int bottom = Math.min(screenHeight, top + visibleHeight());
        for (int i = 0; i < categories.length; i++) {
            int y = top + i * 14 - getScrollY();
            if (y + 14 <= top || y >= bottom) {
                continue;
            }
            if (i == selected()) {
                LegacyRender2D.rect(context, x0 + 1, y, x1 - 1, y + 14, 0x66C58A2B);
                LegacyRender2D.rect(context, x0 + 1, y, x0 + 3, y + 14,
                        LegacyClickGuiConfig.accent());
            } else if (i == hovered) {
                LegacyRender2D.rect(context, x0 + 1, y, x1 - 1, y + 14, 0x66333333);
            }
            LegacyRender2D.text(context, renderer, categories[i].name(),
                    x0 + 6, y + 2, 0xFFFFFFFF);
        }
    }
}

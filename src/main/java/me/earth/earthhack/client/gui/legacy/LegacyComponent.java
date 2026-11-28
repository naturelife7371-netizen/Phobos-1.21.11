package me.earth.earthhack.client.gui.legacy;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;

import java.util.function.Supplier;

/** Port of impl/gui/click/component/Component. */
public class LegacyComponent {
    private final String label;
    private float posX;
    private float posY;
    private float finishedX;
    private float finishedY;
    private float offsetX;
    private float offsetY;
    private float lastPosX;
    private float lastPosY;
    private float width;
    private float height;
    private boolean extended;
    private boolean dragging;
    private Supplier<String> description = () -> null;

    public LegacyComponent(String label, float posX, float posY, float offsetX,
                           float offsetY, float width, float height) {
        this.label = label;
        this.posX = posX;
        this.posY = posY;
        this.offsetX = offsetX;
        this.offsetY = offsetY;
        this.width = width;
        this.height = height;
        this.finishedX = posX + offsetX;
        this.finishedY = posY + offsetY;
    }

    public void init() { }

    public void moved(float posX, float posY) {
        setPosX(posX);
        setPosY(posY);
        setFinishedX(getPosX() + getOffsetX());
        setFinishedY(getPosY() + getOffsetY());
    }

    public void drawScreen(DrawContext context, TextRenderer renderer,
                           int mouseX, int mouseY, float partialTicks) {
        if (LegacyRender2D.mouseWithinBounds(mouseX, mouseY,
                getFinishedX() + 5, getFinishedY() + 1,
                getWidth() - 10, getHeight() - 2)
                && LegacyDescriptionFrame.active != null) {
            LegacyDescriptionFrame.active.setDescription(getDescription());
        }
    }

    public void keyTyped(KeyInput input) { }
    public void charTyped(CharInput input) { }
    public void mouseClicked(Click click) { }
    public void mouseReleased(Click click) { }

    public float getFinishedX() { return finishedX; }
    public void setFinishedX(float finishedX) { this.finishedX = finishedX; }
    public float getFinishedY() { return finishedY; }
    public void setFinishedY(float finishedY) { this.finishedY = finishedY; }

    public float getOffsetX() { return offsetX; }
    public void setOffsetX(float offsetX) { this.offsetX = offsetX; }
    public float getOffsetY() { return offsetY; }
    public void setOffsetY(float offsetY) { this.offsetY = offsetY; }

    public String getLabel() { return label; }
    public float getWidth() { return width; }
    public void setWidth(float width) { this.width = width; }
    public float getHeight() { return height; }
    public void setHeight(float height) { this.height = height; }

    public float getPosX() { return posX; }
    public void setPosX(float posX) { this.posX = posX; }
    public float getPosY() { return posY; }
    public void setPosY(float posY) { this.posY = posY; }

    public float getLastPosX() { return lastPosX; }
    public void setLastPosX(float lastPosX) { this.lastPosX = lastPosX; }
    public float getLastPosY() { return lastPosY; }
    public void setLastPosY(float lastPosY) { this.lastPosY = lastPosY; }

    public boolean isExtended() { return extended; }
    public void setExtended(boolean extended) { this.extended = extended; }
    public boolean isDragging() { return dragging; }
    public void setDragging(boolean dragging) { this.dragging = dragging; }

    public String getDescription() {
        return description.get();
    }

    public void setDescription(Supplier<String> description) {
        this.description = description == null ? () -> null : description;
    }
}

package me.earth.earthhack.client.gui.legacy;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

/** Port of impl/gui/click/frame/Frame. */
public abstract class LegacyFrame {
    private final String label;
    private float posX;
    private float posY;
    private float lastPosX;
    private float lastPosY;
    private float width;
    private final float height;
    private boolean extended;
    private boolean dragging;
    private final List<LegacyComponent> components = new ArrayList<>();
    private int scrollY;
    protected int screenWidth = 1;
    protected int screenHeight = 1;

    protected LegacyFrame(String label, float posX, float posY,
                          float width, float height) {
        this.label = label;
        this.posX = posX;
        this.posY = posY;
        this.width = width;
        this.height = height;
    }

    public void screenBounds(int width, int height) {
        this.screenWidth = Math.max(1, width);
        this.screenHeight = Math.max(1, height);
    }

    public void init() {
        components.forEach(LegacyComponent::init);
    }

    public void moved(float posX, float posY) {
        components.forEach(component -> component.moved(posX, posY));
    }

    public void drawScreen(DrawContext context, TextRenderer renderer,
                           int mouseX, int mouseY, float partialTicks) {
        if (isDragging()) {
            setPosX(mouseX + getLastPosX());
            setPosY(mouseY + getLastPosY());
            components.forEach(component ->
                    component.moved(getPosX(), getPosY() + getScrollY()));
        }
        if (getPosX() < 0) {
            setPosX(0);
            components.forEach(component ->
                    component.moved(getPosX(), getPosY() + getScrollY()));
        }
        if (getPosX() + getWidth() > screenWidth) {
            setPosX(screenWidth - getWidth());
            components.forEach(component ->
                    component.moved(getPosX(), getPosY() + getScrollY()));
        }
        if (getPosY() < 0) {
            setPosY(0);
            components.forEach(component ->
                    component.moved(getPosX(), getPosY() + getScrollY()));
        }
        if (getPosY() + getHeight() > screenHeight) {
            setPosY(screenHeight - getHeight());
            components.forEach(component ->
                    component.moved(getPosX(), getPosY() + getScrollY()));
        }
    }

    public void keyTyped(KeyInput input) {
        // A BIND/string row can still be waiting for input while this frame is
        // collapsed. ClickGuiScreen consumes the key, so dropping it here
        // would leave the row listening forever and write no value.
        components.forEach(component -> component.keyTyped(input));
    }

    public void charTyped(CharInput input) {
        components.forEach(component -> component.charTyped(input));
    }

    public void mouseClicked(Click click) {
        int mouseX = (int) click.x();
        int mouseY = (int) click.y();
        boolean hovered = LegacyRender2D.mouseWithinBounds(mouseX, mouseY,
                getPosX(), getPosY(), getWidth(), getHeight());
        if (click.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT && hovered) {
            setDragging(true);
            setLastPosX(getPosX() - mouseX);
            setLastPosY(getPosY() - mouseY);
        } else if (click.button() == GLFW.GLFW_MOUSE_BUTTON_MIDDLE && hovered) {
            setExtended(!isExtended());
        }
    }

    public void mouseReleased(Click click) {
        if (click.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT && isDragging()) {
            setDragging(false);
        }
        if (isExtended()) {
            components.forEach(component -> component.mouseReleased(click));
        }
    }

    public List<LegacyComponent> getComponents() { return components; }
    public String getLabel() { return label; }
    public float getWidth() { return width; }
    public void setWidth(float width) { this.width = width; }
    public float getHeight() { return height; }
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
    public int getScrollY() { return scrollY; }
    public void setScrollY(int scrollY) { this.scrollY = scrollY; }
}

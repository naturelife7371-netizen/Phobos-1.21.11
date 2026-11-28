package me.earth.earthhack.client.gui.legacy;

import me.earth.earthhack.api.module.Module;
import me.earth.earthhack.client.gui.legacy.visibility.Visibilities;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** Port of impl/gui/click/frame/impl/ModulesFrame. */
public class LegacyModulesFrame extends LegacyFrame {
    private final List<Module> modules = new ArrayList<>();
    private Consumer<Module> settingsOpener;

    public LegacyModulesFrame(String name, float posX, float posY,
                              float width, float height) {
        super(name, posX, posY, width, height);
        setExtended(true);
    }

    public void modules(List<Module> list) {
        modules.clear();
        if (list != null) {
            modules.addAll(list);
        }
        getComponents().clear();
        float offsetY = getHeight() + 1;
        for (Module module : modules) {
            LegacyModuleComponent component = new LegacyModuleComponent(module,
                    getPosX(), getPosY(), 0, offsetY, getWidth(), 14);
            component.settingsOpener(settingsOpener);
            getComponents().add(component);
            offsetY += 14;
        }
        init();
    }

    public List<Module> modules() {
        return modules;
    }

    /** Module under the cursor, used by the description frame. */
    public Module hoveredModule(double mouseX, double mouseY) {
        if (!isExtended() || !LegacyRender2D.mouseWithinBounds(mouseX, mouseY,
                getPosX(), getPosY() + getHeight(), getWidth(),
                Math.min(getScrollCurrentHeight(), screenHeight) + 1)) {
            return null;
        }
        for (LegacyComponent component : getComponents()) {
            if (!(component instanceof LegacyModuleComponent moduleComponent)) {
                continue;
            }
            if (LegacyRender2D.mouseWithinBounds(mouseX, mouseY,
                    moduleComponent.getFinishedX(), moduleComponent.getFinishedY(),
                    moduleComponent.getWidth(), moduleComponent.getHeight())) {
                return moduleComponent.getModule();
            }
            for (LegacyComponent child : moduleComponent.getComponents()) {
                if (LegacyRender2D.mouseWithinBounds(mouseX, mouseY,
                        child.getFinishedX(), child.getFinishedY(),
                        child.getWidth(), child.getHeight())) {
                    return moduleComponent.getModule();
                }
            }
        }
        return null;
    }

    public void settingsOpener(Consumer<Module> opener) {
        this.settingsOpener = opener;
        for (LegacyComponent component : getComponents()) {
            if (component instanceof LegacyModuleComponent) {
                ((LegacyModuleComponent) component).settingsOpener(opener);
            }
        }
    }

    @Override
    public void drawScreen(DrawContext context, TextRenderer renderer,
                           int mouseX, int mouseY, float partialTicks) {
        super.drawScreen(context, renderer, mouseX, mouseY, partialTicks);
        float scrollMaxHeight = screenHeight;
        LegacyRender2D.catEars(context, getPosX(), getPosY(), getWidth());
        LegacyRender2D.rect(context, getPosX(), getPosY(),
                getPosX() + getWidth(), getPosY() + getHeight(),
                LegacyClickGuiConfig.accent());
        LegacyRender2D.borderedRect(context, getPosX(), getPosY(),
                getPosX() + getWidth(), getPosY() + getHeight(),
                0.5F, 0, 0xFF000000);
        LegacyRender2D.text(context, renderer, getLabel(), getPosX() + 3,
                getPosY() + getHeight() / 2F - (LegacyRender2D.textHeight(renderer) >> 1),
                0xFFFFFFFF);
        if (LegacyClickGuiConfig.size()) {
            String count = "[" + getComponents().size() + "]";
            LegacyRender2D.text(context, renderer, count,
                    getPosX() + getWidth() - 3 - LegacyRender2D.textWidth(renderer, count),
                    getPosY() + getHeight() / 2F - (LegacyRender2D.textHeight(renderer) >> 1),
                    0xFFFFFFFF);
        }

        if (isExtended()) {
            int fps = Math.max(1, MinecraftClient.getInstance().getCurrentFps()) >> 3;
            if (LegacyRender2D.mouseWithinBounds(mouseX, mouseY, getPosX(),
                    getPosY() + getHeight(), getWidth(),
                    Math.min(getScrollCurrentHeight(), scrollMaxHeight) + 1)
                    && getScrollCurrentHeight() > scrollMaxHeight) {
                // Wheel events are delivered through scroll(int); keep the
                // original clamping rules here.
            }
            if (getScrollY() > 0) {
                setScrollY(0);
            }
            if (getScrollCurrentHeight() > scrollMaxHeight) {
                if (getScrollY() - 6 < -(getScrollCurrentHeight() - scrollMaxHeight)) {
                    setScrollY((int) -(getScrollCurrentHeight() - scrollMaxHeight));
                }
            } else if (getScrollY() < 0) {
                setScrollY(0);
            }
            LegacyRender2D.rect(context,
                    getPosX(), getPosY() + getHeight(),
                    getPosX() + getWidth(),
                    getPosY() + getHeight() + 1 + getCurrentHeight(), 0x92000000);

            int top = Math.round(getPosY() + getHeight() + 1);
            int bottom = Math.round(getPosY() + getHeight() + scrollMaxHeight + 1);
            context.enableScissor(Math.round(getPosX()), top,
                    Math.round(getPosX() + getWidth()), bottom);
            for (LegacyComponent component : getComponents()) {
                component.drawScreen(context, renderer, mouseX, mouseY, partialTicks);
            }
            context.disableScissor();
        }
        updatePositions();
    }

    /** Fabric wheel event; mirrors the archived wheel -> scrollY calculation. */
    public void scroll(int wheel, double mouseX, double mouseY) {
        float scrollMaxHeight = screenHeight;
        if (!isExtended() || wheel == 0
                || !LegacyRender2D.mouseWithinBounds(mouseX, mouseY, getPosX(),
                        getPosY() + getHeight(), getWidth(),
                        Math.min(getScrollCurrentHeight(), scrollMaxHeight) + 1)
                || getScrollCurrentHeight() <= scrollMaxHeight) {
            return;
        }
        int fps = Math.max(1, MinecraftClient.getInstance().getCurrentFps()) >> 3;
        float scrollSpeed = Math.min(getScrollCurrentHeight(), scrollMaxHeight) / fps;
        if (wheel < 0) {
            float min = -(getScrollCurrentHeight()
                    - Math.min(getScrollCurrentHeight(), scrollMaxHeight));
            setScrollY((int) (getScrollY() - scrollSpeed < min ? min : getScrollY() - scrollSpeed));
        } else {
            setScrollY((int) (getScrollY() + scrollSpeed));
        }
        // Hitboxes are derived from scrollY. Without refreshing them here a
        // click arriving before the next render still hits the old row.
        updatePositions();
    }

    @Override
    public void mouseClicked(Click click) {
        super.mouseClicked(click);
        float scrollMaxHeight = screenHeight;
        if (isExtended() && LegacyRender2D.mouseWithinBounds(click.x(), click.y(),
                getPosX(), getPosY() + getHeight(), getWidth(),
                Math.min(getScrollCurrentHeight(), scrollMaxHeight) + 1)) {
            getComponents().forEach(component ->
                    component.mouseClicked(click));
        }
    }

    private void updatePositions() {
        float offsetY = getHeight() + 1;
        for (LegacyComponent component : getComponents()) {
            component.setOffsetY(offsetY);
            component.moved(getPosX(), getPosY() + getScrollY());
            if (component instanceof LegacyModuleComponent
                    && component.isExtended()) {
                for (LegacyComponent child : ((LegacyModuleComponent) component).getComponents()) {
                    if (isVisibleSetting(child)) {
                        offsetY += child.getHeight();
                    }
                }
                offsetY += 3.F;
            }
            offsetY += component.getHeight();
        }
    }

    private boolean isVisibleSetting(LegacyComponent component) {
        return component instanceof LegacySettingComponent
                && Visibilities.VISIBILITY_MANAGER.isVisible(
                        ((LegacySettingComponent<?, ?>) component).getSetting());
    }

    private float getScrollCurrentHeight() {
        return getCurrentHeight() + getHeight() + 3.F;
    }

    private float getCurrentHeight() {
        float height = 1;
        for (LegacyComponent component : getComponents()) {
            if (component instanceof LegacyModuleComponent
                    && component.isExtended()) {
                for (LegacyComponent child : ((LegacyModuleComponent) component).getComponents()) {
                    if (isVisibleSetting(child)) {
                        height += child.getHeight();
                    }
                }
                height += 3.F;
            }
            height += component.getHeight();
        }
        return height;
    }
}

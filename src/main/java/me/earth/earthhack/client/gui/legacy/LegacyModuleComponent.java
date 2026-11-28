package me.earth.earthhack.client.gui.legacy;

import me.earth.earthhack.api.module.Module;
import me.earth.earthhack.api.module.data.ModuleData;
import me.earth.earthhack.api.setting.Setting;
import me.earth.earthhack.client.gui.legacy.visibility.Visibilities;
import me.earth.earthhack.impl.gui.chat.factory.ComponentFactory;
import me.earth.earthhack.impl.modules.client.configs.ConfigHelperModule;
import me.earth.earthhack.impl.util.text.TextColor;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

/** Port of click/component/impl/ModuleComponent. */
public final class LegacyModuleComponent extends LegacyComponent {
    private final Module module;
    private final List<LegacyComponent> components = new ArrayList<>();
    private Consumer<Module> settingsOpener;

    public LegacyModuleComponent(Module module, float posX, float posY,
                                 float offsetX, float offsetY, float width,
                                 float height) {
        super(module.name(), posX, posY, offsetX, offsetY, width, height);
        this.module = module;
        setDescription(module::description);
    }

    @SuppressWarnings("unchecked")
    @Override
    public void init() {
        components.clear();
        float offsetY = getHeight();
        ModuleData<?> data = module.getData();
        if (data != null) {
            setDescription(data::getDescription);
        }
        for (Setting<?> setting : module.settings()) {
            float before = offsetY;
            LegacyComponent component = LegacyComponentFactory.create(setting,
                    getFinishedX(), getFinishedY(), 0, offsetY,
                    getWidth(), 14);
            if (component == null) {
                continue;
            }
            if (component instanceof LegacyKeybindComponent) {
                ((LegacyKeybindComponent) component).keyWriter(module::key);
            }
            components.add(component);
            offsetY += 14;

            if (data != null && before != offsetY) {
                Setting<?> captured = setting;
                Supplier<String> supplier = () -> {
                    String desc = data.settingDescriptions().get(captured);
                    if (desc == null) {
                        desc = "A Setting ("
                                + captured.getInitial().getClass().getSimpleName()
                                + ").";
                    }
                    if (LegacyClickGuiConfig.descNameValue()) {
                        desc = ComponentFactory.create(captured).getText()
                                + "\n\n" + TextColor.WHITE + desc;
                    }
                    return desc;
                };
                components.get(components.size() - 1).setDescription(supplier);
            }
        }
        components.forEach(LegacyComponent::init);
    }

    @Override
    public void moved(float posX, float posY) {
        super.moved(posX, posY);
        for (LegacyComponent component : components) {
            component.moved(getFinishedX(), getFinishedY());
        }
    }

    @Override
    public void drawScreen(DrawContext context, TextRenderer renderer,
                           int mouseX, int mouseY, float partialTicks) {
        super.drawScreen(context, renderer, mouseX, mouseY, partialTicks);
        boolean hovered = LegacyRender2D.mouseWithinBounds(mouseX, mouseY,
                getFinishedX(), getFinishedY(), getWidth(), getHeight());
        if (hovered) {
            LegacyRender2D.rect(context, getFinishedX() + 1, getFinishedY() + 0.5F,
                    getFinishedX() + getWidth() - 1, getFinishedY() + getHeight() - 0.5F,
                    0x66333333);
        }
        if (getModule().isEnabled()) {
            LegacyRender2D.rect(context, getFinishedX() + 1, getFinishedY() + 0.5F,
                    getFinishedX() + getWidth() - 1, getFinishedY() + getHeight() - 0.5F,
                    hovered ? LegacyClickGuiConfig.accentBrighter() : LegacyClickGuiConfig.accent());
        }

        int textColor = getModule().isEnabled() ? 0xFFFFFFFF : 0xFFAAAAAA;
        int textY = Math.round(getFinishedY() + getHeight() / 2F
                - (LegacyRender2D.textHeight(renderer) >> 1));
        String label = module instanceof ConfigHelperModule
                && ((ConfigHelperModule) module).isDeleted()
                ? TextColor.RED + getLabel() : getLabel();
        LegacyRender2D.text(context, renderer, label,
                getFinishedX() + 4, textY, textColor);

        String toggle = isExtended()
                ? LegacyClickGuiConfig.close() : LegacyClickGuiConfig.open();
        if (!components.isEmpty()) {
            LegacyRender2D.text(context, renderer, toggle,
                    getFinishedX() + getWidth() - 4 - LegacyRender2D.textWidth(renderer, toggle),
                    textY, textColor);
        }

        if (LegacyClickGuiConfig.showBind() && getModule().key() >= 0) {
            String bind = LegacyClickGuiConfig.compactBind(getModule().key());
            bind = bind.substring(0, 1).toUpperCase() + bind.substring(1).toLowerCase();
            if (bind.length() > 3) {
                bind = bind.substring(0, 3);
            }
            bind = "[" + bind + "]";
            float offset = getFinishedX() + getWidth()
                    - LegacyRender2D.textWidth(renderer, toggle);
            int bindWidth = LegacyRender2D.textWidth(renderer, bind);
            int bindHeight = LegacyRender2D.textHeight(renderer);
            context.getMatrices().pushMatrix();
            context.getMatrices().scale(0.5F, 0.5F);
            LegacyRender2D.text(context, renderer, bind,
                    (offset - (bindWidth >> 1)) * 2 - 12,
                    (getFinishedY() + getHeight() / 1.5F - (bindHeight >> 1)) * 2F,
                    textColor);
            context.getMatrices().popMatrix();
        }

        if (isExtended()) {
            int childrenHeight = 0;
            for (LegacyComponent component : components) {
                if (isSettingVisible(component)) {
                    component.drawScreen(context, renderer, mouseX, mouseY, partialTicks);
                    childrenHeight += component.getHeight();
                }
            }
            int accent = hovered ? LegacyClickGuiConfig.accentBrighter() : LegacyClickGuiConfig.accent();
            if (getModule().isEnabled()) {
                LegacyRender2D.rect(context, getFinishedX() + 1,
                        getFinishedY() + getHeight() - 0.5F, getFinishedX() + 3,
                        getFinishedY() + getHeight() + childrenHeight, accent);
                LegacyRender2D.rect(context, getFinishedX() + 1,
                        getFinishedY() + getHeight() + childrenHeight,
                        getFinishedX() + getWidth() - 1,
                        getFinishedY() + getHeight() + childrenHeight + 2, accent);
                LegacyRender2D.rect(context, getFinishedX() + getWidth() - 3,
                        getFinishedY() + getHeight() - 0.5F,
                        getFinishedX() + getWidth() - 1,
                        getFinishedY() + getHeight() + childrenHeight, accent);
            }
            LegacyRender2D.borderedRect(context,
                    getFinishedX() + 3, getFinishedY() + getHeight() - 0.5F,
                    getFinishedX() + getWidth() - 3,
                    getFinishedY() + getHeight() + childrenHeight + 0.5F,
                    0.5F, 0, LegacyClickGuiConfig.white() ? 0xFFFFFFFF : 0xFF000000);
        }
        LegacyRender2D.borderedRect(context,
                getFinishedX() + 1, getFinishedY() + 0.5F,
                getFinishedX() + 1 + getWidth() - 2,
                getFinishedY() - 0.5F + getHeight()
                        + (isExtended() ? getComponentsSize() + 3F : 0),
                0.5F, 0, 0xFF000000);
        updatePositions();
    }

    @Override
    public void keyTyped(KeyInput input) {
        super.keyTyped(input);
        for (LegacyComponent component : components) {
            // A BIND row can be waiting for input even while the module body
            // is collapsed; only that row must still receive the key.
            boolean bindWaiting = component instanceof LegacyKeybindComponent
                    && ((LegacyKeybindComponent) component).isBinding();
            if ((isExtended() && isSettingVisible(component)) || bindWaiting) {
                component.keyTyped(input);
            }
        }
    }

    @Override
    public void charTyped(CharInput input) {
        super.charTyped(input);
        if (!isExtended()) {
            return;
        }
        for (LegacyComponent component : components) {
            if (isSettingVisible(component)) {
                component.charTyped(input);
            }
        }
    }

    @Override
    public void mouseClicked(Click click) {
        super.mouseClicked(click);
        boolean hovered = LegacyRender2D.mouseWithinBounds(click.x(), click.y(),
                getFinishedX(), getFinishedY(), getWidth(), getHeight());
        if (hovered) {
            if (click.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
                getModule().toggle();
            } else if (click.button() == GLFW.GLFW_MOUSE_BUTTON_MIDDLE) {
                if (!components.isEmpty()) {
                    setExtended(!isExtended());
                }
            } else if (click.button() == GLFW.GLFW_MOUSE_BUTTON_RIGHT
                    && settingsOpener != null) {
                settingsOpener.accept(getModule());
            }
        }
        if (isExtended()) {
            for (LegacyComponent component : components) {
                if (isSettingVisible(component)) {
                    component.mouseClicked(click);
                }
            }
        }
    }

    @Override
    public void mouseReleased(Click click) {
        super.mouseReleased(click);
        if (!isExtended()) {
            return;
        }
        for (LegacyComponent component : components) {
            if (isSettingVisible(component)) {
                component.mouseReleased(click);
            }
        }
    }

    /** Called when the GUI closes, matching Click.onGuiClosed in the archive. */
    public void resetInputs() {
        for (LegacyComponent component : components) {
            if (component instanceof LegacyKeybindComponent) {
                ((LegacyKeybindComponent) component).setBinding(false);
            } else if (component instanceof LegacyStringComponent) {
                ((LegacyStringComponent) component).setListening(false);
            }
        }
    }

    private boolean isSettingVisible(LegacyComponent component) {
        return component instanceof LegacySettingComponent
                && Visibilities.VISIBILITY_MANAGER.isVisible(
                        ((LegacySettingComponent<?, ?>) component).getSetting());
    }

    private int getComponentsSize() {
        int size = 0;
        for (LegacyComponent component : components) {
            if (isSettingVisible(component)) {
                size += component.getHeight();
            }
        }
        return size;
    }

    private void updatePositions() {
        float offsetY = getHeight();
        for (LegacyComponent component : components) {
            if (isSettingVisible(component)) {
                component.setOffsetY(offsetY);
                component.moved(getPosX(), getPosY());
                offsetY += component.getHeight();
            }
        }
    }

    public Module getModule() { return module; }
    public List<LegacyComponent> getComponents() { return components; }
    public void settingsOpener(Consumer<Module> opener) { this.settingsOpener = opener; }
}

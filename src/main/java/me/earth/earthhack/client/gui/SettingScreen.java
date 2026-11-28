package me.earth.earthhack.client.gui;

import me.earth.earthhack.api.cache.SettingCache;
import me.earth.earthhack.api.module.Module;
import me.earth.earthhack.api.setting.Setting;
import me.earth.earthhack.api.setting.settings.BooleanSetting;
import me.earth.earthhack.client.gui.legacy.LegacyClickGuiConfig;
import me.earth.earthhack.client.gui.legacy.LegacyComponent;
import me.earth.earthhack.client.gui.legacy.LegacyComponentFactory;
import me.earth.earthhack.client.gui.legacy.LegacyKeybindComponent;
import me.earth.earthhack.client.gui.legacy.LegacyRender2D;
import me.earth.earthhack.client.gui.legacy.LegacySettingComponent;
import me.earth.earthhack.client.gui.legacy.LegacyStringComponent;
import me.earth.earthhack.client.gui.legacy.visibility.Visibilities;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.client.commands.Commands;
import me.earth.earthhack.impl.util.render.Render2DUtil;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

/**
 * Module settings screen. Rows are the original 1.12.2 setting components;
 * the BIND row accepts a key immediately and writes it back to the module.
 */
public final class SettingScreen extends Screen {
    private static final float HEADER_HEIGHT = 16F;
    private static final float ROW_HEIGHT = 14F;
    private static final SettingCache<Boolean, BooleanSetting, Commands> BACK =
            Caches.getSetting(Commands.class, BooleanSetting.class,
                    "BackgroundGui", false);
    private static final Identifier BLACK_PNG =
            Identifier.of("earthhack", "textures/gui/black.png");

    private final Module module;
    private final Screen parent;
    private final List<LegacyComponent> components = new ArrayList<>();
    private float panelX;
    private float panelY;
    private float panelWidth;
    private float panelHeight;
    private int scrollY;

    public SettingScreen(Module module, Screen parent) {
        super(Text.literal(module == null ? "Settings" : module.name()));
        this.module = module;
        this.parent = parent;
    }

    @Override
    protected void init() {
        components.clear();
        panelWidth = Math.min(320F, Math.max(110F, width - 20F));
        panelX = (width - panelWidth) / 2F;
        panelY = Math.max(12, height / 5F);

        if (module != null) {
            for (Setting<?> setting : module.settings()) {
                LegacyComponent component = LegacyComponentFactory.create(setting,
                        panelX, panelY, 0, 0, panelWidth, ROW_HEIGHT);
                if (component == null) {
                    continue;
                }
                if (component instanceof LegacyKeybindComponent) {
                    ((LegacyKeybindComponent) component).keyWriter(module::key);
                }
                components.add(component);
            }
        }
        scrollY = 0;
        clampScroll();
    }

    private boolean isVisible(LegacyComponent component) {
        return component instanceof LegacySettingComponent
                && Visibilities.VISIBILITY_MANAGER.isVisible(
                        ((LegacySettingComponent<?, ?>) component).getSetting());
    }

    private void layout() {
        float offsetY = HEADER_HEIGHT;
        for (LegacyComponent component : components) {
            if (!isVisible(component)) {
                continue;
            }
            component.setOffsetY(offsetY);
            component.moved(panelX, panelY + scrollY);
            // Color components change their own height when the picker opens.
            // The archived GUI advanced by component.getHeight(), not by a
            // fixed row height; otherwise the expanded picker overlaps the
            // following rows and its slider/alpha controls are unclickable.
            offsetY += Math.max(ROW_HEIGHT, component.getHeight());
        }
        panelHeight = offsetY + 2F;
    }

    private void clampScroll() {
        float visible = Math.max(ROW_HEIGHT, height - panelY - HEADER_HEIGHT - 18F);
        float content = 0F;
        for (LegacyComponent component : components) {
            if (isVisible(component)) {
                content += Math.max(ROW_HEIGHT, component.getHeight());
            }
        }
        int min = content > visible ? (int) (visible - content) : 0;
        scrollY = LegacyRender2D.clampInt(scrollY, min, 0);
        layout();
    }

    @Override
    protected void applyBlur(DrawContext context) {
        // No-op: DrawContext.applyBlur() throws if run twice in 1.21.11.
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        if (context == null || client == null || client.world != null) {
            // In a world the archived GUI left the world visible.
            return;
        }
        if (BACK.getValue()) {
            super.renderBackground(context, mouseX, mouseY, delta);
        } else {
            context.drawTexturedQuad(
                    BLACK_PNG, 0, 0, width, height, 0F, 0F, 1F, 1F);
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        if (context == null || module == null || width <= 0 || height <= 0) {
            return;
        }
        // Screen.renderWithTooltip() already called renderBackground() once.
        if (LegacyClickGuiConfig.blur() && client != null) {
            Render2DUtil.drawBlurryRect(context, client.getWindow(),
                    0F, 0F, (float) width, (float) height,
                    LegacyClickGuiConfig.blurAmount(),
                    LegacyClickGuiConfig.blurSize());
        }
        clampScroll();
        int left = Math.round(panelX);
        int top = Math.round(panelY);
        int right = Math.round(panelX + panelWidth);
        int bottom = Math.round(panelY + panelHeight);

        LegacyRender2D.rect(context, panelX, panelY,
                panelX + panelWidth, panelY + HEADER_HEIGHT,
                LegacyClickGuiConfig.accent());
        LegacyRender2D.rect(context, panelX, panelY + HEADER_HEIGHT,
                panelX + panelWidth, panelY + panelHeight, 0x92000000);

        context.enableScissor(left + 1, top + Math.round(HEADER_HEIGHT),
                right - 1, Math.min(height, bottom));
        for (LegacyComponent component : components) {
            if (isVisible(component)) {
                component.drawScreen(context, textRenderer, mouseX, mouseY, delta);
            }
        }
        // drawScreen can resize the expanded color picker; refresh offsets so
        // the next click uses the same bounds that were rendered.
        layout();
        context.disableScissor();

        LegacyRender2D.text(context, textRenderer, module.name(), panelX + 3,
                panelY + HEADER_HEIGHT / 2F - (LegacyRender2D.textHeight(textRenderer) >> 1),
                0xFFFFFFFF);
        LegacyRender2D.borderedRect(context, panelX, panelY,
                panelX + panelWidth, panelY + panelHeight,
                0.5F, 0, 0xFF000000);

        int bar = height - 16;
        LegacyRender2D.rect(context, 0, bar, width, height, 0xC0080B11);
        LegacyRender2D.text(context, textRenderer,
                isListening() ? "PRESS A KEY - ESC / DELETE / BACKSPACE: NONE"
                        : "LMB: SET - ESC: CLOSE",
                8, bar + 3, 0xFFAAAAAA);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (module == null) {
            return super.mouseClicked(click, doubled);
        }
        if (click.button() == GLFW.GLFW_MOUSE_BUTTON_RIGHT) {
            close();
            return false;
        }
        if (click.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT
                && LegacyRender2D.mouseWithinBounds(click.x(), click.y(),
                        panelX, panelY + HEADER_HEIGHT, panelWidth,
                        panelHeight - HEADER_HEIGHT)) {
            for (LegacyComponent component : components) {
                if (isVisible(component)) {
                    component.mouseClicked(click);
                }
            }
            // Returning true would stop 1.21.11 from delivering mouseReleased.
            return false;
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseReleased(Click click) {
        for (LegacyComponent component : components) {
            if (isVisible(component)) {
                component.mouseReleased(click);
            }
        }
        return super.mouseReleased(click);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY,
                                 double horizontalAmount, double verticalAmount) {
        if (LegacyRender2D.mouseWithinBounds(mouseX, mouseY,
                panelX, panelY + HEADER_HEIGHT, panelWidth,
                panelHeight - HEADER_HEIGHT)) {
            scrollY += (int) Math.signum(verticalAmount) * ROW_HEIGHT;
            clampScroll();
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        int key = input.getKeycode();
        boolean listening = isListening();
        for (LegacyComponent component : components) {
            if (isVisible(component)) {
                component.keyTyped(input);
            }
        }
        if (listening) {
            return true;
        }
        if (key == GLFW.GLFW_KEY_ESCAPE) {
            close();
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public boolean charTyped(CharInput input) {
        for (LegacyComponent component : components) {
            if (isVisible(component)) {
                component.charTyped(input);
            }
        }
        return super.charTyped(input);
    }

    public boolean isListeningForInput() {
        return isListening();
    }

    private boolean isListening() {
        for (LegacyComponent component : components) {
            if (!isVisible(component)) {
                continue;
            }
            if (component instanceof LegacyKeybindComponent
                    && ((LegacyKeybindComponent) component).isBinding()) {
                return true;
            }
            if (component instanceof LegacyStringComponent
                    && ((LegacyStringComponent) component).isListening) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void close() {
        for (LegacyComponent component : components) {
            if (component instanceof LegacyKeybindComponent) {
                ((LegacyKeybindComponent) component).setBinding(false);
            } else if (component instanceof LegacyStringComponent) {
                ((LegacyStringComponent) component).setListening(false);
            }
        }
        if (client != null) {
            client.setScreen(parent);
        }
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }
}

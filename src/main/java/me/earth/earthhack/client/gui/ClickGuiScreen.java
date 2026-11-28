package me.earth.earthhack.client.gui;

import me.earth.earthhack.api.module.Category;
import me.earth.earthhack.api.module.Module;
import me.earth.earthhack.client.gui.legacy.LegacyCategoryFrame;
import me.earth.earthhack.client.gui.legacy.LegacyClickGuiConfig;
import me.earth.earthhack.client.gui.legacy.LegacyComponent;
import me.earth.earthhack.client.gui.legacy.LegacyDescriptionFrame;
import me.earth.earthhack.client.gui.legacy.LegacyFrame;
import me.earth.earthhack.client.gui.legacy.LegacyKeybindComponent;
import me.earth.earthhack.client.gui.legacy.LegacyModuleComponent;
import me.earth.earthhack.client.gui.legacy.LegacyModulesFrame;
import me.earth.earthhack.client.gui.legacy.LegacyRender2D;
import me.earth.earthhack.fabric.Bootstrap;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Faithful 1.12.2 ClickGUI port: three draggable, collapsible frames using the
 * original 16px headers, 14px rows, colours and scrolling behaviour.
 */
public final class ClickGuiScreen extends Screen {
    private static final float FRAME_HEIGHT = 16F;
    private static final float CATEGORY_WIDTH = 110F;
    private static final float MODULE_WIDTH = 132F;

    private LegacyCategoryFrame categories;
    private LegacyModulesFrame modules;
    private LegacyDescriptionFrame description;
    private final List<LegacyFrame> frames = new ArrayList<>();
    private final List<Module> filtered = new ArrayList<>();
    private final Screen parent;

    public ClickGuiScreen(Screen parent) {
        super(Text.literal("Earthhack ClickGUI"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int start = LegacyClickGuiConfig.catEars() ? 14 : 2;
        int spacing = LegacyClickGuiConfig.catEars() ? 132 : 112;
        float descriptionWidth = LegacyClickGuiConfig.descriptionWidth();

        categories = new LegacyCategoryFrame(start, start, CATEGORY_WIDTH, FRAME_HEIGHT);
        modules = new LegacyModulesFrame("MODULES", start + spacing, start,
                MODULE_WIDTH, FRAME_HEIGHT);
        description = new LegacyDescriptionFrame(start + spacing * 2, start,
                descriptionWidth, FRAME_HEIGHT);

        frames.clear();
        frames.add(categories);
        frames.add(modules);
        frames.add(description);

        for (LegacyFrame frame : frames) {
            frame.screenBounds(width, height);
        }
        modules.settingsOpener(module -> {
            if (client != null) {
                client.setScreen(new SettingScreen(module, this));
            }
        });
        refresh();
        modules.init();
        categories.init();
        description.init();
    }

    private void refresh() {
        filtered.clear();
        Category category = categories.selectedCategory();
        for (Module module : Bootstrap.modules()) {
            if (module.category() == category) {
                filtered.add(module);
            }
        }
        filtered.sort(Comparator.comparing(Module::name));
        modules.modules(filtered);
    }

    @Override
    protected void applyBlur(DrawContext context) {
        // No-op: DrawContext.applyBlur() throws if run twice in 1.21.11.
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY,
                                  float delta) {
        if (context == null) {
            return;
        }
        // The archive drew a flat 64,64,64 rectangle through black.png.
        context.fill(0, 0, width, height, 0xFF404040);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        if (context == null || width <= 0 || height <= 0 || categories == null) {
            return;
        }
        // This screen does not call super.render(), so it owns its background.
        // The override fills a flat colour and disables blur, so this is safe.
        this.renderBackground(context, mouseX, mouseY, delta);
        for (LegacyFrame frame : frames) {
            frame.screenBounds(width, height);
        }
        categories.updateHover(mouseX, mouseY);
        description.setDescription(null);
        categories.drawScreen(context, textRenderer, mouseX, mouseY, delta);
        // Module components set the hovered description while they draw.
        modules.drawScreen(context, textRenderer, mouseX, mouseY, delta);
        description.drawScreen(context, textRenderer, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (categories == null) {
            return super.mouseClicked(click, doubled);
        }
        int button = click.button();
        if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT
                || button == GLFW.GLFW_MOUSE_BUTTON_MIDDLE) {
            // Frame.dragging / frame collapse, as in Frame.mouseClicked.
            for (LegacyFrame frame : frames) {
                frame.mouseClicked(click);
            }
        }
        int categoryRow = categories.rowAtMouse(click.x(), click.y());
        if (categoryRow >= 0) {
            if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
                categories.selected(categoryRow);
                refresh();
            }
            return true;
        }
        // Frames forward clicks to their own components (as in the archive);
        // doing it here too would toggle every setting twice.
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseReleased(Click click) {
        if (categories != null) {
            for (LegacyFrame frame : frames) {
                frame.mouseReleased(click);
            }
        }
        return super.mouseReleased(click);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY,
                                 double horizontalAmount, double verticalAmount) {
        if (categories != null) {
            categories.scroll((int) verticalAmount, mouseX, mouseY);
            modules.scroll((int) verticalAmount, mouseX, mouseY);
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        int key = input.getKeycode();
        if (isBinding()) {
            for (LegacyFrame frame : frames) {
                frame.keyTyped(input);
            }
            return true;
        }
        if (key == GLFW.GLFW_KEY_ESCAPE) {
            close();
            return true;
        }
        for (LegacyFrame frame : frames) {
            frame.keyTyped(input);
        }
        return super.keyPressed(input);
    }

    @Override
    public boolean charTyped(CharInput input) {
        if (categories != null) {
            for (LegacyFrame frame : frames) {
                frame.charTyped(input);
            }
        }
        return super.charTyped(input);
    }

    private boolean isBinding() {
        for (LegacyFrame frame : frames) {
            if (isBinding(frame.getComponents())) {
                return true;
            }
        }
        return false;
    }

    private boolean isBinding(List<LegacyComponent> components) {
        for (LegacyComponent component : components) {
            if (component instanceof LegacyKeybindComponent
                    && ((LegacyKeybindComponent) component).isBinding()) {
                return true;
            }
            if (component instanceof LegacyModuleComponent
                    && isBinding(((LegacyModuleComponent) component).getComponents())) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void close() {
        if (categories != null) {
            for (LegacyFrame frame : frames) {
                for (LegacyComponent component : frame.getComponents()) {
                    if (component instanceof LegacyModuleComponent) {
                        ((LegacyModuleComponent) component).resetInputs();
                    }
                }
            }
        }
        LegacyDescriptionFrame.active = null;
        if (client != null) {
            client.setScreen(parent);
        }
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }
}

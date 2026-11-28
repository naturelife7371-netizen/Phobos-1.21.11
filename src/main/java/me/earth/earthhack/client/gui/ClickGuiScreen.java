package me.earth.earthhack.client.gui;

import me.earth.earthhack.api.module.Category;
import me.earth.earthhack.api.module.Module;
import me.earth.earthhack.client.gui.legacy.LegacyClickGuiConfig;
import me.earth.earthhack.client.gui.legacy.LegacyComponent;
import me.earth.earthhack.client.gui.legacy.LegacyDescriptionFrame;
import me.earth.earthhack.client.gui.legacy.LegacyFrame;
import me.earth.earthhack.client.gui.legacy.LegacyModuleComponent;
import me.earth.earthhack.client.gui.legacy.LegacyKeybindComponent;
import me.earth.earthhack.client.gui.legacy.LegacyModulesFrame;
import me.earth.earthhack.impl.managers.Managers;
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
 * Port of the archived {@code impl/gui/click/Click}: one frame per module
 * category with the modules expanded inline, plus the description frame.
 */
public final class ClickGuiScreen extends Screen {
    private static final float FRAME_HEIGHT = 16F;
    private static final float FRAME_WIDTH = 110F;

    private final List<LegacyModulesFrame> categoryFrames = new ArrayList<>();
    private final List<LegacyFrame> frames = new ArrayList<>();
    private final Screen parent;
    private LegacyDescriptionFrame description;
    private boolean catEars;

    public ClickGuiScreen(Screen parent) {
        super(Text.literal("Earthhack ClickGUI"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        catEars = LegacyClickGuiConfig.catEars();
        categoryFrames.clear();
        frames.clear();

        int x = catEars ? 14 : 2;
        int y = catEars ? 14 : 2;
        int spacing = catEars ? 132 : 112;

        for (Category category : Category.values()) {
            List<Module> list = new ArrayList<>();
            for (Module module : Managers.MODULES.getRegistered()) {
                if (module != null && module.category() == category) {
                    list.add(module);
                }
            }
            if (list.isEmpty()) {
                continue;
            }
            list.sort(Comparator.comparing(Module::name));

            LegacyModulesFrame frame = new LegacyModulesFrame(
                    category.name(), x, y, FRAME_WIDTH, FRAME_HEIGHT);
            frame.settingsOpener(module -> {
                if (client != null) {
                    client.setScreen(new SettingScreen(module, this));
                }
            });
            frame.modules(list);
            categoryFrames.add(frame);
            frames.add(frame);

            if (x + 220 >= width) {
                x = catEars ? 14 : 2;
                y += catEars ? 32 : 20;
            } else {
                x += spacing;
            }
        }

        description = new LegacyDescriptionFrame(
                x, y, LegacyClickGuiConfig.descriptionWidth(), FRAME_HEIGHT);
        frames.add(description);

        for (LegacyFrame frame : frames) {
            frame.screenBounds(width, height);
            frame.init();
        }
    }

    private void refresh() {
        if (description != null) {
            description.setWidth(LegacyClickGuiConfig.descriptionWidth());
        }
    }

    @Override
    protected void applyBlur(DrawContext context) {
        // No-op: DrawContext.applyBlur() throws if run twice in 1.21.11.
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY,
                                  float delta) {
        if (context == null || client == null || client.world != null) {
            // In a world the archived ClickGUI left the world visible.
            return;
        }
        // black.png is opaque black; the old vertex colour (64,64,64) was
        // multiplied into it and therefore also rendered black.
        context.fill(0, 0, width, height, 0xFF000000);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        if (context == null || width <= 0 || height <= 0 || frames.isEmpty()) {
            return;
        }
        // This screen does not call super.render(), so it owns its background.
        this.renderBackground(context, mouseX, mouseY, delta);
        for (LegacyFrame frame : frames) {
            frame.screenBounds(width, height);
        }

        if (description != null) {
            description.setDescription(null);
        }
        for (LegacyModulesFrame frame : categoryFrames) {
            Module hovered = frame.hoveredModule(mouseX, mouseY);
            if (hovered != null && description != null) {
                description.setDescription(hovered.description());
            }
            frame.drawScreen(context, textRenderer, mouseX, mouseY, delta);
        }
        if (description != null) {
            description.drawScreen(context, textRenderer, mouseX, mouseY, delta);
        }
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (frames.isEmpty()) {
            return super.mouseClicked(click, doubled);
        }
        // Frames forward clicks to their own components, exactly as Click did.
        for (LegacyFrame frame : frames) {
            frame.mouseClicked(click);
        }
        if (LegacyClickGuiConfig.catEars() != catEars) {
            init();
        }
        return true;
    }

    @Override
    public boolean mouseReleased(Click click) {
        for (LegacyFrame frame : frames) {
            frame.mouseReleased(click);
        }
        return super.mouseReleased(click);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY,
                                  double horizontalAmount, double verticalAmount) {
        for (LegacyFrame frame : frames) {
            if (frame instanceof LegacyModulesFrame) {
                ((LegacyModulesFrame) frame).scroll(
                        (int) verticalAmount, mouseX, mouseY);
            }
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (isBinding()) {
            for (LegacyFrame frame : frames) {
                frame.keyTyped(input);
            }
            return true;
        }
        if (input.getKeycode() == GLFW.GLFW_KEY_ESCAPE) {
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
        for (LegacyFrame frame : frames) {
            frame.charTyped(input);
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
        for (LegacyFrame frame : frames) {
            resetInputs(frame.getComponents());
        }
        LegacyDescriptionFrame.active = null;
        if (client != null) {
            client.setScreen(parent);
        }
    }

    private void resetInputs(List<LegacyComponent> components) {
        for (LegacyComponent component : components) {
            if (component instanceof LegacyKeybindComponent) {
                ((LegacyKeybindComponent) component).setBinding(false);
            } else if (component instanceof LegacyModuleComponent) {
                ((LegacyModuleComponent) component).resetInputs();
            }
        }
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }
}

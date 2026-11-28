package me.earth.earthhack.client.gui;

import me.earth.earthhack.api.cache.SettingCache;
import me.earth.earthhack.api.module.Module;
import me.earth.earthhack.api.module.util.Category;
import me.earth.earthhack.api.setting.settings.BooleanSetting;
import me.earth.earthhack.client.gui.legacy.LegacyClickGuiConfig;
import me.earth.earthhack.client.gui.legacy.LegacyComponent;
import me.earth.earthhack.client.gui.legacy.LegacyDescriptionFrame;
import me.earth.earthhack.client.gui.legacy.LegacyFrame;
import me.earth.earthhack.client.gui.legacy.LegacyKeybindComponent;
import me.earth.earthhack.client.gui.legacy.LegacyModuleComponent;
import me.earth.earthhack.client.gui.legacy.LegacyModulesFrame;
import me.earth.earthhack.client.gui.legacy.LegacyStringComponent;
import me.earth.earthhack.impl.managers.Managers;
import me.earth.earthhack.impl.managers.client.ModuleManager;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.client.commands.Commands;
import me.earth.earthhack.impl.util.render.Render2DUtil;
import me.earth.earthhack.pingbypass.modules.SyncModule;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Port of the archived {@code impl/gui/click/Click}: one frame per module
 * category with the modules expanded inline, plus the description frame.
 */
public final class ClickGuiScreen extends Screen {
    private static final float FRAME_HEIGHT = 16F;
    private static final float FRAME_WIDTH = 110F;
    private static final SettingCache<Boolean, BooleanSetting, Commands> BACK =
            Caches.getSetting(Commands.class, BooleanSetting.class,
                    "BackgroundGui", false);
    private static final Identifier BLACK_PNG =
            Identifier.of("earthhack", "textures/gui/black.png");

    private final ModuleManager moduleManager;
    private final Category[] categories;
    private final boolean pingBypass;
    private final boolean addDescriptionFrame;
    private final List<LegacyFrame> frames = new ArrayList<>();
    private final Screen parent;
    private LegacyDescriptionFrame description;
    private boolean catEars;

    public ClickGuiScreen(Screen parent) {
        this(parent, Managers.MODULES, false, true);
    }

    public ClickGuiScreen(Screen parent, ModuleManager moduleManager,
                          boolean pingBypass, boolean addDescriptionFrame) {
        this(parent, moduleManager, Category.values(),
                pingBypass, addDescriptionFrame);
    }

    public ClickGuiScreen(Screen parent, ModuleManager moduleManager,
                          Category[] categories, boolean pingBypass,
                          boolean addDescriptionFrame) {
        super(Text.literal("Earthhack ClickGUI"));
        this.parent = parent;
        this.moduleManager = moduleManager == null ? Managers.MODULES : moduleManager;
        this.categories = categories == null ? Category.values() : categories;
        this.pingBypass = pingBypass;
        this.addDescriptionFrame = addDescriptionFrame;
    }

    private void openSettings(Module module) {
        // Right-clicking a module row opens its settings panel. Resetting here
        // keeps a drag or a pending bind from surviving the screen change.
        for (LegacyFrame frame : frames) {
            frame.setDragging(false);
            resetInputs(frame.getComponents());
        }
        if (client != null) {
            client.setScreen(new SettingScreen(module, this));
        }
    }

    @Override
    protected void init() {
        catEars = LegacyClickGuiConfig.catEars();
        frames.clear();

        int x = catEars ? 14 : 2;
        int y = catEars ? 14 : 2;

        for (Category category : categories) {
            List<Module> list = moduleManager.getModulesFromCategory(category);
            if (list == null || list.isEmpty()) {
                continue;
            }
            list.sort(Comparator.comparing(Module::getName));

            LegacyModulesFrame frame = new LegacyModulesFrame(
                    category.name(), x, y, FRAME_WIDTH, FRAME_HEIGHT);
            frame.settingsOpener(this::openSettings);
            frame.modules(list);
            frames.add(frame);

            if (x + 220 >= width) {
                x = catEars ? 14 : 2;
                y += catEars ? 32 : 20;
            } else {
                x += catEars ? 132 : 112;
            }
        }

        description = null;
        if (addDescriptionFrame) {
            description = new LegacyDescriptionFrame(
                    x, y, LegacyClickGuiConfig.descriptionWidth(), FRAME_HEIGHT);
            frames.add(description);
        }

        if (pingBypass) {
            LegacyDescriptionFrame hint = new LegacyDescriptionFrame(
                    "Info", x, y + 100,
                    LegacyClickGuiConfig.descriptionWidth(), FRAME_HEIGHT);
            hint.setDescription("You are editing the modules running on the "
                    + "PingBypass server, not the ones which run here on your "
                    + "client.");
            frames.add(hint);

            LegacyModulesFrame pbFrame = new LegacyModulesFrame(
                    "PingBypass", x, y + 200, FRAME_WIDTH, FRAME_HEIGHT);
            pbFrame.settingsOpener(this::openSettings);
            pbFrame.modules(Collections.singletonList(new SyncModule()));
            frames.add(pbFrame);
        }

        // Constructors assign active; the hovered component must always write
        // into the real description frame, not the PingBypass info frame.
        LegacyDescriptionFrame.active = description;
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
            // The archived ClickGUI drew no background while in a world.
            return;
        }
        if (BACK.getValue()) {
            super.renderBackground(context, mouseX, mouseY, delta);
        } else {
            // black.png is opaque black; the old vertex colour (64,64,64) was
            // multiplied into it and therefore also rendered black.
            context.drawTexturedQuad(
                    BLACK_PNG, 0, 0, width, height, 0F, 0F, 1F, 1F);
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        if (context == null || width <= 0 || height <= 0 || frames.isEmpty()) {
            return;
        }
        // Screen.renderWithTooltip() already called renderBackground() once.
        refresh();
        if (LegacyClickGuiConfig.blur() && client != null) {
            Render2DUtil.drawBlurryRect(context, client.getWindow(),
                    0F, 0F, (float) width, (float) height,
                    LegacyClickGuiConfig.blurAmount(),
                    LegacyClickGuiConfig.blurSize());
        }
        for (LegacyFrame frame : frames) {
            frame.screenBounds(width, height);
        }

        if (LegacyDescriptionFrame.active != null) {
            LegacyDescriptionFrame.active.setDescription(null);
        }
        for (LegacyFrame frame : frames) {
            frame.drawScreen(context, textRenderer, mouseX, mouseY, delta);
        }
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (frames.isEmpty()) {
            return super.mouseClicked(click, doubled);
        }
        for (LegacyFrame frame : frames) {
            frame.mouseClicked(click);
        }
        if (LegacyClickGuiConfig.catEars() != catEars) {
            init();
        }
        // 1.21.11 skips mouseReleased entirely when mouseClicked returns true.
        // The legacy components need their release, so let it through.
        return false;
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
                        (int) Math.signum(verticalAmount), mouseX, mouseY);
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

    public boolean isListeningForInput() {
        return isBinding();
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
            if (component instanceof LegacyStringComponent
                    && ((LegacyStringComponent) component).isListening) {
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
            } else if (component instanceof LegacyStringComponent) {
                ((LegacyStringComponent) component).setListening(false);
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

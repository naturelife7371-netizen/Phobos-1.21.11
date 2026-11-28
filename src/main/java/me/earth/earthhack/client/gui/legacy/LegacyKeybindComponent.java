package me.earth.earthhack.client.gui.legacy;

import me.earth.earthhack.api.setting.settings.BindSetting;
import me.earth.earthhack.api.util.bind.Bind;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.input.KeyInput;
import org.lwjgl.glfw.GLFW;

import java.util.function.IntConsumer;

/** Port of click/component/impl/KeybindComponent. */
public final class LegacyKeybindComponent
        extends LegacySettingComponent<Bind, BindSetting> {
    private boolean binding;
    private IntConsumer keyWriter;

    public LegacyKeybindComponent(BindSetting setting, float posX,
                                  float posY, float offsetX, float offsetY,
                                  float width, float height) {
        super(setting.name(), posX, posY, offsetX, offsetY, width, height, setting);
        this.keyWriter = key -> setting.setValue(Bind.fromKey(key));
    }

    @Override
    public void drawScreen(DrawContext context, TextRenderer renderer,
                           int mouseX, int mouseY, float partialTicks) {
        super.drawScreen(context, renderer, mouseX, mouseY, partialTicks);
        boolean hovered = LegacyRender2D.mouseWithinBounds(mouseX, mouseY,
                getFinishedX() + 5, getFinishedY() + 1,
                getWidth() - 10, getHeight() - 2);
        LegacyRender2D.borderedRect(context,
                getFinishedX() + 4.5F, getFinishedY() + 1.0F,
                getFinishedX() + getWidth() - 4.5F,
                getFinishedY() + getHeight() - 0.5F,
                0.5F, hovered ? 0x66333333 : 0, 0xFF000000);
        String value = binding ? "Press a key..."
                : getLabel() + ": " + LegacyClickGuiConfig.compactBind(key());
        LegacyRender2D.text(context, renderer, value,
                getFinishedX() + 6.5F,
                getFinishedY() + getHeight() - LegacyRender2D.textHeight(renderer) - 1F,
                0xFFFFFFFF);
    }

    @Override
    public void keyTyped(KeyInput input) {
        super.keyTyped(input);
        if (!binding) {
            return;
        }
        int key = input.getKeycode();
        if (key == GLFW.GLFW_KEY_ESCAPE
                || key == GLFW.GLFW_KEY_SPACE
                || key == GLFW.GLFW_KEY_DELETE
                || key == GLFW.GLFW_KEY_BACKSPACE) {
            key = -1;
        }
        // Module.key(-1) already produces Bind.none(). Writing "none" again
        // here would bypass Setting observers and leave them out of sync.
        keyWriter.accept(key);
        binding = false;
    }

    @Override
    public void mouseClicked(Click click) {
        super.mouseClicked(click);
        boolean hovered = LegacyRender2D.mouseWithinBounds(click.x(), click.y(),
                getFinishedX() + 5, getFinishedY() + 1,
                getWidth() - 10, getHeight() - 2);
        if (hovered && click.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            binding = !binding;
        }
    }

    /** Uses Module.key(code) when supplied, so the assignment is saved on the module. */
    public void keyWriter(IntConsumer writer) {
        this.keyWriter = writer == null
                ? key -> setting.setValue(Bind.fromKey(key))
                : writer;
    }

    public BindSetting getBindSetting() { return setting; }
    public int key() { return setting.value().getKey(); }
    public boolean isBinding() { return binding; }
    public void setBinding(boolean binding) { this.binding = binding; }
}

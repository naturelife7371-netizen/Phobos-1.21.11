package me.earth.earthhack.impl.modules.client.pingbypass.guis;

import me.earth.earthhack.api.cache.SettingCache;
import me.earth.earthhack.api.setting.settings.StringSetting;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.client.pingbypass.PingBypassModule;
import me.earth.earthhack.pingbypass.input.Keyboard;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;

/**
 * Gui for configuring PingBypass Port and IP,
 * Code mostly from GuiAddServer.
 */
public class GuiAddPingBypass extends Screen
{
    private static final SettingCache<String, StringSetting, PingBypassModule> IP =
     Caches.getSetting(PingBypassModule.class, StringSetting.class, "IP", "Proxy-IP");
    private static final SettingCache<String, StringSetting, PingBypassModule> PORT =
     Caches.getSetting(PingBypassModule.class, StringSetting.class, "Port", "0");
    private static final SettingCache<String, StringSetting, PingBypassModule> PASSWORD =
     Caches.getSetting(PingBypassModule.class, StringSetting.class, "Password", "");

    private final Screen parentScreen;
    private TextFieldWidget serverPortField;
    private TextFieldWidget serverIPField;
    private GuiPasswordField passwordField;

    public GuiAddPingBypass(Screen parentScreenIn)
    {
        super(Text.literal("Edit PingBypass"));
        this.parentScreen = parentScreenIn;
    }

    @Override
    public void tick()
    {
        this.passwordField.updateCursorCounter();
    }

    @Override
    protected void init()
    {
        Keyboard.enableRepeatEvents(true);
        this.clearChildren();
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Done"),
            button -> this.actionPerformed(button, 0))
            .dimensions(this.width / 2 - 100, this.height / 4 + 96 + 18, 200, 20)
            .build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Cancel"),
            button -> this.actionPerformed(button, 1))
            .dimensions(this.width / 2 - 100, this.height / 4 + 120 + 18, 200, 20)
            .build());
        this.serverIPField = new TextFieldWidget(this.textRenderer,
            this.width / 2 - 100, 66, 200, 20, Text.literal("Proxy-IP"));
        this.addDrawableChild(this.serverIPField);
        this.serverIPField.setFocused(true);
        this.serverIPField.setText(IP.getValue());
        this.serverPortField = new TextFieldWidget(this.textRenderer,
            this.width / 2 - 100, 106, 200, 20, Text.literal("Proxy-Port"));
        this.addDrawableChild(this.serverPortField);
        this.serverPortField.setMaxLength(128);
        this.serverPortField.setText(PORT.getValue());
        this.passwordField = new GuiPasswordField(2, this.textRenderer,
            this.width / 2 - 100, 146, 200, 20);
        this.passwordField.setText(PASSWORD.getValue());
    }

    @Override
    public void removed()
    {
        Keyboard.enableRepeatEvents(false);
    }

    private void actionPerformed(ButtonWidget button, int id)
    {
        if (!button.active)
        {
            return;
        }

        if (id == 1)
        {
            this.client.setScreen(parentScreen);
        }
        else if (id == 0)
        {
            IP.computeIfPresent(s ->
                    s.setValue(this.serverIPField.getText()));
            PORT.computeIfPresent(s ->
                    s.setValue(this.serverPortField.getText()));
            PASSWORD.computeIfPresent(s ->
                    s.setValue(this.passwordField.getText()));

            this.client.setScreen(parentScreen);
        }
    }

    @Override
    public boolean keyPressed(KeyInput input)
    {
        boolean result = super.keyPressed(input);
        result |= this.serverIPField.keyPressed(input);
        result |= this.serverPortField.keyPressed(input);
        result |= this.passwordField.textboxKeyTyped('\0', input.key());

        int key = input.key();
        if (key == InputUtil.GLFW_KEY_TAB)
        {
            this.serverIPField.setFocused(!this.serverIPField.isFocused());
            this.serverPortField.setFocused(!this.serverPortField.isFocused());
            this.passwordField.setFocused(!this.passwordField.isFocused());
            return true;
        }

        if (key == InputUtil.GLFW_KEY_ENTER || key == InputUtil.GLFW_KEY_KP_ENTER)
        {
            this.actionPressed(0);
            return true;
        }

        if (key == InputUtil.GLFW_KEY_ESCAPE)
        {
            this.client.setScreen(parentScreen);
            return true;
        }

        return result;
    }

    private void actionPressed(int id)
    {
        for (var child : this.children())
        {
            if (child instanceof ButtonWidget button && button.active)
            {
                this.actionPerformed(button, id);
                return;
            }
        }
    }

    @Override
    public boolean charTyped(CharInput input)
    {
        boolean result = super.charTyped(input);
        result |= this.serverIPField.charTyped(input);
        result |= this.serverPortField.charTyped(input);
        if (input.isValidChar())
        {
            this.passwordField.writeText(input.asString());
        }
        return result;
    }

    @Override
    public boolean mouseClicked(net.minecraft.client.gui.Click click, boolean doubled)
    {
        boolean result = super.mouseClicked(click, doubled);
        result |= this.serverPortField.mouseClicked(click, doubled);
        result |= this.serverIPField.mouseClicked(click, doubled);
        result |= this.passwordField.mouseClicked((int) click.x(), (int) click.y(), click.button());
        return result;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float partialTicks)
    {
        // Screen.render() already renders the background; calling it here a
        // second time trips the one-blur-per-frame limit in 1.21.11.
        context.drawCenteredTextWithShadow(this.textRenderer, "Edit PingBypass",
                this.width / 2, 17, 16777215);
        context.drawTextWithShadow(this.textRenderer, "Proxy-IP",
                this.width / 2 - 100, 53, 10526880);
        context.drawTextWithShadow(this.textRenderer, "Proxy-Port",
                this.width / 2 - 100, 94, 10526880);
        this.serverIPField.render(context, mouseX, mouseY, partialTicks);
        this.serverPortField.render(context, mouseX, mouseY, partialTicks);
        this.passwordField.drawTextBox(context);
        super.render(context, mouseX, mouseY, partialTicks);
    }

}

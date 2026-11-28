package me.earth.earthhack.impl.commands.gui;

import me.earth.earthhack.api.cache.SettingCache;
import me.earth.earthhack.api.setting.settings.BooleanSetting;
import me.earth.earthhack.api.util.interfaces.Globals;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.client.commands.Commands;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class CommandGui extends Screen implements Globals
{
    private static final SettingCache<Boolean, BooleanSetting, Commands> BACK =
      Caches.getSetting(Commands.class, BooleanSetting.class, "BackgroundGui", false);
    private static final Identifier BLACK_PNG =
            Identifier.of("earthhack", "textures/gui/black.png");

    private final CommandChatGui chat = new CommandChatGui();
    private final Screen parent;
    private final int id;

    public CommandGui(Screen parent, int id)
    {
        super(Text.literal(""));
        this.parent = parent;
        this.id = id;
    }

    public void setText(String text)
    {
        this.chat.setText(text);
    }

    @Override
    protected void init()
    {
        this.addDrawableChild(new ExitButton(0, this.width - 24, 5));
        this.chat.init(this.width, this.height);
        this.chat.setFocused(true);
        this.chat.setText(Commands.getPrefix());
    }

    @Override
    public boolean keyPressed(KeyInput input)
    {
        if (input.getKeycode() == net.minecraft.client.util.InputUtil.GLFW_KEY_ESCAPE)
        {
            return super.keyPressed(input);
        }

        return this.chat.keyPressed(input);
    }

    @Override
    public boolean mouseScrolled(double mouseX,
                                 double mouseY,
                                 double horizontalAmount,
                                 double verticalAmount)
    {
        super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
        return this.chat.mouseScrolled(
                mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public void close()
    {
        this.chat.removed();
        super.close();
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY,
                                 float delta)
    {
        // Screen.render() calls this exactly once. Choosing the background
        // here avoids the duplicate-blur crash from drawing it in render().
        if (BACK.getValue())
        {
            super.renderBackground(context, mouseX, mouseY, delta);
        }
        else
        {
            context.drawTexturedQuad(
                    BLACK_PNG, 0, 0, this.width, this.height, 0F, 0F, 1F, 1F);
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta)
    {
        context.createNewRootLayer();
        mc.inGameHud.getChatHud().render(context,
                mc.textRenderer,
                mc.inGameHud.getTicks(),
                mouseX,
                mouseY,
                false,
                false);
        this.chat.render(context, mouseX, mouseY, delta);
        super.render(context, mouseX, mouseY, delta);
    }

    public void onExit()
    {
        if (this.parent instanceof YesNoNonPausing)
        {
            ((YesNoNonPausing) this.parent).confirmClicked(false, id);
        }
    }

}

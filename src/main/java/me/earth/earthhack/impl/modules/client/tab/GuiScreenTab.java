package me.earth.earthhack.impl.modules.client.tab;

import me.earth.earthhack.impl.commands.gui.ExitButton;
import me.earth.earthhack.impl.gui.buttons.SimpleButton;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;

public class GuiScreenTab extends Screen
{
    private final TabModule module;

    public GuiScreenTab(TabModule module)
    {
        super(Text.literal("TabGui"));
        this.module = module;
    }

    @Override
    public boolean shouldPause()
    {
        return module.pause.getValue();
    }

    @Override
    public boolean keyPressed(KeyInput input)
    {
        if (input.getKeycode() == module.getBind().getKey())
        {
            module.disable();
            return true;
        }

        return super.keyPressed(input);
    }

    @Override
    @SuppressWarnings("NullableProblems")
    protected void init()
    {
        this.clearChildren();
        this.addDrawableChild(new ExitButton(0, this.width - 24, 5)
        {
            @Override
            public void onClick(Screen parent, int id)
            {
                actionPerformed(this);
            }
        });
    }

    @Override
    public void render(DrawContext context,
                       int mouseX,
                       int mouseY,
                       float deltaTicks)
    {
        // Screen.render() renders the background itself in 1.21.11.
        super.render(context, mouseX, mouseY, deltaTicks);
    }

    protected void actionPerformed(ButtonWidget button)
    {
        if (((SimpleButton) button).id == 0)
        {
            module.disable();
        }
    }

}

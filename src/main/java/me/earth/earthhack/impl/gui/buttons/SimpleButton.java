package me.earth.earthhack.impl.gui.buttons;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.input.AbstractInput;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class SimpleButton extends ButtonWidget
{
    protected static final Identifier LOCATION =
        Identifier.of("earthhack", "textures/gui/gui_textures.png");

    /** Retained for code that still identifies buttons by their old id. */
    public final int id;

    protected final int textureX;
    protected final int textureY;
    protected final int hoveredX;
    protected final int hoveredY;

    public SimpleButton(int buttonID,
                        int xPos,
                        int yPos,
                        int textureX,
                        int textureY,
                        int hoveredX,
                        int hoveredY)
    {
        super(xPos, yPos, 20, 20, net.minecraft.text.Text.empty(), button -> { },
              ButtonWidget.DEFAULT_NARRATION_SUPPLIER);
        this.id = buttonID;
        this.textureX = textureX;
        this.textureY = textureY;
        this.hoveredX = hoveredX;
        this.hoveredY = hoveredY;
    }

    public void onClick(Screen parent, int id)
    {
        /* Can be implemented by the button. */
    }

    @Override
    public void onPress(AbstractInput input)
    {
        this.onClick(MinecraftClient.getInstance().currentScreen, this.id);
    }

    @SuppressWarnings("NullableProblems")
    public void drawButton(DrawContext context,
                           int mouseX,
                           int mouseY,
                           float partialTicks)
    {
        if (this.visible)
        {
            this.hovered = mouseX >= this.getX()
                    && mouseY >= this.getY()
                    && mouseX < this.getX() + this.getWidth()
                    && mouseY < this.getY() + this.getHeight();

            context.drawTexture(RenderPipelines.GUI_TEXTURED,
                    LOCATION,
                    this.getX(),
                    this.getY(),
                    this.hovered ? hoveredX : textureX,
                    this.hovered ? hoveredY : textureY,
                    this.getWidth(),
                    this.getHeight(),
                    this.getWidth(),
                    this.getHeight(),
                    256,
                    256,
                    0xFFFFFFFF);
        }
    }

    @Override
    protected void drawIcon(DrawContext context,
                            int mouseX,
                            int mouseY,
                            float deltaTicks)
    {
        this.drawButton(context, mouseX, mouseY, deltaTicks);
    }
}

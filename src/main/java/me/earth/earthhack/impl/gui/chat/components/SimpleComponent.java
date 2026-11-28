package me.earth.earthhack.impl.gui.chat.components;

import me.earth.earthhack.impl.gui.chat.AbstractTextComponent;
import net.minecraft.text.Text;

/**
 * Simple Implementation of {@link AbstractTextComponent}.
 */
public class SimpleComponent extends AbstractTextComponent
{
    private final String text;

    public SimpleComponent(String initial)
    {
        super(initial);
        this.text = initial;
    }

    @Override
    public String getText()
    {
        return text;
    }

    @Override
    public String getUnformattedComponentText()
    {
        return text;
    }

    @Override
    public Text createCopy()
    {
        SimpleComponent copy = new SimpleComponent(this.text);
        copy.setStyle(this.getStyle());

        for (Text sibling : this.getSiblings())
        {
            copy.appendSibling(sibling.copy());
        }

        return copy;
    }

}

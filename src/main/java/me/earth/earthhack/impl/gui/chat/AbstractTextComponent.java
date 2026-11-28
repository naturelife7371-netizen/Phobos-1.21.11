package me.earth.earthhack.impl.gui.chat;

import net.minecraft.text.MutableText;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.TextContent;

import java.util.List;

//TODO: For all Components use setInsertion in Style!
//TODO: cool and all but actually not, especially wrapping is shit

/**
 * A Custom TextComponent.
 * <p></p>
 * <p>Important Note:
 * <p>The Parent Component should always be an AbstractComponent!
 * Using a {@link Text} for example and appending
 * AbstractComponents won't work properly. (TODO: fix)
 * For now you can use {@link AbstractTextComponent#EMPTY} for convenience.
 */
@SuppressWarnings("NullableProblems")
public abstract class AbstractTextComponent implements Text
{
    public static final AbstractTextComponent EMPTY = new AbstractTextComponent("")
    {
        @Override
        public String getText()
        {
            return "";
        }

        @Override
        public String getUnformattedComponentText()
        {
            return "";
        }

        @Override
        public Text createCopy()
        {
            return EMPTY;
        }
    };

    private boolean wrap;
    private final MutableText delegate;

    public AbstractTextComponent(String initial)
    {
        this.delegate = Text.literal(initial);
    }

    /**
     * Note that the wrapping on AbstractComponents is different,
     * (and a bit wonky) to preserve the integrity of all siblings
     * and components. So rather try not to wrap these.
     *
     * @param wrap returned by {@link AbstractTextComponent#isWrapping()}
     */
    public AbstractTextComponent setWrap(boolean wrap)
    {
        this.wrap = wrap;
        return this;
    }

    /**
     * @return <tt>false</tt> if this component can go
     *          outside the limits of chat.
     */
    public boolean isWrapping()
    {
        return this.wrap;
    }

    public abstract String getText();

    @Override
    public String getString()
    {
        return this.getText();
    }

    @Override
    public String getLiteralString()
    {
        return this.getText();
    }

    public abstract String getUnformattedComponentText();

    public abstract Text createCopy();

    @Override
    public Style getStyle()
    {
        return delegate.getStyle();
    }

    @Override
    public TextContent getContent()
    {
        return delegate.getContent();
    }

    @Override
    public List<Text> getSiblings()
    {
        return delegate.getSiblings();
    }

    @Override
    public OrderedText asOrderedText()
    {
        MutableText text = Text.literal(getText()).setStyle(getStyle());
        for (Text sibling : delegate.getSiblings())
        {
            text.append(sibling);
        }

        return text.asOrderedText();
    }

    public AbstractTextComponent append(Text sibling)
    {
        delegate.append(sibling);
        return this;
    }

    public AbstractTextComponent append(String sibling)
    {
        delegate.append(sibling);
        return this;
    }

    public AbstractTextComponent appendSibling(Text sibling)
    {
        delegate.append(sibling);
        return this;
    }

    public AbstractTextComponent setStyle(Style style)
    {
        delegate.setStyle(style);
        return this;
    }

    @Override
    public boolean equals(Object o)
    {
        if (this == o)
        {
            return true;
        }
        else if (!(o instanceof AbstractTextComponent))
        {
            return false;
        }
        else
        {
            return this.getText().equals(((AbstractTextComponent) o).getText());
        }
    }

    @Override
    public int hashCode()
    {
        return getText().hashCode();
    }

    @Override
    public String toString()
    {
        return "CustomComponent{text='"
                + this.getText()
                + '\''
                + ", siblings="
                + this.getSiblings()
                + ", style="
                + this.getStyle()
                + '}';
    }

}

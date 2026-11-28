package me.earth.earthhack.impl.gui.chat.components;

import me.earth.earthhack.impl.gui.chat.AbstractTextComponent;
import net.minecraft.text.Text;

import java.util.function.Supplier;

/**
 * An AbstractComponent that returns the
 * Text Supplied by the given {@link Supplier}.
 */
public class SuppliedComponent extends AbstractTextComponent
{
    /** The Supplier for this components text. */
    protected final Supplier<String> supplier;

    /**
     * Constructs a SuppliedComponent. The formatting of the component is
     * derived from {@link SuppliedComponent#getText()} in
     * {@link AbstractTextComponent#asOrderedText()}, which replaces the old
     * formatting hooks.
     *
     * @param supplier the supplier supplying what is returned by
     *                 {@link SuppliedComponent#getText()}.
     */
    public SuppliedComponent(Supplier<String> supplier)
    {
        super(supplier.get());
        this.supplier = supplier;
    }

    @Override
    public String getText()
    {
        return supplier.get();
    }

    @Override
    public String getUnformattedComponentText()
    {
        return supplier.get();
    }

    @Override
    public Text createCopy()
    {
        SuppliedComponent copy = new SuppliedComponent(supplier);
        copy.setStyle(this.getStyle());

        for (Text component : this.getSiblings())
        {
            copy.appendSibling(component.copy());
        }

        return copy;
    }

}

package me.earth.earthhack.impl.core.util;

import me.earth.earthhack.impl.core.ducks.util.ITextComponentBase;
import net.minecraft.text.Text;

import java.util.function.Supplier;

/**
 * An implementation of {@link Supplier<String>} for
 * {@link ITextComponentBase},
 * that formats the given TextComponent with nothing
 * but the UnformattedComponentTexts of the component.
 */
public class SimpleTextFormatHook implements Supplier<String>
{
    private final Text base;

    /**
     * @param base the base to format.
     */
    public SimpleTextFormatHook(Text base)
    {
        this.base = base;
    }

    @Override
    public String get()
    {
        StringBuilder sb = new StringBuilder();

        // Legacy TextComponentBase iterated over itself and then its direct
        // siblings, appending each component's own unformatted text. Text is
        // no longer Iterable and getString() includes siblings, so copy each
        // component's content without its siblings before converting it.
        sb.append(base.copyContentOnly().getString());
        for (Text component : base.getSiblings())
        {
            sb.append(component.copyContentOnly().getString());
        }

        return sb.toString();
    }

}

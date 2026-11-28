package me.earth.earthhack.impl.core.ducks.util;

import net.minecraft.text.Text;

import java.util.function.Supplier;

/**
 * A duck interface for {@link Text}.
 *
 * Allows overriding the legacy formatted/unformatted text hooks on a
 * {@link Text} instance.
 */
public interface ITextComponentBase
{
    /**
     * @param hook overrides the legacy formatted-text hook.
     */
    void setFormattingHook(Supplier<String> hook);

    /**
     * @param hook overrides the legacy unformatted-text hook.
     */
    void setUnFormattedHook(Supplier<String> hook);

    Text copyNoSiblings();



}

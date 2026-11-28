package me.earth.earthhack.impl.commands.gui;

import net.minecraft.client.gui.screen.ConfirmScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/**
 * {@link ConfirmScreen}, but {@link Screen#shouldPause()} returns
 * <tt>false</tt>.
 */
@SuppressWarnings("unused")
public class YesNoNonPausing extends ConfirmScreen
{
    /**
     * Modern replacement for {@code GuiYesNoCallback#confirmClicked}.
     * The button id is retained so all original call sites keep their
     * {@code (result, id) -> ...} callbacks.
     */
    @FunctionalInterface
    public interface Callback
    {
        void accept(boolean result, int id);
    }

    /**
     *  Calls super constructor
     *  {@link ConfirmScreen#ConfirmScreen(it.unimi.dsi.fastutil.booleans.BooleanConsumer, Text, Text)}.
     */
    public YesNoNonPausing(Callback parentScreenIn,
                           String messageLine1In,
                           String messageLine2In,
                           int parentButtonClickedIdIn)
    {
        super(result -> parentScreenIn.accept(result, parentButtonClickedIdIn),
                Text.literal(messageLine1In),
                Text.literal(messageLine2In));
    }

    /**
     *  Calls super constructor
     *  {@link ConfirmScreen#ConfirmScreen(it.unimi.dsi.fastutil.booleans.BooleanConsumer, Text, Text, Text, Text)}.
     */
    public YesNoNonPausing(Callback parentScreenIn,
                           String messageLine1In,
                           String messageLine2In,
                           String confirmButtonTextIn,
                           String cancelButtonTextIn,
                           int parentButtonClickedIdIn)
    {
        super(result -> parentScreenIn.accept(result, parentButtonClickedIdIn),
                Text.literal(messageLine1In),
                Text.literal(messageLine2In),
                Text.literal(confirmButtonTextIn),
                Text.literal(cancelButtonTextIn));
    }

    /**
     * Kept for the old {@code GuiYesNoCallback.confirmClicked} flow used by
     * {@link CommandGui}.
     */
    public void confirmClicked(boolean result, int buttonId)
    {
        this.callback.accept(result);
    }

    @Override
    public boolean shouldPause()
    {
        return false;
    }

}

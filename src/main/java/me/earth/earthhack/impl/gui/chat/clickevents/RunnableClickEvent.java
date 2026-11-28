package me.earth.earthhack.impl.gui.chat.clickevents;

import me.earth.earthhack.impl.core.ducks.util.IClickEvent;
import net.minecraft.text.ClickEvent;

/**
 * Implementation of ClickEvent, that makes use of
 * {@link IClickEvent#getRunnable()} to make the {@link net.minecraft.text.Style}
 * this is added to run the given Runnable when clicked.
 */
public class RunnableClickEvent extends SmartClickEvent
{
    /**
     * Calls the SuperConstructor for {@link Action#RUN_COMMAND}, and
     * "$runnable$", then stores the given Runnable so it can be
     * returned by {@link IClickEvent#getRunnable()}.
     *
     * @param runnable the runnable.
     */
    public RunnableClickEvent(Runnable runnable)
    {
        super(ClickEvent.Action.RUN_COMMAND);
        setRunnable(runnable);
    }

    @Override
    public String getValue()
    {
        return "$runnable$";
    }

}

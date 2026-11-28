package me.earth.earthhack.impl.gui.chat.clickevents;

import me.earth.earthhack.impl.core.ducks.util.IClickEvent;
import net.minecraft.text.ClickEvent;

/**
 * A {@link ClickEvent}, that can return a different
 * values.
 */
public abstract class SmartClickEvent implements ClickEvent, IClickEvent
{
    private final Action action;
    private Runnable runnable;

    /**
     * Calls the SuperConstructor for the given action
     * and "$smart_click_value$".
     *
     * @param theAction the action.
     */
    public SmartClickEvent(Action theAction)
    {
        this.action = theAction;
    }

    @Override
    public Action getAction()
    {
        return action;
    }

    /**
     * The value that is used for the event.
     *
     * @return the value.
     */
    public abstract String getValue();

    @Override
    public void setRunnable(Runnable runnable)
    {
        this.runnable = runnable;
    }

    @Override
    public Runnable getRunnable()
    {
        return runnable;
    }

    @Override
    public boolean equals(Object o)
    {
        if (o instanceof SmartClickEvent)
        {
            SmartClickEvent other = (SmartClickEvent) o;
            return action == other.getAction()
                    && getValue().equals(other.getValue());
        }

        return false;
    }

    @Override
    public int hashCode()
    {
        return action.hashCode() + getValue().hashCode() + 1;
    }

}

package me.earth.earthhack.impl.gui.chat.clickevents;

import me.earth.earthhack.impl.core.ducks.util.IClickEvent;
import net.minecraft.text.ClickEvent;

import java.util.function.Supplier;

public class SuppliedRunnableClickEvent extends SmartClickEvent
        implements IClickEvent
{
    private final Supplier<Runnable> supplier;

    public SuppliedRunnableClickEvent(Supplier<Runnable> supplier)
    {
        super(ClickEvent.Action.RUN_COMMAND);
        this.supplier = supplier;
    }

    @Override
    public String getValue()
    {
        return "$runnable-supplied$";
    }

    @Override
    public void setRunnable(Runnable runnable) { }

    @Override
    public Runnable getRunnable()
    {
        return supplier.get();
    }

}

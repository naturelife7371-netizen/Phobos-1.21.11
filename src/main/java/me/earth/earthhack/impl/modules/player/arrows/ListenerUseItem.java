package me.earth.earthhack.impl.modules.player.arrows;

import me.earth.earthhack.impl.event.events.misc.RightClickItemEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import net.minecraft.item.BowItem;

final class ListenerUseItem extends ModuleListener<Arrows, RightClickItemEvent>
{
    public ListenerUseItem(Arrows module)
    {
        super(module, RightClickItemEvent.class);
    }

    @Override
    public void invoke(RightClickItemEvent event)
    {
        if (mc.player.getStackInHand(event.getHand()).getItem() instanceof BowItem
            && module.cancelTime.getValue() != 0
            && !module.timer.passed(module.cancelTime.getValue())
            && !(module.preCycle.getValue()
                && !module.fastCancel.getValue()
                && module.fast))
        {
            event.setCancelled(true);
        }
    }

}

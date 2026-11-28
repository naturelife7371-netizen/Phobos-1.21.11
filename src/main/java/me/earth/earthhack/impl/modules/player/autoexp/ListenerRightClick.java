package me.earth.earthhack.impl.modules.player.autoexp;

import me.earth.earthhack.impl.event.events.keyboard.ClickRightEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.util.minecraft.InventoryUtil;
import me.earth.earthhack.impl.util.thread.Locks;

final class ListenerRightClick extends ModuleListener<AutoExp, ClickRightEvent>
{
    public ListenerRightClick(AutoExp module)
    {
        super(module, ClickRightEvent.class);
    }

    @Override
    public void invoke(ClickRightEvent event)
    {
        if (mc.player == null
                || mc.world == null
                || event.isCancelled()
                || !InventoryUtil.validScreen()
                || mc.player.isUsingItem())
        {
            return;
        }

        int slot = module.findBottle();
        if (slot == -1)
        {
            // No bottles left: give the hand its original item back.
            module.restore();
            return;
        }

        // Replace the vanilla right click so only the bottle is used.
        event.setCancelled(true);
        Locks.acquire(Locks.PLACE_SWITCH_LOCK, () -> module.use(slot));
    }

}

package me.earth.earthhack.impl.modules.combat.aimbot;

import me.earth.earthhack.impl.event.events.misc.GameLoopEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import net.minecraft.item.BowItem;

final class ListenerGameLoop extends ModuleListener<AimBot, GameLoopEvent>
{
    public ListenerGameLoop(AimBot module)
    {
        super(module, GameLoopEvent.class);
    }

    @Override
    public void invoke(GameLoopEvent event)
    {
        if (module.target != null
            && !module.silent.getValue()
            && mc.player.getActiveItem().getItem() instanceof BowItem)
        {
            mc.player.setYaw(module.yaw);
            mc.player.setPitch(module.pitch);
        }
    }

}

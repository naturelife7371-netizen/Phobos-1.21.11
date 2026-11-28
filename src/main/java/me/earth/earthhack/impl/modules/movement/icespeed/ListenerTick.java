package me.earth.earthhack.impl.modules.movement.icespeed;

import me.earth.earthhack.impl.event.events.misc.TickEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import net.minecraft.block.Blocks;

final class ListenerTick extends ModuleListener<IceSpeed, TickEvent>
{
    public ListenerTick(IceSpeed module)
    {
        super(module, TickEvent.class);
    }

    @Override
    @SuppressWarnings("deprecation")
    public void invoke(TickEvent event)
    {
        IceSpeed.setSlipperiness(Blocks.ICE,         module.speed.getValue());
        IceSpeed.setSlipperiness(Blocks.PACKED_ICE,  module.speed.getValue());
        IceSpeed.setSlipperiness(Blocks.FROSTED_ICE, module.speed.getValue());
    }

}

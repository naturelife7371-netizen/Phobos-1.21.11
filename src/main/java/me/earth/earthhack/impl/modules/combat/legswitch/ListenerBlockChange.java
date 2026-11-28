package me.earth.earthhack.impl.modules.combat.legswitch;

import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.managers.Managers;
import me.earth.earthhack.impl.modules.combat.autocrystal.modes.ACRotate;
import me.earth.earthhack.impl.modules.combat.legswitch.modes.LegAutoSwitch;
import me.earth.earthhack.impl.util.minecraft.InventoryUtil;
import net.minecraft.item.Items;
import net.minecraft.network.packet.s2c.play.BlockUpdateS2CPacket;

final class ListenerBlockChange extends
        ModuleListener<LegSwitch, PacketEvent.Receive<BlockUpdateS2CPacket>>
{
    public ListenerBlockChange(LegSwitch module)
    {
        super(module, PacketEvent.Receive.class, BlockUpdateS2CPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Receive<BlockUpdateS2CPacket> event)
    {
        BlockUpdateS2CPacket p = event.getPacket();
        if (module.breakBlock.getValue()
                && (InventoryUtil.isHolding(Items.END_CRYSTAL)
                    || module.autoSwitch.getValue() != LegAutoSwitch.None)
                && (module.rotate.getValue() == ACRotate.None
                    || module.rotate.getValue() == ACRotate.Break)
                && module.isValid(p.getPos(),
                                  p.getState(),
                                  Managers.ENTITIES.getPlayers()))
        {
            event.addPostEvent(module::startCalculation);
        }
    }

}

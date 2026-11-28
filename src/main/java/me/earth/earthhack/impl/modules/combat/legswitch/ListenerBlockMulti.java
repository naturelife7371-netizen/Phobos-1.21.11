package me.earth.earthhack.impl.modules.combat.legswitch;

import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.managers.Managers;
import me.earth.earthhack.impl.modules.combat.autocrystal.modes.ACRotate;
import me.earth.earthhack.impl.modules.combat.legswitch.modes.LegAutoSwitch;
import me.earth.earthhack.impl.util.minecraft.InventoryUtil;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.network.packet.s2c.play.ChunkDeltaUpdateS2CPacket;

import java.util.List;

final class ListenerBlockMulti extends
        ModuleListener<LegSwitch, PacketEvent.Receive<ChunkDeltaUpdateS2CPacket>>
{
    public ListenerBlockMulti(LegSwitch module)
    {
        super(module, PacketEvent.Receive.class, ChunkDeltaUpdateS2CPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Receive<ChunkDeltaUpdateS2CPacket> event)
    {
        ChunkDeltaUpdateS2CPacket p = event.getPacket();
        if (module.breakBlock.getValue()
                && (InventoryUtil.isHolding(Items.END_CRYSTAL)
                    || module.autoSwitch.getValue() != LegAutoSwitch.None)
                && (module.rotate.getValue() == ACRotate.None
                    || module.rotate.getValue() == ACRotate.Break))
        {
            List<PlayerEntity> players = Managers.ENTITIES.getPlayers();
            boolean[] scheduled = { false };
            p.visitUpdates((pos, state) ->
            {
                if (!scheduled[0] && module.isValid(pos, state, players))
                {
                    event.addPostEvent(module::startCalculation);
                    scheduled[0] = true;
                }
            });
        }
    }

}

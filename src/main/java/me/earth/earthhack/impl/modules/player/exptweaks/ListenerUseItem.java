package me.earth.earthhack.impl.modules.player.exptweaks;

import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.util.math.rotation.RotationUtil;
import me.earth.earthhack.impl.util.network.NetworkUtil;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;

final class ListenerUseItem extends
        ModuleListener<ExpTweaks, PacketEvent.Send<PlayerInteractItemC2SPacket>>
{
    private boolean sending = false;

    public ListenerUseItem(ExpTweaks module)
    {
        super(module, PacketEvent.Send.class, PlayerInteractItemC2SPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Send<PlayerInteractItemC2SPacket> event)
    {
        PlayerInteractItemC2SPacket p = event.getPacket();
        if (sending
                || event.isCancelled()
                || mc.player.getStackInHand(p.getHand())
                            .getItem() != Items.EXPERIENCE_BOTTLE)
        {
            return;
        }

        if (module.simpleWasteStop.getValue() && module.isSimpleWasting()
                || module.wasteStop.getValue() && module.isWasting())
        {
            event.setCancelled(true);
            module.justCancelled = true;
            return;
        }

        int packets = module.isMiddleClick ? module.mcePackets.getValue()
                                           : module.expPackets.getValue();
        if (packets != 0
                && (module.packetsInLoot.getValue()
                    || mc.world
                         .getEntitiesByClass(ItemEntity.class,
                                                RotationUtil.getRotationPlayer().getBoundingBox(),
                                                o -> true)
                         .isEmpty()))
        {
            for (int i = 0; i < packets; i++)
            {
                sending = true; // This isn't really threadsafe...
                NetworkUtil.send(new PlayerInteractItemC2SPacket(p.getHand(), p.getSequence(), p.getYaw(), p.getPitch()));
                sending = false;
            }
        }
    }

}

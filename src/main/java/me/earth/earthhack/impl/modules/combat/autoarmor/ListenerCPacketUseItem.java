package me.earth.earthhack.impl.modules.combat.autoarmor;

import me.earth.earthhack.api.util.interfaces.Globals;
import me.earth.earthhack.impl.event.listeners.SendListener;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.util.Hand;

final class ListenerCPacketUseItem extends SendListener<PlayerInteractItemC2SPacket> implements Globals
{
    public ListenerCPacketUseItem(AutoArmor module)
    {
        super(PlayerInteractItemC2SPacket.class, 1000, p ->
        {
            ClientPlayerEntity player = mc.player;
            if (player != null
                    && (player.getStackInHand(p.getPacket().getHand()).getItem() == Items.EXPERIENCE_BOTTLE
                        // TODO: thought this might be necessary because silent switch but is it really?
                        || p.getPacket().getHand() == Hand.MAIN_HAND
                            && player.getInventory().getStack(player.getInventory().getSelectedSlot()).getItem()
                                == Items.EXPERIENCE_BOTTLE)
                    && module.isBlockingMending())
            {
                p.setCancelled(true);
            }
        });
    }

}

package me.earth.earthhack.impl.modules.movement.noslowdown;

import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.util.network.NetworkUtil;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.BowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.PotionItem;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.util.Hand;

final class ListenerTryUseItem
        extends ModuleListener<NoSlowDown, PacketEvent.Post<PlayerInteractItemC2SPacket>>
{
    public ListenerTryUseItem(NoSlowDown module)
    {
        super(module, PacketEvent.Post.class, PlayerInteractItemC2SPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Post<PlayerInteractItemC2SPacket> event)
    {
        ItemStack stack = mc.player.getStackInHand(Hand.MAIN_HAND);
        if (module.superStrict.getValue() &&
                (stack.contains(DataComponentTypes.FOOD)
                        || stack.getItem() instanceof BowItem
                        || stack.getItem() instanceof PotionItem))
        {
            // int slot = mc.player.getInventory().getSelectedSlot();
            // InventoryUtil.switchTo(mc.player.getInventory().getSelectedSlot() + 1);
            // InventoryUtil.switchTo(slot);
            NetworkUtil.send(new UpdateSelectedSlotC2SPacket(mc.player.getInventory().getSelectedSlot()));
            // NetworkUtil.send(new PlayerActionC2SPacket(PlayerActionC2SPacket.Action.DROP_ITEM, BlockPos.ORIGIN, Direction.DOWN)); // ????????
        }
    }

}

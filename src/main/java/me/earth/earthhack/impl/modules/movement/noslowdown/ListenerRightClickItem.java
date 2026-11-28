package me.earth.earthhack.impl.modules.movement.noslowdown;

import net.minecraft.util.PlayerInput;

import me.earth.earthhack.impl.event.events.misc.RightClickItemEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.managers.Managers;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.BowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.PotionItem;

// TODO: ??????????????????????????????????????????????????????????????????????
final class ListenerRightClickItem extends
        ModuleListener<NoSlowDown, RightClickItemEvent>
{
    public ListenerRightClickItem(NoSlowDown module)
    {
        super(module, RightClickItemEvent.class);
    }

    @Override
    public void invoke(RightClickItemEvent event)
    {
        ItemStack stack = mc.player.getStackInHand(event.getHand());
        if (module.sneakPacket.getValue() &&
                (stack.contains(DataComponentTypes.FOOD)
                    || stack.getItem() instanceof BowItem
                    || stack.getItem() instanceof PotionItem))
        {
            if (!Managers.ACTION.isSneaking())
            {
                /*mc.player.networkHandler.sendPacket(
                    new PlayerInputC2SPacket(
                                PlayerInput.DEFAULT));*/
            }
        }
    }

}

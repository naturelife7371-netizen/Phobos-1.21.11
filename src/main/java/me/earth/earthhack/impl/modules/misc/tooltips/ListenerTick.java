package me.earth.earthhack.impl.modules.misc.tooltips;

import me.earth.earthhack.impl.core.ducks.gui.IGuiContainer;
import me.earth.earthhack.impl.event.events.misc.TickEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.modules.misc.tooltips.util.TimeStack;
import me.earth.earthhack.impl.util.minecraft.KeyBoardUtil;
import me.earth.earthhack.impl.util.minecraft.PlayerUtil;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.Slot;

final class ListenerTick extends ModuleListener<ToolTips, TickEvent>
{
    public ListenerTick(ToolTips module)
    {
        super(module, TickEvent.class);
    }

    @Override
    public void invoke(TickEvent event)
    {
        if (event.isSafe())
        {
            if (mc.currentScreen instanceof IGuiContainer
                    && KeyBoardUtil.isKeyDown(module.peekBind))
            {
                Slot slot = ((IGuiContainer) mc.currentScreen)
                                               .getHoveredSlot();
                if (slot != null)
                {
                    ItemStack stack = slot.getStack();
                    if (stack.getItem() instanceof BlockItem
                    && ((BlockItem) stack.getItem()).getBlock() instanceof ShulkerBoxBlock)
                    {
                        module.displayInventory(stack, null);
                    }
                }
            }

            if (module.shulkerSpy.getValue())
            {
                for (PlayerEntity player : mc.world.getPlayers())
                {
                    if (player != null && player.getMainHandStack().getItem()
                            instanceof BlockItem
                    && ((BlockItem) player.getMainHandStack().getItem())
                            .getBlock() instanceof ShulkerBoxBlock)
                    {
                        if (!PlayerUtil.isFakePlayer(player)
                                && (module.own.getValue()
                                || !mc.player.equals(player)))
                        {
                            ItemStack stack = player.getMainHandStack();
                            module.spiedPlayers
                                    .put(player.getName().getString()
                                                    .toLowerCase(),
                                            new TimeStack(stack,
                                                    System.nanoTime()));
                        }
                    }
                }
            }
        }
    }

}

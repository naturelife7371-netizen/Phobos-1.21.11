package me.earth.earthhack.impl.modules.misc.autoregear;

import me.earth.earthhack.api.setting.Setting;
import me.earth.earthhack.impl.event.events.misc.TickEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.util.minecraft.InventoryUtil;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.ingame.ShulkerBoxScreen;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ContainerComponent;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.collection.DefaultedList;

// TODO: make code not shit
final class ListenerTick
        extends ModuleListener<AutoRegear, TickEvent>
{
    public ListenerTick(AutoRegear module)
    {
        super(module, TickEvent.class);
    }

    @Override
    public void invoke(TickEvent event)
    {
        if (mc.currentScreen instanceof ShulkerBoxScreen)
        {
            for (int i = 0; i < 36; i++)
            {
                if (module.delayTimer.passed(module.delay.getValue()))
                {
                    Setting<?> setting = module.getSettingFromSlot(i);
                    if (setting == null) continue;
                    int itemId = Integer.parseInt(setting.getName().split(":")[1]);
                    if (itemId == 0) continue;
                    Item item = Registries.ITEM.get(itemId);
                    int shulkerSlot = InventoryUtil.findItem(item, ((ShulkerBoxScreen) mc.currentScreen).getScreenHandler());
                    ItemStack stackInSlot = ((HandledScreen) mc.currentScreen).getScreenHandler().getStacks().get(i + 27);
                    if (stackInSlot.getMaxCount() == 1
                            || stackInSlot.getMaxCount() == stackInSlot.getCount()
                            || stackInSlot.getItem() != item && stackInSlot.getItem() != Items.AIR
                            || shulkerSlot == -1
                            || shulkerSlot > 26) continue;
                    mc.interactionManager.clickSlot(((HandledScreen) mc.currentScreen).getScreenHandler().syncId, shulkerSlot, 0, SlotActionType.PICKUP, mc.player);
                    mc.interactionManager.clickSlot(((HandledScreen) mc.currentScreen).getScreenHandler().syncId, i + 27, 0, SlotActionType.PICKUP, mc.player);
                    mc.interactionManager.clickSlot(((HandledScreen) mc.currentScreen).getScreenHandler().syncId, shulkerSlot, 0, SlotActionType.PICKUP, mc.player);
                    module.delayTimer.reset();
                }
            }
        }
        else if (mc.currentScreen instanceof GenericContainerScreen
                && module.shouldRegear
                && module.grabShulker.getValue()
                && !module.hasKit())
        {
            int slot = -1;
            // TODO: improve method of finding kits in chests
            for (int i = 0; i < 28; i++)
            {
                boolean foundExp = false;
                boolean foundCrystals = false;
                boolean foundGapples = false;
                ItemStack stack = ((HandledScreen) mc.currentScreen)
                        .getScreenHandler().getStacks().get(i);
                if (stack.getItem() instanceof BlockItem
                        && ((BlockItem) stack.getItem()).getBlock()
                                instanceof ShulkerBoxBlock)
                {
                    ContainerComponent component =
                            stack.get(DataComponentTypes.CONTAINER);
                    if (component != null)
                    {
                        DefaultedList<ItemStack> nonNullList =
                                DefaultedList.ofSize(27, ItemStack.EMPTY);
                        component.copyTo(nonNullList);
                        for (ItemStack stack1 : nonNullList)
                        {
                            if (stack1.getItem() == Items.GOLDEN_APPLE)
                            {
                                foundGapples = true;
                            }
                            else if (stack1.getItem() == Items.EXPERIENCE_BOTTLE)
                            {
                                foundExp = true;
                            }
                            else if (stack1.getItem() == Items.END_CRYSTAL)
                            {
                                foundCrystals = true;
                            }
                        }
                        if (foundExp && foundGapples && foundCrystals)
                        {
                            slot = i;
                        }
                        else if (!module.hasKit()
                                && module.getShulkerBox() == null)
                        {
                            module.shouldRegear = false;
                            mc.player.closeScreen();
                            return;
                        }
                    }
                }
            }

            if (slot != -1)
            {
                int emptySlot = InventoryUtil.findInInventory(stack -> stack.isEmpty() || stack.getItem() == Items.AIR, false);
                if (emptySlot != -1)
                {
                    mc.interactionManager.clickSlot(((HandledScreen) mc.currentScreen).getScreenHandler().syncId, slot, 0, SlotActionType.QUICK_MOVE, mc.player);
                }
            }
            mc.player.closeScreen();
        }
    }
}

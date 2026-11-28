package me.earth.earthhack.impl.modules.misc.autocraft;

import me.earth.earthhack.impl.event.events.misc.TickEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.util.minecraft.InventoryUtil;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.ingame.CraftingScreen;
import net.minecraft.block.Blocks;
import net.minecraft.screen.slot.SlotActionType;

final class ListenerTick
        extends ModuleListener<AutoCraft, TickEvent>
{
    public ListenerTick(AutoCraft module)
    {
        super(module, TickEvent.class);
    }

    @Override
    public void invoke(TickEvent event)
    {
        if (module.currentTask != null) {
            System.out.println("current task:" + module.currentTask.getRecipe());
        }
        if (module.lastTask != null) {
            System.out.println("last task:" + module.lastTask.getRecipe());
        }
        if (module.delayTimer
                .passed(module.delay.getValue())
                && module.currentTask == null)
        {
            module.currentTask = module.dequeue();
        }

        if (module.currentTask != null
                && module.currentTask.isInTable()
                && !(mc.currentScreen instanceof CraftingScreen))
        {
            if (module.getCraftingTable() == null
                    && InventoryUtil.findBlock(Blocks.CRAFTING_TABLE, false) == -1
                    && module.craftTable.getValue())
            {
                module.lastTask = module.currentTask;
                module.currentTask = new AutoCraft.CraftTask("crafting_table", 1);
            }
            module.shouldTable = true;
            return;
        }

        if (module.lastTask != null
                && InventoryUtil.findBlock(Blocks.CRAFTING_TABLE, false) != -1)
        {
            module.currentTask = module.lastTask;
            module.lastTask = null;
        }

        if (module.clickDelay.getValue() != 0)
        {
            if (module.clickDelayTimer
                    .passed(module.clickDelay.getValue())
                    && module.currentTask != null
                    && (!module.currentTask.isInTable() || mc.currentScreen instanceof CraftingScreen))
            {
                module.currentTask.updateSlots();
                int windowId = 0;
                if (module.currentTask.isInTable()) {
                    assert mc.currentScreen != null;
                    windowId = ((HandledScreen<?>) mc.currentScreen)
                            .getScreenHandler().syncId;
                }
                if (module.currentTask.step < module.currentTask.getSlotToSlotMap().size())
                {
                    AutoCraft.SlotEntry entry = module.currentTask.getSlotToSlotMap().get(module.currentTask.getStep());
                    System.out.println("inventory slot:" + entry.getInventorySlot());
                    System.out.println("gui slot:" + entry.getSlot());
                    mc.interactionManager.clickSlot(windowId, entry.getInventorySlot(), 0, SlotActionType.PICKUP, mc.player);
                    for (int i = 0; i < module.currentTask.runs; i++) {
                        mc.interactionManager.clickSlot(windowId, entry.getSlot(), 1, SlotActionType.PICKUP, mc.player);
                    }
                    mc.interactionManager.clickSlot(windowId, entry.getInventorySlot(), 0, SlotActionType.PICKUP, mc.player);
                    module.currentTask.step++;
                }
                else if (module.currentTask.step == module.currentTask.getSlotToSlotMap().size())
                {
                    mc.interactionManager.clickSlot(windowId, 0, 0, SlotActionType.QUICK_MOVE, mc.player);
                    module.currentTask = null;
                    module.delayTimer.reset();
                    if (mc.currentScreen instanceof CraftingScreen) mc.setScreen(null);
                }
            }
        }
    }
}

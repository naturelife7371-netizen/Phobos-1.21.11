package me.earth.earthhack.impl.modules.player.autoexp;

import me.earth.earthhack.api.module.Module;
import me.earth.earthhack.api.module.util.Category;
import me.earth.earthhack.api.setting.Setting;
import me.earth.earthhack.api.setting.settings.BooleanSetting;
import me.earth.earthhack.impl.util.client.SimpleData;
import me.earth.earthhack.impl.util.minecraft.InventoryUtil;
import me.earth.earthhack.impl.util.thread.Locks;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Hand;

public class AutoExp extends Module
{
    protected final Setting<Boolean> silent =
            register(new BooleanSetting("Silent", true));

    /**
     * Container slot which received the old main-hand stack during a
     * non-silent use. -1 means that nothing has to be restored.
     */
    protected int stickySlot = -1;
    protected ItemStack stickyStack = ItemStack.EMPTY;

    public AutoExp()
    {
        super("AutoExp", Category.Player);
        this.listeners.add(new ListenerRightClick(this));

        SimpleData data = new SimpleData(this,
                "Uses Experience Bottles from any slot of your inventory " +
                "when you right click.");
        data.register(silent,
                "Puts the original item back into your hand immediately. " +
                "No fake held item is sent: the server sees a real " +
                "inventory click and a real item-use packet.");
        this.setData(data);
    }

    @Override
    protected void onEnable()
    {
        stickySlot = -1;
        stickyStack = ItemStack.EMPTY;
    }

    @Override
    protected void onDisable()
    {
        restore();
    }

    /**
     * Searches every slot of the player inventory, including the hotbar,
     * the main inventory, the offhand and the crafting slots. Slot 5 is
     * skipped because it is the crafting result.
     *
     * @return the screen slot of a bottle or -1 if there is none.
     */
    protected int findBottle()
    {
        int selected = InventoryUtil.hotbarToInventory(
                mc.player.getInventory().getSelectedSlot());
        if (isBottle(selected))
        {
            return selected;
        }

        for (int i = 36; i < 45; i++)
        {
            if (isBottle(i))
            {
                return i;
            }
        }

        if (isBottle(45))
        {
            return 45;
        }

        for (int i = 9; i < 36; i++)
        {
            if (isBottle(i))
            {
                return i;
            }
        }

        for (int i = 1; i < 5; i++)
        {
            if (isBottle(i))
            {
                return i;
            }
        }

        return -1;
    }

    private boolean isBottle(int slot)
    {
        return InventoryUtil.get(slot).isOf(Items.EXPERIENCE_BOTTLE);
    }

    /** SWAP action in the player inventory (syncId 0). */
    private void swap(int slot)
    {
        mc.interactionManager.clickSlot(
                0, slot, mc.player.getInventory().getSelectedSlot(),
                SlotActionType.SWAP, mc.player);
    }

    /**
     * Brings the bottle into the hand with a legitimate slot click, uses
     * it with the vanilla item-use packet and restores the slot afterwards.
     */
    protected void use(int slot)
    {
        int selected = InventoryUtil.hotbarToInventory(
                mc.player.getInventory().getSelectedSlot());

        if (stickySlot != -1 && slot != selected)
        {
            restore();
        }

        if (slot == 45)
        {
            // The bottle is already in the offhand, no slot change needed.
            mc.interactionManager.interactItem(mc.player, Hand.OFF_HAND);
            return;
        }

        boolean swapped = slot != selected;
        if (swapped)
        {
            swap(slot);
        }

        if (!mc.player.getMainHandStack().isOf(Items.EXPERIENCE_BOTTLE))
        {
            // The client-side inventory changed while we were swapping.
            if (swapped)
            {
                swap(slot);
            }
            return;
        }

        if (silent.getValue())
        {
            mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
            if (swapped)
            {
                swap(slot);
            }
            return;
        }

        ItemStack previous = swapped ? InventoryUtil.get(slot).copy()
                                     : ItemStack.EMPTY;
        mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
        if (swapped)
        {
            stickySlot = slot;
            stickyStack = previous;
        }
    }

    /** Gives the main hand its original item back after a non-silent use. */
    protected void restore()
    {
        if (stickySlot == -1)
        {
            return;
        }

        int slot = stickySlot;
        ItemStack expected = stickyStack;
        stickySlot = -1;
        stickyStack = ItemStack.EMPTY;

        if (mc.player == null || mc.world == null)
        {
            return;
        }

        ItemStack current = InventoryUtil.get(slot);
        if (!current.isEmpty()
                && !ItemStack.areItemsAndComponentsEqual(current, expected))
        {
            // The slot was changed by something else in the meantime.
            return;
        }

        Locks.acquire(Locks.PLACE_SWITCH_LOCK, () -> swap(slot));
    }

}

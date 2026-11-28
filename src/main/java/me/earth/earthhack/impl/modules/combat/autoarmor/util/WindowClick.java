package me.earth.earthhack.impl.modules.combat.autoarmor.util;

import me.earth.earthhack.api.util.interfaces.Globals;
import me.earth.earthhack.impl.util.minecraft.InventoryUtil;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.item.ItemStack;

import java.util.function.Consumer;

public class WindowClick implements Globals
{
    private final int slot;
    private final int drag;
    private final int target;
    private final ItemStack inSlot;
    private final ItemStack inDrag;
    private final Consumer<ClientPlayerInteractionManager> action;
    private boolean doubleClick;
    private Runnable post;
    private boolean fast;

    public WindowClick(int slot, ItemStack inSlot, ItemStack inDrag)
    {
        this(slot, inSlot, inDrag, slot);
    }

    public WindowClick(int slot, ItemStack inSlot, ItemStack inDrag, int target)
    {
        this(slot, inSlot, inDrag, target,
                p -> p.clickSlot(0, slot, 0, SlotActionType.PICKUP, mc.player));
    }

    public WindowClick(int slot,
                       ItemStack inSlot,
                       ItemStack inDrag,
                       int target,
                       Consumer<ClientPlayerInteractionManager> action)
    {
        this(slot, inSlot, -2, inDrag, target, action);
    }

    public WindowClick(int slot,
                       ItemStack inSlot,
                       int dragSlot,
                       ItemStack inDrag,
                       int target,
                       Consumer<ClientPlayerInteractionManager> action)
    {
        this.slot = slot;
        this.inSlot = inSlot;
        this.inDrag = inDrag;
        this.target = target;
        this.action = action;
        this.drag = dragSlot;
    }

    public void runClick(ClientPlayerInteractionManager controller)
    {
        ItemStack stack = null;
        ItemStack drag  = null;

        if (slot != -1 && slot != -999)
        {
            stack = InventoryUtil.get(slot);
            drag  = mc.player.currentScreenHandler.getCursorStack();
        }

        action.accept(controller);

        if (slot != -1
            && slot != -999
            && fast
            && (!InventoryUtil.equals(stack, mc.player.currentScreenHandler.getCursorStack())
                || !InventoryUtil.equals(drag, InventoryUtil.get(slot))))
        {
            InventoryUtil.put(slot, mc.player.currentScreenHandler.getCursorStack());
            mc.player.currentScreenHandler.setCursorStack(stack);
        }

        if (post != null)
        {
            post.run();
        }
    }

    public boolean isValid()
    {
        if (mc.player != null)
        {
            ItemStack stack = InventoryUtil.get(drag);
            if (InventoryUtil.equals(stack, inDrag))
            {
                if (slot < 0)
                {
                    return true;
                }

                stack = InventoryUtil.get(slot);
                return InventoryUtil.equals(stack, inSlot);
            }
        }

        return false;
    }

    public int getSlot()
    {
        return slot;
    }

    public int getTarget()
    {
        return target;
    }

    public boolean isDoubleClick()
    {
        return doubleClick;
    }

    public void setDoubleClick(boolean doubleClick)
    {
        this.doubleClick = doubleClick;
    }

    public void addPost(Runnable post)
    {
        this.post = post;
    }

    public void setFast(boolean fast)
    {
        this.fast = fast;
    }

}

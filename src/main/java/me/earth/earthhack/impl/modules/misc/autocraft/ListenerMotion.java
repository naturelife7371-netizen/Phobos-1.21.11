package me.earth.earthhack.impl.modules.misc.autocraft;

import me.earth.earthhack.impl.event.events.network.MotionUpdateEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.util.helpers.blocks.modes.Rotate;
import me.earth.earthhack.impl.util.math.RayTraceUtil;
import me.earth.earthhack.impl.util.math.rotation.RotationUtil;
import me.earth.earthhack.impl.util.minecraft.InventoryUtil;
import me.earth.earthhack.impl.util.minecraft.blocks.BlockUtil;
import me.earth.earthhack.impl.util.network.NetworkUtil;
import me.earth.earthhack.impl.util.network.PacketUtil;
import net.minecraft.block.Blocks;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.util.math.Direction;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.hit.HitResult;

final class ListenerMotion
        extends ModuleListener<AutoCraft, MotionUpdateEvent>
{
    public ListenerMotion(AutoCraft module)
    {
        super(module, MotionUpdateEvent.class);
    }

    @Override
    public void invoke(MotionUpdateEvent event)
    {
        BlockPos pos = module.getCraftingTableBlock();
        BlockPos wackyPos = module.getCraftingTable();
        int inventorySlot = InventoryUtil.findBlock(Blocks.CRAFTING_TABLE, false);
        int slot = InventoryUtil.findHotbarBlock(Blocks.CRAFTING_TABLE);
        boolean swapped = false;
        if (slot == -1
                && inventorySlot != -1)
        {
            mc.interactionManager.clickSlot(0, inventorySlot, 0, SlotActionType.PICKUP, mc.player);
            mc.interactionManager.clickSlot(0, InventoryUtil.hotbarToInventory(8), 0, SlotActionType.PICKUP, mc.player);
            mc.interactionManager.clickSlot(0, inventorySlot, 0, SlotActionType.PICKUP, mc.player);
            swapped = true;
        }
        slot = InventoryUtil.findHotbarBlock(Blocks.CRAFTING_TABLE);
        if (module.shouldTable
                && (pos != null || wackyPos != null)
                && slot != -1)
        {
            if (wackyPos == null
                    && module.placeTable.getValue())
            {
                module.slot = slot;
                Direction facing = BlockUtil.getFacing(pos);
                module.placeBlock(pos.offset(facing), facing.getOpposite());
                if (module.rotate.getValue() == Rotate.Normal
                        && module.rotations != null)
                {
                    event.setYaw(module.rotations[0]);
                    event.setPitch(module.rotations[1]);
                }
                module.execute();
                if (swapped)
                {
                    mc.interactionManager.clickSlot(0, inventorySlot, 0, SlotActionType.PICKUP, mc.player);
                    mc.interactionManager.clickSlot(0, InventoryUtil.hotbarToInventory(8), 0, SlotActionType.PICKUP, mc.player);
                    mc.interactionManager.clickSlot(0, inventorySlot, 0, SlotActionType.PICKUP, mc.player);
                }
            }
            else if (wackyPos != null
                    && mc.currentScreen == null)
            {
                BlockPos craftingPos = module.getCraftingTable();
                float[] rotations = RotationUtil.getRotations(craftingPos, Direction.UP);
                HitResult ray = RotationUtil.rayTraceTo(craftingPos, mc.world);
                float[] f = RayTraceUtil.hitVecToPlaceVec(craftingPos, ray.getPos());
                if (module.rotate.getValue() == Rotate.Normal)
                {
                    event.setYaw(rotations[0]);
                    event.setPitch(rotations[1]);
                }
                else if (module.rotate.getValue() == Rotate.None)
                {
                    PacketUtil.doRotation(rotations[0], rotations[1], mc.player.isOnGround());
                }
                NetworkUtil.send(new PlayerInteractBlockC2SPacket(Hand.MAIN_HAND, AutoCraft.getBlockHitResult(craftingPos, ray), 0));
                module.shouldTable = false;
            }
        }
    }
}

package me.earth.earthhack.impl.modules.misc.autoregear;

import me.earth.earthhack.api.event.events.Stage;
import me.earth.earthhack.impl.event.events.network.MotionUpdateEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.util.helpers.blocks.modes.Rotate;
import me.earth.earthhack.impl.util.math.RayTraceUtil;
import me.earth.earthhack.impl.util.math.rotation.RotationUtil;
import me.earth.earthhack.impl.util.minecraft.InventoryUtil;
import me.earth.earthhack.impl.util.minecraft.blocks.BlockUtil;
import me.earth.earthhack.impl.util.network.NetworkUtil;
import me.earth.earthhack.impl.util.network.PacketUtil;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.block.Blocks;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.item.BlockItem;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.util.math.Direction;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.hit.HitResult;

// TODO: move duplicated code to methods
final class ListenerMotion
        extends ModuleListener<AutoRegear, MotionUpdateEvent>
{
    public ListenerMotion(AutoRegear module)
    {
        super(module, MotionUpdateEvent.class);
    }

    @Override
    public void invoke(MotionUpdateEvent event)
    {
        if (event.getStage() == Stage.PRE)
        {

        }
        else
        {

        }

        if (module.steal.getValue()
                && mc.currentScreen == null
                && !module.shouldRegear)
        {
            BlockPos craftingPos = module.getShulkerBox();
            float[] rotations = RotationUtil.getRotations(craftingPos, Direction.UP);
            HitResult ray = RotationUtil.rayTraceTo(craftingPos, mc.world);
            float[] f = RayTraceUtil.hitVecToPlaceVec(craftingPos, ray.getPos());
            if (module.rotate.getValue() == Rotate.Normal)
            {
                event.setYaw(rotations[0]);
                event.setPitch(rotations[1]);
            }
            else if (module.rotate.getValue() != Rotate.None)
            {
                PacketUtil.doRotation(rotations[0], rotations[1], mc.player.isOnGround());
            }
            NetworkUtil.send(new PlayerInteractBlockC2SPacket(Hand.MAIN_HAND, AutoRegear.getBlockHitResult(craftingPos, ray), 0));
            return;
        }

        if (module.shouldRegear
                && mc.currentScreen == null)
        {
            BlockPos optimal = module.getOptimalPlacePos(false);
            int slot;
            boolean swapped = false;

            if (module.placeEchest.getValue()
                    && module.getBlock(Blocks.ENDER_CHEST) == null
                    && InventoryUtil.findHotbarBlock(Blocks.ENDER_CHEST) != -1
                    && !module.hasKit()
                    && optimal != null)
            {
                slot = InventoryUtil.findHotbarBlock(Blocks.ENDER_CHEST);
                if (slot == -1) return;
                module.slot = slot;
                Direction facing = BlockUtil.getFacing(optimal);
                module.placeBlock(optimal.offset(facing), facing.getOpposite());
                if (module.rotate.getValue() == Rotate.Normal
                        && module.rotations != null)
                {
                    event.setYaw(module.rotations[0]);
                    event.setPitch(module.rotations[1]);
                }
                module.execute();
                return;
            }

            if (module.grabShulker.getValue()
                    && module.getBlock(Blocks.ENDER_CHEST) != null
                    && module.getShulkerBox() == null
                    && mc.currentScreen == null
                    && !module.hasKit())
            {
                BlockPos craftingPos = module.getBlock(Blocks.ENDER_CHEST);
                float[] rotations = RotationUtil.getRotations(craftingPos, Direction.UP);
                HitResult ray = RotationUtil.rayTraceTo(craftingPos, mc.world);
                float[] f = RayTraceUtil.hitVecToPlaceVec(craftingPos, ray.getPos());
                if (module.rotate.getValue() == Rotate.Normal)
                {
                    event.setYaw(rotations[0]);
                    event.setPitch(rotations[1]);
                }
                else if (module.rotate.getValue() != Rotate.None)
                {
                    PacketUtil.doRotation(rotations[0], rotations[1], mc.player.isOnGround());
                }
                NetworkUtil.send(new PlayerInteractBlockC2SPacket(Hand.MAIN_HAND, AutoRegear.getBlockHitResult(craftingPos, ray), 0));
                return;
            }

            if (module.placeShulker.getValue()
                    && module.getShulkerBox() == null
                    && module.hasKit()
                    && optimal != null)
            {
                optimal = module.getOptimalPlacePos(true);
                if (optimal == null) return;
                slot = InventoryUtil.findInHotbar(stack -> stack.getItem() instanceof BlockItem
                        && ((BlockItem) stack.getItem()).getBlock() instanceof ShulkerBoxBlock);
                int inventorySlot = InventoryUtil.findInInventory(stack -> stack.getItem() instanceof BlockItem
                        && ((BlockItem) stack.getItem()).getBlock() instanceof ShulkerBoxBlock, true);
                if (slot == -1) {
                    if (inventorySlot == -1) return;
                    slot = InventoryUtil.hotbarToInventory(8);
                    mc.interactionManager.clickSlot(0, inventorySlot, 0, SlotActionType.PICKUP, mc.player);
                    mc.interactionManager.clickSlot(0, slot, 0, SlotActionType.PICKUP, mc.player);
                    mc.interactionManager.clickSlot(0, inventorySlot, 0, SlotActionType.PICKUP, mc.player);
                    swapped = true;
                }
                module.slot = slot;
                Direction facing = Direction.DOWN;
                module.placeBlock(optimal.offset(facing), facing.getOpposite());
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
                    mc.interactionManager.clickSlot(0, slot, 0, SlotActionType.PICKUP, mc.player);
                    mc.interactionManager.clickSlot(0, inventorySlot, 0, SlotActionType.PICKUP, mc.player);
                }
                return;
            }

            BlockPos craftingPos = module.getShulkerBox();
            if (craftingPos == null) return;
            float[] rotations = RotationUtil.getRotations(craftingPos, Direction.UP);
            HitResult ray = RotationUtil.rayTraceTo(craftingPos, mc.world);
            float[] f = RayTraceUtil.hitVecToPlaceVec(craftingPos, ray.getPos());
            if (module.rotate.getValue() == Rotate.Normal)
            {
                event.setYaw(rotations[0]);
                event.setPitch(rotations[1]);
            }
            else if (module.rotate.getValue() != Rotate.None)
            {
                PacketUtil.doRotation(rotations[0], rotations[1], mc.player.isOnGround());
            }
            NetworkUtil.send(new PlayerInteractBlockC2SPacket(Hand.MAIN_HAND, AutoRegear.getBlockHitResult(craftingPos, ray), 0));
            module.shouldRegear = false;
        }
    }
}

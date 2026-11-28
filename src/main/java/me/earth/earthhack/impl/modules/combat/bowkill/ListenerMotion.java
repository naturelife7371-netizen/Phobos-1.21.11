package me.earth.earthhack.impl.modules.combat.bowkill;

import me.earth.earthhack.impl.util.network.PacketUtil;
import net.minecraft.block.Blocks;
import me.earth.earthhack.api.event.events.Stage;
import me.earth.earthhack.impl.event.events.network.MotionUpdateEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.util.client.ModuleUtil;
import me.earth.earthhack.impl.util.math.position.PositionUtil;
import me.earth.earthhack.impl.util.math.rotation.RotationUtil;
import me.earth.earthhack.impl.util.text.TextColor;
import net.minecraft.block.Block;
import net.minecraft.block.AirBlock;
import net.minecraft.block.Blocks;
import net.minecraft.item.Items;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.util.math.Direction;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

final class ListenerMotion extends ModuleListener<BowKiller, MotionUpdateEvent> {
    public ListenerMotion(BowKiller module) {
        super(module, MotionUpdateEvent.class);
    }

    @Override
    public void invoke(MotionUpdateEvent event) {
        module.entityDataArrayList.removeIf(e -> e.getTime() + 60000 < System.currentTimeMillis());
        if (!mc.player.verticalCollision)
            return;


        if (event.getStage() == Stage.PRE) {
            module.blockUnder = isBlockUnder();
            if (module.rotate.getValue() && mc.player.getActiveItem().getItem() == Items.BOW
                    && mc.options.useKey.isPressed() && module.blockUnder) {
                module.target = module.findTarget();
                if (module.target != null) {
                    float[] rotations
                            = module.rotationSmoother
                            .getRotations(RotationUtil.getRotationPlayer(),
                                    module.target,
                                    module.height.getValue(),
                                    module.soft.getValue());
                    if (rotations != null) {
                        if (module.silent.getValue()) {
                            event.setYaw(rotations[0]);
                            event.setPitch(rotations[1]);
                        } else {
                            mc.player.setYaw(rotations[0]);
                            mc.player.setPitch(rotations[1]);
                        }
                    }
                }
            }
            if (mc.player.getActiveItem().getItem() == Items.BOW
                    && mc.player.isUsingItem()) {
                if (!module.blockUnder) {
                    final int newSlot = findBlockInHotbar();
                    if (newSlot != -1) {
                        final int oldSlot = mc.player.getInventory().getSelectedSlot();
                        mc.player.getInventory().setSelectedSlot(newSlot);
                        placeBlock(PositionUtil.getPosition(RotationUtil.getRotationPlayer()).down(1), event);
                        mc.player.getInventory().setSelectedSlot(oldSlot);
                    }
                }
            }
        } else {
            if (mc.player.getActiveItem().getItem() != Items.BOW) {
                module.cancelling = false;
                module.packetsSent = 0;
            } else if (mc.player.getActiveItem().getItem() == Items.BOW
                    && mc.player.isUsingItem()
                    && module.cancelling && module.blockUnder) {

                module.packetsSent++; // The server expects a packet to be sent every time this event is called.
                if (module.packetsSent > module.runs.getValue() * 2
                        && !module.always.getValue()
                        && module.needsMessage) {
                    ModuleUtil.sendMessage(module, TextColor.GREEN + "Charged!");
                }
            }
        }
    }

    private int findBlockInHotbar() {
        for (int i = 0; i < 9; ++i) {
            final ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack != ItemStack.EMPTY && stack.getItem() instanceof BlockItem) {
                final Block block = ((BlockItem) stack.getItem()).getBlock();
                if (block == Blocks.OBSIDIAN) {
                    return i;
                }
            }
        }
        return -1;
    }

    private boolean canBeClicked(BlockPos pos) {
        return mc.world.getBlockState(pos).isSolid();
    }

    private void placeBlock(BlockPos pos, MotionUpdateEvent event) {
        for (Direction side : Direction.values()) {
            final BlockPos neighbor = pos.offset(side);
            final Direction side2 = side.getOpposite();
            if (!canBeClicked(neighbor))
                continue;
            final Vec3d hitVec = new Vec3d(neighbor).add(new Vec3d(0.5, 0.5, 0.5)).add(new Vec3d(side2.getVector()).multiply(0.5));
            float[] rotations
                    = RotationUtil.getRotations(hitVec);
            event.setYaw(rotations[0]);
            event.setPitch(rotations[1]);
            PacketUtil.doRotation(rotations);
            PacketUtil.sneak(true);
            mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, new net.minecraft.util.hit.BlockHitResult(hitVec, side2, neighbor, false));
            mc.player.swingHand(Hand.MAIN_HAND);
            PacketUtil.sneak(false);
            return;
        }
    }

    private boolean isBlockUnder() {
        return !(mc.world.getBlockState(PositionUtil.getPosition(RotationUtil.getRotationPlayer()).down(1)).getBlock() instanceof AirBlock);
    }
}

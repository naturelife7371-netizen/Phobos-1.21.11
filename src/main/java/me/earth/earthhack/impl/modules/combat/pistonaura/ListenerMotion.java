package me.earth.earthhack.impl.modules.combat.pistonaura;

import me.earth.earthhack.impl.util.network.PacketUtil;

import me.earth.earthhack.api.cache.ModuleCache;
import me.earth.earthhack.api.event.events.Stage;
import me.earth.earthhack.impl.event.events.network.MotionUpdateEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.managers.Managers;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.combat.pistonaura.util.PistonStage;
import me.earth.earthhack.impl.modules.player.noglitchblocks.NoGlitchBlocks;
import me.earth.earthhack.impl.util.helpers.blocks.modes.Rotate;
import me.earth.earthhack.impl.util.math.RayTraceUtil;
import me.earth.earthhack.impl.util.math.rotation.RotationUtil;
import me.earth.earthhack.impl.util.minecraft.InventoryUtil;
import me.earth.earthhack.impl.util.minecraft.Swing;
import me.earth.earthhack.impl.util.minecraft.blocks.BlockUtil;
import me.earth.earthhack.impl.util.minecraft.blocks.SpecialBlocks;
import me.earth.earthhack.impl.util.minecraft.entity.EntityUtil;
import me.earth.earthhack.impl.util.misc.collections.CollectionUtil;
import me.earth.earthhack.impl.util.text.TextColor;
import me.earth.earthhack.impl.util.thread.Locks;
import me.earth.earthhack.pingbypass.PingBypass;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.block.Blocks;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.*;
import net.minecraft.util.math.Direction;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.Vec3d;

final class ListenerMotion extends ModuleListener<PistonAura, MotionUpdateEvent>
{
    private static final ModuleCache<NoGlitchBlocks> NO_GLITCH_BLOCKS =
            Caches.getModule(NoGlitchBlocks.class);

    public ListenerMotion(PistonAura module)
    {
        super(module, MotionUpdateEvent.class);
    }

    @Override
    public void invoke(MotionUpdateEvent event)
    {
        if (event.getStage() == Stage.PRE)
        {
            module.clicked.clear();
            module.blocksPlaced = 0;
            module.rotations = null;
            module.pistonSlot = InventoryUtil.findHotbarBlock(
                                                        Blocks.PISTON,
                                                        Blocks.STICKY_PISTON);
            if (module.pistonSlot == -1
                    && shouldDisable(PistonStage.PISTON))
            {
                module.disableWithMessage("<"
                                + module.getDisplayName()
                                + "> "
                                + TextColor.RED
                                + "No Pistons found!");
                return;
            }

            module.redstoneSlot = InventoryUtil.findHotbarBlock(
                                                        Blocks.REDSTONE_BLOCK,
                                                        Blocks.REDSTONE_TORCH);
            if (module.redstoneSlot == -1
                    && shouldDisable(PistonStage.REDSTONE))
            {
                module.disableWithMessage("<"
                        + module.getDisplayName()
                        + "> "
                        + TextColor.RED
                        + "No Redstone found!");
                return;
            }

            module.crystalSlot = InventoryUtil.findHotbarItem(
                                                        Items.END_CRYSTAL);
            if (module.crystalSlot == -1
                    && shouldDisable(PistonStage.CRYSTAL))
            {
                module.disableWithMessage("<"
                        + module.getDisplayName()
                        + "> "
                        + TextColor.RED
                        + "No Crystals found!");
                return;
            }

            if (module.reset
                    && module.nextTimer.passed(module.next.getValue())
                    && module.current != null)
            {
                module.current.setValid(false);
            }

            if (module.current == null || !module.current.isValid())
            {
                module.current = module.findTarget();
                if (module.current == null || !module.current.isValid())
                {
                    return;
                }
            }

            module.stage = module.current.getOrder()[module.index];
            while (module.index < 3 && module.stage == null)
            {
                module.index++;
                module.stage = module.current.getOrder()[module.index];
            }

            while (module.blocksPlaced < module.blocks.getValue())
            {
                if (!runPre()
                        || module.rotations != null
                            && module.rotate.getValue() == Rotate.Normal)
                {
                    break;
                }
            }

            if (module.blocksPlaced > 0)
            {
                module.timer.reset(module.delay.getValue());
            }

            if (module.rotations != null)
            {
                event.setYaw(module.rotations[0]);
                event.setPitch(module.rotations[1]);
            }
        }
        else
        {
            if (module.current == null || !module.current.isValid())
            {
                return;
            }

            Locks.acquire(Locks.PLACE_SWITCH_LOCK, () ->
            {
                module.slot = mc.player.getInventory().getSelectedSlot();

                boolean sneak = module.blocksPlaced == 0
                        || module.actions.isEmpty()
                        || module.smartSneak.getValue()
                            && !(Managers.ACTION.isSneaking()
                                || module.clicked.stream().anyMatch(b ->
                                    SpecialBlocks.shouldSneak(b, false)));
                if (!sneak)
                {
                    PacketUtil.sneak(true);
                }

                CollectionUtil.emptyQueue(module.actions);

                if (!sneak)
                {
                    PacketUtil.sneak(false);
                }

                if (mc.player.getInventory().getSelectedSlot() != module.slot)
                {
                    InventoryUtil.switchTo(module.slot);
                }
            });
        }
    }

    private boolean runPre()
    {
        module.stage = module.current.getOrder()[module.index];
        BlockPos pos = module.stage.getPos(module.current);

        if (module.stage == PistonStage.BREAK)
        {
            if (!module.explode.getValue())
            {
                return false;
            }

            for (EndCrystalEntity crystal : mc.world
                    .getEntitiesByType(net.minecraft.util.TypeFilter.instanceOf(EndCrystalEntity.class),
                                             new Box(pos),
                                             entity -> true))
            {
                if (crystal.getBlockPos().equals(pos.up())
                        || crystal.getBlockPos().equals(
                                module.current.getStartPos().up()))
                {
                    float[] crystalRots = RotationUtil.getRotations(crystal);
                    PlayerMoveC2SPacket rotation = null;
                    if (module.rotate.getValue() == Rotate.Packet
                            && module.rotations != null)
                    {
                        rotation =
                                new PlayerMoveC2SPacket.LookAndOnGround(crystalRots[0],
                                                           crystalRots[1],
                                                           mc.player.isOnGround(), false);
                    }
                    else if (module.rotate.getValue() != Rotate.None)
                    {
                        module.rotations = crystalRots;
                    }

                    PlayerMoveC2SPacket finalRotation = rotation;
                    module.actions.add(() ->
                    {
                        if (module.breakTimer
                                  .passed(module.breakDelay.getValue())
                                    && Managers.SWITCH.getLastSwitch() >=
                                        module.coolDown.getValue())
                        {
                            if (finalRotation != null)
                            {
                                PingBypass.sendToActualServer(finalRotation);
                            }

                            PingBypass.sendToActualServer(
                                    PlayerInteractEntityC2SPacket.attack(crystal, mc.player.isSneaking()));
                            PingBypass.sendToActualServer(
                                    new HandSwingC2SPacket(Hand.MAIN_HAND));
                            module.breakTimer.reset();

                            module.nextTimer.reset();
                            module.reset = true;
                        }
                    });

                    return false;
                }
            }

            return false;
        }

        if (!module.timer.passed(module.delay.getValue()))
        {
            return false;
        }

        if (module.stage == PistonStage.CRYSTAL)
        {
            for (Entity entity : mc.world
                    .getEntitiesByType(net.minecraft.util.TypeFilter.instanceOf(Entity.class),
                             new Box(pos.up().toCenterPos(),
                                              module.current.getStartPos().toCenterPos()),
                             entity -> true))
            {
                if (entity == null || EntityUtil.isDead(entity))
                {
                    continue;
                }

                if (entity instanceof EndCrystalEntity
                        && entity.getBlockPos().equals(pos.up()))
                {
                    module.index++;
                    module.stage = module.current.getOrder()[module.index];
                    pos = module.stage.getPos(module.current);
                    break;
                }

                module.current.setValid(false);
                return false;
            }
        }

        //TODO: Use BlockPlacingModule#placeBlock here, its almost the same!
        if (pos != null)
        {
            Direction facing = BlockUtil.getFacing(pos);
            if (facing == null
                    && module.stage != PistonStage.CRYSTAL
                    && (!module.packet.getValue()
                        || module.packetTimer
                                .passed(module.confirmation.getValue()))
                    || module.stage != PistonStage.CRYSTAL
                        && module.checkEntities(pos))
            {
                module.current.setValid(false);
                return false;
            }

            if (facing == null && module.stage != PistonStage.CRYSTAL)
            {
                return false;
            }

            int slot = module.getSlot();
            if (slot == -1)
            {
                module.disableWithMessage("<"
                        + module.getDisplayName()
                        + "> "
                        + TextColor.RED
                        + "Items missing!");
                return false;
            }

            module.actions.add(() -> InventoryUtil.switchTo(slot));

            float[] rotations;
            if (module.stage == PistonStage.CRYSTAL)
            {
                BlockHitResult result;
                if (module.rotate.getValue() != Rotate.None)
                {
                    rotations = RotationUtil.getRotationsToTopMiddle(pos.up());
                    result = RayTraceUtil.getBlockHitResult(
                                                rotations[0],
                                                rotations[1],
                                                module.placeRange.getValue());
                }
                else
                {
                    result = new BlockHitResult(new Vec3d(0.5, 1.0, 0.5),
                                                 Direction.UP,
                                                 net.minecraft.util.math.BlockPos.ofFloored(new Vec3d(0.5, 1.0, 0.5)),
                                                 false);
                }

                // Opposite because tge PlacePacket gets the Opposite
                facing = result.getSide().getOpposite();
                rotations = RotationUtil.getRotationsToTopMiddle(pos.up());
            }
            else
            {
                assert facing != null;
                rotations = RotationUtil
                        .getRotations(pos.offset(facing), facing.getOpposite());
            }

            Hand hand = slot == -2 ? Hand.OFF_HAND : Hand.MAIN_HAND;

            if (module.stage == PistonStage.PISTON
                    && module.multiDirectional.getValue())
            {
                Direction toFace = module.current.getFacing().getOpposite();
                Direction piston = module.getFacing(pos, rotations);
                if (piston == Direction.UP || piston == Direction.DOWN)
                {
                    module.current.setValid(false);
                    return false;
                }

                int index = 0;
                while (piston != toFace && index < 36)
                {
                    rotations[0] = (rotations[0] + 10) % 360.0f;
                    piston = module.getFacing(pos, rotations);
                    index++;
                }

                if (piston != toFace)
                {
                    return false;
                }
            }

            switch (module.rotate.getValue())
            {
                case None:
                    if (module.stage != PistonStage.PISTON)
                    {
                        break;
                    }
                case Normal:
                    if (module.rotations == null)
                    {
                        module.rotations = rotations;
                    }
                    else
                    {
                        return false;
                    }
                    break;
                case Packet:
                    PlayerMoveC2SPacket rotation =
                            new PlayerMoveC2SPacket.LookAndOnGround(rotations[0],
                                                       rotations[1],
                                                       mc.player.isOnGround(), false);
                    module.actions.add(() ->
                           PingBypass.sendToActualServer(rotation));
                    break;
                default:
            }

            BlockHitResult result = RayTraceUtil.getBlockHitResult(
                                                                rotations[0],
                                                                rotations[1]);

            float[] f = RayTraceUtil.hitVecToPlaceVec(pos.offset(facing),
                                                      result.getPos());

            BlockPos on = module.stage == PistonStage.CRYSTAL
                                ? pos
                                : pos.offset(facing);

            module.clicked.add(mc.world.getBlockState(on).getBlock());

            PlayerInteractBlockC2SPacket place =
                    PacketUtil.placePacket(hand,
                        new net.minecraft.util.hit.BlockHitResult(
                            new net.minecraft.util.math.Vec3d(on.getX() + f[0],
                                                              on.getY() + f[1],
                                                              on.getZ() + f[2]),
                            facing.getOpposite(), on, false));

            if (module.stage != PistonStage.CRYSTAL
                    && !module.packet.getValue()
                    && (!NO_GLITCH_BLOCKS.isPresent()
                            || !NO_GLITCH_BLOCKS.get().noPlace()))
            {
                ItemStack stack = slot == -2
                                    ? mc.player.getOffHandStack()
                                    : mc.player.getInventory().getStack(slot);

                module.placeClient(stack,
                        on,
                        InventoryUtil.getHand(slot),
                        facing,
                        f[0],
                        f[1],
                        f[2]);
            }

            module.actions.add(() ->
            {
                PingBypass.sendToActualServer(place);
                PingBypass.sendToActualServer(new HandSwingC2SPacket(hand));

                if (module.swing.getValue())
                {
                    Swing.Client.swing(hand);
                }

                module.packetTimer.reset();
            });

            module.blocksPlaced++;
            module.index = module.index == 4 ? 4 : module.index + 1;
            return module.rotate.getValue() != Rotate.Normal;
        }

        return false;
    }

    /**
     * If we are missing an item this method checks if we are
     * going to need that item and if we do returns <tt>true</tt>.
     *
     * @param missing the pistonStage we dont have an item for.
     * @return <tt>true</tt> if theres a pistonStage left that needs
     *          the missing one.
     */
    private boolean shouldDisable(PistonStage missing)
    {
        if (module.current == null || !module.current.isValid())
        {
            return true;
        }

        if (module.stage == PistonStage.BREAK)
        {
            return false;
        }

        for (int i = module.index; i < 4; i++)
        {
            if (module.current.getOrder()[i] == missing)
            {
                return true;
            }
        }

        return false;
    }

}

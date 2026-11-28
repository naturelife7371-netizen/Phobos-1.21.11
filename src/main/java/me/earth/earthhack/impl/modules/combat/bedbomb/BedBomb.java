package me.earth.earthhack.impl.modules.combat.bedbomb;

import me.earth.earthhack.impl.util.network.PacketUtil;

import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.math.MathHelper;
import com.google.common.util.concurrent.AtomicDouble;
import me.earth.earthhack.api.event.bus.EventListener;
import me.earth.earthhack.api.event.events.Stage;
import me.earth.earthhack.api.module.Module;
import me.earth.earthhack.api.module.util.Category;
import me.earth.earthhack.api.setting.Setting;
import me.earth.earthhack.api.setting.settings.BooleanSetting;
import me.earth.earthhack.api.setting.settings.EnumSetting;
import me.earth.earthhack.api.setting.settings.NumberSetting;
import me.earth.earthhack.impl.core.mixins.network.client.ICPacketPlayer;
import me.earth.earthhack.impl.event.events.network.MotionUpdateEvent;
import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.CPacketPlayerListener;
import me.earth.earthhack.impl.util.client.SimpleData;
import me.earth.earthhack.impl.util.math.MathUtil;
import me.earth.earthhack.impl.util.math.StopWatch;
import me.earth.earthhack.impl.util.math.position.PositionUtil;
import me.earth.earthhack.impl.util.minecraft.DamageUtil;
import me.earth.earthhack.impl.util.minecraft.InventoryUtil;
import me.earth.earthhack.impl.util.minecraft.blocks.SpecialBlocks;
import me.earth.earthhack.impl.util.minecraft.entity.EntityUtil;
import net.minecraft.block.*;
import net.minecraft.block.BlockState;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.ingame.CraftingScreen;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.block.Blocks;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BedBlockEntity;
import net.minecraft.util.math.Direction;
import net.minecraft.util.Hand;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.*; import net.minecraft.util.hit.BlockHitResult;

import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

// TODO: Rewrite
public class BedBomb extends Module
{
    private final Setting<Boolean> place = register(new BooleanSetting("Place", false));
    private final Setting<Integer> placeDelay = register(new NumberSetting<>("Placedelay", 50, 0, 500));
    private final Setting<Float> placeRange = register(new NumberSetting<>("PlaceRange", 6.0f, 1.0f, 10.0f));
    private final Setting<Boolean> extraPacket = register(new BooleanSetting("InsanePacket", false));
    private final Setting<Boolean> packet = register(new BooleanSetting("Packet", false));

    private final Setting<Boolean> explode = register(new BooleanSetting("Break", true));
    private final Setting<BreakLogic> breakMode = register(new EnumSetting<>("BreakMode", BreakLogic.ALL));
    private final Setting<Integer> breakDelay = register(new NumberSetting<>("Breakdelay", 50, 0, 500));
    private final Setting<Float> breakRange = register(new NumberSetting<>("BreakRange", 6.0f, 1.0f, 10.0f));
    private final Setting<Float> minDamage = register(new NumberSetting<>("MinDamage", 5.0f, 1.0f, 36.0f));
    private final Setting<Float> range = register(new NumberSetting<>("Range", 10.0f, 1.0f, 12.0f));
    private final Setting<Boolean> suicide = register(new BooleanSetting("Suicide", false));
    private final Setting<Boolean> removeTiles = register(new BooleanSetting("RemoveTiles", false));
    private final Setting<Boolean> rotate = register(new BooleanSetting("Rotate", false));
    private final Setting<Boolean> oneDot15 = register(new BooleanSetting("1.15", false));
    private final Setting<Logic> logic = register(new EnumSetting<>("Logic", Logic.BREAKPLACE));

    private final Setting<Boolean> craft = register(new BooleanSetting("Craft", false));
    private final Setting<Boolean> placeCraftingTable = register(new BooleanSetting("PlaceTable", false));
    private final Setting<Boolean> openCraftingTable = register(new BooleanSetting("OpenTable", false));
    private final Setting<Boolean> craftTable = register(new BooleanSetting("CraftTable", false));
    private final Setting<Float> tableRange = register(new NumberSetting<>("TableRange", 6.0f, 1.0f, 10.0f));
    private final Setting<Integer> craftDelay = register(new NumberSetting<>("CraftDelay", 4, 1, 10));
    private final Setting<Integer> tableSlot = register(new NumberSetting<>("TableSlot", 8, 0, 8));

    private final StopWatch breakTimer = new StopWatch();
    private final StopWatch placeTimer = new StopWatch();
    private final StopWatch craftTimer = new StopWatch();

    private PlayerEntity target = null;
    private boolean sendRotationPacket = false;

    private final AtomicDouble yaw = new AtomicDouble(-1D);
    private final AtomicDouble pitch = new AtomicDouble(-1D);
    private final AtomicBoolean shouldRotate = new AtomicBoolean(false);

    private MotionUpdateEvent current;

    private boolean one;
    private boolean two;
    private boolean three;
    private boolean four;
    private boolean five;
    private boolean six;

    private BlockPos maxPos = null;
    private boolean shouldCraft;
    private int craftStage = 0;
    private int bedSlot = -1;

    private BlockPos finalPos;
    private Direction finalFacing;

    public BedBomb()
    {
        super("BedBomb", Category.Combat);
        this.setData(new SimpleData(this, "Quick and dirty Port of the awful old Phobos BedBomb."));
        this.listeners.add(new EventListener<MotionUpdateEvent>(MotionUpdateEvent.class)
        {
            @Override
            public void invoke(MotionUpdateEvent event)
            {
                onUpdateWalkingPlayer(event);
            }
        });
        this.listeners.addAll(new CPacketPlayerListener()
        {
            @Override
            protected void onPacket(PacketEvent.Send<PlayerMoveC2SPacket> event)
            {
                BedBomb.this.onPacket(event.getPacket());
            }

            @Override
            protected void onPosition(PacketEvent.Send<PlayerMoveC2SPacket.PositionAndOnGround> event)
            {
                BedBomb.this.onPacket(event.getPacket());
            }

            @Override
            protected void onRotation(PacketEvent.Send<PlayerMoveC2SPacket.LookAndOnGround> event)
            {
                BedBomb.this.onPacket(event.getPacket());
            }

            @Override
            protected void onPositionRotation(PacketEvent.Send<PlayerMoveC2SPacket.Full> event)
            {
                BedBomb.this.onPacket(event.getPacket());
            }
        }.getListeners());
    }

    @Override
    protected void onEnable()
    {
        current = null;
        bedSlot = -1;
        sendRotationPacket = false;
        target = null;
        yaw.set(-1D);
        pitch.set(-1D);
        shouldRotate.set(false);
        shouldCraft = false;
    }

    public void onPacket(PlayerMoveC2SPacket packet) {
        if (shouldRotate.get()) {
            ((ICPacketPlayer) packet).setYaw((float) this.yaw.get());
            ((ICPacketPlayer) packet).setPitch((float) this.pitch.get());
            shouldRotate.set(false);
        }
    }

    public static int findInventoryWool() {
        return InventoryUtil.findInInventory(s ->
        {
            if (s.getItem() instanceof BlockItem)
            {
                Block block = ((BlockItem) s.getItem()).getBlock();
                return block.getDefaultState().isIn(net.minecraft.registry.tag.BlockTags.WOOL);
            }

            return false;
        }, true);
    }

    public static void rightClickBlock(BlockPos pos, Vec3d vec, Hand hand, Direction direction, boolean packet) {
        // Rotate for real before every bed interaction. The Rotate setting
        // only controls visual/motion spoofing, not server-visible look.
        PacketUtil.doRotation(vec);
        if (packet) {
            float f = (float)(vec.x - (double)pos.getX());
            float f1 = (float)(vec.y - (double)pos.getY());
            float f2 = (float)(vec.z - (double)pos.getZ());
            mc.player.networkHandler.sendPacket(PacketUtil.placePacket(hand, new net.minecraft.util.hit.BlockHitResult(new net.minecraft.util.math.Vec3d(pos.getX() + f, pos.getY() + f1, pos.getZ() + f2), direction, pos, false)));
        } else {
            mc.interactionManager.interactBlock(mc.player, hand, new net.minecraft.util.hit.BlockHitResult(vec, direction, pos, false));
        }
        mc.player.swingHand(Hand.MAIN_HAND);
    }

    public void onUpdateWalkingPlayer(MotionUpdateEvent event) {
        current = event;
        if (mc.world.getRegistryKey() != net.minecraft.world.World.NETHER
                && mc.world.getRegistryKey() != net.minecraft.world.World.END) {
            return;
        }

        if (event.getStage() == Stage.PRE)
        {
            doBedBomb();

            if (shouldCraft)
            {
                if (mc.currentScreen instanceof CraftingScreen)
                {
                    int woolSlot = findInventoryWool();
                    int woodSlot = InventoryUtil.findInInventory(s -> s.getItem() instanceof BlockItem && s.isIn(ItemTags.PLANKS), true);
                    if (woolSlot == -1 || woodSlot == -1 || woolSlot == -2 || woodSlot == -2)
                    {
                        mc.setScreen(null);
                        mc.currentScreen = null;
                        shouldCraft = false;
                        return;
                    }
                    if (craftStage > 1 && !one)
                    {
                        mc.interactionManager.clickSlot(((HandledScreen) mc.currentScreen).getScreenHandler().syncId, woolSlot, 0, SlotActionType.PICKUP, mc.player);
                        mc.interactionManager.clickSlot(((HandledScreen) mc.currentScreen).getScreenHandler().syncId, 1, 1, SlotActionType.PICKUP, mc.player);
                        mc.interactionManager.clickSlot(((HandledScreen) mc.currentScreen).getScreenHandler().syncId, woolSlot, 0, SlotActionType.PICKUP, mc.player);
                        one = true;
                    } else if (craftStage > (1 + craftDelay.getValue()) && !two)
                    {
                        mc.interactionManager.clickSlot(((HandledScreen) mc.currentScreen).getScreenHandler().syncId, woolSlot, 0, SlotActionType.PICKUP, mc.player);
                        mc.interactionManager.clickSlot(((HandledScreen) mc.currentScreen).getScreenHandler().syncId, 2, 1, SlotActionType.PICKUP, mc.player);
                        mc.interactionManager.clickSlot(((HandledScreen) mc.currentScreen).getScreenHandler().syncId, woolSlot, 0, SlotActionType.PICKUP, mc.player);
                        two = true;
                    } else if (craftStage > (1 + craftDelay.getValue() * 2) && !three)
                    {
                        mc.interactionManager.clickSlot(((HandledScreen) mc.currentScreen).getScreenHandler().syncId, woolSlot, 0, SlotActionType.PICKUP, mc.player);
                        mc.interactionManager.clickSlot(((HandledScreen) mc.currentScreen).getScreenHandler().syncId, 3, 1, SlotActionType.PICKUP, mc.player);
                        mc.interactionManager.clickSlot(((HandledScreen) mc.currentScreen).getScreenHandler().syncId, woolSlot, 0, SlotActionType.PICKUP, mc.player);
                        three = true;
                    } else if (craftStage > (1 + craftDelay.getValue() * 3) && !four)
                    {
                        mc.interactionManager.clickSlot(((HandledScreen) mc.currentScreen).getScreenHandler().syncId, woodSlot, 0, SlotActionType.PICKUP, mc.player);
                        mc.interactionManager.clickSlot(((HandledScreen) mc.currentScreen).getScreenHandler().syncId, 4, 1, SlotActionType.PICKUP, mc.player);
                        mc.interactionManager.clickSlot(((HandledScreen) mc.currentScreen).getScreenHandler().syncId, woodSlot, 0, SlotActionType.PICKUP, mc.player);
                        four = true;
                    } else if (craftStage > (1 + craftDelay.getValue() * 4) && !five)
                    {
                        mc.interactionManager.clickSlot(((HandledScreen) mc.currentScreen).getScreenHandler().syncId, woodSlot, 0, SlotActionType.PICKUP, mc.player);
                        mc.interactionManager.clickSlot(((HandledScreen) mc.currentScreen).getScreenHandler().syncId, 5, 1, SlotActionType.PICKUP, mc.player);
                        mc.interactionManager.clickSlot(((HandledScreen) mc.currentScreen).getScreenHandler().syncId, woodSlot, 0, SlotActionType.PICKUP, mc.player);
                        five = true;
                    } else if (craftStage > (1 + craftDelay.getValue() * 5) && !six)
                    {
                        mc.interactionManager.clickSlot(((HandledScreen) mc.currentScreen).getScreenHandler().syncId, woodSlot, 0, SlotActionType.PICKUP, mc.player);
                        mc.interactionManager.clickSlot(((HandledScreen) mc.currentScreen).getScreenHandler().syncId, 6, 1, SlotActionType.PICKUP, mc.player);
                        mc.interactionManager.clickSlot(((HandledScreen) mc.currentScreen).getScreenHandler().syncId, woodSlot, 0, SlotActionType.PICKUP, mc.player);
                        recheckBedSlots(woolSlot, woodSlot);
                        mc.interactionManager.clickSlot(((HandledScreen) mc.currentScreen).getScreenHandler().syncId, 0, 0, SlotActionType.QUICK_MOVE, mc.player);
                        six = true;
                        one = false;
                        two = false;
                        three = false;
                        four = false;
                        five = false;
                        six = false;
                        craftStage = -2;
                        shouldCraft = false;
                    }
                    craftStage++;
                    /*if (craftTimer.passedMs(craftDelay.getValue() * 10)) {
                        mc.interactionManager.clickSlot(1, 0, 0, SlotActionType.QUICK_MOVE, mc.player);
                        shouldCraft = false;
                        craftTimer.reset();
                        return;
                    } else if (craftTimer.passedMs(craftDelay.getValue() * 9)) {
                        mc.interactionManager.clickSlot(1, InventoryUtil.findEmptySlot(), 0, SlotActionType.PICKUP, mc.player);
                        return;
                    } else if (craftTimer.passedMs(craftDelay.getValue() * 8)) {
                        mc.interactionManager.clickSlot(1, 6, 1, SlotActionType.PICKUP, mc.player);
                        return;
                    } else if (craftTimer.passedMs(craftDelay.getValue() * 7)) {
                        mc.interactionManager.clickSlot(1, 5, 1, SlotActionType.PICKUP, mc.player);
                        return;
                    } else if (craftTimer.passedMs(craftDelay.getValue() * 6)) {
                        mc.interactionManager.clickSlot(1, 4, 1, SlotActionType.PICKUP, mc.player);
                        return;
                    } else if (craftTimer.passedMs(craftDelay.getValue() * 5)) {
                        mc.interactionManager.clickSlot(1, woodSlot, 0, SlotActionType.PICKUP, mc.player);
                        return;
                    } else if (craftTimer.passedMs(craftDelay.getValue() * 4)) {
                        mc.interactionManager.clickSlot(1, 3, 1, SlotActionType.PICKUP, mc.player);
                        return;
                    } else if (craftTimer.passedMs(craftDelay.getValue() * 3)) {
                        mc.interactionManager.clickSlot(1, 2, 1, SlotActionType.PICKUP, mc.player);
                        return;
                    } else if (craftTimer.passedMs(craftDelay.getValue() * 2)) {
                        mc.interactionManager.clickSlot(1, 1, 1, SlotActionType.PICKUP, mc.player);
                        return;
                    } else if (craftTimer.passedMs(craftDelay.getValue())) {
                        mc.interactionManager.clickSlot(1, woolSlot, 0, SlotActionType.PICKUP, mc.player);
                        return;
                    }*/
                    // if (lastCraftStage == craftStage) return;
                    /*switch(craftStage) {
                        case 0:
                            mc.interactionManager.clickSlot(1, woolSlot, 0, SlotActionType.PICKUP, mc.player);
                            incrementCraftStage();
                            break;
                        case 1:
                            mc.interactionManager.clickSlot(1, 1, 1, SlotActionType.PICKUP, mc.player);
                            incrementCraftStage();
                            break;
                        case 2:
                            mc.interactionManager.clickSlot(1, 2, 1, SlotActionType.PICKUP, mc.player);
                            incrementCraftStage();
                            break;
                        case 3:
                            mc.interactionManager.clickSlot(1, 3, 1, SlotActionType.PICKUP, mc.player);
                            incrementCraftStage();
                            break;
                        case 4:
                            mc.interactionManager.clickSlot(1, woodSlot, 0, SlotActionType.PICKUP, mc.player);
                            incrementCraftStage();
                            break;
                        case 5:
                            mc.interactionManager.clickSlot(1, 4, 1, SlotActionType.PICKUP, mc.player);
                            incrementCraftStage();
                            break;
                        case 6:
                            mc.interactionManager.clickSlot(1, 5, 1, SlotActionType.PICKUP, mc.player);
                            incrementCraftStage();
                            break;
                        case 7:
                            mc.interactionManager.clickSlot(1, 6, 1, SlotActionType.PICKUP, mc.player);
                            incrementCraftStage();
                            break;
                        case 8:
                            mc.interactionManager.clickSlot(1, InventoryUtil.findEmptySlot(), 0, SlotActionType.PICKUP, mc.player);
                            incrementCraftStage();
                            break;
                        case 9:
                            mc.interactionManager.clickSlot(1, 0, 0, SlotActionType.QUICK_MOVE, mc.player);
                            incrementCraftStage();
                            shouldCraft = false;
                            break;
                    }*/
                }
            }
        } else if (event.getStage() == Stage.POST && finalPos != null) {
            BlockPos support = finalPos.down();
            Vec3d hitVec = me.earth.earthhack.impl.util.helpers.blocks
                    .BlockPlacingModule.faceHitVec(support, Direction.UP);
            PacketUtil.sneak(true);
            InventoryUtil.switchTo(bedSlot);
            // rightClickBlock sends its own real look packet; do not let the
            // pending motion spoof overwrite it.
            shouldRotate.set(false);
            rightClickBlock(support, hitVec, bedSlot == -2 ? Hand.OFF_HAND : Hand.MAIN_HAND, Direction.UP, packet.getValue());
            PacketUtil.sneak(false);
            placeTimer.reset();
            finalPos = null;
        }
    }

    public void recheckBedSlots(int woolSlot, int woodSlot) {
        for (int i = 1; i <= 3; i++) {
            if (mc.player.currentScreenHandler.getStacks().get(i) == ItemStack.EMPTY) {
                mc.interactionManager.clickSlot(1, woolSlot, 0, SlotActionType.PICKUP, mc.player);
                mc.interactionManager.clickSlot(1, i, 1, SlotActionType.PICKUP, mc.player);
                mc.interactionManager.clickSlot(1, woolSlot, 0, SlotActionType.PICKUP, mc.player);
            }
        }
        for (int i = 4; i <= 6; i++) {
            if (mc.player.currentScreenHandler.getStacks().get(i) == ItemStack.EMPTY) {
                mc.interactionManager.clickSlot(1, woodSlot, 0, SlotActionType.PICKUP, mc.player);
                mc.interactionManager.clickSlot(1, i, 1, SlotActionType.PICKUP, mc.player);
                mc.interactionManager.clickSlot(1, woodSlot, 0, SlotActionType.PICKUP, mc.player);
            }
        }
    }

    public void incrementCraftStage() {
        if (craftTimer.passed(craftDelay.getValue())) {
            // lastCraftStage = craftStage;
            craftStage++;
            if (craftStage > 9) {
                craftStage = 0;
            }
            craftTimer.reset();
        }
    }

    private void doBedBomb() {
        switch (logic.getValue()) {
            case BREAKPLACE:
                mapBeds();
                breakBeds();
                placeBeds();
                break;
            case PLACEBREAK:
                mapBeds();
                placeBeds();
                breakBeds();
                break;
        }
    }

    public static float[] getLegitRotations(Vec3d vec) {
        Vec3d eyesPos = PositionUtil.getEyePos();
        double diffX = vec.x - eyesPos.x;
        double diffY = vec.y - eyesPos.y;
        double diffZ = vec.z - eyesPos.z;
        double diffXZ = Math.sqrt(diffX * diffX + diffZ * diffZ);

        float yaw = (float) Math.toDegrees(Math.atan2(diffZ, diffX)) - 90F;
        float pitch = (float) -Math.toDegrees(Math.atan2(diffY, diffXZ));

        return new float[] {
                mc.player.getYaw() + MathHelper.wrapDegrees(yaw - mc.player.getYaw()),
                mc.player.getPitch() + MathHelper.wrapDegrees(pitch - mc.player.getPitch())
        };
    }

    private void breakBeds() {
        if (explode.getValue() && breakTimer.passed(breakDelay.getValue())) {
            if (breakMode.getValue() == BreakLogic.CALC) {
                if (maxPos != null) {
                    //PacketUtil.sneak(false);
                    //BlockUtil.rightClickBlockLegit(maxPos, range.getValue(), rotate.getValue() && !place.getValue(), Hand.MAIN_HAND, yaw, pitch, shouldRotate, true);
                    Vec3d hitVec = new Vec3d(maxPos).add(0.5, 0.5, 0.5);
                    float[] rotations = getLegitRotations(hitVec);
                    yaw.set(rotations[0]);
                    if (rotate.getValue()) {
                        shouldRotate.set(true);
                        pitch.set(rotations[1]);
                    }
                    BlockHitResult result = mc.world.raycast(new net.minecraft.world.RaycastContext(new Vec3d(mc.player.getX(), mc.player.getY() + mc.player.getEyeHeight(mc.player.getPose()), mc.player.getZ()), new Vec3d(maxPos.getX() + .5, maxPos.getY() - .5d, maxPos.getZ() + .5), net.minecraft.world.RaycastContext.ShapeType.COLLIDER, net.minecraft.world.RaycastContext.FluidHandling.NONE, net.minecraft.block.ShapeContext.absent()));
                    Direction facing = (result == null
                            || result.getType() != net.minecraft.util.hit.HitResult.Type.BLOCK
                            || result.getSide() == null) ? Direction.UP : result.getSide();
                    //if (mc.player.isSneaking()) {
                    rightClickBlock(maxPos, hitVec, Hand.MAIN_HAND, facing, true);
                    //PacketUtil.sneak(true);
                    //}
                    breakTimer.reset();
                }
            } else {
                for (BlockEntity entityBed : mc.world.getBlockEntities()) {
                    if (!(entityBed instanceof BedBlockEntity)) continue;
                    if (mc.player.squaredDistanceTo(net.minecraft.util.math.Vec3d.ofCenter(entityBed.getPos())) > MathUtil.square(breakRange.getValue())) continue;
                    //PacketUtil.sneak(false);
                    Vec3d hitVec = new Vec3d(entityBed.getPos()).add(0.5, 0.5, 0.5);
                    //BlockUtil.rightClickBlockLegit(maxPos, range.getValue(), rotate.getValue() && !place.getValue(), Hand.MAIN_HAND, yaw, pitch, shouldRotate, true);
                    float[] rotations = getLegitRotations(hitVec);
                    yaw.set(rotations[0]);
                    if (rotate.getValue()) {
                        shouldRotate.set(true);
                        pitch.set(rotations[1]);
                    }
                    BlockHitResult result = mc.world.raycast(new net.minecraft.world.RaycastContext(new Vec3d(mc.player.getX(), mc.player.getY() + mc.player.getEyeHeight(mc.player.getPose()), mc.player.getZ()), new Vec3d(entityBed.getPos().getX() + .5, entityBed.getPos().getY() - .5d, entityBed.getPos().getZ() + .5), net.minecraft.world.RaycastContext.ShapeType.COLLIDER, net.minecraft.world.RaycastContext.FluidHandling.NONE, net.minecraft.block.ShapeContext.absent()));
                    //if (mc.player.isSneaking()) {
                    Direction facing = (result == null
                            || result.getType() != net.minecraft.util.hit.HitResult.Type.BLOCK
                            || result.getSide() == null) ? Direction.UP : result.getSide();
                    rightClickBlock(entityBed.getPos(), hitVec, Hand.MAIN_HAND, facing, true);
                    //PacketUtil.sneak(true);
                    //}
                    breakTimer.reset();
                }
            }
        }
    }

    public static boolean cantTakeDamage(boolean suicide) {
        return mc.player.getAbilities().creativeMode || suicide;
    }

    private void mapBeds() {
        maxPos = null;
        float maxDamage = 0.5f;

        if (removeTiles.getValue()) {
            List<BedData> removedBlocks = new ArrayList<>();
            for (BlockEntity tile : mc.world.getBlockEntities()) {
                if (tile instanceof BedBlockEntity) {
                    BedBlockEntity bed = (BedBlockEntity) tile;
                    BedData data = new BedData(tile.getPos(), mc.world.getBlockState(tile.getPos()), bed, mc.world.getBlockState(bed.getPos()).get(net.minecraft.block.BedBlock.PART) == net.minecraft.block.enums.BedPart.HEAD);
                    removedBlocks.add(data);
                }
            }

            for (BedData data : removedBlocks) {
                mc.world.removeBlock(data.getPos(), false);
                //data.getEntity().onChunkUnload();
            }

            for (BedData data : removedBlocks) {
                if (data.isHeadPiece()) {
                    BlockPos pos = data.getPos();
                    if (mc.player.squaredDistanceTo(net.minecraft.util.math.Vec3d.ofCenter(pos)) <= MathUtil.square(breakRange.getValue())) {
                        float selfDamage = DamageUtil.calculate(pos, mc.player);
                        if (selfDamage + 1.0 < EntityUtil.getHealth(mc.player) || cantTakeDamage(suicide.getValue())) {
                            for (PlayerEntity player : new java.util.ArrayList<net.minecraft.entity.player.PlayerEntity>(mc.world.getPlayers())) {
                                if (player.squaredDistanceTo(net.minecraft.util.math.Vec3d.ofCenter(pos)) < MathUtil.square((range.getValue())) && EntityUtil.isValid(player, (range.getValue() + breakRange.getValue()))) {
                                    float damage = DamageUtil.calculate(pos, player);
                                    if (damage > selfDamage || (damage > minDamage.getValue() && cantTakeDamage(suicide.getValue())) || damage > EntityUtil.getHealth(player)) {
                                        if (damage > maxDamage) {
                                            maxDamage = damage;
                                            maxPos = pos;
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            for (BedData data : removedBlocks) {
                //mc.world.addTileEntity(data.getEntity());
                mc.world.setBlockState(data.getPos(), data.getState());
            }
        } else {
            for(BlockEntity tile : mc.world.getBlockEntities()) {
                if (tile instanceof BedBlockEntity) {
                    BedBlockEntity bed = (BedBlockEntity) tile;
                    //You could make a check here if the headpiece is out of range get the footpiece and click that blabla whatever
                    if (mc.world.getBlockState(bed.getPos()).get(net.minecraft.block.BedBlock.PART) == net.minecraft.block.enums.BedPart.HEAD) { //Damage comes from the headpiece
                        BlockPos pos = bed.getPos();
                        if (mc.player.squaredDistanceTo(net.minecraft.util.math.Vec3d.ofCenter(pos)) <= MathUtil.square(breakRange.getValue())) {
                            float selfDamage = DamageUtil.calculate(pos, mc.player);
                            //added 1.0 for some more safety
                            if (selfDamage + 1.0 < EntityUtil.getHealth(mc.player) || cantTakeDamage(suicide.getValue())) {
                                for (PlayerEntity player : new java.util.ArrayList<net.minecraft.entity.player.PlayerEntity>(mc.world.getPlayers())) {
                                    if (player.squaredDistanceTo(net.minecraft.util.math.Vec3d.ofCenter(pos)) < MathUtil.square((range.getValue())) && EntityUtil.isValid(player, (range.getValue() + breakRange.getValue()))) {
                                        float damage = DamageUtil.calculate(pos, player);
                                        if (damage > selfDamage || (damage > minDamage.getValue() && cantTakeDamage(suicide.getValue())) || damage > EntityUtil.getHealth(player)) {
                                            if (damage > maxDamage) {
                                                maxDamage = damage;
                                                maxPos = pos;
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private void placeBeds() {
        if (place.getValue() && placeTimer.passed(placeDelay.getValue()) && maxPos == null) {
            bedSlot = findBedSlot();
            if (bedSlot == -1) {
                if (mc.player.getOffHandStack().getItem() == Items.RED_BED) {
                    bedSlot = -2;
                } else {
                    if (craft.getValue() && !shouldCraft && EntityUtil.getClosestEnemy(new java.util.ArrayList<net.minecraft.entity.player.PlayerEntity>(mc.world.getPlayers())) != null) {
                        doBedCraft();
                    }
                    return;
                }
            }

            target = EntityUtil.getClosestEnemy(new java.util.ArrayList<net.minecraft.entity.player.PlayerEntity>(mc.world.getPlayers()));
            if (target != null && target.squaredDistanceTo(mc.player) < 49) {
                BlockPos targetPos = BlockPos.ofFloored(target.getEntityPos());
                placeBed(targetPos, true);
                if (craft.getValue()) {
                    doBedCraft();
                }
            }
        }
    }

    private void placeBed(BlockPos pos, boolean firstCheck) {
        if (mc.world.getBlockState(pos).getBlock() == Blocks.RED_BED) {
            return;
        }

        float damage = DamageUtil.calculate(pos, mc.player);
        if (damage > EntityUtil.getHealth(mc.player) + 0.5) {
            if (firstCheck && oneDot15.getValue()) {
                placeBed(pos.up(), false);
            }
            return;
        }

        if (!mc.world.getBlockState(pos).isReplaceable()) {
            if (firstCheck && oneDot15.getValue()) {
                placeBed(pos.up(), false);
            }
            return;
        }

        List<BlockPos> positions = new ArrayList<>();
        Map<BlockPos, Direction> facings = new HashMap<>();
        for (Direction facing : Direction.values()) {
            if (facing == Direction.DOWN || facing == Direction.UP) {
                continue;
            }

            BlockPos position = pos.offset(facing);
            if (mc.player.squaredDistanceTo(net.minecraft.util.math.Vec3d.ofCenter(position)) <= MathUtil.square(placeRange.getValue()) && mc.world.getBlockState(position).isReplaceable() && !mc.world.getBlockState(position.down()).isReplaceable()) {
                positions.add(position);
                facings.put(position, facing.getOpposite());
            }
        }

        if (positions.isEmpty()) {
            if (firstCheck && oneDot15.getValue()) {
                placeBed(pos.up(), false);
            }
            return;
        }

        positions.sort(Comparator.comparingDouble(pos2 -> mc.player.squaredDistanceTo(net.minecraft.util.math.Vec3d.ofCenter(pos2))));
        finalPos = positions.get(0);
        finalFacing = facings.get(finalPos);
        float[] rotation = simpleFacing(finalFacing);
        if (!sendRotationPacket && extraPacket.getValue()) {
            faceYawAndPitch(rotation[0], rotation[1]);
            sendRotationPacket = true;
        }

        yaw.set(rotation[0]);
        pitch.set(rotation[1]);
        shouldRotate.set(true);

        if (current != null)
        {
            current.setYaw(rotation[0]);
            current.setPitch(rotation[1]);
        }
    }

    public static void faceYawAndPitch(float yaw, float pitch) {
        mc.player.networkHandler.sendPacket(new PlayerMoveC2SPacket.LookAndOnGround(yaw, pitch, mc.player.isOnGround(), false));
    }

    public static float[] simpleFacing(Direction facing) {
        switch(facing) {
            case DOWN:
                return new float[]{mc.player.getYaw(), 90.0f};
            case UP:
                return new float[]{mc.player.getYaw(), -90.0f};
            case NORTH:
                return new float[]{180.0f, 0.0f};
            case SOUTH:
                return new float[]{0.0f, 0.0f};
            case WEST:
                return new float[]{90.0f, 0.0f};
            default:
                return new float[]{270.0f, 0.0f};
        }
    }

    @Override
    public String getDisplayInfo() {
        if (target != null) {
            return target.getName().getString();
        }
        return null;
    }

    public static List<BlockPos> getSphere(BlockPos pos, float r, int h, boolean hollow, boolean sphere, int plus_y) {
        List<BlockPos> circleblocks = new ArrayList<>();
        int cx = pos.getX();
        int cy = pos.getY();
        int cz = pos.getZ();
        for (int x = cx - (int) r; x <= cx + r; x++) {
            for (int z = cz - (int) r; z <= cz + r; z++) {
                for (int y = (sphere ? cy - (int) r : cy); y < (sphere ? cy + r : cy + h); y++) {
                    double dist = (cx - x) * (cx - x) + (cz - z) * (cz - z) + (sphere ? (cy - y) * (cy - y) : 0);
                    if (dist < r * r && !(hollow && dist < (r - 1) * (r - 1))) {
                        BlockPos l = new BlockPos(x, y + plus_y, z);
                        circleblocks.add(l);
                    }
                }
            }
        }
        return circleblocks;
    }

    public static List<BlockPos> getBlockSphere(float breakRange, Class<?> clazz) {
        DefaultedList<BlockPos> positions = DefaultedList.of();
        positions.addAll(getSphere(mc.player.getBlockPos(), breakRange, (int)breakRange, false, true, 0).stream().filter(pos -> clazz.isInstance(mc.world.getBlockState(pos).getBlock())).collect(Collectors.toList()));
        return positions;
    }

    public static int isPositionPlaceable(BlockPos pos, boolean rayTrace) {
        return isPositionPlaceable(pos, rayTrace, true);
    }

    public static boolean rayTracePlaceCheck(BlockPos pos, boolean shouldCheck, float height) {
        return !shouldCheck || mc.world.raycast(new net.minecraft.world.RaycastContext(new Vec3d(mc.player.getX(), mc.player.getY() + (double)mc.player.getEyeHeight(mc.player.getPose()), mc.player.getZ()), new Vec3d(pos.getX(), pos.getY() + height, pos.getZ()), net.minecraft.world.RaycastContext.ShapeType.COLLIDER, net.minecraft.world.RaycastContext.FluidHandling.NONE, net.minecraft.block.ShapeContext.absent())).getType() == net.minecraft.util.hit.HitResult.Type.MISS;
    }

    public static List<Direction> getPossibleSides(BlockPos pos) {
        List<Direction> facings = new ArrayList<>();
        if (mc.world == null || pos == null) {
            return facings;
        }

        for (Direction side : Direction.values()) {
            BlockPos neighbour = pos.offset(side);
            BlockState blockState = mc.world.getBlockState(neighbour);
            if (blockState != null && blockState.isSolid()) {
                if (!blockState.isReplaceable()) {
                    facings.add(side);
                }
            }
        }
        return facings;
    }

    public static boolean canBeClicked(BlockPos pos) {
        return getState(pos).isSolid();
    }

    private static Block getBlock(BlockPos pos) {
        return getState(pos).getBlock();
    }

    private static BlockState getState(BlockPos pos) {
        return mc.world.getBlockState(pos);
    }


    public static int isPositionPlaceable(BlockPos pos, boolean rayTrace, boolean entityCheck) {
        Block block = mc.world.getBlockState(pos).getBlock();
        if (!(block instanceof AirBlock) && !(block instanceof FluidBlock) && !(block == Blocks.TALL_GRASS) && !(block == Blocks.FIRE) && !(block == Blocks.DEAD_BUSH) && !(block instanceof SnowBlock)) {
            return 0;
        }

        if (!rayTracePlaceCheck(pos, rayTrace, 0.0f)) {
            return -1;
        }

        if (entityCheck) {
            for (Entity entity : mc.world.getEntitiesByType(net.minecraft.util.TypeFilter.instanceOf(Entity.class), new Box(pos), entity -> true)) {
                if (!(entity instanceof ItemEntity) && !(entity instanceof ExperienceOrbEntity)) {
                    return 1;
                }
            }
        }

        for(Direction side : getPossibleSides(pos)) {
            if (canBeClicked(pos.offset(side))) {
                return 3;
            }
        }

        return 2;
    }

    public static Direction getFirstFacing(BlockPos pos) {
        for(Direction facing : getPossibleSides(pos)) {
            return facing;
        }
        return null;
    }

    public static boolean placeBlock(BlockPos pos, Hand hand, boolean rotate, boolean packet, boolean isSneaking) {
        boolean sneaking = false;
        Direction side = getFirstFacing(pos);
        if (side == null) {
            return isSneaking;
        }

        BlockPos neighbour = pos.offset(side);
        Direction opposite = side.getOpposite();

        Vec3d hitVec = new Vec3d(neighbour).add(0.5, 0.5, 0.5).add(new Vec3d(opposite.getVector()).multiply(0.5));
        Block neighbourBlock = mc.world.getBlockState(neighbour).getBlock();

        if (!mc.player.isSneaking() && (SpecialBlocks.BAD_BLOCKS.contains(neighbourBlock) || SpecialBlocks.SHULKERS.contains(neighbourBlock))) {
            PacketUtil.sneak(true);
            mc.player.setSneaking(true);
            sneaking = true;
        }

        if (rotate) {
            faceVector(hitVec, true);
        }

        rightClickBlock(neighbour, hitVec, hand, opposite, packet);
        mc.player.swingHand(Hand.MAIN_HAND);
        return sneaking || isSneaking;
    }

    public static void faceVector(Vec3d vec, boolean normalizeAngle) {
        float[] rotations = getLegitRotations(vec);
        mc.player.networkHandler.sendPacket(new PlayerMoveC2SPacket.LookAndOnGround(rotations[0], normalizeAngle ? MathHelper.wrapDegrees(rotations[1]) : rotations[1], mc.player.isOnGround(), false));
    }

    public void doBedCraft() {
        int woolSlot = findInventoryWool();
        int woodSlot = InventoryUtil.findInInventory(s -> s.getItem() instanceof BlockItem && s.isIn(ItemTags.PLANKS), true);
        if (woolSlot == -1 || woodSlot == -1) {
            if (mc.currentScreen instanceof CraftingScreen) {
                mc.setScreen(null);
                mc.currentScreen = null;
            }
            return;
        }
        if (placeCraftingTable.getValue() && getBlockSphere(tableRange.getValue() - 1, net.minecraft.block.CraftingTableBlock.class).size() == 0) {
            List<BlockPos> targets = getSphere(mc.player.getBlockPos(), tableRange.getValue(), tableRange.getValue().intValue(), false, true, 0)
                    .stream()
                    .filter(pos -> isPositionPlaceable(pos, false) == 3)
                    .sorted(Comparator.comparingInt(pos -> -safety(pos)))
                    .collect(Collectors.toList());
            if (!targets.isEmpty()) {
                BlockPos target = targets.get(0);
                int tableSlot = InventoryUtil.findInInventory(s -> s.getItem() instanceof BlockItem && s.isIn(ItemTags.PLANKS), true);
                if (tableSlot != -1) {
                    mc.player.getInventory().setSelectedSlot(tableSlot);
                    /*float[] rotations = RotationUtil.getLegitRotations(new Vec3d(target));
                    yaw.set(rotations[0]);
                    if (rotate.getValue()) {
                        shouldRotate.set(true);
                        pitch.set(rotations[1]);
                    }*/
                    placeBlock(target, Hand.MAIN_HAND, rotate.getValue(), true, false);
                } else {
                    if (craftTable.getValue()) {
                        craftTable();
                    }
                    tableSlot = InventoryUtil.findInHotbar(s -> s.getItem() instanceof BlockItem && s.isIn(ItemTags.PLANKS));
                    if (tableSlot != -1 && tableSlot != -2) {
                        mc.player.getInventory().setSelectedSlot(tableSlot);
                        placeBlock(target, Hand.MAIN_HAND, rotate.getValue(), true, false);
                    }
                    /*float[] rotations = RotationUtil.getLegitRotations(new Vec3d(target));
                    yaw.set(rotations[0]);
                    if (rotate.getValue()) {
                        shouldRotate.set(true);
                        pitch.set(rotations[1]);
                    }*/
                }
            }
        }
        if (openCraftingTable.getValue()) {
            List<BlockPos> tables = getBlockSphere(tableRange.getValue(), net.minecraft.block.CraftingTableBlock.class);
            tables.sort(Comparator.comparingDouble(pos -> mc.player.squaredDistanceTo(net.minecraft.util.math.Vec3d.ofCenter(pos))));
            if (!tables.isEmpty() && !(mc.currentScreen instanceof CraftingScreen)) {
                BlockPos target = tables.get(0);
                PacketUtil.sneak(false);
                // BlockUtil.rightClickBlock(target, tableRange.getValue(), rotate.getValue() && !place.getValue(), Hand.MAIN_HAND, yaw, pitch, shouldRotate, true);
                if (mc.player.squaredDistanceTo(net.minecraft.util.math.Vec3d.ofCenter(target)) > MathUtil.square(breakRange.getValue())) return;
                //PacketUtil.sneak(false);
                Vec3d hitVec = new Vec3d(target); // .add(0.5, 0.5, 0.5);
                //BlockUtil.rightClickBlockLegit(maxPos, range.getValue(), rotate.getValue() && !place.getValue(), Hand.MAIN_HAND, yaw, pitch, shouldRotate, true);
                float[] rotations = getLegitRotations(hitVec);
                yaw.set(rotations[0]);
                if (rotate.getValue()) {
                    shouldRotate.set(true);
                    pitch.set(rotations[1]);
                }
                BlockHitResult result = mc.world.raycast(new net.minecraft.world.RaycastContext(new Vec3d(mc.player.getX(), mc.player.getY() + mc.player.getEyeHeight(mc.player.getPose()), mc.player.getZ()), new Vec3d(target.getX() + .5, target.getY() - .5d, target.getZ() + .5), net.minecraft.world.RaycastContext.ShapeType.COLLIDER, net.minecraft.world.RaycastContext.FluidHandling.NONE, net.minecraft.block.ShapeContext.absent()));
                //if (mc.player.isSneaking()) {
                Direction facing = (result == null
                            || result.getType() != net.minecraft.util.hit.HitResult.Type.BLOCK
                            || result.getSide() == null) ? Direction.UP : result.getSide();
                rightClickBlock(target, hitVec, Hand.MAIN_HAND, facing, true);
                //PacketUtil.sneak(true);
                //}
                breakTimer.reset();
                if (mc.player.isSneaking()) {
                    PacketUtil.sneak(true);
                }
            }
            shouldCraft = mc.currentScreen instanceof CraftingScreen;
            craftStage = 0;
            craftTimer.reset();
            /*if (mc.currentScreen instanceof CraftingScreen) {
                mc.player.networkHandler.sendPacket(new CraftRecipeRequestC2SPacket(mc.player.currentScreenHandler.syncId, CraftingManager.getRecipe(new Identifier("white_bed")), true));
                mc.interactionManager.clickSlot(mc.player.currentScreenHandler.syncId, 0, 0, SlotActionType.QUICK_MOVE, mc.player);
                mc.interactionManager.updateController();
            }*/
        }
    }

    public void craftTable() {
        int woodSlot = InventoryUtil.findInInventory(s -> s.getItem() instanceof BlockItem && s.isIn(ItemTags.PLANKS), true);
        if (woodSlot != -1) {
            mc.interactionManager.clickSlot(0, woodSlot, 0, SlotActionType.PICKUP, mc.player);
            mc.interactionManager.clickSlot(0, 1, 1, SlotActionType.PICKUP, mc.player);
            mc.interactionManager.clickSlot(0, 2, 1, SlotActionType.PICKUP, mc.player);
            mc.interactionManager.clickSlot(0, 3, 1, SlotActionType.PICKUP, mc.player);
            mc.interactionManager.clickSlot(0, 4, 1, SlotActionType.PICKUP, mc.player);
            mc.interactionManager.clickSlot(0, 0, 0, SlotActionType.QUICK_MOVE, mc.player);
            int table = InventoryUtil.findInInventory(s -> s.getItem() instanceof BlockItem && s.isIn(ItemTags.PLANKS), true);
            if (table != -1) {
                mc.interactionManager.clickSlot(0, table, 0, SlotActionType.PICKUP, mc.player);
                mc.interactionManager.clickSlot(0, tableSlot.getValue(), 0, SlotActionType.PICKUP, mc.player);
                mc.interactionManager.clickSlot(0, table, 0, SlotActionType.PICKUP, mc.player);
            }
        }
    }

    private int findBedSlot() {
        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack == ItemStack.EMPTY) {
                continue;
            }

            if (stack.getItem() == Items.RED_BED) {
                return i;
            }
        }
        return -1;
    }

    public static class BedData {

        private final BlockPos pos;
        private final BlockState state;
        private final boolean isHeadPiece;
        private final BedBlockEntity entity;

        public BedData(BlockPos pos, BlockState state, BedBlockEntity bed, boolean isHeadPiece) {
            this.pos = pos;
            this.state = state;
            this.entity = bed;
            this.isHeadPiece = isHeadPiece;
        }

        public BlockPos getPos() {
            return pos;
        }

        public BlockState getState() {
            return state;
        }

        public boolean isHeadPiece() {
            return isHeadPiece;
        }

        public BedBlockEntity getEntity() {
            return entity;
        }
    }

    private int safety(BlockPos pos) {
        int safety = 0;
        for(Direction facing : Direction.values()) {
            if (!mc.world.getBlockState(pos.offset(facing)).isReplaceable()) {
                safety++;
            }
        }
        return safety;
    }

    public enum Logic {
        BREAKPLACE,
        PLACEBREAK
    }

    public enum BreakLogic {
        ALL,
        CALC
    }
}

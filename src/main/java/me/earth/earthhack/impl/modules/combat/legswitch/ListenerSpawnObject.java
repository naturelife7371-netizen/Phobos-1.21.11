package me.earth.earthhack.impl.modules.combat.legswitch;

import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.managers.Managers;
import me.earth.earthhack.impl.modules.combat.autocrystal.modes.ACRotate;
import me.earth.earthhack.impl.modules.combat.legswitch.modes.LegAutoSwitch;
import me.earth.earthhack.impl.util.math.rotation.RotationUtil;
import me.earth.earthhack.impl.util.minecraft.DamageUtil;
import me.earth.earthhack.impl.util.minecraft.InventoryUtil;
import me.earth.earthhack.impl.util.helpers.blocks.BlockPlacingModule;
import me.earth.earthhack.impl.util.network.PacketUtil;
import me.earth.earthhack.impl.util.thread.Locks;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.s2c.play.EntitySpawnS2CPacket;
import net.minecraft.util.math.Direction;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.Vec3d;

final class ListenerSpawnObject extends
        ModuleListener<LegSwitch, PacketEvent.Receive<EntitySpawnS2CPacket>>
{
    public ListenerSpawnObject(LegSwitch module)
    {
        super(module, PacketEvent.Receive.class, EntitySpawnS2CPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Receive<EntitySpawnS2CPacket> event)
    {
        ClientPlayerEntity player = mc.player;
        if (module.instant.getValue()
            && player != null
            && Managers.SWITCH.getLastSwitch() >= module.coolDown.getValue()
            && !DamageUtil.isWeaknessed()
            && module.timer.passed(module.delay.getValue())
            && event.getPacket().getEntityType() == net.minecraft.entity.EntityType.END_CRYSTAL)
        {
            EntitySpawnS2CPacket packet = event.getPacket();
            LegConstellation constellation = module.constellation;
            if (constellation != null
                && !constellation.firstNeedsObby // TODO: make it place asnyc?
                && !constellation.secondNeedsObby
                && (InventoryUtil.isHolding(Items.END_CRYSTAL)
                    || module.autoSwitch.getValue() != LegAutoSwitch.None))
            {
                double x = packet.getX();
                double y = packet.getY();
                double z = packet.getZ();
                BlockPos pos = BlockPos.ofFloored(x, y - 1, z);
                BlockPos previous = module.targetPos;
                if (!pos.equals(previous))
                {
                    return;
                }

                BlockPos targetPos = constellation.firstPos.equals(previous)
                                            ? constellation.secondPos
                                            : constellation.firstPos;
                EndCrystalEntity entity =
                        new EndCrystalEntity(mc.world, x, y, z);

                if (!module.rotate.getValue().noRotate(ACRotate.Break)
                        && !RotationUtil.isLegit(entity)
                    || !module.rotate.getValue().noRotate(ACRotate.Place)
                        && !RotationUtil.isLegit(targetPos))
                {
                    return;
                }

                BlockHitResult result =
                        RotationUtil.rayTraceTo(targetPos, mc.world);

                if (result == null)
                {
                    result = new BlockHitResult(
                            BlockPlacingModule.faceHitVec(targetPos, Direction.UP),
                            Direction.UP, targetPos, false);
                }

                entity.setUuid(packet.getUuid());
                entity.setId(packet.getEntityId());
                entity.setShowBottom(false);

                int slot = InventoryUtil.findHotbarItem(Items.END_CRYSTAL);
                BlockHitResult finalResult = result;
                Locks.acquire(Locks.PLACE_SWITCH_LOCK, () ->
                {
                    int last = player.getInventory().getSelectedSlot();
                    Hand hand = player.getMainHandStack().getItem()
                                        == Items.END_CRYSTAL || slot != -2
                                    ? Hand.MAIN_HAND
                                    : Hand.OFF_HAND;

                    PacketUtil.doRotation(entity);
                    player.networkHandler.sendPacket(
                            PlayerInteractEntityC2SPacket.attack(entity, mc.player.isSneaking()));
                    player.networkHandler.sendPacket(
                            new HandSwingC2SPacket(Hand.MAIN_HAND));

                    InventoryUtil.switchTo(slot);

                    PacketUtil.doRotation(finalResult.getPos());
                    player.networkHandler.sendPacket(
                        PacketUtil.placePacket(hand,
                            new BlockHitResult(
                                finalResult.getPos(),
                                finalResult.getSide(), targetPos, false)));

                    player.networkHandler.sendPacket(
                        new HandSwingC2SPacket(hand));

                    if (last != slot
                        && module.autoSwitch.getValue() != LegAutoSwitch.Keep)
                    {
                        InventoryUtil.switchTo(last);
                    }
                });

                module.targetPos = targetPos;
                if (module.setDead.getValue())
                {
                    event.addPostEvent(() ->
                    {
                        if (mc.world != null)
                        {
                            Entity e =
                                mc.world.getEntityById(packet.getEntityId());
                            if (e != null)
                            {
                                Managers.SET_DEAD.setDead(e);
                            }
                        }
                    });
                }

                module.timer.reset(module.delay.getValue());
            }
        }
    }

}

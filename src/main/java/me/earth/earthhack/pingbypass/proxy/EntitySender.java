package me.earth.earthhack.pingbypass.proxy;

import com.mojang.datafixers.util.Pair;
import me.earth.earthhack.pingbypass.protocol.s2c.S2CWorldTickPacket;
import net.minecraft.block.Block;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.AreaEffectCloudEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.EyeOfEnderEntity;
import net.minecraft.entity.FallingBlockEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Ownable;
import net.minecraft.entity.TntEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.decoration.LeashKnotEntity;
import net.minecraft.entity.decoration.painting.PaintingEntity;
import net.minecraft.entity.mob.EvokerFangsEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.projectile.AbstractFireballEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.projectile.FireworkRocketEntity;
import net.minecraft.entity.projectile.FishingBobberEntity;
import net.minecraft.entity.projectile.LlamaSpitEntity;
import net.minecraft.entity.projectile.ShulkerBulletEntity;
import net.minecraft.entity.projectile.SpectralArrowEntity;
import net.minecraft.entity.projectile.thrown.EggEntity;
import net.minecraft.entity.projectile.thrown.EnderPearlEntity;
import net.minecraft.entity.projectile.thrown.ExperienceBottleEntity;
import net.minecraft.entity.projectile.thrown.PotionEntity;
import net.minecraft.entity.projectile.thrown.SnowballEntity;
import net.minecraft.entity.vehicle.AbstractMinecartEntity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.EntityAttributesS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityEquipmentUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityPassengersSetS2CPacket;
import net.minecraft.network.packet.s2c.play.EntitySpawnS2CPacket;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// TODO: Passengers, Leashes???
public class EntitySender {
    public static void sendEntities(ClientWorld world, ClientConnection manager) {
        List<Entity> entities = new ArrayList<>();
        List<Entity> weatherEffects = new ArrayList<>();

        for (Entity entity : world.getEntities()) {
            if (entity instanceof ClientPlayerEntity) {
                continue;
            }

            if (entity instanceof LightningEntity) {
                weatherEffects.add(entity);
            } else {
                entities.add(entity);
            }
        }

        for (Entity entity : entities) {
            manager.send(createSpawnPacket(entity));
        }

        for (Entity weatherEffect : weatherEffects) {
            manager.send(createSpawnPacket(weatherEffect));
        }

        manager.send(new S2CWorldTickPacket());

        for (Entity entity : world.getEntities()) {
            if (!entity.getPassengerList().isEmpty()) {
                manager.send(new EntityPassengersSetS2CPacket(entity));
            }

            if (entity instanceof LivingEntity living) {
                for (EquipmentSlot entityequipmentslot : EquipmentSlot.values()) {
                    ItemStack itemstack = living.getEquippedStack(entityequipmentslot);

                    if (!itemstack.isEmpty()) {
                        manager.send(new EntityEquipmentUpdateS2CPacket(
                            entity.getId(), Collections.singletonList(
                                Pair.of(entityequipmentslot, itemstack))));
                    }
                }
            }

            if (entity instanceof LivingEntity living) {
                manager.send(new EntityAttributesS2CPacket(
                    entity.getId(), living.getAttributes().getAttributesToSend()));
            }
        }
    }

    // TF mojang
    public static Packet<?> createSpawnPacket(Entity entity)
    {
        if (entity instanceof OtherClientPlayerEntity)
        {
            return spawn(entity);
        }
        else if (entity instanceof MobEntity)
        {
            return spawn(entity);
        }
        else if (entity instanceof PaintingEntity painting)
        {
            return new EntitySpawnS2CPacket(painting,
                painting.getHorizontalFacing().getIndex(),
                painting.getAttachedBlockPos());
        }
        else if (entity instanceof ItemEntity)
        {
            return spawn(entity);
        }
        else if (entity instanceof AbstractMinecartEntity)
        {
            return spawn(entity);
        }
        else if (entity instanceof BoatEntity)
        {
            return spawn(entity);
        }
        else if (entity instanceof ExperienceOrbEntity)
        {
            return spawn(entity);
        }
        else if (entity instanceof FishingBobberEntity)
        {
            return spawn(entity, ownerId(entity));
        }
        else if (entity instanceof SpectralArrowEntity)
        {
            return spawn(entity, ownerId(entity));
        }
        else if (entity instanceof ArrowEntity)
        {
            return spawn(entity, ownerId(entity));
        }
        else if (entity instanceof SnowballEntity)
        {
            return spawn(entity, ownerId(entity));
        }
        else if (entity instanceof LlamaSpitEntity)
        {
            return spawn(entity, ownerId(entity));
        }
        else if (entity instanceof PotionEntity)
        {
            return spawn(entity, ownerId(entity));
        }
        else if (entity instanceof ExperienceBottleEntity)
        {
            return spawn(entity, ownerId(entity));
        }
        else if (entity instanceof EnderPearlEntity)
        {
            return spawn(entity, ownerId(entity));
        }
        else if (entity instanceof EyeOfEnderEntity)
        {
            return spawn(entity);
        }
        else if (entity instanceof FireworkRocketEntity)
        {
            return spawn(entity, ownerId(entity));
        }
        else if (entity instanceof AbstractFireballEntity)
        {
            return spawn(entity, ownerId(entity));
        }
        else if (entity instanceof ShulkerBulletEntity)
        {
            return spawn(entity, ownerId(entity));
        }
        else if (entity instanceof EggEntity)
        {
            return spawn(entity, ownerId(entity));
        }
        else if (entity instanceof EvokerFangsEntity)
        {
            return spawn(entity, ownerId(entity));
        }
        else if (entity instanceof TntEntity)
        {
            return spawn(entity);
        }
        else if (entity instanceof EndCrystalEntity)
        {
            return spawn(entity);
        }
        else if (entity instanceof FallingBlockEntity fallingBlock)
        {
            return spawn(entity, Block.getRawIdFromState(fallingBlock.getBlockState()));
        }
        else if (entity instanceof ArmorStandEntity)
        {
            return spawn(entity);
        }
        else if (entity instanceof ItemFrameEntity frame)
        {
            return new EntitySpawnS2CPacket(frame,
                frame.getHorizontalFacing().getIndex(),
                frame.getAttachedBlockPos());
        }
        else if (entity instanceof LeashKnotEntity knot)
        {
            return new EntitySpawnS2CPacket(knot, 0, knot.getAttachedBlockPos());
        }
        else if (entity instanceof AreaEffectCloudEntity)
        {
            return spawn(entity);
        }
        else if (entity instanceof LightningEntity)
        {
            return spawn(entity);
        }
        else
        {
            throw new IllegalArgumentException("Don't know how to add " + entity.getClass() + "!");
        }
    }

    private static EntitySpawnS2CPacket spawn(Entity entity) {
        return spawn(entity, 0);
    }

    private static EntitySpawnS2CPacket spawn(Entity entity, int data) {
        return new EntitySpawnS2CPacket(
            entity.getId(),
            entity.getUuid(),
            entity.getX(),
            entity.getY(),
            entity.getZ(),
            entity.getPitch(),
            entity.getYaw(),
            entity.getType(),
            data,
            entity.getVelocity(),
            entity.getHeadYaw());
    }

    private static int ownerId(Entity entity) {
        if (entity instanceof Ownable ownable) {
            Entity owner = ownable.getOwner();
            return owner == null ? 0 : owner.getId();
        }

        return 0;
    }

}

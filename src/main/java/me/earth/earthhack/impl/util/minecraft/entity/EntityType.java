package me.earth.earthhack.impl.util.minecraft.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EyeOfEnderEntity;
import net.minecraft.entity.FallingBlockEntity;
import net.minecraft.entity.boss.WitherEntity;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraft.entity.mob.Angerable;
import net.minecraft.entity.mob.BlazeEntity;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.entity.mob.EndermanEntity;
import net.minecraft.entity.mob.EndermiteEntity;
import net.minecraft.entity.mob.EvokerEntity;
import net.minecraft.entity.mob.EvokerFangsEntity;
import net.minecraft.entity.mob.GhastEntity;
import net.minecraft.entity.mob.GiantEntity;
import net.minecraft.entity.mob.GuardianEntity;
import net.minecraft.entity.mob.IllusionerEntity;
import net.minecraft.entity.mob.SilverfishEntity;
import net.minecraft.entity.mob.SkeletonEntity;
import net.minecraft.entity.mob.SlimeEntity;
import net.minecraft.entity.mob.SpiderEntity;
import net.minecraft.entity.mob.StrayEntity;
import net.minecraft.entity.mob.VexEntity;
import net.minecraft.entity.mob.VindicatorEntity;
import net.minecraft.entity.mob.WitchEntity;
import net.minecraft.entity.mob.WitherSkeletonEntity;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.mob.ZombifiedPiglinEntity;
import net.minecraft.entity.passive.BatEntity;
import net.minecraft.entity.passive.ChickenEntity;
import net.minecraft.entity.passive.CowEntity;
import net.minecraft.entity.passive.DonkeyEntity;
import net.minecraft.entity.passive.HorseEntity;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.entity.passive.LlamaEntity;
import net.minecraft.entity.passive.MuleEntity;
import net.minecraft.entity.passive.OcelotEntity;
import net.minecraft.entity.passive.ParrotEntity;
import net.minecraft.entity.passive.PigEntity;
import net.minecraft.entity.passive.PolarBearEntity;
import net.minecraft.entity.passive.RabbitEntity;
import net.minecraft.entity.passive.SheepEntity;
import net.minecraft.entity.mob.SkeletonHorseEntity;
import net.minecraft.entity.passive.SnowGolemEntity;
import net.minecraft.entity.passive.SquidEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.entity.mob.ZombieHorseEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.AbstractFireballEntity;
import net.minecraft.entity.projectile.ShulkerBulletEntity;
import net.minecraft.entity.projectile.thrown.EnderPearlEntity;
import net.minecraft.entity.vehicle.AbstractMinecartEntity;
import net.minecraft.entity.vehicle.BoatEntity;

import java.awt.Color;
import java.util.function.Supplier;

public enum EntityType
{
    Animal(new Color(0, 200, 0, 255)),
    Monster(new Color(200, 60, 60, 255)),
    Player(new Color(255, 255, 255, 255)),
    Boss(new Color(40, 0, 255, 255)),
    Vehicle(new Color(200, 100, 0, 255)),
    Other(new Color(200, 100, 200, 255)),
    Entity(new Color(255, 255, 0, 255));

    private final Color color;

    EntityType(Color color)
    {
        this.color = color;
    }

    /** @return the Color belonging to the given EntityType. */
    public Color getColor()
    {
        return color;
    }

    /*------------------- Static Util -------------------*/
    public static Supplier<EntityType> getEntityType(Entity entity)
    {
        if (entity instanceof WolfEntity)
        {
            return () -> isAngryWolf((WolfEntity) entity)
                            ? Monster
                            : Animal;
        }

        if (entity instanceof EndermanEntity)
        {
            return () -> isAngryEnderMan((EndermanEntity) entity)
                            ? Monster
                            : Entity;
        }

        if (entity instanceof PolarBearEntity)
        {
            return () -> isAngryPolarBear((PolarBearEntity) entity)
                            ? Monster
                            : Animal;
        }

        if (entity instanceof ZombifiedPiglinEntity)
        {
            return () -> entity.getPitch() == 0.0F
                            && ((Angerable) entity).getAngerEndTime() <= 0
                            ? Monster
                            : Entity;
        }

        if (entity instanceof IronGolemEntity)
        {
            return () -> isAngryGolem((IronGolemEntity) entity)
                            ? Monster
                            : Entity;
        }

        if (entity instanceof VillagerEntity)
        {
            return () -> Entity;
        }

        if (entity instanceof RabbitEntity)
        {
            return () -> isFriendlyRabbit((RabbitEntity) entity)
                            ? Animal
                            : Monster;
        }

        if (isAnimal(entity))
        {
            return () -> Animal;
        }

        if (isMonster(entity))
        {
            return () -> Monster;
        }

        if (isPlayer(entity))
        {
            return () -> Player;
        }

        if (isVehicle(entity))
        {
            return () -> Vehicle;
        }

        if (isBoss(entity))
        {
            return () -> Boss;
        }

        if (isOther(entity))
        {
            return () -> Other;
        }

        return () -> Entity;
    }

    public static boolean isPlayer(Entity entity)
    {
        return entity instanceof PlayerEntity;
    }

    public static boolean isAnimal(Entity entity)
    {
        return entity instanceof PigEntity
                || entity instanceof ParrotEntity
                || entity instanceof CowEntity
                || entity instanceof SheepEntity
                || entity instanceof ChickenEntity
                || entity instanceof SquidEntity
                || entity instanceof BatEntity
                || entity instanceof VillagerEntity
                || entity instanceof OcelotEntity
                || entity instanceof HorseEntity
                || entity instanceof LlamaEntity
                || entity instanceof MuleEntity
                || entity instanceof DonkeyEntity
                || entity instanceof SkeletonHorseEntity
                || entity instanceof ZombieHorseEntity
                || entity instanceof SnowGolemEntity
                || entity instanceof RabbitEntity
                    && isFriendlyRabbit((RabbitEntity) entity);
    }

    public static boolean isMonster(Entity entity)
    {
        return entity instanceof CreeperEntity
                || entity instanceof IllusionerEntity
                || entity instanceof SkeletonEntity
                || entity instanceof ZombieEntity
                    && !(entity instanceof ZombifiedPiglinEntity)
                || entity instanceof BlazeEntity
                || entity instanceof SpiderEntity
                || entity instanceof WitchEntity
                || entity instanceof SlimeEntity
                || entity instanceof SilverfishEntity
                || entity instanceof GuardianEntity
                || entity instanceof EndermiteEntity
                || entity instanceof GhastEntity
                || entity instanceof EvokerEntity
                || entity instanceof net.minecraft.entity.mob.ShulkerEntity
                || entity instanceof WitherSkeletonEntity
                || entity instanceof StrayEntity
                || entity instanceof VexEntity
                || entity instanceof VindicatorEntity
                || entity instanceof PolarBearEntity
                    && !isAngryPolarBear((PolarBearEntity) entity)
                || entity instanceof WolfEntity
                    && !isAngryWolf((WolfEntity) entity)
                || entity instanceof ZombifiedPiglinEntity
                    && !isAngryPigMan(entity)
                || entity instanceof EndermanEntity
                    && !isAngryEnderMan((EndermanEntity) entity)
                || entity instanceof RabbitEntity
                    && !isFriendlyRabbit((RabbitEntity) entity)
                || entity instanceof IronGolemEntity
                    && !isAngryGolem((IronGolemEntity) entity);
    }

    public static boolean isBoss(Entity entity)
    {
        return entity instanceof EnderDragonEntity
                || entity instanceof WitherEntity
                || entity instanceof GiantEntity;
    }

    public static boolean isOther(Entity entity)
    {
        return entity instanceof net.minecraft.entity.decoration.EndCrystalEntity
                || entity instanceof EvokerFangsEntity
                || entity instanceof ShulkerBulletEntity
                || entity instanceof FallingBlockEntity
                || entity instanceof AbstractFireballEntity
                || entity instanceof EyeOfEnderEntity
                || entity instanceof EnderPearlEntity;
    }

    public static boolean isVehicle(Entity entity)
    {
        return entity instanceof BoatEntity || entity instanceof AbstractMinecartEntity;
    }

    public static boolean isAngryEnderMan(EndermanEntity enderman)
    {
        return enderman.isAngry();
    }

    public static boolean isAngryPigMan(Entity entity)
    {
        return entity instanceof ZombifiedPiglinEntity
                && entity.getPitch() == 0.0F
                && ((Angerable) entity).getAngerEndTime() <= 0;
    }

    public static boolean isAngryGolem(IronGolemEntity ironGolem)
    {
        return ironGolem.getPitch() == 0.0F;
    }

    public static boolean isAngryWolf(WolfEntity wolf)
    {
        return ((Angerable) wolf).hasAngerTime();
    }

    public static boolean isAngryPolarBear(PolarBearEntity polarBear)
    {
        return polarBear.getPitch() == 0.0f
                && ((Angerable) polarBear).getAngerEndTime() <= 0;
    }

    public static boolean isFriendlyRabbit(RabbitEntity rabbit)
    {
        return rabbit.getVariant() != RabbitEntity.Variant.EVIL;
    }

}

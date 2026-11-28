package me.earth.earthhack.impl.util.minecraft;

import net.minecraft.entity.Entity;
import net.minecraft.entity.FallingBlockEntity;
import net.minecraft.entity.EyeOfEnderEntity;
import net.minecraft.entity.boss.WitherEntity;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.mob.Angerable;
import net.minecraft.entity.mob.BlazeEntity;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.entity.mob.EndermanEntity;
import net.minecraft.entity.mob.EndermiteEntity;
import net.minecraft.entity.mob.EvokerEntity;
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
import net.minecraft.entity.mob.EvokerFangsEntity;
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
import net.minecraft.entity.vehicle.FurnaceMinecartEntity;
import net.minecraft.entity.vehicle.MinecartEntity;
import net.minecraft.entity.vehicle.TntMinecartEntity;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Predicate;

//TODO: Rework to be faster
public enum EntityType
{
    Animal(EntityType::isAnimal),
    Player(EntityType::isPlayer),
    Boss(EntityType::isBoss),
    Monster(EntityType::isMonster),
    Vehicle(EntityType::isVehicle),
    Other(EntityType::isOther);

    /**
     * Contains Entity classes that don't
     * have a translation key mapped to a Name.
     */
    private static final Map<Class<? extends Entity>, String> entityNames;

    static
    {
        entityNames = new HashMap<>();
        entityNames.put(ItemFrameEntity.class, "Item Frame");
        entityNames.put(net.minecraft.entity.decoration.EndCrystalEntity.class, "End Crystal");
        entityNames.put(MinecartEntity.class, "Minecart");
        entityNames.put(AbstractMinecartEntity.class, "Minecart");
        entityNames.put(FurnaceMinecartEntity.class, "Minecart with Furnace");
        entityNames.put(TntMinecartEntity.class, "Minecart with TNT");
        //TODO: All Entities without translation keys.
    }

    final Predicate<Entity> predicate;

    EntityType(Predicate<Entity> predicate)
    {
        this.predicate = predicate;
    }

    public boolean is(Entity entity)
    {
        return predicate.test(entity);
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
                || entity instanceof WolfEntity
                || entity instanceof RabbitEntity && isFriendlyRabbit(entity);
    }

    public static boolean isMonster(Entity entity)
    {
        return entity instanceof CreeperEntity
                || entity instanceof IllusionerEntity
                || entity instanceof SkeletonEntity
                || entity instanceof ZombieEntity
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
                || entity instanceof WolfEntity
                || entity instanceof EndermanEntity
                || entity instanceof RabbitEntity
                || entity instanceof IronGolemEntity;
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

    public static boolean isAngry(Entity entity)
    {
        return entity instanceof WolfEntity && isAngryWolf(entity)
                || entity instanceof PolarBearEntity && isAngryPolarBear(entity)
                || entity instanceof IronGolemEntity && isAngryGolem(entity)
                || entity instanceof EndermanEntity && isAngryEnderMan(entity)
                || entity instanceof ZombifiedPiglinEntity && isAngryPigMan(entity);
    }

    public static boolean isAngryEnderMan(Entity entity)
    {
        return entity instanceof EndermanEntity
                    && !((EndermanEntity)entity).isAngry();
    }

    public static boolean isAngryPigMan(Entity entity)
    {
        return entity instanceof ZombifiedPiglinEntity
                && entity.getPitch() == 0.0F
                && ((Angerable) entity).getAngerEndTime() <= 0;
    }

    public static boolean isAngryGolem(Entity entity)
    {
        return entity instanceof IronGolemEntity
                    && entity.getPitch() == 0.0F;
    }

    public static boolean isAngryWolf(Entity entity)
    {
        return entity instanceof WolfEntity && !((Angerable)entity).hasAngerTime();
    }

    public static boolean isAngryPolarBear(Entity entity)
    {
        return entity instanceof PolarBearEntity
                && entity.getPitch() == 0.0F
                && ((Angerable) entity).getAngerEndTime() <= 0;
    }

    public static boolean isFriendlyRabbit(Entity entity)
    {
        return entity instanceof RabbitEntity
                    && ((RabbitEntity)entity).getVariant() != RabbitEntity.Variant.EVIL;
    }

    public static String getName(Entity entity)
    {
        String name = entityNames.get(entity.getClass());
        if (name != null)
        {
            return name;
        }

        return entity.getName().getString();
    }

}

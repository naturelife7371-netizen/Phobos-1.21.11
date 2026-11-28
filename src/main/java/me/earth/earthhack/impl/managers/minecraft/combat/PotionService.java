package me.earth.earthhack.impl.managers.minecraft.combat;

import me.earth.earthhack.api.event.bus.SubscriberImpl;
import me.earth.earthhack.api.util.interfaces.Globals;
import me.earth.earthhack.impl.core.ducks.entity.IEntityPlayer;
import me.earth.earthhack.impl.event.listeners.ReceiveListener;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityTrackerUpdateS2CPacket;

public class PotionService extends SubscriberImpl implements Globals
{
    public PotionService()
    {
        this.listeners.add(new ReceiveListener<>(EntityStatusS2CPacket.class, e ->
        {
            if (e.getPacket().getStatus() == 35)
            {
                mc.execute(() -> onTotemPop(e.getPacket()));
            }
        }));

        this.listeners.add(new ReceiveListener<>(EntityTrackerUpdateS2CPacket.class,
            e -> mc.execute(() -> onEntityMetaData(e.getPacket()))));
    }

    public void onTotemPop(EntityStatusS2CPacket packet)
    {
        if (mc.world == null)
        {
            return;
        }

        Entity entity = packet.getEntity(mc.world);
        if (entity instanceof LivingEntity)
        {
            LivingEntity base = (LivingEntity) entity;
            base.clearStatusEffects();
            base.addStatusEffect(
                    new StatusEffectInstance(StatusEffects.REGENERATION, 900, 1));
            base.addStatusEffect(
                    new StatusEffectInstance(StatusEffects.ABSORPTION, 100, 1));
        }
    }

    public void onEntityMetaData(EntityTrackerUpdateS2CPacket packet)
    {
        if (mc.world == null || packet.trackedValues() == null)
        {
            return;
        }

        Entity e = mc.world.getEntityById(packet.id());
        if (e instanceof PlayerEntity)
        {
            PlayerEntity p = (PlayerEntity) e;
            for (net.minecraft.entity.data.DataTracker.SerializedEntry<?> entry :
                    packet.trackedValues())
            {
                if (entry.id() == ((IEntityPlayer) p).getAbsorption().id())
                {
                    float value = (Float) entry.value();
                    float prev  = p.getAbsorptionAmount();

                    if (value == 4.0f && prev < value) // Normal Golden Apple
                    {
                        p.addStatusEffect(
                            new StatusEffectInstance(StatusEffects.REGENERATION, 100, 1));
                        p.addStatusEffect(
                            new StatusEffectInstance(StatusEffects.ABSORPTION, 2400, 0));
                    }
                    else if (value == 16.0f) // Enchanted Golden Apple
                    {
                        p.addStatusEffect(
                         new StatusEffectInstance(StatusEffects.REGENERATION, 400, 1));
                        p.addStatusEffect(
                         new StatusEffectInstance(StatusEffects.RESISTANCE, 6000, 0));
                        p.addStatusEffect(
                         new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE, 6000, 0));
                        p.addStatusEffect(
                         new StatusEffectInstance(StatusEffects.ABSORPTION, 2400, 3));
                    }

                    break;
                }
            }
        }
    }


}

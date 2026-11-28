package me.earth.earthhack.impl.modules.misc.packets;

import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import net.minecraft.client.particle.ItemPickupParticle;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.sound.SoundEvents;
import net.minecraft.network.packet.s2c.play.ItemPickupAnimationS2CPacket;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.Random;

final class ListenerCollect extends
        ModuleListener<Packets, PacketEvent.Receive<ItemPickupAnimationS2CPacket>>
{
    private final Random rnd = new Random();

    public ListenerCollect(Packets module)
    {
        super(module, PacketEvent.Receive.class, ItemPickupAnimationS2CPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Receive<ItemPickupAnimationS2CPacket> event)
    {
        if (!module.fastCollect.getValue())
        {
            return;
        }

        ClientWorld world = mc.world;
        if (world == null)
        {
            return;
        }

        ItemPickupAnimationS2CPacket p = event.getPacket();
        Entity entity = world.getEntityById(p.getEntityId());
        Entity living = world.getEntityById(p.getCollectorEntityId());
        if (entity == null
            || living != null && !(living instanceof LivingEntity))
        {
            return;
        }

        if (living == null)
        {
            living = mc.player;
            if (living == null)
            {
                return;
            }
        }

        event.setCancelled(true);
        SoundEvent soundEvent;
        float volume;
        float pitch;
        if (entity instanceof ExperienceOrbEntity)
        {
            soundEvent = SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP;
            volume = 0.1f;
            pitch = (rnd.nextFloat() - rnd.nextFloat()) * 0.35f + 0.9f;
        }
        else
        {
            soundEvent = SoundEvents.ENTITY_ITEM_PICKUP;
            volume = 0.2f;
            pitch = (rnd.nextFloat() - rnd.nextFloat()) * 1.4F + 2.0f;
        }

        if (entity instanceof ItemEntity)
        {
            ((ItemEntity) entity).getStack().setCount(p.getStackAmount());
        }

        Entity finalLiving = living;
        mc.execute(() ->
        {
            world.playSoundClient(entity.getX(), entity.getY(), entity.getZ(),
                soundEvent, SoundCategory.PLAYERS, volume, pitch, false);
            EntityRenderer renderer =
                mc.getEntityRenderDispatcher().getRenderer(entity);
            EntityRenderState state =
                renderer.getAndUpdateRenderState(entity, 1.0f);
            mc.particleManager.addParticle(new ItemPickupParticle(
                world,
                state,
                entity,
                new Vec3d(entity.getX(), entity.getY(), entity.getZ())));
            Entity collected = world.getEntityById(p.getEntityId());
            if (collected != null)
            {
                collected.discard();
            }
        });

        entity.discard();
    }

}

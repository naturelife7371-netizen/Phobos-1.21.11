package me.earth.earthhack.impl.core.mixins.world;

import me.earth.earthhack.api.cache.ModuleCache;
import me.earth.earthhack.api.event.bus.instance.Bus;
import me.earth.earthhack.impl.event.events.misc.UpdateEntitiesEvent;
import me.earth.earthhack.impl.managers.Managers;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.render.norender.NoRender;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleType;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.world.entity.EntityLike;
import net.minecraft.world.entity.EntityLookup;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Client-side replacements for hooks that used to live on {@code World}:
 * particle spawning, entity ticking and entity-by-id lookup.
 */
@Mixin(ClientWorld.class)
public abstract class MixinClientWorldHooks
{
    private static final ModuleCache<NoRender> NO_RENDER =
            Caches.getModule(NoRender.class);

    @Inject(
        method = "addParticleClient(Lnet/minecraft/particle/ParticleEffect;DDDDDD)V",
        at = @At("HEAD"),
        cancellable = true)
    private void addParticleClientHook(ParticleEffect particle,
                                       double x,
                                       double y,
                                       double z,
                                       double vx,
                                       double vy,
                                       double vz,
                                       CallbackInfo ci)
    {
        cancelExplosionParticle(particle, ci);
    }

    @Inject(
        method = "addImportantParticleClient" +
                 "(Lnet/minecraft/particle/ParticleEffect;DDDDDD)V",
        at = @At("HEAD"),
        cancellable = true)
    private void addImportantParticleClientHook(ParticleEffect particle,
                                                double x,
                                                double y,
                                                double z,
                                                double vx,
                                                double vy,
                                                double vz,
                                                CallbackInfo ci)
    {
        cancelExplosionParticle(particle, ci);
    }

    private static void cancelExplosionParticle(ParticleEffect particle,
                                                CallbackInfo ci)
    {
        if (NO_RENDER.isEnabled() && NO_RENDER.get().explosions.getValue())
        {
            ParticleType type = particle.getType();
            if (type == ParticleTypes.EXPLOSION
                    || type == ParticleTypes.LARGE_SMOKE
                    || type == ParticleTypes.EXPLOSION_EMITTER
                    || type == ParticleTypes.FIREWORK)
            {
                ci.cancel();
            }
        }
    }

    /** {@code World.updateEntities} with its profiler section is gone; this is
     *  the client-only entity tick entry point. */
    @Inject(method = "tickEntities", at = @At("HEAD"))
    public void tickEntitiesHook(CallbackInfo ci)
    {
        Bus.EVENT_BUS.post(new UpdateEntitiesEvent());
    }

    @Redirect(
        method = "getEntityById",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/EntityLookup;" +
                     "get(I)Lnet/minecraft/world/entity/EntityLike;"))
    private EntityLike getEntityByIdHook(EntityLookup<?> lookup, int id)
    {
        EntityLike entity = lookup.get(id);
        if (entity == null)
        {
            Entity dead = Managers.SET_DEAD.getEntity(id);
            if (dead != null)
            {
                dead.updateTrackedPosition(dead.getX(), dead.getY(), dead.getZ());
                entity = dead;
            }
        }

        return entity;
    }
}

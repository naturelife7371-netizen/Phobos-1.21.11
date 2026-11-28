package me.earth.earthhack.impl.core.mixins;

import me.earth.earthhack.api.cache.ModuleCache;
import me.earth.earthhack.api.event.bus.instance.Bus;
import me.earth.earthhack.api.event.events.Stage;
import me.earth.earthhack.impl.event.events.network.EntityChunkEvent;
import me.earth.earthhack.impl.event.events.network.WorldClientEvent;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.render.norender.NoRender;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientWorld.class)
public abstract class MixinWorldClient
{
    private static final ModuleCache<NoRender> NO_RENDER =
            Caches.getModule(NoRender.class);

    @Shadow private Block getBlockParticle()
    {
        return Blocks.AIR;
    }

    @Inject(method = "<init>", at = @At(value = "RETURN"))
    public void constructorHook(CallbackInfo callbackInfo)
    {
        Bus.EVENT_BUS.post(new WorldClientEvent.Load(
                ClientWorld.class.cast(this)));
    }

    /**
     * Legacy showBarrierParticles boolean -> 1.21.11 getBlockParticle in
     * doRandomBlockDisplayTicks. Returning BARRIER makes every barrier visible,
     * matching the old "show barriers" setting.
     */
    @Redirect(
        method = "doRandomBlockDisplayTicks(III)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/world/ClientWorld;" +
                     "getBlockParticle()Lnet/minecraft/block/Block;"))
    private Block showBarrierParticlesHook(ClientWorld world)
    {
        if (NO_RENDER.returnIfPresent(NoRender::showBarriers, false))
        {
            return Blocks.BARRIER;
        }
        return this.getBlockParticle();
    }

    /** Legacy onEntityAdded -> addEntity. */
    @Inject(method = "addEntity(Lnet/minecraft/entity/Entity;)V",
            at = @At("HEAD"))
    public void onEntityAdded(Entity entity, CallbackInfo info)
    {
        Bus.EVENT_BUS.post(new EntityChunkEvent(Stage.PRE, entity));
    }

    /** Legacy onEntityRemoved -> removeEntity(int, RemovalReason). */
    @Inject(
        method = "removeEntity(ILnet/minecraft/entity/Entity$RemovalReason;)V",
        at = @At("HEAD"))
    public void onEntityRemoved(int id,
                                Entity.RemovalReason reason,
                                CallbackInfo info)
    {
        Entity entity = ((ClientWorld) (Object) this).getEntityById(id);
        if (entity != null)
        {
            Bus.EVENT_BUS.post(new EntityChunkEvent(Stage.POST, entity));
        }
    }
}

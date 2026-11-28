package me.earth.earthhack.impl.core.mixins.world;

import me.earth.earthhack.impl.managers.Managers;
import net.minecraft.entity.Entity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.entity.EntityLike;
import net.minecraft.world.entity.EntityLookup;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Server counterpart of {@link MixinClientWorldHooks}'s entity-by-id lookup. */
@Mixin(ServerWorld.class)
public abstract class MixinServerWorldEntityLookup
{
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

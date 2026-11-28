package me.earth.earthhack.impl.core.mixins;

import me.earth.earthhack.api.cache.ModuleCache;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.misc.packets.Packets;
import me.earth.earthhack.impl.modules.render.norender.NoRender;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(World.class)
public abstract class MixinWorld
{
    private static final ModuleCache<NoRender> NO_RENDER =
            Caches.getModule(NoRender.class);
    private static final ModuleCache<Packets> PACKETS =
            Caches.getModule(Packets.class);

    // Legacy "getRainStrength" -> 1.21.11 getRainGradient(float)F.
    @Inject(method = "getRainGradient(F)F",
            at = @At("HEAD"),
            cancellable = true)
    public void getRainGradientHook(CallbackInfoReturnable<Float> cir)
    {
        if (NO_RENDER.returnIfPresent(NoRender::noWeather, false))
        {
            cir.setReturnValue(0.0F);
        }
    }

    // We could inject this in the chunks as well, but that would affect render
    @Inject(method = "getBlockState", at = @At("HEAD"), cancellable = true)
    public void getBlockStateHook(BlockPos pos,
                                   CallbackInfoReturnable<BlockState> cir)
    {
        if (PACKETS.isEnabled())
        {
            BlockState state = PACKETS.get().getStateMap().get(pos);
            if (state != null)
            {
                cir.setReturnValue(state);
            }
        }
    }

    /*
     * LEGACY TARGETS MOVED OFF World IN 1.21.11 (verified with javap against
     * minecraft-merged-1.21.11-net.fabricmc.yarn...+build.6-v2.jar):
     *
     * - handleMaterialAcceleration / Entity.isPushedByWater() -> Entity
     *   updateMovementInFluid(TagKey;D)Z calling isPushedByFluids()Z.
     *   Now entity/MixinEntityFluidPush.
     * - checkLightFor(LightType,BlockPos) -> WorldView
     *   getLightLevel(BlockPos,I)I with the sky component stripped.
     *   Now world/MixinWorldViewLight.
     * - spawnParticle(ParticleType;DDDDDD[I)V -> ClientWorld
     *   addParticleClient(ParticleEffect;DDDDDD)V and
     *   addImportantParticleClient(ParticleEffect;DDDDDD)V.
     *   Now world/MixinClientWorldHooks.
     * - getEntityByID / Int2ObjectBiMap.get(I) -> ClientWorld/ServerWorld
     *   getEntityById(I)Entity calling EntityLookup.get(I)EntityLike.
     *   Now world/MixinClientWorldHooks and world/MixinServerWorldEntityLookup.
     * - updateEntities -> ClientWorld.tickEntities()V (client only).
     *   Now world/MixinClientWorldHooks.
     * - canPlace(...ShapeContext;)Z -> CollisionView default method calling
     *   CollisionView.doesNotIntersectEntities(Entity,VoxelShape).
     *   Now world/MixinCollisionView.
     * - @Invoker isChunkLoaded(int,int,boolean) removed: no callers existed and
     *   1.21.11 only has the 2-arg WorldAccess.isChunkLoaded(int,int).
     */
}

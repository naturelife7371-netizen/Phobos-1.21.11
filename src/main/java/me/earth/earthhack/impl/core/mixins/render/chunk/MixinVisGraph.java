package me.earth.earthhack.impl.core.mixins.render.chunk;

import me.earth.earthhack.api.cache.ModuleCache;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.player.freecam.Freecam;
import me.earth.earthhack.impl.modules.player.spectate.Spectate;
import me.earth.earthhack.impl.modules.render.xray.XRay;
import me.earth.earthhack.impl.modules.render.xray.mode.XrayMode;
import net.minecraft.client.render.chunk.ChunkOcclusionData;
import net.minecraft.client.render.chunk.ChunkOcclusionDataBuilder;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 1.21.11 port of the old VisGraph hooks.
 *
 * <p>getVisibleFacings/setOpaqueCube became ChunkOcclusionDataBuilder.build()
 * and markClosed(BlockPos). Returning a fully filled ChunkOcclusionData is the
 * equivalent of the old all-directions Set returned for Freecam/Spectate.</p>
 */
@Mixin(ChunkOcclusionDataBuilder.class)
public abstract class MixinVisGraph
{
    private static final ModuleCache<XRay> XRAY =
        Caches.getModule(XRay.class);
    private static final ModuleCache<Freecam> FREECAM =
        Caches.getModule(Freecam.class);
    private static final ModuleCache<Spectate> SPECTATE =
        Caches.getModule(Spectate.class);

    @Inject(
        method = "build()Lnet/minecraft/client/render/chunk/ChunkOcclusionData;",
        at = @At("HEAD"),
        cancellable = true)
    public void getVisibleFacingsHook(
        CallbackInfoReturnable<ChunkOcclusionData> cir)
    {
        if (FREECAM.isEnabled() || SPECTATE.isEnabled())
        {
            ChunkOcclusionData data = new ChunkOcclusionData();
            data.fill(true);
            cir.setReturnValue(data);
        }
    }

    @Inject(
        method = "markClosed(Lnet/minecraft/util/math/BlockPos;)V",
        at = @At("HEAD"),
        cancellable = true)
    public void setOpaqueCubeHook(BlockPos pos, CallbackInfo info)
    {
        if (XRAY.isEnabled() && XRAY.get().getMode() == XrayMode.Simple)
        {
            info.cancel();
        }
    }
}

package me.earth.earthhack.impl.core.mixins.render.chunk;

import me.earth.earthhack.api.cache.SettingCache;
import me.earth.earthhack.api.setting.settings.BooleanSetting;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.client.debug.Debug;
import net.minecraft.client.render.chunk.ChunkBuilder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * 1.21.11 port of the old RenderChunk.needsImmediateUpdate HEAD inject.
 *
 * <p>The old flag became the {@code important} argument of
 * {@link ChunkBuilder.BuiltChunk#scheduleRebuild(boolean)}. Demoting that
 * argument keeps chunk rebuilds non-urgent while Debug.SlowUpdates is on.</p>
 */
@Mixin(ChunkBuilder.BuiltChunk.class)
public abstract class MixinRenderChunk
{
    private static final SettingCache<Boolean, BooleanSetting, Debug> SLOW =
        Caches.getSetting(Debug.class, BooleanSetting.class, "SlowUpdates", false);

    @ModifyVariable(
        method = "scheduleRebuild(Z)V",
        at = @At("HEAD"),
        index = 1,
        argsOnly = true)
    private boolean needsImmediateUpdateHook(boolean important)
    {
        return SLOW.getValue() ? false : important;
    }
}

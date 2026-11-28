package me.earth.earthhack.impl.core.hook;

import me.earth.earthhack.api.cache.ModuleCache;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.player.blocktweaks.BlockTweaks;

/** Static holder for the CollisionView interface mixin. */
public final class CollisionViewHooks
{
    public static final ModuleCache<BlockTweaks> BLOCK_TWEAKS =
            Caches.getModule(BlockTweaks.class);

    private CollisionViewHooks()
    {
    }
}

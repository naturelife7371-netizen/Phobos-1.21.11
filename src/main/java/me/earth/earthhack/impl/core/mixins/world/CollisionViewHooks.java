package me.earth.earthhack.impl.core.mixins.world;

import me.earth.earthhack.api.cache.ModuleCache;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.player.blocktweaks.BlockTweaks;

/** Static holder for the CollisionView interface mixin. */
final class CollisionViewHooks
{
    static final ModuleCache<BlockTweaks> BLOCK_TWEAKS =
            Caches.getModule(BlockTweaks.class);

    private CollisionViewHooks()
    {
    }
}

package me.earth.earthhack.impl.core.mixins.world;

import me.earth.earthhack.api.cache.ModuleCache;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.render.norender.NoRender;

/**
 * Static holder for the interface mixin: interfaces cannot declare private
 * fields, and the cache is shared by every WorldView implementation.
 */
final class WorldViewLightHooks
{
    static final ModuleCache<NoRender> NO_RENDER =
            Caches.getModule(NoRender.class);

    private WorldViewLightHooks()
    {
    }
}

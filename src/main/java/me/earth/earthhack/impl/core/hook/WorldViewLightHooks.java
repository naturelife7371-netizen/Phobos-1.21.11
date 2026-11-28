package me.earth.earthhack.impl.core.hook;

import me.earth.earthhack.api.cache.ModuleCache;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.render.norender.NoRender;

/**
 * Static holder for the interface mixin: interfaces cannot declare private
 * fields, and the cache is shared by every WorldView implementation.
 */
public final class WorldViewLightHooks
{
    public static final ModuleCache<NoRender> NO_RENDER =
            Caches.getModule(NoRender.class);

    private WorldViewLightHooks()
    {
    }
}

package me.earth.earthhack.impl.core.util;

import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.entity.Entity;

import java.util.IdentityHashMap;
import java.util.Map;

/**
 * Shared state for render mixins. Kept outside the mixin packages so that the
 * hooks can be called directly without making mixin classes loadable and so
 * that no helper method is merged into EntityRenderManager.
 */
public final class RenderManagerHooks
{
    private static final ThreadLocal<Map<EntityRenderState, Entity>> ENTITIES =
            ThreadLocal.withInitial(IdentityHashMap::new);

    private RenderManagerHooks()
    {
    }

    public static void cache(EntityRenderState state, Entity entity)
    {
        if (state != null)
        {
            ENTITIES.get().put(state, entity);
        }
    }

    public static Entity entityFor(EntityRenderState state)
    {
        return state == null ? null : ENTITIES.get().get(state);
    }

    public static void forget(EntityRenderState state)
    {
        if (state != null)
        {
            ENTITIES.get().remove(state);
        }
    }
}

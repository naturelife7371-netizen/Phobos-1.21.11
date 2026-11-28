package me.earth.earthhack.impl.core.mixins.render.model;

import me.earth.earthhack.impl.event.events.render.RenderCrystalCubeEvent;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.model.EndCrystalEntityModel;

import java.util.IdentityHashMap;
import java.util.Map;

/**
 * Static holder for the EndCrystal model bridge. Mixin classes may not expose
 * non-private static methods, so the renderer registers parts through this
 * helper instead of calling a method on the mixin itself.
 */
public final class EnderCrystalModelHooks
{
    public static final Map<ModelPart, RenderCrystalCubeEvent.Model> PARTS =
            new IdentityHashMap<>();

    public static void register(EndCrystalEntityModel model)
    {
        PARTS.clear();
        if (model == null)
        {
            return;
        }
        PARTS.put(model.base, RenderCrystalCubeEvent.Model.BASE);
        PARTS.put(model.innerGlass, RenderCrystalCubeEvent.Model.GLASS_1);
        PARTS.put(model.outerGlass, RenderCrystalCubeEvent.Model.GLASS_2);
        PARTS.put(model.cube, RenderCrystalCubeEvent.Model.CUBE);
    }

    private EnderCrystalModelHooks()
    {
    }
}

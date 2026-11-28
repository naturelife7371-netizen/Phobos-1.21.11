package me.earth.earthhack.impl.core.ducks.render;

import net.minecraft.client.render.model.BakedGeometry;
import net.minecraft.item.ItemStack;

/**
 * Duck interface for {@link net.minecraft.client.render.item.ItemRenderer}.
 */
public interface IRenderItem
{
    void setNotRenderingEffectsInGUI(boolean render);

    void invokeRenderModel(BakedGeometry model, ItemStack stack);
}

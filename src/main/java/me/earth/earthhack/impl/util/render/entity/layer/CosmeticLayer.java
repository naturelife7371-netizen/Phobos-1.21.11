package me.earth.earthhack.impl.util.render.entity.layer;

import net.minecraft.entity.player.PlayerEntity;

/**
 * Legacy cosmetic layer hook. Forge's LayerRenderer was removed in 1.21.11;
 * the layer is kept as a plain hook so existing module code can still
 * construct and register it with the Fabric feature-renderer bridge.
 */
public class CosmeticLayer
{
    public void doRenderLayer(PlayerEntity entitylivingbaseIn,
                              float limbSwing,
                              float limbSwingAmount,
                              float partialTicks,
                              float ageInTicks,
                              float netHeadYaw,
                              float headPitch,
                              float scale)
    {

    }

    public boolean shouldCombineTextures()
    {
        return false;
    }

}

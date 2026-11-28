package me.earth.earthhack.impl.util.render;

import me.earth.earthhack.api.util.interfaces.Globals;

public class WorldRenderUtil implements Globals
{
    public static void reload(boolean soft)
    {
        if (soft && mc.player != null)
        {
            // The 1.21 chunk renderer no longer exposes a block-range rebuild;
            // moving the builder camera is the closest equivalent.
            mc.worldRenderer.getChunkBuilder().setCameraPosition(mc.player.getEntityPos());
            return;
        }

        mc.worldRenderer.reload();
    }
}

package me.earth.earthhack.impl.modules.render.newchunks;

import me.earth.earthhack.impl.event.events.render.Render3DEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.modules.render.newchunks.util.ChunkData;
import me.earth.earthhack.impl.util.render.Interpolation;
import me.earth.earthhack.impl.util.render.RenderAdapter;
import me.earth.earthhack.impl.util.render.RenderUtil;
import net.minecraft.client.render.Frustum;
import net.minecraft.util.math.Box;

final class ListenerRender extends ModuleListener<NewChunks, Render3DEvent>
{
    public ListenerRender(NewChunks module)
    {
        super(module, Render3DEvent.class);
    }

    @Override
    @SuppressWarnings("DuplicatedCode") //TODO: maybe a glManager class?
    public void invoke(Render3DEvent event)
    {
        RenderUtil.startRender();
        RenderAdapter.lineWidth(0.5f);
        RenderUtil.color(1.0f, 0.0f, 0.0f, 1.0f);

        Frustum frustum = Interpolation.createFrustum(RenderUtil.getEntity());

        for (ChunkData data : module.data)
        {
            double dX = data.getX() * 16.0;
            double dZ = data.getZ() * 16.0;
            Box bb = new Box(dX, 0.0, dZ, dX + 16.0, 0.0, dZ + 16.0);

            if (frustum.isVisible(bb))
            {
                RenderUtil.doPosition(Interpolation.offsetRenderPos(bb));
            }
        }

        RenderUtil.color(1.0f, 1.0f, 1.0f, 1.0f);
        RenderAdapter.lineWidth(1.0f);
        RenderUtil.endRender();
    }
}

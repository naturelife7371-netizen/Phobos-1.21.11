package me.earth.earthhack.impl.modules.misc.tooltips;

import me.earth.earthhack.impl.event.events.render.ToolTipEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.util.render.RenderAdapter;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.MapRenderState;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.MapIdComponent;
import net.minecraft.item.FilledMapItem;
import net.minecraft.item.Items;
import net.minecraft.item.map.MapState;

final class ListenerPostToolTip extends
        ModuleListener<ToolTips, ToolTipEvent.Post>
{
    public ListenerPostToolTip(ToolTips module)
    {
        super(module, ToolTipEvent.Post.class);
    }

    @Override
    public void invoke(ToolTipEvent.Post event)
    {
        if (!module.maps.getValue()
                || event.getStack().isEmpty()
                || !event.getStack().isOf(Items.FILLED_MAP))
        {
            return;
        }

        MapIdComponent id = event.getStack().get(DataComponentTypes.MAP_ID);
        if (id == null)
        {
            return;
        }

        MapState mapData =
                FilledMapItem.getMapState(id, mc.world);
        if (mapData == null || RenderAdapter.guiEvent() == null)
        {
            return;
        }

        DrawContext context = RenderAdapter.context();
        if (context == null)
        {
            return;
        }

        MapRenderState state = new MapRenderState();
        mc.getMapRenderer().update(id, mapData, state);

        // The archived code drew the 142px quad at half scale, centred on the
        // tooltip. 71px is the resulting on-screen size.
        int size = 71;
        int x = event.getX() - 3;
        int y = event.getY() - 75;

        context.drawTexture(RenderPipelines.GUI_TEXTURED, ToolTips.MAP,
                x, y, 0.0F, 0.0F, size, size, 128, 128);
        context.drawTexture(RenderPipelines.GUI_TEXTURED, state.texture,
                x + 4, y + 4, 0.0F, 0.0F, size - 8, size - 8, 128, 128);
    }

}

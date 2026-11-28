package me.earth.earthhack.impl.modules.render.itemchams;

import me.earth.earthhack.impl.core.ducks.entity.IEntityRenderer;
import me.earth.earthhack.impl.event.events.render.WorldRenderEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.util.render.ItemShader;
import me.earth.earthhack.impl.util.render.RenderAdapter;
import org.lwjgl.glfw.GLFW;

public class ListenerRenderWorld extends ModuleListener<ItemChams, WorldRenderEvent>
{
    public ListenerRenderWorld(ItemChams module)
    {
        super(module, WorldRenderEvent.class);
    }

    @Override
    public void invoke(WorldRenderEvent event)
    {
        if (!isWindowActive())
        {
            return;
        }

        if (module.chams.getValue())
        {
            ItemShader shader = ItemShader.ITEM_SHADER;
            shader.blur = module.blur.getValue();
            shader.mix = module.mix.getValue();
            shader.alpha = module.chamColor.getValue().getAlpha() / 255.0f;
            shader.imageMix = module.imageMix.getValue();
            shader.useImage = module.useImage.getValue();
            shader.rotate = module.rotate.getValue();

            float partialTicks = RenderAdapter.partialTicks();
            shader.startDraw(partialTicks);
            module.forceRender = true;
            ((IEntityRenderer) mc.gameRenderer).invokeRenderHand(partialTicks, 2);
            module.forceRender = false;
            shader.stopDraw(module.chamColor.getValue(),
                    module.radius.getValue(), 1.0f);
        }
    }

    private boolean isWindowActive()
    {
        long handle = mc.getWindow().getHandle();
        return GLFW.glfwGetWindowAttrib(handle, GLFW.GLFW_FOCUSED)
                    != GLFW.GLFW_FALSE
                || GLFW.glfwGetWindowAttrib(handle, GLFW.GLFW_VISIBLE)
                    != GLFW.GLFW_FALSE;
    }
}

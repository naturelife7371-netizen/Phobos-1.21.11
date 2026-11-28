package me.earth.earthhack.impl.modules.render.chams;

import me.earth.earthhack.impl.event.events.render.ModelRenderEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.modules.render.ModelRenderBridge;
import me.earth.earthhack.impl.modules.render.chams.mode.ChamsMode;
import me.earth.earthhack.impl.modules.render.chams.mode.WireFrameMode;
import me.earth.earthhack.impl.modules.render.esp.ESP;

final class ListenerModelPost extends ModuleListener<Chams, ModelRenderEvent.Post> {

    public ListenerModelPost(Chams module) {
        super(module, ModelRenderEvent.Post.class);
    }

    @Override
    public void invoke(ModelRenderEvent.Post event) {
        if (!ESP.isRendering && module.mode.getValue() == ChamsMode.JelloTop
                && module.isValid(event.getEntity())) {
            event.setCancelled(true);
            if (module.xqz.getValue()) {
                ModelRenderBridge.render(event.getModel(),
                        module.getWallsColor(event.getEntity()).getRGB(),
                        module.texture.getValue(), true, true);
            }
            ModelRenderBridge.render(event.getModel(),
                    module.getVisibleColor(event.getEntity()).getRGB(),
                    module.texture.getValue(), false, false);
        }

        if (!ESP.isRendering
                && (module.wireframe.getValue() == WireFrameMode.Post
                    || module.wireframe.getValue() == WireFrameMode.All)) {
            module.doWireFrame(event);
        }
    }
}

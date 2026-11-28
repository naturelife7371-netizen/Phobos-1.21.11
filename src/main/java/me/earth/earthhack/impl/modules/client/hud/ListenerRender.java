package me.earth.earthhack.impl.modules.client.hud;

import me.earth.earthhack.impl.event.events.render.Render2DEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;

final class ListenerRender extends ModuleListener<HUD, Render2DEvent> {
    public ListenerRender(HUD module) {
        super(module, Render2DEvent.class);
    }

    @Override
    public void invoke(Render2DEvent event) {
        module.setDrawContext(event.context());
        module.resolution = event.getWindow();
        if (module.animations.getValue()) {
            final float ySpeed = 22.f / (mc.getCurrentFps() >> 2);
            if (mc.inGameHud.getChatHud().isChatFocused()) {
                if (module.animationY != 14) {
                    if (module.animationY > 14) {
                        module.animationY = Math.max(module.animationY - ySpeed, 14);
                    } else if (module.animationY < 14) {
                        module.animationY = Math.min(module.animationY + ySpeed, 14);
                    }
                }
            } else {
                if (module.animationY != 0) {
                    if (module.animationY > 0) {
                        module.animationY = Math.max(module.animationY - ySpeed, 0);
                    } else if (module.animationY < 0) {
                        module.animationY = Math.min(module.animationY + ySpeed, 0);
                    }
                }
            }
        } else {
            if (mc.inGameHud.getChatHud().isChatFocused()) {
                module.animationY = 14;
            } else {
                module.animationY = 0;
            }
        }

        module.renderLogo();
        module.renderModules();
    }

}

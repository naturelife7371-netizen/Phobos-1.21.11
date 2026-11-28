package me.earth.earthhack.impl.modules.client.hud.arraylist;

import me.earth.earthhack.api.cache.ModuleCache;
import me.earth.earthhack.api.module.Module;
import me.earth.earthhack.api.module.util.Hidden;
import me.earth.earthhack.api.util.interfaces.Globals;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.client.hud.HUD;
import me.earth.earthhack.impl.util.client.ModuleUtil;
import me.earth.earthhack.impl.util.math.StopWatch;
import net.minecraft.client.gui.DrawContext;

/**
 * @author Gerald
 * @since 3/22/2021
 **/

public class ArrayEntry implements Globals {
    private Module module;
    private float x, startX;
    private boolean atDesired;
    private static final ModuleCache<HUD> HUD_MODULE_CACHE = Caches.getModule(HUD.class);
    private final StopWatch stopWatch = new StopWatch();
    public ArrayEntry(Module module) {
        this.module = module;
        this.x = this.startX = mc.getWindow().getScaledWidth();
        stopWatch.reset();
    }

    public void drawArrayEntry(float desiredX, float desiredY) {
        // If module registration was interrupted the HUD instance may not
        // exist yet. Never crash the render thread because of that.
        HUD hud = HUD_MODULE_CACHE.get();
        if (hud == null || mc.getCurrentFps() == 0) {
            return;
        }

        final float textWidth = HUD.RENDERER.getStringWidth(ModuleUtil.getHudName(getModule()));
        final float xSpeed = textWidth / (mc.getCurrentFps() >> 2);
        DrawContext context = hud.getDrawContext();
        if (context != null) {
            context.getMatrices().pushMatrix();
            context.enableScissor((int) (desiredX - textWidth - 1),
                                  (int) (desiredY - 1),
                                  (int) (desiredX + 1),
                                  (int) (desiredY + HUD.RENDERER.getStringHeightI() + 3));
        }
        hud.renderText(ModuleUtil.getHudName(getModule()), getX(), desiredY);
        if (context != null) {
            context.disableScissor();
            context.getMatrices().popMatrix();
        }
        if (module.isEnabled() && module.isHidden() != Hidden.Hidden) {
            if (stopWatch.passed(1000)) {
                setX(desiredX - textWidth);
                setAtDesired(true);
            } else {
                if (isAtDesired()) {
                    setX(desiredX - textWidth);
                } else {
                    if (!isDone(desiredX)) {
                        if (getX() != desiredX- textWidth) {
                            setX(Math.max(getX() - xSpeed, desiredX - textWidth));
                        }
                    } else {
                        setAtDesired(true);
                    }
                }
            }
        } else {
            if (!shouldDelete()) {
                setX(getX() + xSpeed);
            } else {
                hud.getRemoveEntries().put(module,this);
            }
            setAtDesired(false);
            stopWatch.reset();
        }
    }

    private boolean isDone(float desiredX) {
        final float textWidth = HUD.RENDERER.getStringWidth(ModuleUtil.getHudName(getModule()));
        return getX() <= desiredX - textWidth;
    }

    private boolean shouldDelete() {
        return getX() > getStartX();
    }

    public Module getModule() {
        return module;
    }

    public void setModule(Module module) {
        this.module = module;
    }

    public float getX() {
        return x;
    }

    public void setX(float x) {
        this.x = x;
    }

    public boolean isAtDesired() {
        return atDesired;
    }

    public void setAtDesired(boolean atDesired) {
        this.atDesired = atDesired;
    }

    public float getStartX() {
        return startX;
    }

    public void setStartX(float startX) {
        this.startX = startX;
    }
}

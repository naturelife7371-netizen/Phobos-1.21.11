package me.earth.earthhack.impl.modules.render.skybox;

import me.earth.earthhack.api.module.Module;
import me.earth.earthhack.api.module.util.Category;
import me.earth.earthhack.api.setting.Setting;
import me.earth.earthhack.api.setting.settings.ColorSetting;
import me.earth.earthhack.api.setting.settings.EnumSetting;
import me.earth.earthhack.api.setting.settings.NumberSetting;
import me.earth.earthhack.impl.util.render.GlShader;

import java.awt.Color;

public class Skybox extends Module
{
    protected final Setting<SkyboxMode> mode =
            register(new EnumSetting<>("Mode", SkyboxMode.Galaxy));
    protected final Setting<Float> speed =
            register(new NumberSetting<>("Speed", 1.0f, 0.0f, 5.0f));
    protected final Setting<Float> alpha =
            register(new NumberSetting<>("Alpha", 1.0f, 0.0f, 1.0f));
    protected final Setting<Color> color =
            register(new ColorSetting("Color", new Color(80, 120, 255, 255)));

    protected final GlShader shader = GlShader.createShader("skybox");
    protected final long startTime = System.nanoTime();

    public Skybox()
    {
        super("Skybox", Category.Render);
        this.listeners.add(new ListenerRenderSkybox(this));
    }
}

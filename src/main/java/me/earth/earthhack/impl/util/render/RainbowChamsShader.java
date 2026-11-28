package me.earth.earthhack.impl.util.render;

import me.earth.earthhack.api.cache.ModuleCache;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.render.chams.Chams;

public class RainbowChamsShader extends FramebufferShader
{
    public static final RainbowChamsShader RAINBOW_CHAMS_SHADER =
            new RainbowChamsShader();

    private final ModuleCache<Chams> CHAMS = Caches.getModule(Chams.class);

    private final long initTime = System.currentTimeMillis();

    private RainbowChamsShader()
    {
        super("rainbowchams.frag");
    }

    @Override
    public void setupUniforms()
    {
        setupUniform("time");
        setupUniform("resolution");
        setupUniform("alpha");
    }

    @Override
    public void updateUniforms()
    {
        uniform1f("time", (System.currentTimeMillis() - initTime) / 1000.0F);
        uniform2f("resolution",
                (mc.getWindow().getWidth() * 2) / 20.0F,
                (mc.getWindow().getHeight() * 2) / 20.0F);
        uniform1f("alpha", 1.0F);
    }
}

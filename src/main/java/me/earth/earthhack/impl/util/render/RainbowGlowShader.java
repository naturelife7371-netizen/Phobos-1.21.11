package me.earth.earthhack.impl.util.render;

public class RainbowGlowShader extends FramebufferShader
{
    public static final RainbowGlowShader RAINBOW_GLOW_SHADER =
            new RainbowGlowShader();

    private final long initTime = System.currentTimeMillis();

    public RainbowGlowShader()
    {
        super("rainbow.frag");
    }

    @Override
    public void setupUniforms()
    {
        setupUniform("texture");
        setupUniform("texelSize");
        setupUniform("divider");
        setupUniform("radius");
        setupUniform("maxSample");
        setupUniform("time");
        setupUniform("resolution");
    }

    @Override
    public void updateUniforms()
    {
        uniform1i("texture", 0);
        uniform2f("texelSize",
                1.0F / mc.getWindow().getWidth() * (radius * quality),
                1.0F / mc.getWindow().getHeight() * (radius * quality));
        uniform1f("divider", 140.0F);
        uniform1f("radius", radius);
        uniform1f("maxSample", 10.0F);
        uniform1f("time", (System.currentTimeMillis() - initTime) / 1000.0F);
        uniform2f("resolution",
                (mc.getWindow().getWidth() * 2) / 20.0F,
                (mc.getWindow().getHeight() * 2) / 20.0F);
    }
}

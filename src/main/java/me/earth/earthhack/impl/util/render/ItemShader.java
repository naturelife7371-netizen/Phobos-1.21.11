package me.earth.earthhack.impl.util.render;

import me.earth.earthhack.api.cache.ModuleCache;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.render.itemchams.ItemChams;
import me.earth.earthhack.impl.util.render.image.EfficientTexture;

public class ItemShader extends FramebufferShader
{
    private static final ModuleCache<ItemChams> ITEM_CHAMS =
            Caches.getModule(ItemChams.class);

    public boolean blur;
    public float mix = 0.0f;
    public float alpha = 1.0f;
    public float imageMix = 0.0f;
    public boolean useImage;
    public boolean rotate;
    public static final ItemShader ITEM_SHADER = new ItemShader();

    public ItemShader()
    {
        super("itemglow.frag");
    }

    @Override
    public void setupUniforms()
    {
        setupUniform("texture");
        setupUniform("texelSize");
        setupUniform("color");
        setupUniform("divider");
        setupUniform("radius");
        setupUniform("maxSample");
        setupUniform("dimensions");
        setupUniform("blur");
        setupUniform("mixFactor");
        setupUniform("minAlpha");
        setupUniform("image");
        setupUniform("imageMix");
        setupUniform("useImage");
        // setupUniform("rotate");
    }

    @Override
    public void updateUniforms()
    {
        uniform1i("texture", 0);
        uniform2f("texelSize",
                1.0F / mc.getWindow().getWidth() * (radius * quality),
                1.0F / mc.getWindow().getHeight() * (radius * quality));
        uniform3f("color", red, green, blue);
        uniform1f("divider", 140.0F);
        uniform1f("radius", radius);
        uniform1f("maxSample", 10.0F);
        uniform2f("dimensions",
                mc.getWindow().getWidth(), mc.getWindow().getHeight());
        uniform1i("blur", blur ? 1 : 0);
        uniform1f("mixFactor", mix);
        uniform1f("minAlpha", alpha);

        ItemChams module = ITEM_CHAMS.get();
        EfficientTexture overlay = null;
        if (module != null)
        {
            if (module.useGif.getValue() && module.gif.getValue() != null)
            {
                overlay = module.gif.getValue().getDynamicTexture();
            }
            else if (module.image.getValue() != null)
            {
                overlay = module.image.getValue().getTexture();
            }
        }
        bindSampler("image", overlay == null ? null : overlay.getGlTextureView());
        uniform1i("image", 8);
        uniform1f("imageMix", imageMix);
        uniform1i("useImage", useImage ? 1 : 0);
    }
}

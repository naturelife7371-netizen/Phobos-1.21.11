package me.earth.earthhack.impl.modules.render.crystalchams;

import me.earth.earthhack.api.module.Module;
import me.earth.earthhack.api.module.util.Category;
import me.earth.earthhack.api.setting.Setting;
import me.earth.earthhack.api.setting.settings.BooleanSetting;
import me.earth.earthhack.api.setting.settings.ColorSetting;
import me.earth.earthhack.api.setting.settings.EnumSetting;
import me.earth.earthhack.api.setting.settings.NumberSetting;
import me.earth.earthhack.impl.event.events.render.CrystalRenderEvent;
import me.earth.earthhack.impl.event.listeners.LambdaListener;
import me.earth.earthhack.impl.modules.render.ModelRenderBridge;
import me.earth.earthhack.impl.modules.render.handchams.modes.ChamsMode;

import java.awt.Color;

public class CrystalChams extends Module {
    public final Setting<ChamsMode> mode       =
        register(new EnumSetting<>("Mode", ChamsMode.Normal));
    public final Setting<Boolean> chams        =
        register(new BooleanSetting("Chams", false));
    public final Setting<Boolean> throughWalls =
        register(new BooleanSetting("ThroughWalls", false));
    public final Setting<Boolean> wireframe    =
        register(new BooleanSetting("Wireframe", false));
    public final Setting<Boolean> wireWalls    =
        register(new BooleanSetting("WireThroughWalls", false));
    public final Setting<Boolean> texture    =
        register(new BooleanSetting("Texture", false));
    public final NumberSetting<Float> lineWidth =
        register(new NumberSetting<>("LineWidth" , 1f , 0.1f , 4f));
    public final Setting<Color> color          =
        register(new ColorSetting("Color", new Color(255, 255, 255, 255)));
    public final Setting<Color> wireFrameColor =
        register(new ColorSetting("WireframeColor", new Color(255, 255, 255, 255)));

    public CrystalChams() {
        super("CrystalChams", Category.Render);
        this.listeners.add(new LambdaListener<>(CrystalRenderEvent.Pre.class, event ->
        {
            if (event.getEntity() == null || event.getModel() == null)
            {
                return;
            }

            boolean replace = wireframe.getValue()
                    || chams.getValue()
                    || mode.getValue() == ChamsMode.Gradient;
            if (!texture.getValue() && replace)
            {
                event.setCancelled(true);
            }

            if (!replace)
            {
                return;
            }

            if (mode.getValue() == ChamsMode.Gradient)
            {
                renderGradient(event);
            }
            else
            {
                if (wireframe.getValue())
                {
                    ModelRenderBridge.wireframe(event.getModel(),
                            wireFrameColor.getValue().getRGB(),
                            lineWidth.getValue(), wireWalls.getValue());
                }

                if (chams.getValue())
                {
                    ModelRenderBridge.render(event.getModel(),
                            color.getValue().getRGB(), false,
                            throughWalls.getValue());
                }
            }
        }));
    }

    private void renderGradient(CrystalRenderEvent.Pre event)
    {
        Color base = color.getValue();
        float alpha = base.getAlpha() / 255.0F;
        float time = (System.currentTimeMillis() % 2000L) / 2000.0F;

        ModelRenderBridge.render(event.getModel(),
                ModelRenderBridge.SOLID_TEXTURE, base.getRGB(), true,
                throughWalls.getValue());

        for (int i = 0; i < 2; i++)
        {
            Color rainbow = gradient(time + i * 0.5F, alpha);
            ModelRenderBridge.render(event.getModel(),
                    ModelRenderBridge.RAINBOW_TEXTURE, rainbow.getRGB(),
                    true, throughWalls.getValue());
        }
    }

    private Color gradient(float hue, float alpha)
    {
        int rgb = Color.HSBtoRGB(hue % 1.0F, 1.0F, 1.0F);
        return new Color(rgb >>> 16 & 0xFF, rgb >>> 8 & 0xFF,
                rgb & 0xFF, Math.round(alpha * 255.0F));
    }

}

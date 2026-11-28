package me.earth.earthhack.impl.modules.render.weather;

import me.earth.earthhack.api.module.Module;
import me.earth.earthhack.api.module.util.Category;
import me.earth.earthhack.api.setting.Setting;
import me.earth.earthhack.api.setting.settings.BooleanSetting;
import me.earth.earthhack.api.setting.settings.NumberSetting;
import me.earth.earthhack.impl.event.events.render.Render3DEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.option.GraphicsMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

import java.util.Random;

public class Weather extends Module {

    private static final Random RANDOM = new Random();
    private static final Random COORD_RANDOM = new Random();
    private static final Identifier RAIN_TEXTURES =
            Identifier.of("textures/environment/rain.png");
    private static final Identifier SNOW_TEXTURES =
            Identifier.of("textures/environment/snow.png");
    private static final float[] RAIN_X_COORDS = new float[1024];
    private static final float[] RAIN_Y_COORDS = new float[1024];

    protected final Setting<Boolean> snow     =
            register(new BooleanSetting("Snow", true));
    protected final Setting<Integer> height   =
            register(new NumberSetting<>("Height", 80, 0, 255));
    protected final Setting<Float> strength   =
            register(new NumberSetting<>("Strength", 0.8f, 0.1f, 2.0f));

    private Render3DEvent currentEvent;

    public Weather()
    {
        super("Weather", Category.Render);
        this.listeners.add(new ListenerRender(this));
    }

    public void render(float partialTicks)
    {
        Render3DEvent event = currentEvent;
        if (event == null || mc.world == null)
        {
            return;
        }

        float f = strength.getValue();
        Entity entity = mc.getCameraEntity();
        if (entity == null)
        {
            return;
        }

        World world = mc.world;
        int i = MathHelper.floor(entity.getX());
        int j = MathHelper.floor(entity.getY());
        int k = MathHelper.floor(entity.getZ());
        double d0 = entity.lastX + (entity.getX() - entity.lastX) * (double) partialTicks;
        double d1 = entity.lastY + (entity.getY() - entity.lastY) * (double) partialTicks;
        double d2 = entity.lastZ + (entity.getZ() - entity.lastZ) * (double) partialTicks;
        int l = MathHelper.floor(d1);
        int i1 = mc.options.getPreset().getValue() == GraphicsMode.FAST ? 5 : 10;

        int rendererUpdateCount = (int) (world.getTime() & 0x7FFFFFFF);
        updateRainCoords(rendererUpdateCount);

        MatrixStack matrices = event.matrices();
        VertexConsumer rain = event.consumers().getBuffer(
                RenderLayers.weather(RAIN_TEXTURES, false));
        VertexConsumer snowBuffer = event.consumers().getBuffer(
                RenderLayers.weather(SNOW_TEXTURES, false));
        MatrixStack.Entry entry = matrices.peek();
        BlockPos.Mutable mutable = new BlockPos.Mutable();

        for (int k1 = k - i1; k1 <= k + i1; ++k1)
        {
            for (int l1 = i - i1; l1 <= i + i1; ++l1)
            {
                int i2 = (k1 - k + 16) * 32 + l1 - i + 16;
                double d3 = RAIN_X_COORDS[i2] * 0.5D;
                double d4 = RAIN_Y_COORDS[i2] * 0.5D;
                mutable.set(l1, 0, k1);
                float temperature = world.getBiome(mutable).value().getTemperature();

                int j2 = height.getValue();
                int k2 = Math.max(j - i1, j2);
                int l2 = Math.max(j + i1, j2);
                int i3 = Math.max(j2, l);

                if (k2 == l2)
                {
                    continue;
                }

                RANDOM.setSeed((long) (l1 * l1 * 3121 + l1 * 45238971
                        ^ k1 * k1 * 418711 + k1 * 13761));
                mutable.set(l1, k2, k1);

                int packedLight = world.getLightLevel(mutable, 0);
                int skyLight = LightmapTextureManager.getSkyLightCoordinates(packedLight);
                int blockLight = LightmapTextureManager.getBlockLightCoordinates(packedLight);

                if (!snow.getValue())
                {
                    double d5 = -(((rendererUpdateCount + l1 * l1 * 3121
                            + l1 * 45238971 + k1 * k1 * 418711 + k1 * 13761)
                            & 31) + partialTicks) / 32.0D
                            * (3.0D + RANDOM.nextDouble());
                    double d6 = (float) l1 + 0.5F - entity.getX();
                    double d7 = (float) k1 + 0.5F - entity.getZ();
                    float f3 = (float) Math.sqrt(d6 * d6 + d7 * d7) / i1;
                    float f4 = ((1.0F - f3 * f3) * 0.5F + 0.5F) * f;
                    int light = LightmapTextureManager.pack(skyLight, blockLight);
                    quad(rain, entry, l1, k1, d3, d4, d5, k2, l2, f4, light, 0.0D);
                }
                else
                {
                    double d8 = -((rendererUpdateCount & 511) + partialTicks) / 512.0D;
                    double d9 = RANDOM.nextDouble()
                            + (rendererUpdateCount + partialTicks) * 0.01D
                            * RANDOM.nextGaussian();
                    double d10 = RANDOM.nextDouble()
                            + (rendererUpdateCount + partialTicks)
                            * RANDOM.nextGaussian() * 0.001D;
                    double d11 = (float) l1 + 0.5F - entity.getX();
                    double d12 = (float) k1 + 0.5F - entity.getZ();
                    float f6 = (float) Math.sqrt(d11 * d11 + d12 * d12) / i1;
                    float f5 = ((1.0F - f6 * f6) * 0.3F + 0.5F) * f;
                    int brightSky = (skyLight * 3 + 240) / 4;
                    int brightBlock = (blockLight * 3 + 240) / 4;
                    int light = LightmapTextureManager.pack(brightSky, brightBlock);
                    quad(snowBuffer, entry, l1, k1, d3, d4, d8 + d9 / 4.0D,
                            k2, l2, f5, light, d10);
                }
            }
        }
    }

    private void quad(VertexConsumer consumer, MatrixStack.Entry entry,
                      int x, int z, double offsetX, double offsetZ,
                      double vOffset, int bottom, int top, float alpha,
                      int light, double jitter)
    {
        double x0 = x - offsetX + 0.5D - 0.0D;
        double x1 = x + offsetX + 0.5D;
        double z0 = z - offsetZ + 0.5D;
        double z1 = z + offsetZ + 0.5D;
        vertex(consumer, entry, x0, top, z0, 0.0D + jitter, bottom * 0.25D + vOffset, alpha, light);
        vertex(consumer, entry, x1, top, z1, 1.0D + jitter, bottom * 0.25D + vOffset, alpha, light);
        vertex(consumer, entry, x1, bottom, z1, 1.0D + jitter, top * 0.25D + vOffset, alpha, light);
        vertex(consumer, entry, x0, bottom, z0, 0.0D + jitter, top * 0.25D + vOffset, alpha, light);
    }

    private void vertex(VertexConsumer consumer, MatrixStack.Entry entry,
                        double x, double y, double z, double u, double v,
                        float alpha, int light)
    {
        consumer.vertex(entry, (float) x, (float) y, (float) z)
                .texture((float) u, (float) v)
                .color(1.0F, 1.0F, 1.0F, alpha)
                .light(light);
    }

    private void updateRainCoords(int rendererUpdateCount)
    {
        COORD_RANDOM.setSeed(rendererUpdateCount);
        for (int x = 0; x < 32; x++)
        {
            for (int z = 0; z < 32; z++)
            {
                int index = x * 32 + z;
                RAIN_X_COORDS[index] = COORD_RANDOM.nextFloat() * 2.0F - 1.0F;
                RAIN_Y_COORDS[index] = COORD_RANDOM.nextFloat() * 2.0F - 1.0F;
            }
        }
    }

    private static final class ListenerRender extends ModuleListener<Weather, Render3DEvent>
    {
        public ListenerRender(Weather module)
        {
            super(module, Render3DEvent.class, Integer.MIN_VALUE);
        }

        @Override
        public void invoke(Render3DEvent event)
        {
            module.currentEvent = event;
        }
    }
}

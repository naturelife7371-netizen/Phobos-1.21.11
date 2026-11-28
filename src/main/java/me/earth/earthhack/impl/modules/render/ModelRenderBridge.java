package me.earth.earthhack.impl.modules.render;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import me.earth.earthhack.impl.util.render.RenderAdapter;
import me.earth.earthhack.impl.util.render.TextureLoader;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

/**
 * Supplies the render state that the archived model hooks no longer carry.
 * Fabric's entity pass owns the matrices and vertex consumers, so the current
 * {@link net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext}
 * is captured around that pass and reused by the model listeners.
 */
public final class ModelRenderBridge
{
    public static final Identifier SOLID_TEXTURE =
            Identifier.of("minecraft", "textures/block/white_concrete.png");
    public static final Identifier RAINBOW_TEXTURE =
            Identifier.of("minecraft", "textures/rainbow.png");
    public static final Identifier GALAXY_TEXTURE =
            Identifier.of("earthhack", "textures/client/galaxy.jpg");

    private static final RenderLayer SOLID =
            RenderLayers.entitySolid(SOLID_TEXTURE);
    private static final RenderLayer TRANSLUCENT =
            RenderLayers.entityTranslucent(SOLID_TEXTURE);
    private static final RenderLayer THROUGH_SOLID =
            entityLayer(SOLID_TEXTURE, false, true);
    private static final RenderLayer THROUGH_TRANSLUCENT =
            entityLayer(SOLID_TEXTURE, true, true);
    private static final RenderLayer RAINBOW =
            entityLayer(RAINBOW_TEXTURE, true, false);
    private static final RenderLayer RAINBOW_THROUGH =
            entityLayer(RAINBOW_TEXTURE, true, true);
    private static final RenderLayer GALAXY =
            entityLayer(GALAXY_TEXTURE, true, false);
    private static final RenderLayer GALAXY_THROUGH =
            entityLayer(GALAXY_TEXTURE, true, true);
    private static final RenderLayer WIREFRAME_THROUGH = lineLayer(true);

    private static final ThreadLocal<MatrixStack> MATRICES = new ThreadLocal<>();
    private static final ThreadLocal<VertexConsumerProvider> CONSUMERS =
            new ThreadLocal<>();
    // Set by the submitModel redirect so custom geometry uses the same pose
    // as the vanilla model instead of the stale entity-pass stack.
    private static final ThreadLocal<MatrixStack> MODEL_MATRICES =
            new ThreadLocal<>();

    static
    {
        WorldRenderEvents.BEFORE_ENTITIES.register(context ->
        {
            MATRICES.set(context.matrices());
            CONSUMERS.set(context.consumers());
        });
        WorldRenderEvents.AFTER_ENTITIES.register(context ->
        {
            MATRICES.remove();
            CONSUMERS.remove();
        });
    }

    private ModelRenderBridge() { }

    private static RenderPipeline entityPipeline(boolean through)
    {
        RenderPipeline.Builder builder = RenderPipeline
                .builder(RenderPipelines.ENTITY_SNIPPET)
                .withLocation("pipeline/earthhack/chams_entity_"
                        + (through ? "through" : "normal"))
                .withSampler("Sampler1")
                .withCull(false)
                .withBlend(BlendFunction.TRANSLUCENT)
                .withDepthWrite(!through);
        if (through)
        {
            builder.withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST);
        }
        return RenderPipelines.register(builder.build());
    }

    private static RenderLayer entityLayer(Identifier texture,
                                           boolean translucent,
                                           boolean through)
    {
        RenderSetup.Builder setup = RenderSetup.builder(entityPipeline(through))
                .texture("Sampler0", texture)
                .useLightmap()
                .useOverlay();
        if (translucent)
        {
            setup.translucent();
        }
        return RenderLayer.of("earthhack_entity_" + texture.getPath()
                + (translucent ? "_translucent" : "_solid")
                + (through ? "_through" : ""), setup.build());
    }

    private static RenderLayer lineLayer(boolean through)
    {
        RenderPipeline.Builder builder = RenderPipeline
                .builder(RenderPipelines.RENDERTYPE_LINES_SNIPPET)
                .withLocation("pipeline/earthhack/chams_lines_"
                        + (through ? "through" : "normal"))
                .withBlend(BlendFunction.TRANSLUCENT)
                .withDepthWrite(false);
        if (through)
        {
            builder.withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST);
        }
        RenderPipeline pipeline = RenderPipelines.register(builder.build());
        return RenderLayer.of("earthhack_lines"
                + (through ? "_through" : ""),
                RenderSetup.builder(pipeline).build());
    }

    public static boolean isAvailable()
    {
        return MATRICES.get() != null && CONSUMERS.get() != null;
    }

    public static void setModelMatrices(MatrixStack matrices)
    {
        if (matrices == null)
        {
            MODEL_MATRICES.remove();
        }
        else
        {
            MODEL_MATRICES.set(matrices);
        }
    }

    public static void clearModelMatrices()
    {
        MODEL_MATRICES.remove();
    }

    public static MatrixStack matrices()
    {
        MatrixStack model = MODEL_MATRICES.get();
        if (model != null)
        {
            return model;
        }
        MatrixStack matrices = MATRICES.get();
        return matrices == null ? RenderAdapter.matrices() : matrices;
    }

    public static VertexConsumerProvider consumers()
    {
        return CONSUMERS.get();
    }

    public static void render(EntityModel<?> model, int color,
                              boolean texture, boolean translucent)
    {
        render(model, color, texture, translucent, false);
    }

    public static void render(EntityModel<?> model, int color,
                              boolean texture, boolean translucent,
                              boolean throughWalls)
    {
        // The archived Chams "Texture" setting bound the galaxy texture while
        // the solid path disabled texturing. The boolean overload lost that
        // choice and always used SOLID_TEXTURE.
        render(model, texture ? GALAXY_TEXTURE : SOLID_TEXTURE, color,
                translucent, throughWalls);
    }

    public static void render(EntityModel<?> model, Identifier texture,
                              int color, boolean translucent,
                              boolean throughWalls)
    {
        VertexConsumerProvider provider = consumers();
        if (model == null || provider == null)
        {
            return;
        }

        RenderLayer layer = chooseLayer(texture, translucent, throughWalls);
        model.render(matrices(), provider.getBuffer(layer),
                LightmapTextureManager.pack(15, 15),
                OverlayTexture.DEFAULT_UV, color);
    }

    private static RenderLayer chooseLayer(Identifier texture,
                                           boolean translucent,
                                           boolean throughWalls)
    {
        // RenderSetup.getTextures() dereferences the GpuTextureView when the
        // batch is submitted. Textures registered after the resource reload
        // have no view yet, so upload them here exactly as 1.8 bound them.
        TextureLoader.ensure(texture);
        if (texture.equals(RAINBOW_TEXTURE))
        {
            return throughWalls ? RAINBOW_THROUGH : RAINBOW;
        }
        if (texture.equals(GALAXY_TEXTURE))
        {
            return throughWalls ? GALAXY_THROUGH : GALAXY;
        }
        if (throughWalls)
        {
            return translucent ? THROUGH_TRANSLUCENT : THROUGH_SOLID;
        }
        return translucent ? TRANSLUCENT : SOLID;
    }

    public static void wireframe(EntityModel<?> model, int color, float width)
    {
        wireframe(model, color, width, false);
    }

    public static void wireframe(EntityModel<?> model, int color, float width,
                                 boolean throughWalls)
    {
        VertexConsumerProvider provider = consumers();
        if (model == null || provider == null)
        {
            return;
        }

        MatrixStack matrices = matrices();
        VertexConsumer consumer = provider.getBuffer(throughWalls
                ? WIREFRAME_THROUGH
                : RenderLayers.linesTranslucent());
        model.getRootPart().forEachCuboid(matrices, (entry, name, index, cuboid) ->
        {
            for (ModelPart.Quad quad : cuboid.sides)
            {
                ModelPart.Vertex[] vertices = quad.vertices();
                for (int i = 0; i < vertices.length; i++)
                {
                    ModelPart.Vertex from = vertices[i];
                    ModelPart.Vertex to = vertices[(i + 1) % vertices.length];
                    RenderAdapter.line(consumer, entry,
                            from.worldX(), from.worldY(), from.worldZ(),
                            to.worldX(), to.worldY(), to.worldZ(),
                            color, width);
                }
            }
        });
    }
}

package me.earth.earthhack.impl.util.render.entity;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;

import java.nio.ByteBuffer;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Used when the color of a cube will not be changing frequently.
 *
 * The archived GL15 VBO is now a {@link GpuBuffer} uploaded once at
 * construction and drawn with a RenderPass. The legacy mode is
 * translated to the matching VertexFormat draw mode.
 *
 * @author megyn
 */
public class StaticCubeRenderer implements AutoCloseable
{
    private static final AtomicInteger IDS = new AtomicInteger();

    private final GpuBuffer buffer;
    private final RenderPipeline pipeline;
    private final VertexFormat.DrawMode drawMode;
    private final int vertices;
    private final int id;

    public StaticCubeRenderer(ByteBuffer vertices, VertexFormat format, int mode)
    {
        this.id = IDS.incrementAndGet();
        this.drawMode = drawMode(mode);
        this.vertices = vertices.remaining() / format.getVertexSize();
        this.buffer = RenderSystem.getDevice().createBuffer(
                () -> "earthhack-static-cube-" + id,
                GpuBuffer.USAGE_VERTEX, vertices.slice());
        // RenderPipeline.Builder#withSnippet is package private in 1.21.11;
        // the fully declared vanilla line pipeline is used instead.
        this.pipeline = RenderPipelines.LINES;
    }

    private static VertexFormat.DrawMode drawMode(int mode)
    {
        return switch (mode)
        {
            case 0x0000 -> VertexFormat.DrawMode.POINTS;
            case 0x0001, 0x0002 -> VertexFormat.DrawMode.LINES;
            case 0x0003 -> VertexFormat.DrawMode.DEBUG_LINE_STRIP;
            case 0x0005 -> VertexFormat.DrawMode.TRIANGLE_STRIP;
            case 0x0006 -> VertexFormat.DrawMode.TRIANGLE_FAN;
            case 0x0007 -> VertexFormat.DrawMode.QUADS;
            default -> VertexFormat.DrawMode.TRIANGLES;
        };
    }

    public void render(double partialTicks)
    {
        GpuTextureView color =
                RenderSystem.outputColorTextureOverride != null
                        ? RenderSystem.outputColorTextureOverride
                        : MinecraftClient.getInstance().getFramebuffer()
                                .getColorAttachmentView();
        try (RenderPass pass = RenderSystem.getDevice().createCommandEncoder()
                .createRenderPass(() -> "earthhack-static-cube-" + id,
                        color, java.util.OptionalInt.empty()))
        {
            RenderSystem.bindDefaultUniforms(pass);
            pass.setPipeline(pipeline);
            pass.setVertexBuffer(0, buffer);
            pass.draw(vertices, 0);
        }
    }

    public VertexFormat.DrawMode getDrawMode()
    {
        return drawMode;
    }

    @Override
    public void close()
    {
        buffer.close();
    }
}

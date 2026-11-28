package me.earth.earthhack.impl.util.render.entity;

import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import me.earth.earthhack.impl.util.math.Vector3f;
import net.minecraft.client.render.BufferBuilder;

import java.nio.FloatBuffer;

/**
 * ONLY USE FLOATS FOR COORDINATES
 *
 * VertexFormat/BufferBuilder moved to com.mojang.blaze3d.vertex and the
 * per-vertex methods were renamed in 1.21.11. The caller now owns begin/end
 * of the buffer; this class only appends the four vertices.
 *
 * @author megyn
 */
public class PlainQuad
{
    private final Vector3f[] vertices = new Vector3f[4];
    private final VertexFormat format;
    private FloatBuffer buffer;

    public PlainQuad(Vector3f f, Vector3f f1, Vector3f f2, Vector3f f3,
                     VertexFormat format, FloatBuffer buffer)
    {
        vertices[0] = f;
        vertices[1] = f1;
        vertices[2] = f2;
        vertices[3] = f3;
        this.format = format;
        this.buffer = buffer;
    }

    public void render(BufferBuilder renderer, float scale)
    {
        int bufferIndex = 0;
        for (int i = 0; i < 4; ++i)
        {
            for (VertexFormatElement element : format.getElements())
            {
                int size = element.count();
                VertexFormatElement.Usage usage = element.usage();
                if (usage == VertexFormatElement.Usage.POSITION)
                {
                    float x = size >= 1 ? buffer.get(bufferIndex) : 0.0f;
                    float y = size >= 2 ? buffer.get(bufferIndex + 1) : 0;
                    float z = size >= 3 ? buffer.get(bufferIndex + 2) : 0;
                    renderer.vertex(x * scale, y * scale, z * scale);
                }
                else if (usage == VertexFormatElement.Usage.UV)
                {
                    float u = size >= 1 ? buffer.get(bufferIndex) : 0.0f;
                    float v = size >= 2 ? buffer.get(bufferIndex + 1) : 0.0f;
                    renderer.texture(u * scale, v * scale);
                }
                else if (usage == VertexFormatElement.Usage.NORMAL)
                {
                    float nx = size >= 1 ? buffer.get(bufferIndex) : 0.0f;
                    float ny = size >= 2 ? buffer.get(bufferIndex + 1) : 0.0f;
                    float nz = size >= 3 ? buffer.get(bufferIndex + 2) : 0.0f;
                    renderer.normal(nx * scale, ny * scale, nz * scale);
                }
                else if (usage == VertexFormatElement.Usage.COLOR)
                {
                    float r = size >= 1 ? buffer.get(bufferIndex) : 0.0f;
                    float g = size >= 2 ? buffer.get(bufferIndex + 1) : 0.0f;
                    float b = size >= 3 ? buffer.get(bufferIndex + 2) : 0.0f;
                    float a = size >= 4 ? buffer.get(bufferIndex + 3) : 1.0f;
                    renderer.color((int) (r * 255 * scale),
                            (int) (g * 255 * scale),
                            (int) (b * 255 * scale),
                            (int) (a * 255 * scale));
                }
                bufferIndex += size;
            }
        }
    }

    public FloatBuffer getBuffer()
    {
        return buffer;
    }

    public void setBuffer(FloatBuffer buffer)
    {
        // this.buffer.clear();
        this.buffer = buffer;
    }

}

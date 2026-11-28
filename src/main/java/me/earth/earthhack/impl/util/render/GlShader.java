package me.earth.earthhack.impl.util.render;

import me.earth.earthhack.api.util.interfaces.Nameable;
import me.earth.earthhack.impl.util.render.shader.ModernShader;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector4f;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.FloatBuffer;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Compatibility facade for the archived custom shaders. The public API is
 * unchanged; compilation and uniform storage are delegated to
 * {@link ModernShader}, which targets the 1.21.11 render-pipeline API.
 */
public class GlShader implements Nameable, AutoCloseable
{
    private static final AtomicInteger IDS = new AtomicInteger();
    private static volatile GlShader current;

    private final ModernShader shader;
    private final String name;
    private final int programId;
    private final int vertexShaderId;
    private final int fragmentShaderId;

    public GlShader(InputStream sourceStream, String name)
    {
        this.name = name;
        String[] sources = split(readSource(sourceStream));
        this.shader = ModernShader.create(name, sources[1]);
        this.programId = IDS.incrementAndGet();
        this.vertexShaderId = IDS.incrementAndGet();
        this.fragmentShaderId = IDS.incrementAndGet();
    }

    public GlShader(String name)
    {
        this(GlShader.class.getResourceAsStream("/shaders/" + name + ".shader"), name);
    }

    public GlShader(int programId, int vertexShaderId, int fragmentShaderId)
    {
        this.programId = programId;
        this.vertexShaderId = vertexShaderId;
        this.fragmentShaderId = fragmentShaderId;
        this.name = "legacy-" + programId;
        this.shader = ModernShader.create(this.name,
                "uniform sampler2D sampler;\n"
                        + "void main() { fragColor = texture(sampler, tex_coord.xy); }\n");
    }

    public static GlShader current()
    {
        return current;
    }

    public ModernShader modernShader()
    {
        return shader;
    }

    public void bind()
    {
        current = this;
    }

    public void unbind()
    {
        if (current == this)
        {
            current = null;
        }
    }

    @Override
    public void close()
    {
        unbind();
        shader.close();
    }

    @Override
    protected void finalize()
    {
        close();
    }

    public int createUniform(String uniformName)
    {
        return shader.slot(uniformName);
    }

    public void set(String uniformName, int value)
    {
        shader.set(uniformName, value);
    }

    public void set(String uniformName, float value)
    {
        shader.set(uniformName, value);
    }

    public void set(String uniformName, boolean value)
    {
        shader.set(uniformName, value);
    }

    public void set(String uniformName, Vec2f value)
    {
        shader.set(uniformName, value);
    }

    public void set(String uniformName, Vec3d value)
    {
        shader.set(uniformName, value);
    }

    public void set(String uniformName, Vector4f value)
    {
        shader.set(uniformName, value);
    }

    public void set(String uniformName, Color value)
    {
        shader.set(uniformName, new Color(
                value.getRed(), value.getBlue(),
                value.getGreen(), value.getAlpha()));
    }

    public void set(String uniformName, FloatBuffer matrix)
    {
        shader.set(uniformName, matrix);
    }

    public void set(String uniformName, int[] integers)
    {
        shader.set(uniformName, integers);
    }

    public int getVertexShaderId()
    {
        return vertexShaderId;
    }

    public int getFragmentShaderId()
    {
        return fragmentShaderId;
    }

    public int getProgramId()
    {
        return programId;
    }

    @Override
    public String getName()
    {
        return name;
    }

    public static GlShader createShader(String name)
    {
        return createShader(name,
                GlShader.class.getResourceAsStream("/shaders/" + name + ".shader"));
    }

    public static GlShader createShader(String name, InputStream sourceStream)
    {
        if (sourceStream == null)
        {
            return null;
        }
        return new GlShader(sourceStream, name);
    }

    private static String readSource(InputStream stream)
    {
        if (stream == null)
        {
            return "";
        }
        try (InputStream input = stream)
        {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[512];
            int read;
            while ((read = input.read(buffer, 0, buffer.length)) != -1)
            {
                out.write(buffer, 0, read);
            }
            return new String(out.toByteArray(), StandardCharsets.UTF_8);
        }
        catch (IOException e)
        {
            e.printStackTrace();
            return "";
        }
    }

    private static String[] split(String source)
    {
        StringBuilder vertex = new StringBuilder();
        StringBuilder fragment = new StringBuilder();
        int mode = -1;
        for (String line : source.split("\n"))
        {
            if (line.contains("#shader vert") || line.contains("#shader vertex"))
            {
                mode = 0;
            }
            else if (line.contains("#shader frag")
                    || line.contains("#shader fragment"))
            {
                mode = 1;
            }
            else if (mode == 0)
            {
                vertex.append(line).append('\n');
            }
            else if (mode == 1)
            {
                fragment.append(line).append('\n');
            }
        }
        if (fragment.length() == 0)
        {
            fragment.append(source);
        }
        return new String[]{vertex.toString(), fragment.toString()};
    }
}

package me.earth.earthhack.impl.util.render.shader;

import me.earth.earthhack.api.util.interfaces.Nameable;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

/**
 * Compatibility base for the archived standalone shaders. Source files are
 * still read from their original locations and compiled through
 * {@link ModernShader} instead of the removed ARB entry points.
 */
public abstract class Shader implements Nameable
{
    private final ModernShader shader;
    private final String name;
    private final boolean initialized;
    private final List<String> declaredUniforms;

    public Shader(String name, String path, String[] uniforms)
    {
        this(name, path);
        this.declaredUniforms.addAll(Arrays.asList(uniforms));
    }

    public Shader(String name, String path)
    {
        this.name = name;
        this.declaredUniforms = new java.util.ArrayList<>();
        String source = readResource("/shaders/" + path);
        this.shader = source.isEmpty() ? null : ModernShader.create(name, source);
        this.initialized = shader != null;
    }

    @Override
    public String getName()
    {
        return name;
    }

    public boolean isInitialized()
    {
        return initialized;
    }

    public ModernShader getShader()
    {
        return shader;
    }

    public List<String> getDeclaredUniforms()
    {
        return declaredUniforms;
    }

    private static String readResource(String path)
    {
        try (InputStream stream = Shader.class.getResourceAsStream(path))
        {
            if (stream == null)
            {
                return "";
            }
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[512];
            int read;
            while ((read = stream.read(buffer, 0, buffer.length)) != -1)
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
}

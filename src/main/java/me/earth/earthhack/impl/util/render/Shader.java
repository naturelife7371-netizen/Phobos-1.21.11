package me.earth.earthhack.impl.util.render;

import com.mojang.blaze3d.textures.GpuTextureView;
import me.earth.earthhack.api.util.interfaces.Globals;
import me.earth.earthhack.impl.util.render.shader.ModernShader;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * Modern replacement for the legacy ARB shader base. Sources are read from the
 * archived resource locations, translated and compiled as a RenderPipeline.
 */
public abstract class Shader implements Globals
{
    protected final ModernShader modernShader;
    private final Map<String, Integer> uniformsMap = new HashMap<>();

    public Shader(final String fragmentShader)
    {
        String source = readResource(
                "/assets/minecraft/earthhack/shaders/frag/" + fragmentShader);
        readResource("/assets/minecraft/earthhack/shaders/vertex.vert");
        this.modernShader = ModernShader.create(fragmentShader, source);
    }

    private boolean pushedMatrix;

    public void startShader()
    {
        if (RenderAdapter.worldEvent() != null && RenderAdapter.matrices() != null)
        {
            RenderAdapter.matrices().push();
            pushedMatrix = true;
        }
        if (uniformsMap.isEmpty())
        {
            setupUniforms();
        }
        updateUniforms();
    }

    public void stopShader()
    {
        if (pushedMatrix && RenderAdapter.matrices() != null)
        {
            RenderAdapter.matrices().pop();
        }
        pushedMatrix = false;
    }

    public abstract void setupUniforms();

    public abstract void updateUniforms();

    public void setUniform(final String uniformName, final int location)
    {
        uniformsMap.put(uniformName, location);
    }

    public void setupUniform(final String uniformName)
    {
        setUniform(uniformName, modernShader.slot(uniformName));
    }

    public int getUniform(final String uniformName)
    {
        Integer location = uniformsMap.get(uniformName);
        return location == null ? -1 : location;
    }

    protected void uniform1i(String name, int value)
    {
        modernShader.set(name, value);
    }

    protected void uniform1f(String name, float value)
    {
        modernShader.set(name, value);
    }

    protected void uniform2f(String name, float x, float y)
    {
        modernShader.set(name, new org.joml.Vector2f(x, y));
    }

    protected void uniform3f(String name, float x, float y, float z)
    {
        modernShader.set(name, new org.joml.Vector3f(x, y, z));
    }

    protected void uniform4f(String name, float x, float y, float z, float w)
    {
        modernShader.set(name, new org.joml.Vector4f(x, y, z, w));
    }

    protected void bindSampler(String name, GpuTextureView view)
    {
        modernShader.bindTexture(name, view);
    }

    protected ModernShader shader()
    {
        return modernShader;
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

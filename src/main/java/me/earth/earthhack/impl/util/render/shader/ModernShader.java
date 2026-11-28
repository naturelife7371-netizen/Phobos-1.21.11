package me.earth.earthhack.impl.util.render.shader;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.shaders.ShaderType;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.textures.TextureFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.GlImportProcessor;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.gl.GpuSampler;
import net.minecraft.client.gl.ShaderSourceGetter;
import net.minecraft.client.gl.UniformType;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.resource.Resource;
import net.minecraft.util.Identifier;
import org.joml.Vector2f;
import org.joml.Vector3f;
import org.joml.Vector4f;

import java.awt.Color;
import java.io.BufferedReader;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Runtime bridge for the archived GLSL 120 shaders. The shader files themselves
 * are unchanged; their sources are split, translated to GLSL 330 and compiled
 * as ordinary 1.21.11 render pipelines. Non-sampler uniforms are packed into a
 * single std140 uniform buffer and samplers are bound through RenderPass.
 */
public final class ModernShader implements AutoCloseable
{
    private static final AtomicInteger NEXT_ID = new AtomicInteger();
    private static final Pattern UNIFORM = Pattern.compile(
            "^\\s*uniform\\s+(bool|int|float|vec2|vec3|vec4|mat4|sampler2D)\\s+"
                    + "([A-Za-z_]\\w*)\\s*(?:\\[[^]]+])?\\s*;.*$",
            Pattern.MULTILINE);
    private static final Pattern VERSION = Pattern.compile(
            "^\\s*#version\\s+\\d+.*$", Pattern.MULTILINE);
    private static final Pattern VARYING = Pattern.compile(
            "\\bvarying\\b");
    private static final Pattern FRAG_COLOR = Pattern.compile(
            "\\bgl_FragColor\\b");
    private static final Pattern TEX_COORD = Pattern.compile(
            "\\bgl_TexCoord\\s*\\[\\s*0\\s*]");
    private static final Pattern TEXTURE_2D = Pattern.compile(
            "\\btexture2D\\s*\\(");
    private static final Pattern FRAG_COORD = Pattern.compile(
            "\\bgl_FragCoord\\b(?!\\s*\\.)");
    private static final Pattern MAIN = Pattern.compile(
            "void\\s+main\\s*\\(\\s*(?:void\\s*)?\\)\\s*\\{");
    private static final Pattern TEX_COORD_DECL = Pattern.compile(
            "(?m)^\\s*in\\s+vec4\\s+tex_coord\\s*;");

    // The archived shaders were drawn as a scaled-GUI overlay with an
    // orthographic projection. 1.21.11 owns ProjMat/ModelViewMat for the
    // active pass, so use a clip-space fullscreen quad instead. Otherwise the
    // 0..1 quad is projected with the world camera and lands in the wrong
    // place with stale texture data.
    private static final String VERTEX_SOURCE =
            "#version 330\n"
            + "in vec3 Position;\n"
            + "in vec3 Normal;\n"
            + "in vec2 UV;\n"
            + "in vec4 Color;\n"
            + "out vec2 texCoord;\n"
            + "out vec3 pos;\n"
            + "out vec3 normal;\n"
            + "out vec4 tex_coord;\n"
            + "void main() {\n"
            + "    gl_Position = vec4(Position.xy * 2.0 - 1.0, 0.0, 1.0);\n"
            + "    texCoord = UV;\n"
            + "    pos = Position;\n"
            + "    normal = Normal;\n"
            + "    tex_coord = vec4(UV, 0.0, 1.0);\n"
            + "}\n";

    private final String name;
    private final Identifier vertexId;
    private final Identifier fragmentId;
    private final RenderPipeline pipeline;
    private final GpuSampler sampler;
    private final Map<String, Uniform> uniforms = new LinkedHashMap<>();
    private final Map<String, String> samplers = new LinkedHashMap<>();
    private final Map<String, GpuTextureView> textures = new HashMap<>();
    private final ByteBuffer values;
    private final GpuBuffer uniformBuffer;

    private ModernShader(String name, String fragmentSource)
    {
        this.name = name;
        int id = NEXT_ID.incrementAndGet();
        String safe = name.replaceAll("[^a-zA-Z0-9_.-]", "_");
        this.vertexId = Identifier.of("earthhack",
                "shader/" + safe + "/" + id + "/vertex");
        this.fragmentId = Identifier.of("earthhack",
                "shader/" + safe + "/" + id + "/fragment");

        collectUniforms(fragmentSource);
        String translated = translateFragment(fragmentSource);
        String vertexSource = resolveImports(VERTEX_SOURCE);
        ShaderSourceGetter getter = (identifier, type) ->
        {
            if (identifier.equals(vertexId) && type == ShaderType.VERTEX)
            {
                return vertexSource;
            }
            if (identifier.equals(fragmentId) && type == ShaderType.FRAGMENT)
            {
                return translated;
            }
            MinecraftClient client = MinecraftClient.getInstance();
            return client == null || client.getShaderLoader() == null
                    ? null : client.getShaderLoader().getSource(identifier, type);
        };

        RenderPipeline.Builder builder = RenderPipeline.builder()
                .withLocation(Identifier.of("earthhack",
                        "pipeline/" + safe + "/" + id))
                .withVertexShader(vertexId)
                .withFragmentShader(fragmentId)
                .withVertexFormat(
                        VertexFormats.POSITION_TEXTURE,
                        VertexFormat.DrawMode.TRIANGLES)
                .withDepthTestFunction(
                        com.mojang.blaze3d.platform.DepthTestFunction.NO_DEPTH_TEST)
                .withDepthWrite(false)
                .withCull(false)
                .withBlend(BlendFunction.TRANSLUCENT);
        if (!uniforms.isEmpty())
        {
            builder.withUniform("EarthhackUniforms", UniformType.UNIFORM_BUFFER);
        }
        for (String sampler : samplers.values())
        {
            builder.withSampler(sampler);
        }
        this.pipeline = builder.build();

        int size = uniformBufferSize();
        this.values = ByteBuffer.allocateDirect(Math.max(16, size))
                .order(ByteOrder.nativeOrder());
        GpuBuffer buffer = RenderSystem.getDevice().createBuffer(
                () -> "earthhack-uniforms-" + name,
                GpuBuffer.USAGE_UNIFORM | GpuBuffer.USAGE_COPY_DST,
                Math.max(16, size));
        this.uniformBuffer = buffer;
        this.sampler = RenderSystem.getDevice().createSampler(
                com.mojang.blaze3d.textures.AddressMode.CLAMP_TO_EDGE,
                com.mojang.blaze3d.textures.AddressMode.CLAMP_TO_EDGE,
                com.mojang.blaze3d.textures.FilterMode.LINEAR,
                com.mojang.blaze3d.textures.FilterMode.LINEAR,
                1, java.util.OptionalDouble.empty());
        RenderSystem.getDevice().precompilePipeline(pipeline, getter);
    }

    public static ModernShader create(String name, String fragmentSource)
    {
        return new ModernShader(name, fragmentSource);
    }

    private void collectUniforms(String source)
    {
        Matcher matcher = UNIFORM.matcher(source);
        int slot = 0;
        int byteOffset = 0;
        while (matcher.find())
        {
            String type = matcher.group(1);
            String uniformName = matcher.group(2);
            if ("sampler2D".equals(type))
            {
                // Several archived shaders declare a sampler but never sample
                // it. Registering those with the pipeline makes Minecraft warn
                // about an unused sampler and leaves a texture unit bound to
                // stale data. Only real samples get a pipeline sampler.
                if (occurrences(source, uniformName) > 1)
                {
                    String internal = "EarthhackSampler" + samplers.size();
                    samplers.put(uniformName, internal);
                }
                continue;
            }
            int slots = "mat4".equals(type) ? 4 : 1;
            int size = slots * 16;
            uniforms.put(uniformName,
                    new Uniform(uniformName, type, slot, byteOffset, size));
            slot += slots;
            byteOffset += size;
        }
    }

    private static int occurrences(String source, String identifier)
    {
        Matcher matcher = Pattern.compile("\\b" + Pattern.quote(identifier)
                + "\\b").matcher(stripComments(source));
        int count = 0;
        while (matcher.find())
        {
            count++;
        }
        return count;
    }

    private static String stripComments(String source)
    {
        StringBuilder result = new StringBuilder(source.length());
        boolean lineComment = false;
        boolean blockComment = false;
        for (int i = 0; i < source.length(); i++)
        {
            char c = source.charAt(i);
            char next = i + 1 < source.length() ? source.charAt(i + 1) : '\0';
            if (lineComment)
            {
                if (c == '\n')
                {
                    lineComment = false;
                    result.append(c);
                }
                continue;
            }
            if (blockComment)
            {
                if (c == '*' && next == '/')
                {
                    blockComment = false;
                    i++;
                }
                continue;
            }
            if (c == '/' && next == '/')
            {
                lineComment = true;
                i++;
            }
            else if (c == '/' && next == '*')
            {
                blockComment = true;
                i++;
            }
            else
            {
                result.append(c);
            }
        }
        return result.toString();
    }

    private String translateFragment(String source)
    {
        StringBuilder block = new StringBuilder();
        StringBuilder globals = new StringBuilder();
        if (!uniforms.isEmpty())
        {
            block.append("layout(std140) uniform EarthhackUniforms {\n");
            int slot = 0;
            for (Uniform uniform : uniforms.values())
            {
                if ("mat4".equals(uniform.type))
                {
                    block.append("    mat4 earthhackSlot").append(slot)
                            .append(";\n");
                    slot += 4;
                }
                else
                {
                    block.append("    vec4 earthhackSlot").append(slot)
                            .append(";\n");
                    slot++;
                }
            }
            block.append("};\n");
            for (Uniform uniform : uniforms.values())
            {
                globals.append(declaration(uniform)).append('\n');
            }
        }
        for (Map.Entry<String, String> entry : samplers.entrySet())
        {
            globals.append("uniform sampler2D ").append(entry.getValue())
                    .append(";\n");
        }

        String body = VERSION.matcher(source).replaceAll("");
        Matcher matcher = UNIFORM.matcher(body);
        StringBuffer stripped = new StringBuffer();
        while (matcher.find())
        {
            matcher.appendReplacement(stripped, "");
        }
        matcher.appendTail(stripped);
        body = stripped.toString();
        body = VARYING.matcher(body).replaceAll("in");
        body = FRAG_COLOR.matcher(body).replaceAll("fragColor");
        body = TEX_COORD.matcher(body).replaceAll("tex_coord");
        body = FRAG_COORD.matcher(body).replaceAll("gl_FragCoord.xy");
        for (Map.Entry<String, String> entry : samplers.entrySet())
        {
            body = replaceIdentifier(body, entry.getKey(), entry.getValue());
        }
        body = TEXTURE_2D.matcher(body).replaceAll("texture(");

        StringBuilder assignments = new StringBuilder();
        for (Uniform uniform : uniforms.values())
        {
            assignments.append("    ").append(uniform.name).append(" = ")
                    .append(readUniform(uniform)).append(";\n");
        }
        if (assignments.length() > 0)
        {
            Matcher main = MAIN.matcher(body);
            if (main.find())
            {
                StringBuffer withAssignments = new StringBuffer();
                main.appendReplacement(withAssignments,
                        Matcher.quoteReplacement(main.group() + "\n" + assignments));
                main.appendTail(withAssignments);
                body = withAssignments.toString();
            }
        }

        StringBuilder result = new StringBuilder();
        result.append("#version 330\n");
        if (!TEX_COORD_DECL.matcher(body).find())
        {
            result.append("in vec4 tex_coord;\n");
        }
        result.append("layout(location = 0) out vec4 fragColor;\n");
        result.append(block);
        result.append(globals);
        result.append(body);
        return result.toString();
    }

    private static String declaration(Uniform uniform)
    {
        return switch (uniform.type)
        {
            case "bool", "int", "float", "vec2", "vec3", "vec4", "mat4"
                    -> uniform.type + " " + uniform.name + ";";
            default -> "";
        };
    }

    private static String readUniform(Uniform uniform)
    {
        String ref = "earthhackSlot" + uniform.slot;
        return switch (uniform.type)
        {
            case "bool" -> "(int(" + ref + ".x) != 0)";
            case "int" -> "int(" + ref + ".x)";
            case "float" -> ref + ".x";
            case "vec2" -> ref + ".xy";
            case "vec3" -> ref + ".xyz";
            case "vec4", "mat4" -> ref;
            default -> ref;
        };
    }

    private static String replaceIdentifier(String source, String from, String to)
    {
        return Pattern.compile("\\b" + Pattern.quote(from) + "\\b")
                .matcher(source).replaceAll(Matcher.quoteReplacement(to));
    }

    private static String resolveImports(String source)
    {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.getResourceManager() == null)
        {
            return source;
        }
        Set<Identifier> processed = new HashSet<>();
        GlImportProcessor processor = new GlImportProcessor()
        {
            @Override
            public String loadImport(boolean shaderSource, String name)
            {
                try
                {
                    Identifier id = Identifier.of(name)
                            .withPrefixedPath("shaders/include/");
                    if (!processed.add(id))
                    {
                        return null;
                    }
                    Optional<Resource> resource =
                            client.getResourceManager().getResource(id);
                    if (resource.isEmpty())
                    {
                        return "";
                    }
                    try (BufferedReader reader = resource.get().getReader())
                    {
                        return reader.lines()
                                .collect(Collectors.joining("\n", "", "\n"));
                    }
                }
                catch (Exception e)
                {
                    return "";
                }
            }
        };
        return String.join("\n", processor.readSource(source));
    }

    private int uniformBufferSize()
    {
        int size = 16;
        for (Uniform uniform : uniforms.values())
        {
            size = Math.max(size, uniform.offset + uniform.size);
        }
        return (size + 15) & ~15;
    }

    private void write(Uniform uniform, float[] components)
    {
        if (uniform == null || uniform.type.equals("mat4"))
        {
            return;
        }
        ByteBuffer buffer = values.duplicate();
        buffer.position(uniform.offset);
        for (int i = 0; i < Math.min(4, components.length); i++)
        {
            buffer.putFloat(components[i]);
        }
        upload();
    }

    private void writeMatrix(Uniform uniform, FloatBuffer matrix)
    {
        if (uniform == null || !uniform.type.equals("mat4"))
        {
            return;
        }
        ByteBuffer buffer = values.duplicate();
        buffer.position(uniform.offset);
        FloatBuffer view = matrix.duplicate();
        for (int i = 0; i < 16 && view.hasRemaining(); i++)
        {
            buffer.putFloat(view.get());
        }
        upload();
    }

    private void upload()
    {
        ByteBuffer upload = values.duplicate();
        // duplicate() shares the bytes but not position/limit. values.position()
        // stays 0 while write() advances only its duplicate, so flip() would
        // upload 0 bytes and leave the GLSL UBO stale. Send the full block.
        upload.clear();
        RenderSystem.getDevice().createCommandEncoder()
                .writeToBuffer(uniformBuffer.slice(), upload);
    }

    public void set(String uniformName, int value)
    {
        Uniform uniform = uniforms.get(uniformName);
        write(uniform, new float[]{value, 0.0F, 0.0F, 0.0F});
    }

    public void set(String uniformName, float value)
    {
        write(uniforms.get(uniformName),
                new float[]{value, 0.0F, 0.0F, 0.0F});
    }

    public void set(String uniformName, boolean value)
    {
        set(uniformName, value ? 1 : 0);
    }

    public void set(String uniformName, Vector2f value)
    {
        write(uniforms.get(uniformName),
                new float[]{value.x(), value.y(), 0.0F, 0.0F});
    }

    public void set(String uniformName, net.minecraft.util.math.Vec2f value)
    {
        write(uniforms.get(uniformName),
                new float[]{value.x, value.y, 0.0F, 0.0F});
    }

    public void set(String uniformName, Vector3f value)
    {
        write(uniforms.get(uniformName),
                new float[]{value.x(), value.y(), value.z(), 0.0F});
    }

    public void set(String uniformName, net.minecraft.util.math.Vec3d value)
    {
        write(uniforms.get(uniformName),
                new float[]{(float) value.x, (float) value.y, (float) value.z, 0.0F});
    }

    public void set(String uniformName, Vector4f value)
    {
        write(uniforms.get(uniformName),
                new float[]{value.x(), value.y(), value.z(), value.w()});
    }

    public void set(String uniformName, Color value)
    {
        write(uniforms.get(uniformName), new float[]{
                value.getRed() / 255.0F,
                value.getGreen() / 255.0F,
                value.getBlue() / 255.0F,
                value.getAlpha() / 255.0F});
    }

    public void set(String uniformName, FloatBuffer matrix)
    {
        writeMatrix(uniforms.get(uniformName), matrix);
    }

    public void set(String uniformName, int[] values)
    {
        if (values == null)
        {
            return;
        }
        float[] components = new float[4];
        for (int i = 0; i < Math.min(4, values.length); i++)
        {
            components[i] = values[i];
        }
        write(uniforms.get(uniformName), components);
    }

    public void bindTexture(String uniformName, GpuTextureView view)
    {
        String internal = samplers.get(uniformName);
        if (internal == null)
        {
            return;
        }
        if (view == null)
        {
            textures.remove(internal);
        }
        else
        {
            textures.put(internal, view);
        }
    }

    public int slot(String uniformName)
    {
        Uniform uniform = uniforms.get(uniformName);
        return uniform == null ? -1 : uniform.slot();
    }

    public RenderPipeline pipeline()
    {
        return pipeline;
    }

    public String getName()
    {
        return name;
    }

    /**
     * Draws the translated shader over the supplied target. The quad covers
     * clip space; no pass-owned projection matrix is involved.
     */
    public void draw(GpuTextureView target, int width, int height)
    {
        if (target == null)
        {
            return;
        }
        // 1.21.11 rejects buffer writes while a render pass is open. Update
        // the UBO before opening our pass, otherwise draw() crashes with
        // "Close the existing render pass before performing additional
        // commands" (visible with Skybox).
        if (!uniforms.isEmpty())
        {
            upload();
        }

        CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();
        try (RenderPass pass = encoder.createRenderPass(
                () -> "earthhack-shader-" + name, target, java.util.OptionalInt.empty()))
        {
            pass.setPipeline(pipeline);
            if (!uniforms.isEmpty())
            {
                pass.setUniform("EarthhackUniforms", uniformBuffer);
            }
            for (Map.Entry<String, String> entry : samplers.entrySet())
            {
                GpuTextureView view = textures.get(entry.getValue());
                // Always bind something. Leaving a sampler bound to the unit
                // left over from a previous pass samples stale rainbow/galaxy
                // data into the composite.
                pass.bindTexture(entry.getValue(),
                        view == null ? transparentView() : view, sampler);
            }
            pass.setVertexBuffer(0, quadVertices());
            pass.draw(6, 0);
        }
    }

    private static synchronized GpuTextureView transparentView()
    {
        if (TRANSPARENT_VIEW != null)
        {
            return TRANSPARENT_VIEW;
        }
        GpuTexture texture = RenderSystem.getDevice().createTexture(
                () -> "earthhack-transparent-sampler",
                GpuTexture.USAGE_TEXTURE_BINDING | GpuTexture.USAGE_COPY_DST,
                TextureFormat.RGBA8, 1, 1, 1, 1);
        ByteBuffer pixel = ByteBuffer.allocateDirect(Integer.BYTES)
                .order(ByteOrder.nativeOrder());
        pixel.putInt(0).flip();
        RenderSystem.getDevice().createCommandEncoder().writeToTexture(
                texture, pixel, NativeImage.Format.RGBA, 0, 0, 0, 0, 1, 1);
        TRANSPARENT_TEXTURE = texture;
        TRANSPARENT_VIEW = RenderSystem.getDevice().createTextureView(texture);
        return TRANSPARENT_VIEW;
    }

    private static GpuBuffer quadVertices()
    {
        if (QUAD_VERTICES != null)
        {
            return QUAD_VERTICES;
        }
        ByteBuffer buffer = ByteBuffer.allocateDirect(6 * 5 * Float.BYTES)
                .order(ByteOrder.nativeOrder());
        vertex(buffer, 0.0F, 0.0F, 0.0F, 0.0F);
        vertex(buffer, 0.0F, 1.0F, 0.0F, 1.0F);
        vertex(buffer, 1.0F, 0.0F, 1.0F, 0.0F);
        vertex(buffer, 1.0F, 0.0F, 1.0F, 0.0F);
        vertex(buffer, 0.0F, 1.0F, 0.0F, 1.0F);
        vertex(buffer, 1.0F, 1.0F, 1.0F, 1.0F);
        buffer.flip();
        QUAD_VERTICES = RenderSystem.getDevice().createBuffer(
                () -> "earthhack-fullscreen-quad",
                GpuBuffer.USAGE_VERTEX, buffer);
        return QUAD_VERTICES;
    }

    private static void vertex(ByteBuffer buffer, float x, float y, float u, float v)
    {
        buffer.putFloat(x).putFloat(y).putFloat(0.0F).putFloat(u).putFloat(v);
    }

    @Override
    public void close()
    {
        uniformBuffer.close();
        sampler.close();
    }

    private static GpuBuffer QUAD_VERTICES;
    private static GpuTexture TRANSPARENT_TEXTURE;
    private static GpuTextureView TRANSPARENT_VIEW;

    private record Uniform(String name, String type, int slot,
                           int offset, int size) { }
}

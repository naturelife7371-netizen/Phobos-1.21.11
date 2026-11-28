package me.earth.earthhack.vanilla;

import me.earth.earthhack.impl.core.util.AsmUtil;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.ClassNode;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

public enum Environment
{
    VANILLA,
    SEARGE,
    MCP;

    private static Environment environment;
    private static boolean forge;

    static
    {
        // The LaunchWrapper EarthhackTweaker hook does not exist on Fabric;
        // initialize here so the environment is available before Managers load.
        loadEnvironment();
    }

    public static Environment getEnvironment()
    {
        return environment;
    }

    public static boolean hasForge()
    {
        return forge;
    }

    /**
     * {@code EarthhackTweaker#acceptOptions(List, File, File, String)}
     */
    @SuppressWarnings("unused")
    public static void loadEnvironment()
    {
        Environment env = SEARGE;

        try
        {
            String fml = "net.minecraftforge.common.ForgeHooks";
            byte[] forgeBytes = getClassBytes(fml);
            if (forgeBytes != null)
            {
                forge = true;
            }
            else
            {
                env = VANILLA;
            }
        }
        catch (IOException e)
        {
            env = VANILLA;
        }

        String world = "net.minecraft.world.World";
        byte[] bs = null;
        try
        {
            bs = getClassBytes(world);
        }
        catch (IOException ignored) { }
        if (bs != null)
        {
            ClassNode node = new ClassNode();
            ClassReader reader = new ClassReader(bs);
            reader.accept(node, 0);
            if (AsmUtil.findField(node, "loadedEntityList") != null)
            {
                env = MCP;
            }
        }

        environment = env;
    }

    /** Fabric equivalent of Launch.classLoader.getClassBytes(String). */
    private static byte[] getClassBytes(String name) throws IOException
    {
        InputStream stream = Environment.class.getClassLoader()
                                 .getResourceAsStream(name.replace('.', '/')
                                                      + ".class");
        if (stream == null)
        {
            return null;
        }

        try (InputStream in = stream)
        {
            return in.readAllBytes();
        }
    }

}

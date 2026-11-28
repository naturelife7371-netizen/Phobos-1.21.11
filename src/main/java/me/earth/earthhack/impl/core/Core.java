package me.earth.earthhack.impl.core;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Fabric-side logger holder. The original Forge/LaunchWrapper bootstrap from
 * this class was preserved byte-for-byte under src/forgeonly/java and is not
 * compiled into the Fabric jar. Only the archived LOGGER field is kept here so
 * managers such as PluginManager and PluginRemapper keep their original code.
 */
public final class Core
{
    public static final Logger LOGGER = LogManager.getLogger("3arthh4ck-Core");

    private Core()
    {
    }
}

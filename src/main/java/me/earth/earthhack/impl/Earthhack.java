package me.earth.earthhack.impl;

import me.earth.earthhack.api.util.interfaces.Globals;
import me.earth.earthhack.impl.core.ducks.IMinecraft;
import me.earth.earthhack.impl.managers.Managers;
import me.earth.earthhack.impl.managers.thread.GlobalExecutor;
import me.earth.earthhack.impl.modules.client.commands.Commands;
import me.earth.earthhack.impl.util.math.geocache.Sphere;
import me.earth.earthhack.impl.util.render.SplashScreenHelper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class Earthhack implements Globals
{
    private static final Logger LOGGER = LogManager.getLogger("3arthh4ck");
    public static final String NAME = "3arthh4ck";
    public static final String VERSION = "1.8.5";

    private static boolean initialized;

    public static void preInit()
    {
        GlobalExecutor.EXECUTOR.submit(() -> Sphere.cacheSphere(LOGGER));
    }

    public static void init()
    {
        // MinecraftClient.onFinishedLoading is invoked on more than one path
        // (normal load and the resource-reload completion callback). Its
        // finishedLoading field only guards the body, so a @At("RETURN")
        // hook still fires on the guarded, no-op call. Managers.load() is
        // explicitly single-use, so keep init() idempotent for every caller.
        if (initialized)
        {
            return;
        }
        initialized = true;

        LOGGER.info("\n\nInitializing 3arthh4ck.");
        SplashScreenHelper.setSplashScreen("Initializing 3arthh4ck", 7);
        mc.getWindow().setTitle(NAME + " - " + VERSION);
        Managers.load();
        LOGGER.info("Prefix is " + Commands.getPrefix());
        SplashScreenHelper.clear();
        LOGGER.info("\n3arthh4ck initialized.\n");
    }

    public static void postInit()
    {
        // For Plugins if they need it.
    }
    
    public static Logger getLogger()
    {
        return LOGGER;
    }

    public static boolean isRunning()
    {
        return ((IMinecraft) mc).isEarthhackRunning();
    }

}

package me.earth.earthhack.impl.util.render;

import me.earth.earthhack.tweaker.launch.DevArguments;
import me.earth.earthhack.vanilla.Environment;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

/**
 * Reflective bridge to Forge's ProgressManager: the Forge class is not part of
 * the Fabric classpath, so it cannot be referenced directly any more.
 */
public class SplashScreenHelper
{
    private static final String PROGRESS_MANAGER =
            "net.minecraftforge.fml.common.ProgressManager";

    private static Object bar;

    public static void setSplashScreen(String message, int steps)
    {
        if (Environment.hasForge())
        {
            push(message, steps);
        }
    }

    public static void setSubStep(String message)
    {
        if (Environment.hasForge())
        {
            step(message);
        }
    }

    public static void clear()
    {
        if (Environment.hasForge())
        {
            pop();
        }
    }

    private static void push(String message, int steps)
    {
        Object splash = DevArguments.getInstance().getArgument("splash");
        if (splash == null || !Boolean.TRUE.equals(((me.earth.earthhack.tweaker.launch
                .Argument<?>) splash).getValue()))
        {
            return;
        }

        try
        {
            Class<?> manager = Class.forName(PROGRESS_MANAGER);
            Field field = manager.getDeclaredField("bars");
            field.setAccessible(true);
            List<?> list = (List<?>) field.get(null);
            list.clear();

            Method push = manager.getMethod("push", String.class,
                    int.class, boolean.class);
            bar = push.invoke(null, message, steps, true);
        }
        catch (ReflectiveOperationException e)
        {
            e.printStackTrace();
        }
    }

    private static void step(String step)
    {
        if (bar == null)
        {
            return;
        }

        try
        {
            bar.getClass().getMethod("step", String.class).invoke(bar, step);
        }
        catch (ReflectiveOperationException e)
        {
            e.printStackTrace();
        }
    }

    private static void pop()
    {
        if (bar == null)
        {
            return;
        }

        try
        {
            Class<?> manager = Class.forName(PROGRESS_MANAGER);
            for (Method method : manager.getDeclaredMethods())
            {
                if (method.getName().equals("pop")
                        && method.getParameterCount() == 1)
                {
                    method.setAccessible(true);
                    method.invoke(null, bar);
                    break;
                }
            }
        }
        catch (ReflectiveOperationException e)
        {
            e.printStackTrace();
        }
        bar = null;
    }
}

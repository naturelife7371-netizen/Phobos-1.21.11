package me.earth.earthhack.impl.commands.packet.arguments;

import me.earth.earthhack.impl.commands.packet.AbstractArgument;
import me.earth.earthhack.impl.commands.packet.exception.ArgParseException;
import net.minecraft.stat.Stat;
import net.minecraft.stat.StatFormatter;
import net.minecraft.stat.StatType;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;

public class StatBaseArgument extends AbstractArgument<Stat>
{
    private static final Constructor<Stat> CONSTRUCTOR;

    static
    {
        try
        {
            CONSTRUCTOR = (Constructor<Stat>) Stat.class
                .getDeclaredConstructor(StatType.class, Object.class,
                                        StatFormatter.class);
            CONSTRUCTOR.setAccessible(true);
        }
        catch (NoSuchMethodException e)
        {
            throw new IllegalStateException(
                    "Couldn't find Stat constructor!", e);
        }
    }

    public StatBaseArgument()
    {
        super(Stat.class);
    }

    @Override
    @SuppressWarnings("unchecked")
    public Stat fromString(String argument) throws ArgParseException
    {
        try
        {
            return CONSTRUCTOR.newInstance(null, argument,
                                           StatFormatter.DEFAULT);
        }
        catch (InstantiationException | IllegalAccessException
                | InvocationTargetException e)
        {
            throw new ArgParseException("Couldn't parse Stat from "
                    + argument + "!");
        }
    }

}

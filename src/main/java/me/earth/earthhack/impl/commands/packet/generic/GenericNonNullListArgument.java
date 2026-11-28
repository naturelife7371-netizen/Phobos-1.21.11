package me.earth.earthhack.impl.commands.packet.generic;

import me.earth.earthhack.impl.commands.packet.PacketArgument;
import net.minecraft.util.collection.DefaultedList;

import java.lang.reflect.Constructor;

public class GenericNonNullListArgument<T>
        extends AbstractIterableArgument<T, DefaultedList<T>>
{
    public GenericNonNullListArgument(Constructor<?> ctr,
                                      int argIndex,
                                      PacketArgument<T> parser)
    {
        super(Iterable.class, ctr, argIndex, parser);
    }

    @Override
    protected DefaultedList<T> create(T[] array)
    {
        DefaultedList<T> list = DefaultedList.of();
        for (T t : array)
        {
            if (t != null)
            {
                list.add(t);
            }
        }

        return list;
    }

}

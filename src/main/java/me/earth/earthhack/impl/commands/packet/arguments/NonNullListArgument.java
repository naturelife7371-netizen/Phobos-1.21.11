package me.earth.earthhack.impl.commands.packet.arguments;

import me.earth.earthhack.impl.commands.packet.AbstractArgument;
import me.earth.earthhack.impl.commands.packet.exception.ArgParseException;
import net.minecraft.util.collection.DefaultedList;

@SuppressWarnings("rawtypes")
public class NonNullListArgument extends AbstractArgument<DefaultedList>
{
    public NonNullListArgument()
    {
        super(DefaultedList.class);
    }

    @Override
    public DefaultedList fromString(String argument) throws ArgParseException
    {
        return DefaultedList.of();
    }

}

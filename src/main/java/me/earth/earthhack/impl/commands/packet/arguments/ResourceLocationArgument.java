package me.earth.earthhack.impl.commands.packet.arguments;

import me.earth.earthhack.impl.commands.packet.AbstractArgument;
import me.earth.earthhack.impl.commands.packet.exception.ArgParseException;
import net.minecraft.util.Identifier;

public class ResourceLocationArgument extends AbstractArgument<Identifier>
{
    public ResourceLocationArgument()
    {
        super(Identifier.class);
    }

    @Override
    public Identifier fromString(String argument) throws ArgParseException
    {
        return Identifier.of(argument);
    }

}

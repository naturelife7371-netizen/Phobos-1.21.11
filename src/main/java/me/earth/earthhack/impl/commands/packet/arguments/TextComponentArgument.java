package me.earth.earthhack.impl.commands.packet.arguments;

import me.earth.earthhack.impl.commands.packet.AbstractArgument;
import me.earth.earthhack.impl.commands.packet.exception.ArgParseException;
import net.minecraft.text.Text;

public class TextComponentArgument extends AbstractArgument<Text>
{
    public TextComponentArgument()
    {
        super(Text.class);
    }

    @Override
    public Text fromString(String argument) throws ArgParseException
    {
        return Text.literal(argument);
    }

}

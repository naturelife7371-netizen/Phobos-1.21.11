package me.earth.earthhack.impl.commands.packet.arguments;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import me.earth.earthhack.impl.commands.packet.AbstractArgument;
import me.earth.earthhack.impl.commands.packet.exception.ArgParseException;
import net.minecraft.nbt.StringNbtReader;
import net.minecraft.nbt.NbtCompound;

public class NBTTagCompoundArgument extends AbstractArgument<NbtCompound>
{
    public NBTTagCompoundArgument()
    {
        super(NbtCompound.class);
    }

    @Override
    public NbtCompound fromString(String argument) throws ArgParseException
    {
        NbtCompound compound;

        try
        {
            compound = StringNbtReader.readCompound(argument);
        }
        catch (CommandSyntaxException e)
        {
            throw new ArgParseException(
                    "Couldn't parse NBT: " + e.getMessage());
        }

        return compound;
    }

}

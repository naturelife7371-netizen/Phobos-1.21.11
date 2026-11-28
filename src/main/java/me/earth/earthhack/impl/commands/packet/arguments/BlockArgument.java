package me.earth.earthhack.impl.commands.packet.arguments;

import me.earth.earthhack.api.command.PossibleInputs;
import me.earth.earthhack.api.util.TextUtil;
import me.earth.earthhack.impl.commands.packet.AbstractArgument;
import me.earth.earthhack.impl.commands.packet.exception.ArgParseException;
import me.earth.earthhack.impl.util.helpers.addable.ItemAddingModule;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.BlockItem;
import net.minecraft.registry.Registries;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;

public class BlockArgument extends AbstractArgument<Block>
{
    public BlockArgument()
    {
        super(Block.class);
    }

    @Override
    public Block fromString(String argument) throws ArgParseException
    {
        Item item = ItemAddingModule.getItemStartingWith(argument,
                                                 i -> i instanceof BlockItem);
        Block block;
        if (item == null)
        {
            Identifier id = Identifier.tryParse(argument);
            block = id == null ? null
                               : Registries.BLOCK.getEntry(id)
                                                 .map(RegistryEntry::value)
                                                 .orElse(null);
            if (block == null)
            {
                try
                {
                    int numericId = Integer.parseInt(argument);
                    block = Registries.BLOCK.getEntry(numericId)
                                            .map(RegistryEntry::value)
                                            .orElse(null);
                }
                catch (NumberFormatException e)
                {
                    block = null;
                }

                if (block == null)
                {
                    throw new ArgParseException(
                            "Couldn't parse Block from " + argument + "!");
                }
            }
        }
        else if (item instanceof BlockItem)
        {
            block = ((BlockItem) item).getBlock();
        }
        else
        {
            throw new IllegalStateException("Item wasn't ItemBlock!");
        }

        return block;
    }

    @Override
    public PossibleInputs getPossibleInputs(String arg)
    {
        if (arg == null || arg.isEmpty())
        {
            return PossibleInputs.empty().setRest("<block>");
        }

        PossibleInputs inputs = PossibleInputs.empty();
        String s = ItemAddingModule.getItemStartingWithDefault(arg,
                                                 i -> i instanceof BlockItem);
        if (s != null)
        {
            return inputs.setCompletion(TextUtil.substring(s, arg.length()));
        }

        for (Identifier location : Registries.BLOCK.getIds())
        {
            if (TextUtil.startsWith(location.toString(), arg))
            {
                return inputs.setCompletion(
                        TextUtil.substring(location.toString(), arg.length()));
            }
        }

        return PossibleInputs.empty();
    }

}

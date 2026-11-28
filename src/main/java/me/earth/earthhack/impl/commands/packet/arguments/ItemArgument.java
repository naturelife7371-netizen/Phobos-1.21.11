package me.earth.earthhack.impl.commands.packet.arguments;

import me.earth.earthhack.api.command.PossibleInputs;
import me.earth.earthhack.api.util.TextUtil;
import me.earth.earthhack.impl.commands.packet.AbstractArgument;
import me.earth.earthhack.impl.commands.packet.exception.ArgParseException;
import me.earth.earthhack.impl.util.helpers.addable.ItemAddingModule;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;

public class ItemArgument extends AbstractArgument<Item>
{
    public ItemArgument()
    {
        super(Item.class);
    }

    @Override
    public Item fromString(String argument) throws ArgParseException
    {
        Item item = ItemAddingModule.getItemStartingWith(argument, i -> true);
        if (item != null)
        {
            return item;
        }

        Identifier id = Identifier.tryParse(argument);
        item = id == null ? null
                          : Registries.ITEM.getEntry(id)
                                           .map(RegistryEntry::value)
                                           .orElse(null);
        if (item == null)
        {
            try
            {
                int numericId = Integer.parseInt(argument);
                item = Registries.ITEM.getEntry(numericId)
                                      .map(RegistryEntry::value)
                                      .orElse(null);
            }
            catch (NumberFormatException ignored) { }
        }

        if (item == null)
        {
            throw new ArgParseException(
                    "Could not parse Item from " + argument + ".");
        }

        return item;
    }

    @Override
    public PossibleInputs getPossibleInputs(String arg)
    {
        if (arg == null || arg.isEmpty())
        {
            return PossibleInputs.empty().setRest("<item>");
        }

        PossibleInputs inputs = PossibleInputs.empty();
        String s = ItemAddingModule.getItemStartingWithDefault(arg, i -> true);
        if (s != null)
        {
            return inputs.setCompletion(TextUtil.substring(s, arg.length()));
        }

        for (Identifier location : Registries.ITEM.getIds())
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

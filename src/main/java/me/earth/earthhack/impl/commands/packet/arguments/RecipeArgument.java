package me.earth.earthhack.impl.commands.packet.arguments;

import me.earth.earthhack.api.command.PossibleInputs;
import me.earth.earthhack.api.util.interfaces.Globals;
import me.earth.earthhack.impl.commands.packet.AbstractArgument;
import me.earth.earthhack.impl.commands.packet.exception.ArgParseException;
import net.minecraft.recipe.Recipe;

import java.lang.reflect.Method;
import java.util.Collection;
import java.util.stream.StreamSupport;

public class RecipeArgument extends AbstractArgument<Recipe>
        implements Globals
{
    public RecipeArgument()
    {
        super(Recipe.class);
    }

    @Override
    public Recipe fromString(String argument) throws ArgParseException
    {
        int id;
        try
        {
            id = Integer.parseInt(argument);
        }
        catch (Exception e)
        {
            throw new ArgParseException(
                    "Could not parse Recipe-ID to integer: " + argument + "!");
        }

        Recipe recipe = null;
        if (mc.getServer() != null)
        {
            try
            {
                Object manager = mc.getServer().getRecipeManager();
                Method values = manager.getClass().getMethod("values");
                Collection<?> entries = (Collection<?>) values.invoke(manager);
                if (id >= 0 && id < entries.size())
                {
                    Object entry = StreamSupport
                            .stream(entries.spliterator(), false)
                            .skip(id)
                            .findFirst()
                            .orElse(null);
                    if (entry != null)
                    {
                        Method value = entry.getClass().getMethod("value");
                        recipe = (Recipe) value.invoke(entry);
                    }
                }
            }
            catch (Exception ignored) { }
        }

        if (recipe == null)
        {
            throw new ArgParseException("No Recipe found for id: " + id + "!");
        }

        return recipe;
    }

    @Override
    public PossibleInputs getPossibleInputs(String argument)
    {
        if (argument == null || argument.isEmpty())
        {
            return new PossibleInputs("", "<Recipe-ID>");
        }

        return PossibleInputs.empty();
    }

}

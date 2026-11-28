package me.earth.earthhack.impl.commands.packet.arguments;

import me.earth.earthhack.api.command.PossibleInputs;
import me.earth.earthhack.api.util.TextUtil;
import me.earth.earthhack.impl.commands.packet.AbstractArgument;
import me.earth.earthhack.impl.commands.packet.exception.ArgParseException;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.registry.Registries;
import net.minecraft.registry.entry.RegistryEntry;

public class PotionArgument extends AbstractArgument<StatusEffect>
{
    public PotionArgument()
    {
        super(StatusEffect.class);
    }

    @Override
    public StatusEffect fromString(String argument) throws ArgParseException
    {
        StatusEffect potion = getPotionStartingWith(argument);
        if (potion == null)
        {
            try
            {
                int id = Integer.parseInt(argument);
                potion = Registries.STATUS_EFFECT.getEntry(id)
                                   .map(RegistryEntry::value)
                                   .orElse(null);
            }
            catch (NumberFormatException e)
            {
                potion = null;
            }

            if (potion == null)
            {
                throw new ArgParseException("Could not parse potion from" +
                        " name or id: " + argument + "!");
            }
        }

        return potion;
    }

    @Override
    public PossibleInputs getPossibleInputs(String arg)
    {
        if (arg == null || arg.isEmpty())
        {
            return PossibleInputs.empty().setRest("<potion>");
        }

        PossibleInputs inputs = PossibleInputs.empty();
        StatusEffect potion = getPotionStartingWith(arg);
        if (potion != null)
        {
            return inputs.setCompletion(TextUtil.substring(
                    potion.getName().getString(), arg.length()));
        }

        return inputs;
    }

    public static StatusEffect getPotionStartingWith(String argument)
    {
        for (StatusEffect potion : Registries.STATUS_EFFECT)
        {
            String name = potion.getName().getString();
            if (TextUtil.startsWith(name, argument))
            {
                return potion;
            }
        }

        return null;
    }

}

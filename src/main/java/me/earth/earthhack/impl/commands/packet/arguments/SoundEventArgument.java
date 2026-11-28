package me.earth.earthhack.impl.commands.packet.arguments;

import me.earth.earthhack.api.command.PossibleInputs;
import me.earth.earthhack.api.util.TextUtil;
import me.earth.earthhack.impl.commands.packet.AbstractArgument;
import me.earth.earthhack.impl.commands.packet.exception.ArgParseException;
import net.minecraft.registry.Registries;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.sound.SoundEvent;

public class SoundEventArgument extends AbstractArgument<SoundEvent>
{
    public SoundEventArgument()
    {
        super(SoundEvent.class);
    }

    @Override
    public SoundEvent fromString(String argument) throws ArgParseException
    {
        SoundEvent event = getSoundStartingWith(argument);
        if (event == null)
        {
            try
            {
                int id = Integer.parseInt(argument);
                event = Registries.SOUND_EVENT.getEntry(id)
                                .map(RegistryEntry::value)
                                .orElse(null);
            }
            catch (NumberFormatException e)
            {
                event = null;
            }

            if (event == null)
            {
                throw new ArgParseException("Could not parse SoundEvent from" +
                        " name or id: " + argument + "!");
            }
        }

        return event;
    }

    @Override
    public PossibleInputs getPossibleInputs(String arg)
    {
        if (arg == null || arg.isEmpty())
        {
            return PossibleInputs.empty().setRest("<SoundEvent>");
        }

        PossibleInputs inputs = PossibleInputs.empty();
        SoundEvent event = getSoundStartingWith(arg);
        if (event != null)
        {
            return inputs.setCompletion(TextUtil.substring(
                    event.id().toString(), arg.length()));
        }

        return inputs;
    }

    public static SoundEvent getSoundStartingWith(String argument)
    {
        for (SoundEvent event : Registries.SOUND_EVENT)
        {
            String name = event.id().toString();
            if (TextUtil.startsWith(name, argument))
            {
                return event;
            }
        }

        return null;
    }

}

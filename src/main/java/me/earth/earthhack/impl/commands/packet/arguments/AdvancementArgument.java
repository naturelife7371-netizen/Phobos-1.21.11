package me.earth.earthhack.impl.commands.packet.arguments;

import me.earth.earthhack.api.command.PossibleInputs;
import me.earth.earthhack.api.util.TextUtil;
import me.earth.earthhack.impl.commands.packet.AbstractArgument;
import me.earth.earthhack.impl.commands.packet.exception.ArgParseException;
import net.minecraft.advancement.Advancement;
import net.minecraft.advancement.AdvancementManager;
import net.minecraft.advancement.PlacedAdvancement;

public class AdvancementArgument extends AbstractArgument<Advancement>
{
    public static final AdvancementManager MANAGER =
            new AdvancementManager();

    public AdvancementArgument()
    {
        super(Advancement.class);
    }

    @Override
    public Advancement fromString(String argument) throws ArgParseException
    {
        Advancement advancement = getAdvancementStartingWith(argument);
        if (advancement == null)
        {
            throw new ArgParseException(
                    "Couldn't parse Advancement from " + argument + "!");
        }

        return advancement;
    }

    @Override
    public PossibleInputs getPossibleInputs(String argument)
    {
        PossibleInputs inputs = PossibleInputs.empty();
        if (argument == null || argument.isEmpty())
        {
            return inputs.setRest("<Advancement>");
        }

        PlacedAdvancement advancement = getPlacedAdvancement(argument);
        if (advancement != null)
        {
            inputs.setCompletion(TextUtil.substring(
                    advancement.getAdvancementEntry()
                               .id().toString(), argument.length()));
        }

        return inputs;
    }

    private Advancement getAdvancementStartingWith(String name)
    {
        PlacedAdvancement placed = getPlacedAdvancement(name);
        return placed == null ? null : placed.getAdvancement();
    }

    private PlacedAdvancement getPlacedAdvancement(String name)
    {
        for (PlacedAdvancement placed : MANAGER.getAdvancements())
        {
            if (TextUtil.startsWith(
                    placed.getAdvancementEntry().id().toString(), name))
            {
                return placed;
            }
        }

        return null;
    }

}

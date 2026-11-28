package me.earth.earthhack.impl.commands.packet.arguments;

import com.google.gson.JsonElement;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import me.earth.earthhack.api.config.Jsonable;
import me.earth.earthhack.impl.commands.packet.AbstractArgument;
import me.earth.earthhack.impl.commands.packet.exception.ArgParseException;
import net.minecraft.advancement.AdvancementProgress;

public class AdvancementProgressArgument
        extends AbstractArgument<AdvancementProgress>
{
    public AdvancementProgressArgument()
    {
        super(AdvancementProgress.class);
    }

    @Override
    public AdvancementProgress fromString(String argument)
            throws ArgParseException
    {
        JsonElement element = Jsonable.parse(argument);
        if (element == null)
        {
            throw new ArgParseException("Couldn't parse " + argument
                    + " to Json! Check the log.");
        }

        try
        {
            DataResult<AdvancementProgress> result =
                    AdvancementProgress.CODEC.parse(JsonOps.INSTANCE, element);
            if (result.result().isPresent())
            {
                return result.result().get();
            }

            throw new ArgParseException(
                    "Couldn't read AdvancementProgress from Json: "
                            + element + ": "
                            + result.error().map(error -> error.message())
                                     .orElse("unknown error"));
        }
        catch (ArgParseException e)
        {
            throw e;
        }
        catch (Exception e)
        {
            throw new ArgParseException(
                    "Couldn't read AdvancementProgress from Json: "
                            + element + ": " + e.getMessage());
        }
    }

}

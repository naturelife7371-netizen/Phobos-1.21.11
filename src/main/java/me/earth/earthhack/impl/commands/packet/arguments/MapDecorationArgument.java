package me.earth.earthhack.impl.commands.packet.arguments;

import me.earth.earthhack.api.command.PossibleInputs;
import me.earth.earthhack.api.util.TextUtil;
import me.earth.earthhack.impl.commands.packet.AbstractArgument;
import me.earth.earthhack.impl.commands.packet.PacketArgument;
import me.earth.earthhack.impl.commands.packet.exception.ArgParseException;
import net.minecraft.item.map.MapDecoration;
import net.minecraft.item.map.MapDecorationType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;

import java.util.Optional;

public class MapDecorationArgument extends AbstractArgument<MapDecoration>
{
    private static final PacketArgument<RegistryEntry<MapDecorationType>> TYPE =
            new MapDecorationTypeArgument();
    private static final PacketArgument<Byte> BYTE =
            new ByteArgument();

    public MapDecorationArgument()
    {
        super(MapDecoration.class);
    }

    @Override
    public MapDecoration fromString(String argument) throws ArgParseException
    {
        String[] split = argument.split(",");
        if (split.length != 4)
        {
            throw new ArgParseException(
                    "MapDecoration takes 4 arguments, but found: " + split.length);
        }

        RegistryEntry<MapDecorationType> type = TYPE.fromString(split[0]);
        byte x = parseByte(split[0], "MapDecoration-X");
        byte y = parseByte(split[1], "MapDecoration-Y");
        byte rotation = parseByte(split[2], "MapDecoration-Rotation");

        return new MapDecoration(type, x, y, rotation, Optional.empty());
    }

    @Override
    public PossibleInputs getPossibleInputs(String argument)
    {
        PossibleInputs inputs = PossibleInputs.empty();
        if (argument == null || argument.isEmpty())
        {
            return inputs.setRest("<MapDecoration:type,x,y,rotation");
        }

        String[] split = argument.split(",");
        switch (split.length)
        {
            case 0:
                return inputs.setRest("<MapDecoration:type,x,y,rotation");
            case 1:
                inputs = TYPE.getPossibleInputs(split[0]);
                return inputs.setCompletion(inputs.getCompletion() + ",")
                              .setRest("x,y,rotation");
            case 2:
                return inputs.setCompletion(",").setRest("y,rotation");
            case 3:
                return inputs.setCompletion(",").setRest("rotation");
            default:
        }

        return inputs;
    }

    private byte parseByte(String string, String message)
            throws ArgParseException
    {
        try
        {
            return BYTE.fromString(string);
        }
        catch (ArgParseException e)
        {
            throw new ArgParseException(
                    "Couldn't parse " + message + " from " + string + "!");
        }
    }

    private static final class MapDecorationTypeArgument
            extends AbstractArgument<RegistryEntry<MapDecorationType>>
    {
        private MapDecorationTypeArgument()
        {
            super(RegistryEntry.class);
        }

        @Override
        public RegistryEntry<MapDecorationType> fromString(String argument)
                throws ArgParseException
        {
            Identifier id = Identifier.tryParse(argument);
            RegistryEntry<MapDecorationType> type = id == null ? null
                    : Registries.MAP_DECORATION_TYPE.getEntry(id).orElse(null);
            if (type == null)
            {
                throw new ArgParseException(
                        "Couldn't parse MapDecoration-Type from "
                                + argument + "!");
            }

            return type;
        }

        @Override
        public PossibleInputs getPossibleInputs(String argument)
        {
            PossibleInputs inputs = PossibleInputs.empty();
            if (argument == null || argument.isEmpty())
            {
                return inputs.setRest("<MapDecoration-Type>");
            }

            for (Identifier id : Registries.MAP_DECORATION_TYPE.getIds())
            {
                String name = id.toString();
                if (TextUtil.startsWith(name, argument))
                {
                    return inputs.setCompletion(
                            TextUtil.substring(name, argument.length()));
                }
            }

            return inputs;
        }
    }

}

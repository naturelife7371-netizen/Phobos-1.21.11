package me.earth.earthhack.impl.commands.packet.factory.playerlistitem;

import me.earth.earthhack.api.command.PossibleInputs;
import me.earth.earthhack.impl.commands.packet.PacketArgument;
import me.earth.earthhack.impl.commands.packet.PacketCommand;
import me.earth.earthhack.impl.commands.packet.arguments.EnumArgument;
import me.earth.earthhack.impl.commands.packet.array.FunctionArrayArgument;
import me.earth.earthhack.impl.commands.packet.exception.ArgParseException;
import me.earth.earthhack.impl.commands.packet.factory.DefaultFactory;
import me.earth.earthhack.impl.commands.packet.generic.GenericArgument;
import me.earth.earthhack.impl.commands.packet.generic.GenericIterableArgument;
import me.earth.earthhack.impl.util.misc.ReflectionUtil;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.PlayerListS2CPacket;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;

public class SPacketPlayerListItemFactory extends DefaultFactory
{
    private static final
        PacketArgument<PlayerListS2CPacket.Entry>
            ARGUMENT;
    private static final
        PacketArgument<PlayerListS2CPacket.Action>
            ACTION_ARGUMENT;
    private static final
        PacketArgument<PlayerListS2CPacket.Entry[]>
            ARRAY_ARGUMENT;
    private static final
        GenericIterableArgument<PlayerListS2CPacket.Entry>
            ITERABLE_ARGUMENT;
    private static final
        List<GenericArgument<?>>
            GENERICS;
    static
    {
        ARGUMENT =
            new AddPlayerDataArgument();

        ACTION_ARGUMENT =
            new EnumArgument<>(PlayerListS2CPacket.Action.class);

        ARRAY_ARGUMENT =
            new FunctionArrayArgument<>(
                PlayerListS2CPacket.Entry[].class, ARGUMENT,
                PlayerListS2CPacket.Entry[]::new);
        try
        {
            Constructor<PlayerListS2CPacket> ctr = PlayerListS2CPacket.class
                .getDeclaredConstructor(EnumSet.class, java.util.Collection.class);

            ITERABLE_ARGUMENT = new GenericIterableArgument<>(ctr, 1, ARGUMENT);
        }
        catch (NoSuchMethodException e)
        {
            throw new IllegalStateException(
                "Couldn't find Iterable Constructor in PlayerListS2CPacket!");
        }

        GENERICS = new ArrayList<>(1);
        GENERICS.add(ITERABLE_ARGUMENT);
    }

    public SPacketPlayerListItemFactory(PacketCommand command)
    {
        super(command);
    }

    @Override
    public Packet<?> create(Class<? extends Packet<?>> clazz, String[] args)
            throws ArgParseException
    {
        if (!PlayerListS2CPacket.class.isAssignableFrom(clazz))
        {
            throw new IllegalStateException("This definitely shouldn't happen!"
                    + " SPacketPlayerListFactory got: " + clazz.getName());
        }

        if (args.length != 5)
        {
            throw new ArgParseException("Expected 5 Arguments for"
                    + " PlayerListS2CPacket, but found: " + args.length + "!");
        }

        PlayerListS2CPacket.Action action =
                ACTION_ARGUMENT.fromString(args[3]);
        PlayerListS2CPacket.Entry[] entries =
                ARRAY_ARGUMENT.fromString(args[4]);
        if (entries == null)
        {
            entries = new PlayerListS2CPacket.Entry[0];
        }

        PlayerListS2CPacket packet = new PlayerListS2CPacket(
                EnumSet.of(action), Collections.emptyList());
        try
        {
            setAction(packet, action);
            Field entryField = ReflectionUtil.getField(
                    PlayerListS2CPacket.class,
                    "entries", "field_192705_b", "b");
            entryField.setAccessible(true);
            entryField.set(packet, new ArrayList<>(Arrays.asList(entries)));
        }
        catch (NoSuchFieldException | IllegalAccessException e)
        {
            throw new ArgParseException("Couldn't set entries: "
                    + e.getMessage());
        }

        return packet;
    }

    @Override
    public PossibleInputs getInputs(Class<? extends Packet<?>> clazz,
                                     String[] args)
    {
        if (!PlayerListS2CPacket.class.isAssignableFrom(clazz))
        {
            throw new IllegalStateException("This definitely shouldn't happen!"
                    + " SPacketPlayerListFactory got: " + clazz.getName());
        }

        return super.getInputs(clazz, args);
    }

    protected Packet<?> instantiate(Constructor<? extends Packet<?>> ctr,
                                     Object[] parameters)
            throws NoSuchFieldException, IllegalAccessException
    {
        PlayerListS2CPacket.Action action =
                (PlayerListS2CPacket.Action) parameters[0];
        PlayerListS2CPacket packet = new PlayerListS2CPacket(
                EnumSet.of(action), Collections.emptyList());
        setAction(packet, action);

        List<PlayerListS2CPacket.Entry> entries = new ArrayList<>();
        for (int i = 1; i < parameters.length; i++)
        {
            Object o = parameters[i];
            if (o == null)
            {
                continue;
            }

            if (o.getClass().isArray())
            {
                for (int j = 0; j < Array.getLength(o); j++)
                {
                    entries.add((PlayerListS2CPacket.Entry) Array.get(o, j));
                }
            }
            else if (o instanceof Iterable)
            {
                for (Object data : (Iterable<?>) o)
                {
                    entries.add((PlayerListS2CPacket.Entry) data);
                }
            }
        }

        Field entryField = ReflectionUtil.getField(
                PlayerListS2CPacket.class,
                "entries", "field_192705_b", "b");
        entryField.setAccessible(true);
        entryField.set(packet, entries);
        return packet;
    }

    public static void setAction(PlayerListS2CPacket packet,
                                 PlayerListS2CPacket.Action actionIn)
            throws NoSuchFieldException, IllegalAccessException
    {
        Field action = ReflectionUtil.getField(
                PlayerListS2CPacket.class,
                "actions", "field_179770_a", "a");
        action.setAccessible(true);
        action.set(packet, actionIn == null
                ? EnumSet.noneOf(PlayerListS2CPacket.Action.class)
                : EnumSet.of(actionIn));
    }

    @Override
    protected PacketArgument<?> getArgument(Constructor<?> ctr,
                                             Class<?> type,
                                             Class<? extends Packet<?>> clazz,
                                             int i)
    {
        List<GenericArgument<?>> gs = getGeneric(clazz);
        if (gs != null)
        {
            for (GenericArgument<?> g : gs)
            {
                if (i == g.getArgIndex())
                {
                    return g;
                }
            }
        }

        return getArgumentForType(type);
    }

    @Override
    protected List<GenericArgument<?>> getGeneric(
            Class<? extends Packet<?>> clazz)
    {
        return GENERICS;
    }

    @Override
    protected PacketArgument<?> getArgumentForType(Class<?> type)
    {
        if (PlayerListS2CPacket.Action.class.isAssignableFrom(type))
        {
            return ACTION_ARGUMENT;
        }

        if (Iterable.class.isAssignableFrom(type))
        {
            return ITERABLE_ARGUMENT;
        }

        if (PlayerListS2CPacket.Entry[].class.isAssignableFrom(type))
        {
            return ARRAY_ARGUMENT;
        }

        return null;
    }

}

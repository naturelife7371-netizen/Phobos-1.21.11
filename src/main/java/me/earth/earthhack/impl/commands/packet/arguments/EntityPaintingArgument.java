package me.earth.earthhack.impl.commands.packet.arguments;

import me.earth.earthhack.api.command.PossibleInputs;
import me.earth.earthhack.api.util.interfaces.Globals;
import me.earth.earthhack.impl.commands.packet.AbstractArgument;
import me.earth.earthhack.impl.commands.packet.PacketArgument;
import me.earth.earthhack.impl.commands.packet.exception.ArgParseException;
import net.minecraft.entity.decoration.painting.PaintingEntity;
import net.minecraft.entity.decoration.painting.PaintingVariant;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.BlockPos;

import static me.earth.earthhack.impl.commands.packet.exception.ArgParseException.tryDouble;
import static me.earth.earthhack.impl.commands.packet.exception.ArgParseException.tryLong;

public class EntityPaintingArgument extends AbstractArgument<PaintingEntity>
        implements Globals
{
    private static final PacketArgument<Direction> FACING_ARGUMENT =
            new EnumArgument<>(Direction.class);

    public EntityPaintingArgument()
    {
        super(PaintingEntity.class);
    }

    @Override
    public PaintingEntity fromString(String argument) throws ArgParseException
    {
        if (mc.world == null || mc.player == null)
        {
            throw new ArgParseException("Minecraft.World was null!");
        }

        String[] split = argument.split(",");
        if (split.length < 1)
        {
            throw new ArgParseException(
                    "At least define an ID for the Painting!");
        }

        int id = (int) tryLong(split[0], "id");
        double x = split.length > 1 ? tryDouble(split[1], "x") : mc.player.getX();
        double y = split.length > 2 ? tryDouble(split[2], "y") : mc.player.getY();
        double z = split.length > 3 ? tryDouble(split[3], "z") : mc.player.getZ();

        Direction facing = split.length > 4
                ? FACING_ARGUMENT.fromString(split[4])
                : Direction.UP;

        BlockPos pos = BlockPos.ofFloored(x, y, z);
        Registry<PaintingVariant> variants = mc.world.getRegistryManager()
                .getOrThrow(RegistryKeys.PAINTING_VARIANT);
        PaintingVariant variant = variants.stream().findFirst().orElse(null);
        if (variant == null)
        {
            throw new ArgParseException("No PaintingVariant was available!");
        }

        PaintingEntity painting = new PaintingEntity(mc.world, pos, facing,
                                                    RegistryEntry.of(variant));
        painting.setId(id);
        return painting;
    }

    @Override
    public PossibleInputs getPossibleInputs(String argument)
    {
        PossibleInputs inputs = PossibleInputs.empty();
        if (argument == null || argument.isEmpty())
        {
            return inputs.setRest("<Painting:id,x,y,z,facing>");
        }

        String[] split = argument.split(",");
        switch (split.length)
        {
            case 0:
                return inputs.setRest("<Painting:id,x,y,z,facing>");
            case 1:
                return inputs.setCompletion(",").setRest("x,y,z,facing>");
            case 2:
                return inputs.setCompletion(",").setRest("y,z,facing>");
            case 3:
                return inputs.setCompletion(",").setRest("z,facing>");
            case 4:
                return inputs.setCompletion(",").setRest("facing>");
            case 5:
                return FACING_ARGUMENT.getPossibleInputs(argument);
            default:
        }

        return inputs;
    }

}

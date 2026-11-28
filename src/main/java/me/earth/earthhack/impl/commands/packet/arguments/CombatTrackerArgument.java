package me.earth.earthhack.impl.commands.packet.arguments;

import me.earth.earthhack.api.util.interfaces.Globals;
import me.earth.earthhack.impl.commands.packet.AbstractArgument;
import me.earth.earthhack.impl.commands.packet.exception.ArgParseException;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageTracker;

public class CombatTrackerArgument extends AbstractArgument<DamageTracker>
        implements Globals
{
    public CombatTrackerArgument()
    {
        super(DamageTracker.class);
    }

    @Override
    public DamageTracker fromString(String argument) throws ArgParseException
    {
        if (mc.world == null)
        {
            throw new ArgParseException("Minecraft.World was null!");
        }

        LivingEntity entity = AbstractEntityArgument.getEntity(argument,
                                                        LivingEntity.class);
        if (entity == null)
        {
            throw new ArgParseException(
                    "Could not parse " + argument + " to EntityLivingBase!");
        }

        return entity.getDamageTracker();
    }

}

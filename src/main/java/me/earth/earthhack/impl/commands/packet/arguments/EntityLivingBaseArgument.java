package me.earth.earthhack.impl.commands.packet.arguments;

import net.minecraft.entity.LivingEntity;

public class EntityLivingBaseArgument
        extends AbstractEntityArgument<LivingEntity>
{
    public EntityLivingBaseArgument()
    {
        super(LivingEntity.class);
    }

}

package me.earth.earthhack.impl.core.mixins.network.server;

import me.earth.earthhack.impl.core.ducks.network.server.ISPacketEntityStatus;

import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(EntityStatusS2CPacket.class)
public abstract class MixinEntityStatusS2CPacket implements ISPacketEntityStatus
{
    @Override
    @Accessor("entityId")
    public abstract int getEntityId();

    @Override
    @Accessor("status")
    public abstract byte getLogicOpcode();
}

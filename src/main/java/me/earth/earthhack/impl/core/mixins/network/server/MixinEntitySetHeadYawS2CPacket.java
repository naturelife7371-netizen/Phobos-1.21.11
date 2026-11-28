package me.earth.earthhack.impl.core.mixins.network.server;

import me.earth.earthhack.impl.core.ducks.network.server.ISPacketEntityHeadLook;

import net.minecraft.network.packet.s2c.play.EntitySetHeadYawS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(EntitySetHeadYawS2CPacket.class)
public abstract class MixinEntitySetHeadYawS2CPacket implements ISPacketEntityHeadLook
{
    @Override
    @Accessor(value = "entityId")
    public abstract int getEntityId();
}

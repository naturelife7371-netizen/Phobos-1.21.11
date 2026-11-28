package me.earth.earthhack.impl.core.mixins.network.server;

import me.earth.earthhack.impl.core.ducks.network.server.ISPacketEntity;

import net.minecraft.network.packet.s2c.play.EntityS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(EntityS2CPacket.class)
public abstract class MixinEntityS2CPacket implements ISPacketEntity
{
    @Override
    @Accessor("id")
    public abstract int getEntityId();
}

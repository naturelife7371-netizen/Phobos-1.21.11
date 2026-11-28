package me.earth.earthhack.impl.core.mixins.network.server;

import me.earth.earthhack.impl.core.ducks.network.server.ISPacketSetSlot;

import net.minecraft.network.packet.s2c.play.ScreenHandlerSlotUpdateS2CPacket;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ScreenHandlerSlotUpdateS2CPacket.class)
public abstract class MixinScreenHandlerSlotUpdateS2CPacket implements ISPacketSetSlot
{
}

package me.earth.earthhack.impl.core.mixins.network.client;

import me.earth.earthhack.impl.core.ducks.network.client.ICPacketCloseWindow;

import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(CloseHandledScreenC2SPacket.class)
public abstract class MixinCloseHandledScreenC2SPacket implements ICPacketCloseWindow
{
    @Override
    @Accessor("syncId")
    public abstract int getWindowId();
}

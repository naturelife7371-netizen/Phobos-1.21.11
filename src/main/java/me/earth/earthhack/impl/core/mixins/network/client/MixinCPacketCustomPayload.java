package me.earth.earthhack.impl.core.mixins.network.client;

import me.earth.earthhack.impl.core.ducks.network.client.ICPacketCustomPayload;

import me.earth.earthhack.pingbypass.nethandler.IPbNetHandler;
import net.minecraft.network.listener.ServerCommonPacketListener;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.network.packet.c2s.common.CustomPayloadC2SPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CustomPayloadC2SPacket.class)
public abstract class MixinCPacketCustomPayload implements ICPacketCustomPayload
{
    @Override
    @Accessor("payload")
    public abstract void setData(CustomPayload payload);

    /**
     * apply now takes ServerCommonPacketListener instead of the old
     * ServerPlayPacketListener. Keep the PingBypass short-circuit so the
     * payload buffer is not released before it can be sent again.
     */
    @Inject(
        method = "apply(Lnet/minecraft/network/listener/ServerCommonPacketListener;)V",
        at = @At("HEAD"),
        cancellable = true)
    public void processPacketHook(ServerCommonPacketListener handler,
                                  CallbackInfo ci)
    {
        if ((Object) handler instanceof IPbNetHandler pbHandler)
        {
            pbHandler.onCustomPayload((CustomPayloadC2SPacket) (Object) this);
            ci.cancel();
        }
    }
}

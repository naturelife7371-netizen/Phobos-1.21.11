package me.earth.earthhack.impl.core.mixins.network.server;

import me.earth.earthhack.pingbypass.util.DataManagerUtil;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.packet.s2c.play.EntityTrackerUpdateS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/**
 * The legacy spawn-mob packet embedded its tracker entries and needed a
 * null-manager fallback. In 1.21.11 the entries live in
 * {@link EntityTrackerUpdateS2CPacket}; this half handles a null entry list so
 * a PingBypass-serialised packet can still be re-encoded after its live tracker
 * is gone.
 */
@Mixin(EntityTrackerUpdateS2CPacket.class)
public abstract class MixinSPacketSpawnMob
{
    @Inject(
        method = "write(Ljava/util/List;Lnet/minecraft/network/RegistryByteBuf;)V",
        at = @At("HEAD"),
        cancellable = true)
    private static void writeEntriesHook(
            List<DataTracker.SerializedEntry<?>> entries,
            RegistryByteBuf buffer,
            CallbackInfo ci)
    {
        if (entries == null)
        {
            DataManagerUtil.writeDataEntries(buffer, null);
            ci.cancel();
        }
    }
}

package me.earth.earthhack.pingbypass.listeners;

import com.google.common.collect.Sets;
import me.earth.earthhack.api.cache.SettingCache;
import me.earth.earthhack.api.event.bus.EventListener;
import me.earth.earthhack.api.setting.settings.BooleanSetting;
import me.earth.earthhack.impl.core.ducks.network.ISPacketChunkData;
import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.client.management.Management;
import me.earth.earthhack.impl.util.thread.Locks;
import me.earth.earthhack.pingbypass.PingBypass;
import net.minecraft.network.packet.s2c.login.LoginCompressionS2CPacket;
import net.minecraft.network.packet.s2c.login.LoginHelloS2CPacket;
import net.minecraft.network.packet.s2c.login.LoginSuccessS2CPacket;
import net.minecraft.network.packet.s2c.play.ChunkDataS2CPacket;
import net.minecraft.network.packet.s2c.common.DisconnectS2CPacket;
import net.minecraft.network.packet.s2c.common.KeepAliveS2CPacket;
import net.minecraft.network.packet.s2c.query.PingResultS2CPacket;
import net.minecraft.network.packet.s2c.query.QueryResponseS2CPacket;

import java.util.Set;

public class PbReceiveListener extends EventListener<PacketEvent.Receive<?>> {
    private static final SettingCache<Boolean, BooleanSetting, Management>
        FIX_CHUNKS = Caches.getSetting(
        Management.class, BooleanSetting.class, "PB-FixChunks", false);

    private final Set<Class<?>> blacklist = Sets.newHashSet(
        PingResultS2CPacket.class, QueryResponseS2CPacket.class,
        LoginHelloS2CPacket.class, LoginSuccessS2CPacket.class,
        LoginCompressionS2CPacket.class, KeepAliveS2CPacket.class,
        DisconnectS2CPacket.class,
        net.minecraft.network.packet.s2c.common.DisconnectS2CPacket.class
    );

    public PbReceiveListener() {
        super(PacketEvent.Receive.class, Integer.MIN_VALUE);
        try {
            blacklist.add(Class.forName("net.minecraftforge.fml.common.network.internal.FMLProxyPacket"));
        } catch (ClassNotFoundException ignored) {

        }
    }

    @Override
    public void invoke(PacketEvent.Receive<?> event) {
        if (!event.isPingBypassCancelled()
            && !blacklist.contains(event.getPacket().getClass())) {
            if (FIX_CHUNKS.getValue() && event.getPacket() instanceof ISPacketChunkData) {
                ChunkDataS2CPacket copy =
                    ((ISPacketChunkData) event.getPacket()).copy();
                Locks.acquire(Locks.PINGBYPASS_PACKET_LOCK,
                              () -> PingBypass.sendPacket(copy));
                return;
            }

            // TODO: locking will take a long time when joining the world,
            //  could we instead queue the packets we receive?
            Locks.acquire(Locks.PINGBYPASS_PACKET_LOCK,
                          () -> PingBypass.sendPacket(event.getPacket()));
        }
    }

}

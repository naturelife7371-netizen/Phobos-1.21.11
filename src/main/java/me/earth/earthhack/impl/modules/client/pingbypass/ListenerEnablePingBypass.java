package me.earth.earthhack.impl.modules.client.pingbypass;

import me.earth.earthhack.pingbypass.protocol.PbCustomPayload;

import me.earth.earthhack.impl.Earthhack;
import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.pingbypass.PingBypass;
import net.minecraft.client.gui.screen.DisconnectedScreen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.network.packet.s2c.common.CustomPayloadS2CPacket;
import net.minecraft.text.Text;
import net.minecraft.text.Text;

import java.util.concurrent.TimeUnit;

public class ListenerEnablePingBypass extends ModuleListener<PingBypassModule, PacketEvent.Receive<CustomPayloadS2CPacket>>
{
    private long lastRequest = 0;

    public ListenerEnablePingBypass(PingBypassModule module)
    {
        super(module, PacketEvent.Receive.class, CustomPayloadS2CPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Receive<CustomPayloadS2CPacket> event)
    {
        // TODO: make it so servers cant troll us
        if ("PingBypass|Enable".equals(PbCustomPayload.getChannelName(event.getPacket())))
        {
            if (PingBypass.isServer()) {
                Text reason = Text.literal(
                    "PingBypass server should not connect" +
                        " to another PingBypass server!");
                Earthhack.getLogger().error(reason.getString());
                event.getNetworkManager().disconnect(reason);
                mc.execute(() -> mc.setScreen(
                    new DisconnectedScreen(new TitleScreen(),
                                        Text.translatable("connect.failed"), reason)));
                return;
            }

            event.setCancelled(true);
            if (module.allowEnable.getValue() && !module.isEnabled()
                && TimeUnit.NANOSECONDS.toSeconds(System.nanoTime() - lastRequest) > 5)
            {
                lastRequest = System.nanoTime();
                module.protocol.setValue(PbProtocol.New, false);
                module.shouldDisconnect = false;
                module.enable();
                module.shouldDisconnect = true;
            }
        }
    }

}

package me.earth.earthhack.impl.modules.misc.settingspoof;

import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.util.network.NetworkUtil;
import net.minecraft.network.packet.c2s.common.ClientOptionsC2SPacket;
import net.minecraft.network.packet.c2s.common.SyncedClientOptions;

final class ListenerSettings extends
        ModuleListener<SettingSpoof, PacketEvent.Send<ClientOptionsC2SPacket>>
{
    public ListenerSettings(SettingSpoof module)
    {
        super(module, PacketEvent.Send.class, ClientOptionsC2SPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Send<ClientOptionsC2SPacket> event)
    {
        SyncedClientOptions p = event.getPacket().options();
        SyncedClientOptions spoofed = new SyncedClientOptions(
                module.getLanguage(p.language()),
                module.getRenderDistance(p.viewDistance()),
                module.getVisibility(p.chatVisibility()),
                module.getChatColors(p.chatColorsEnabled()),
                module.getModelParts(p.playerModelParts()),
                module.getHandSide(p.mainArm()),
                p.filtersText(),
                p.allowsServerListing(),
                p.particleStatus());

        // 1.12 mutated the mutable packet in place; 1.21 packets are records.
        event.setCancelled(true);
        NetworkUtil.sendPacketNoEvent(new ClientOptionsC2SPacket(spoofed));
    }

}

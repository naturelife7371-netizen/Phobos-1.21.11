package me.earth.earthhack.impl.modules.combat.surround;

import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.network.packet.c2s.play.TeleportConfirmC2SPacket;

final class ListenerTeleport
    extends ModuleListener<Surround, PacketEvent.Post<TeleportConfirmC2SPacket>>
{
    public ListenerTeleport(Surround module) {
        super(module, PacketEvent.Post.class, TeleportConfirmC2SPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Post<TeleportConfirmC2SPacket> event) {
        ClientPlayerEntity player = mc.player;
        if (player != null
            && module.teleport.getValue()
            && !module.blockTeleporting) {
            module.startPos = module.getPlayerPos();
        }
    }

}

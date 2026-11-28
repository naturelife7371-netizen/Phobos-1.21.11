package me.earth.earthhack.impl.modules.client.pingbypass.submodules.sautototem;

import me.earth.earthhack.api.cache.ModuleCache;
import me.earth.earthhack.impl.core.ducks.util.IContainer;
import me.earth.earthhack.impl.core.ducks.network.server.ISPacketSetSlot;
import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.combat.offhand.Offhand;
import me.earth.earthhack.impl.modules.combat.offhand.modes.OffhandMode;
import net.minecraft.screen.slot.Slot;
import net.minecraft.network.packet.s2c.play.ScreenHandlerSlotUpdateS2CPacket;

/**
 * Handles the SPacketSetSlots sent by PingBypass AutoTotem.
 * Sets mc.player.openContainers transactionId accordingly as
 * well has the mouse slot.
 */
final class ListenerSetSlot extends
        ModuleListener<ServerAutoTotem, PacketEvent.Receive<ScreenHandlerSlotUpdateS2CPacket>>
{
    private static final ModuleCache<Offhand> OFFHAND =
            Caches.getModule(Offhand.class);

    public ListenerSetSlot(ServerAutoTotem module)
    {
        super(module, PacketEvent.Receive.class, ScreenHandlerSlotUpdateS2CPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Receive<ScreenHandlerSlotUpdateS2CPacket> event)
    {
        if (module.getParent().isEnabled() && mc.player != null)
        {
            ScreenHandlerSlotUpdateS2CPacket packet = event.getPacket();
            if (packet.getSlot() == -1337)
            {
                ((IContainer) mc.player.currentScreenHandler)
                        .setTransactionID((short) packet.getSyncId());
                //make NetHandlerPlayClient set mouse slot.
                ((ISPacketSetSlot) packet).setWindowId(-1);

            }
            else if (packet.getSyncId() == -128)
            {
                event.setCancelled(true);
                mc.execute(() ->
                {
                    OffhandMode recovery = OFFHAND.returnIfPresent(Offhand::getMode, null);
                    OFFHAND.computeIfPresent(offhand ->
                    {
                        offhand.setMode(OffhandMode.TOTEM);
                        offhand.postWindowClick();
                    });

                    OFFHAND.computeIfPresent(offhand ->
                            offhand.setRecovery(recovery));

                    Slot slot = mc.player.playerScreenHandler
                                         .slots
                                         .get(packet.getSlot());

                    slot.setStack(packet.getStack());
                });
            }
        }
    }

}

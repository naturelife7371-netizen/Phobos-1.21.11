package me.earth.earthhack.impl.modules.client.pingbypass;

import me.earth.earthhack.impl.core.ducks.util.IContainer;
import me.earth.earthhack.impl.event.events.misc.TickEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.pingbypass.util.PbPacketUtil;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.ClickSlotC2SPacket;
import net.minecraft.network.packet.c2s.common.KeepAliveC2SPacket;

/**
 * We manage ping from this side, because it allows us to send
 * clearly identified Packets (id == -1337). Everytime a KeepAliveC2SPacket
 * is sent we also sync the transactionId for mc.player.openContainer.
 */
final class ListenerTick extends ModuleListener<PingBypassModule, TickEvent>
{
    public ListenerTick(PingBypassModule module)
    {
        super(module, TickEvent.class);
    }

    @Override
    public void invoke(TickEvent event)
    {
        if (module.timer.passed(module.pings.getValue() * 1000))
        {
            ClientPlayNetworkHandler connection = mc.getNetworkHandler();
            if (connection != null)
            {
                module.startTime = System.currentTimeMillis();
                module.handled = false;

                if (module.isOld())
                {
                    ClickSlotC2SPacket container = PbPacketUtil.clickSlot(1, -1337, 1, SlotActionType.PICKUP, ItemStack.EMPTY, ((IContainer) mc.player.currentScreenHandler).getTransactionID());
                    KeepAliveC2SPacket alive = new KeepAliveC2SPacket(-1337);
                    connection.sendPacket(container);
                    connection.sendPacket(alive);
                }
                else
                {
                    // it was just convenient to use the old protocol where the client sends KeepAlives to get the ping
                    KeepAliveC2SPacket alive = new KeepAliveC2SPacket(-1337);
                    connection.sendPacket(alive);
                }

                module.timer.reset();
            }
        }
    }

}

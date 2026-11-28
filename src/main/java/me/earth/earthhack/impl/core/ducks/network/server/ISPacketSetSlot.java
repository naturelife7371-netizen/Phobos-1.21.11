package me.earth.earthhack.impl.core.ducks.network.server;

import net.minecraft.network.packet.s2c.play.ScreenHandlerSlotUpdateS2CPacket;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * The legacy {@code windowId == -1} mutation meant "apply this stack to the
 * cursor slot". 1.21.11 uses {@code syncId == 0} for the player inventory and a
 * separate cursor packet, so the duck setter records the legacy value and
 * {@code MixinNetHandlerPlayClient} forwards the stack to the cursor handler.
 */
public interface ISPacketSetSlot
{
    Map<ScreenHandlerSlotUpdateS2CPacket, Integer> WINDOW_ID_OVERRIDES =
            Collections.synchronizedMap(new WeakHashMap<>());

    default void setWindowId(int id)
    {
        WINDOW_ID_OVERRIDES.put((ScreenHandlerSlotUpdateS2CPacket) this, id);
    }

    static Integer windowIdOverride(ScreenHandlerSlotUpdateS2CPacket packet)
    {
        return WINDOW_ID_OVERRIDES.get(packet);
    }
}

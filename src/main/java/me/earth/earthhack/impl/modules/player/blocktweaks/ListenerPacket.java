package me.earth.earthhack.impl.modules.player.blocktweaks;

import me.earth.earthhack.api.cache.ModuleCache;
import me.earth.earthhack.api.cache.SettingCache;
import me.earth.earthhack.api.setting.settings.BooleanSetting;
import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.misc.nuker.Nuker;
import me.earth.earthhack.impl.util.minecraft.PlayerUtil;
import me.earth.earthhack.impl.util.minecraft.blocks.mine.MineUtil;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.util.math.BlockPos;

final class ListenerPacket extends
        ModuleListener<BlockTweaks, PacketEvent.Post<PlayerActionC2SPacket>>
{
    private static final ModuleCache<Nuker> NUKER =
        Caches.getModule(Nuker.class);
    private static final SettingCache<Boolean, BooleanSetting, Nuker> NUKE =
        Caches.getSetting(Nuker.class, BooleanSetting.class, "Nuke", false);

    public ListenerPacket(BlockTweaks module)
    {
        super(module, PacketEvent.Post.class, PlayerActionC2SPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Post<PlayerActionC2SPacket> event)
    {
        if (module.noBreakAnim.getValue()
                && !PlayerUtil.isCreative(mc.player)
                && (!NUKER.isEnabled() || !NUKE.getValue()))
        {
            PlayerActionC2SPacket packet = event.getPacket();
            if (packet.getAction()
                    == PlayerActionC2SPacket.Action.START_DESTROY_BLOCK)
            {
                BlockPos pos = packet.getPos();
                if (MineUtil.canBreak(pos))
                {
                    mc.player.networkHandler.sendPacket(
                            new PlayerActionC2SPacket(PlayerActionC2SPacket
                                                    .Action
                                                        .ABORT_DESTROY_BLOCK,
                                                    packet.getPos(),
                                                    packet.getDirection()));
                }
            }
        }
    }

}

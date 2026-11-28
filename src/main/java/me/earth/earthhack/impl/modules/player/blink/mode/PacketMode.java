package me.earth.earthhack.impl.modules.player.blink.mode;

import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.ChatMessageC2SPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.network.packet.c2s.common.KeepAliveC2SPacket;
import net.minecraft.network.packet.c2s.play.TeleportConfirmC2SPacket;
import net.minecraft.network.packet.c2s.play.RequestCommandCompletionsC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientStatusC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.network.packet.c2s.play.VehicleMoveC2SPacket;

public enum PacketMode
{
    All()
    {
        @Override
        public boolean shouldCancel(Packet<?> packet)
        {
            return true;
        }
    },
    PlayerMoveC2SPacket()
    {
        @Override
        public boolean shouldCancel(Packet<?> packet)
        {
            return packet instanceof PlayerMoveC2SPacket;
        }
    },
    Filtered()
    {
        @Override
        public boolean shouldCancel(Packet<?> packet)
        {
            return !(packet instanceof ChatMessageC2SPacket
                        || packet instanceof TeleportConfirmC2SPacket
                        || packet instanceof KeepAliveC2SPacket
                        || packet instanceof RequestCommandCompletionsC2SPacket
                        || packet instanceof ClientStatusC2SPacket);
        }
    };

    public abstract boolean shouldCancel(Packet<?> packet);
}

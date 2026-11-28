package me.earth.earthhack.impl.modules.render.sounds;

import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.modules.render.sounds.util.SoundPosition;
import net.minecraft.client.sound.WeightedSoundSet;
import net.minecraft.sound.SoundEvents;
import net.minecraft.network.packet.s2c.play.PlaySoundS2CPacket;
import net.minecraft.util.Identifier;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.MathHelper;
import net.minecraft.text.Text;

final class ListenerSound extends
        ModuleListener<Sounds, PacketEvent.Receive<PlaySoundS2CPacket>>
{
    public ListenerSound(Sounds module)
    {
        super(module,
                PacketEvent.Receive.class,
                Integer.MIN_VALUE,
                PlaySoundS2CPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Receive<PlaySoundS2CPacket> event)
    {
        PlaySoundS2CPacket packet = event.getPacket();
        if (module.thunder.getValue()
            && packet.getCategory() == SoundCategory.WEATHER
            && packet.getSound().value() == SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER)
        {
            double x = packet.getX() - mc.player.getX();
            double z = packet.getZ() - mc.player.getZ();
            double yaw = MathHelper.wrapDegrees(
                            Math.toDegrees(Math.atan2(x, z) - 90.0));

            module.log("Lightning: " + mc.player.getX()
                        + "-x, " + mc.player.getZ()
                        + "-z, " + yaw + "-angle.");
        }

        boolean cancelled = event.isCancelled();
        if (module.client.getValue()
            || !module.packet.getValue()
            || cancelled && !module.cancelled.getValue())
        {
            return;
        }

        Identifier location = packet.getSound().value().id();
        WeightedSoundSet access = mc.getSoundManager().get(location);
        Text c = access == null ? null : access.getSubtitle();
        if (c != null
                && module.isValid(c.getString())
            || c == null && module.isValid(location.toString()))
        {
            String s = c != null ? c.getString()
                                 : location.toString();
            module.sounds.put(
                new SoundPosition(packet.getX(),
                                  packet.getY(),
                                  packet.getZ(),
                                  (cancelled ? "Cancelled: " : "") + s),
                System.currentTimeMillis());
        }
    }

}

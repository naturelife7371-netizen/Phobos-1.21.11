package me.earth.earthhack.impl.modules.render.sounds;

import me.earth.earthhack.impl.event.events.audio.PlaySoundEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.modules.render.sounds.util.SoundPosition;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.sound.WeightedSoundSet;
import net.minecraft.util.Identifier;
import net.minecraft.text.Text;

final class ListenerClientSound extends ModuleListener<Sounds, PlaySoundEvent>
{
    public ListenerClientSound(Sounds module)
    {
        super(module, PlaySoundEvent.class, Integer.MIN_VALUE);
    }

    @Override
    public void invoke(PlaySoundEvent event)
    {
        boolean cancelled = event.isCancelled();
        if (!module.client.getValue()
            || cancelled && !module.cancelled.getValue())
        {
            return;
        }

        SoundInstance sound = event.getSound();
        Identifier location = sound.getId();
        WeightedSoundSet access = mc.getSoundManager().get(location);
        Text c = access == null ? null : access.getSubtitle();
        if (c != null
                && module.isValid(c.getString())
                || c == null && module.isValid(location.toString()))
        {
            String s = c != null ? c.getString()
                                 : location.toString();
            module.sounds.put(
                    new SoundPosition(sound.getX(),
                                      sound.getY(),
                                      sound.getZ(),
                                      (cancelled ? "Cancelled: " : "") + s),
                    System.currentTimeMillis());
        }
    }

}

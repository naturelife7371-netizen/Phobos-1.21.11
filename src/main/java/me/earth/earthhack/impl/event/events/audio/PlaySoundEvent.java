package me.earth.earthhack.impl.event.events.audio;

import me.earth.earthhack.api.event.events.Event;
import net.minecraft.client.sound.SoundInstance;

public class PlaySoundEvent extends Event
{
    private final SoundInstance sound;

    public PlaySoundEvent(SoundInstance sound)
    {
        this.sound = sound;
    }

    public SoundInstance getSound()
    {
        return sound;
    }

}

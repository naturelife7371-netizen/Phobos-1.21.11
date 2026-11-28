package me.earth.earthhack.impl.core.ducks.audio;

import net.minecraft.client.sound.SoundManager;
import net.minecraft.client.sound.SoundSystem;

public interface ISoundHandler
{
    SoundManager getManager();

    SoundSystem getRegistry();

}

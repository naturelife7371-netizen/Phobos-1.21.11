package me.earth.earthhack.impl.core.mixins.audio;

import me.earth.earthhack.impl.core.ducks.audio.ISoundHandler;

import me.earth.earthhack.api.event.bus.instance.Bus;
import me.earth.earthhack.impl.event.events.audio.PlaySoundEvent;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.sound.SoundManager;
import net.minecraft.client.sound.SoundSystem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SoundManager.class)
public abstract class MixinSoundManager implements ISoundHandler
{
    @Shadow private SoundSystem soundSystem;

    @Override
    public SoundManager getManager()
    {
        return (SoundManager) (Object) this;
    }

    @Override
    public SoundSystem getRegistry()
    {
        return this.soundSystem;
    }

    @Inject(
        method = "play(Lnet/minecraft/client/sound/SoundInstance;)" +
                "Lnet/minecraft/client/sound/SoundSystem$PlayResult;",
        at = @At("HEAD"),
        cancellable = true)
    public void playSoundHook(SoundInstance p_sound,
                              CallbackInfoReturnable<SoundSystem.PlayResult> ci)
    {
        if (this.soundSystem != null)
        {
            PlaySoundEvent event = new PlaySoundEvent(p_sound);
            Bus.EVENT_BUS.post(event);
            if (event.isCancelled())
            {
                ci.cancel();
            }
        }
    }

}

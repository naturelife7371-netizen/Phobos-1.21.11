package me.earth.earthhack.impl.modules.render.fullbright;

import me.earth.earthhack.impl.event.events.misc.TickEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.effect.StatusEffectInstance;

final class ListenerTick extends ModuleListener<Fullbright, TickEvent>
{
    public ListenerTick(Fullbright module)
    {
        super(module, TickEvent.class);
    }

    @Override
    public void invoke(TickEvent event)
    {
        if (event.isSafe())
        {
            switch (module.mode.getValue())
            {
                case Gamma:
                    // 1.21.11 clamps gamma to 0..1; 1000.0 was the 1.8 value
                    // and is rejected on every tick by the option parser.
                    mc.options.getGamma().setValue(1.0);
                    break;
                case Potion:
                    mc.options.getGamma().setValue(1.0);
                    mc.player.addStatusEffect(
                            new StatusEffectInstance(StatusEffects.NIGHT_VISION, 1215, 0));
                    break;
            }
        }
    }

}

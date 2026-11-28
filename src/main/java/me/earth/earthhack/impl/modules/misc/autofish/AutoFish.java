package me.earth.earthhack.impl.modules.misc.autofish;

import me.earth.earthhack.api.module.Module;
import me.earth.earthhack.api.module.util.Category;
import me.earth.earthhack.api.setting.Setting;
import me.earth.earthhack.api.setting.settings.BooleanSetting;
import me.earth.earthhack.api.setting.settings.NumberSetting;
import me.earth.earthhack.impl.core.ducks.IMinecraft;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.FishingBobberEntity;
import net.minecraft.item.FishingRodItem;

public class AutoFish extends Module
{
    protected final Setting<Boolean> openInv =
            register(new BooleanSetting("OpenInventory", true));
    protected final Setting<Float> delay     =
            register(new NumberSetting<>("Delay", 15.0f, 10.0f, 25.0f));
    protected final Setting<Double> range    =
            register(new NumberSetting<>("SoundRange", 2.0, 0.1, 5.0));

    protected boolean splash;
    protected int delayCounter;
    protected int splashTicks;
    protected int timeout;

    public AutoFish()
    {
        super("AutoFish", Category.Misc);
        this.listeners.add(new ListenerSound(this));
        this.listeners.add(new ListenerTick(this));
    }

    @Override
    protected void onEnable()
    {
        splash = false;
        splashTicks = 0;
        delayCounter = 0;
        timeout = 0;
    }

    protected void click()
    {
        if (!mc.player.getMainHandStack().isEmpty()
                || mc.player.getMainHandStack().getItem()
                                                instanceof FishingRodItem)
        {
            if (openInv.getValue()
                    || mc.currentScreen instanceof ChatScreen
                    || mc.currentScreen == null)
            {
                ((IMinecraft) mc).click(IMinecraft.Click.RIGHT);
                delayCounter = delay.getValue().intValue();
                timeout = 0;
            }
        }
    }

    /** 1.12 stored the bobber directly on the player; 1.21 resolves it from the world. */
    protected static FishingBobberEntity getFishEntity(PlayerEntity player)
    {
        if (player == null || mc.world == null)
        {
            return null;
        }

        for (Entity entity : mc.world.getEntities())
        {
            if (entity instanceof FishingBobberEntity bobber
                    && player.equals(bobber.getPlayerOwner()))
            {
                return bobber;
            }
        }

        return null;
    }

}

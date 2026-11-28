package me.earth.earthhack.impl.modules.render.trajectories;

import me.earth.earthhack.api.module.Module;
import me.earth.earthhack.api.module.util.Category;
import me.earth.earthhack.api.setting.Setting;
import me.earth.earthhack.api.setting.settings.BooleanSetting;
import me.earth.earthhack.api.setting.settings.ColorSetting;
import net.minecraft.entity.Entity;
import net.minecraft.item.BowItem;
import net.minecraft.item.EggItem;
import net.minecraft.item.EnderPearlItem;
import net.minecraft.item.ExperienceBottleItem;
import net.minecraft.item.Item;
import net.minecraft.item.LingeringPotionItem;
import net.minecraft.item.SnowballItem;
import net.minecraft.item.SplashPotionItem;
import net.minecraft.util.math.Box;

import java.awt.*;
import java.util.List;

public class Trajectories extends Module {
    public final Setting<Color> color = register(new ColorSetting("Color", new Color(0, 255, 0)));
    public final Setting<Boolean> landed = register(new BooleanSetting("Landed", true));

    public Trajectories() {
        super("Trajectories", Category.Render);
        this.listeners.add(new ListenerRender(this));
    }

    protected boolean isThrowable(Item item) {
        return item instanceof EnderPearlItem
                || item instanceof ExperienceBottleItem
                || item instanceof SnowballItem
                || item instanceof EggItem
                || item instanceof SplashPotionItem
                || item instanceof LingeringPotionItem;
    }

    protected float getDistance(Item item) {
        return item instanceof BowItem ? 1.0f : 0.4f;
    }

    protected float getThrowVelocity(Item item) {
        if (item instanceof SplashPotionItem || item instanceof LingeringPotionItem) {
            return 0.5f;
        }
        if (item instanceof ExperienceBottleItem) {
           return 0.59f;
        }
        return 1.5f;
    }

    protected int getThrowPitch(Item item) {
        if (item instanceof SplashPotionItem || item instanceof LingeringPotionItem || item instanceof ExperienceBottleItem) {
            return 20;
        }
        return 0;
    }

    protected float getGravity(Item item) {
         if (item instanceof BowItem || item instanceof SplashPotionItem || item instanceof LingeringPotionItem || item instanceof ExperienceBottleItem) {
            return 0.05f;
        }
        return 0.03f;
    }

    protected List<Entity> getEntitiesWithinAABB(Box bb) {
        return mc.world.getOtherEntities(mc.player, bb,
                entity -> entity.canBeHitByProjectile());
    }
}

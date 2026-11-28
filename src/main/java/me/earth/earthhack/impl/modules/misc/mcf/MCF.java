package me.earth.earthhack.impl.modules.misc.mcf;

import com.mojang.authlib.GameProfile;
import me.earth.earthhack.api.module.Module;
import me.earth.earthhack.api.module.util.Category;
import me.earth.earthhack.api.setting.Setting;
import me.earth.earthhack.api.setting.settings.BooleanSetting;
import me.earth.earthhack.impl.managers.Managers;
import me.earth.earthhack.impl.util.text.ChatIDs;
import me.earth.earthhack.impl.util.text.TextColor;
import me.earth.earthhack.pingbypass.PingBypass;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;

public class MCF extends Module
{
    protected Setting<Boolean> pickBlock =
        register(new BooleanSetting("PickBlock", false));

    public MCF()
    {
        super("MCF", Category.Misc);
        this.listeners.add(new PickBlockListener(this));
        this.listeners.add(new MouseListener(this));
        this.setData(new MCFData(this));
    }

    protected void onMiddleClick()
    {
        if (this.isEnabled()
                && !PingBypass.isConnected()
                && mc.crosshairTarget != null
                && mc.crosshairTarget.getType() == HitResult.Type.ENTITY)
        {
            Entity entity =
                    ((EntityHitResult) mc.crosshairTarget).getEntity();
            if (entity instanceof PlayerEntity)
            {
                String name = entity.getName().getString();
                if (Managers.FRIENDS.contains((PlayerEntity) entity))
                {
                    Managers.FRIENDS.remove(entity);
                    Managers.CHAT.sendDeleteMessage(
                            TextColor.RED + name + " unfriended.",
                            name, ChatIDs.FRIEND);
                }
                else
                {
                    GameProfile profile =
                            ((PlayerEntity) entity).getGameProfile();
                    Managers.FRIENDS.add(profile.name(), profile.id());

                    Managers.CHAT.sendDeleteMessage(
                            TextColor.AQUA + name + " friended.",
                            name, ChatIDs.FRIEND);
                }
            }
        }
    }

}

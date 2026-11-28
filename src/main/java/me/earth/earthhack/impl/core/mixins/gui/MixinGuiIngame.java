package me.earth.earthhack.impl.core.mixins.gui;

import me.earth.earthhack.api.cache.ModuleCache;
import me.earth.earthhack.api.cache.SettingCache;
import me.earth.earthhack.api.event.bus.instance.Bus;
import me.earth.earthhack.api.setting.Setting;
import me.earth.earthhack.api.setting.settings.EnumSetting;
import me.earth.earthhack.impl.event.events.render.CrosshairEvent;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.client.hud.HUD;
import me.earth.earthhack.impl.modules.client.hud.modes.Potions;
import me.earth.earthhack.impl.modules.player.sorter.Sorter;
import me.earth.earthhack.impl.modules.render.norender.NoRender;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.util.collection.DefaultedList;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public abstract class MixinGuiIngame
{
    private static final ModuleCache<Sorter> SORTER =
     Caches.getModule(Sorter.class);
    private static final SettingCache<Potions, EnumSetting<Potions>, HUD> POTS =
     Caches.getSetting(HUD.class, Setting.class, "Potions", Potions.Keep);
    private static final ModuleCache<NoRender> NO_RENDER =
     Caches.getModule(NoRender.class);

    /** Legacy renderPortal -> renderPortalOverlay(DrawContext,float). */
    @Inject(
        method = "renderPortalOverlay",
        at = @At("HEAD"),
        cancellable = true)
    protected void renderPortalHook(DrawContext context,
                                    float timeInPortal,
                                    CallbackInfo info)
    {
        if (NO_RENDER.returnIfPresent(NoRender::noPortal, false))
        {
            info.cancel();
        }
    }

    /* Legacy renderPumpkinOverlay no longer exists in 1.21.11 - the pumpkin
       blur overlay was removed from InGameHud entirely. */

    /** Legacy renderPotionEffects -> renderStatusEffectOverlay. */
    @Inject(
        method = "renderStatusEffectOverlay",
        at = @At("HEAD"),
        cancellable = true)
    protected void renderPotionEffectsHook(DrawContext context,
                                           RenderTickCounter tickCounter,
                                           CallbackInfo info)
    {
        if (POTS.getValue() == Potions.Hide || POTS.getValue() == Potions.Text)
        {
            info.cancel();
        }
    }

    /** Legacy renderAttackIndicator -> renderCrosshair. */
    @Inject(
        method = "renderCrosshair",
        at = @At("HEAD"),
        cancellable = true)
    protected void renderAttackIndicator(DrawContext context,
                                         RenderTickCounter tickCounter,
                                         CallbackInfo ci)
    {
        final CrosshairEvent event = new CrosshairEvent();
        Bus.EVENT_BUS.post(event);
        if (event.isCancelled())
        {
            ci.cancel();
        }
    }

    /** Legacy renderHotbar(mouseX,mouseY,partialTicks) -> (context,tickCounter). */
    @Inject(method = "renderHotbar", at = @At("HEAD"))
    public void onRenderHotbar(DrawContext context,
                               RenderTickCounter tickCounter,
                               CallbackInfo ci)
    {
        SORTER.computeIfPresent(Sorter::updateMapping);
    }

    /** Legacy currentItem field -> selectedSlot. */
    @Redirect(
        method = "renderHotbar",
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/entity/player/PlayerInventory;selectedSlot:I",
            opcode = Opcodes.GETFIELD))
    public int renderHotbarHook(PlayerInventory inventoryPlayer)
    {
        int slot = inventoryPlayer.getSelectedSlot();
        return SORTER.returnIfPresent(s -> s.getReverseMapping(slot), slot);
    }

    @Redirect(
        method = "renderHotbar",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/util/collection/DefaultedList;get(I)Ljava/lang/Object;"))
    private Object renderHotbarHook(DefaultedList<ItemStack> nonNullList, int index)
    {
        int slot = SORTER.returnIfPresent(s -> s.getHotbarMapping(index), index);
        return nonNullList.get(slot);
    }

}

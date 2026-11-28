package me.earth.earthhack.impl.core.mixins.gui;

import me.earth.earthhack.api.cache.ModuleCache;
import me.earth.earthhack.api.cache.SettingCache;
import me.earth.earthhack.api.setting.settings.BooleanSetting;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.client.media.Media;
import me.earth.earthhack.impl.modules.misc.extratab.ExtraTab;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.PlayerListHud;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.Team;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(PlayerListHud.class)
public abstract class MixinGuiPlayerTabOverlay
{
    private static final ModuleCache<ExtraTab> EXTRA_TAB =
            Caches.getModule(ExtraTab.class);
    private static final ModuleCache<Media> MEDIA =
            Caches.getModule(Media.class);
    private static final SettingCache<Boolean, BooleanSetting, ExtraTab>
        PING = Caches.getSetting(ExtraTab.class, BooleanSetting.class,
                                 "Ping", false);
    private static final SettingCache<Boolean, BooleanSetting, ExtraTab>
        BARS = Caches.getSetting(ExtraTab.class, BooleanSetting.class,
                                 "Bars", true);

    @Shadow
    @Final
    private MinecraftClient client;

    @Unique
    private int maxPingOffset;

    @Redirect(
        method = "render",
        at = @At(
            value = "INVOKE",
            target = "Ljava/util/List;subList(II)Ljava/util/List;",
            remap = false))
    public List<PlayerListEntry> subListHook(List<PlayerListEntry> list,
                                               int from,
                                               int to)
    {
        return list.subList(from, EXTRA_TAB.returnIfPresent(e ->
                        Math.min(e.getSize(to), list.size()), to));
    }

    @Inject(method = "render", at = @At("HEAD"))
    private void renderPlayerlistHeadHook(DrawContext context,
                                          int width,
                                          Scoreboard scoreboardIn,
                                          ScoreboardObjective scoreObjectiveIn,
                                          CallbackInfo ci)
    {
        if (PING.getValue())
        {
            maxPingOffset = this.client.player.networkHandler
                .getPlayerList()
                .stream()
                .map(PlayerListEntry::getLatency)
                .map(String::valueOf)
                .map(this.client.textRenderer::getWidth)
                .max(Integer::compare)
                .orElse(0)
                    + 1
                    + (BARS.getValue() ? 12 : 0);
        }
    }

    @Inject(
        method = "getPlayerName",
        at = @At("HEAD"),
        cancellable = true)
    public void getPlayerNameHook(PlayerListEntry playerInfo,
                                  CallbackInfoReturnable<Text> info)
    {
        final String tabName = EXTRA_TAB.returnIfPresent(e ->
                e.getName(playerInfo), getPlayerNameDefault(playerInfo));
        // Media's replacement and name colour also apply to the Tab list.
        final String name = MEDIA.returnIfPresent(m -> m.convertTab(tabName), tabName);
        info.setReturnValue(Text.literal(name));
    }

    private String getPlayerNameDefault(PlayerListEntry info)
    {
        return info.getDisplayName() != null
                ? info.getDisplayName().getString()
                : info.getScoreboardTeam() != null
                    ? info.getScoreboardTeam().decorateName(
                        Text.literal(info.getProfile().name())).getString()
                    : info.getProfile().name();
    }

    @Redirect(
        method = "render",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/font/TextRenderer;getWidth(Ljava/lang/String;)I",
            ordinal = 0))
    private int getStringWidthHook(TextRenderer instance, String k)
    {
        return PING.getValue()
            ? instance.getWidth(k) + maxPingOffset
            : instance.getWidth(k);
    }

    @Inject(method = "renderLatencyIcon", at = @At("HEAD"), cancellable = true)
    private void drawPingHook(DrawContext context,
                              int x,
                              int xOff,
                              int y,
                              PlayerListEntry networkPlayerInfoIn,
                              CallbackInfo ci)
    {
        if (PING.getValue())
        {
            int color = networkPlayerInfoIn.getLatency() < 50
                ? 0xFF00FF00
                : networkPlayerInfoIn.getLatency() < 100
                    ? 0xFFFFFF00
                    : 0xFFFF0000;

            String toDraw = String.valueOf(networkPlayerInfoIn.getLatency());
            context.drawTextWithShadow(
                this.client.textRenderer,
                toDraw,
                x + xOff - (BARS.getValue() ? 12 : 0)
                    - this.client.textRenderer.getWidth(toDraw),
                y,
                color);
        }

        if (!BARS.getValue())
        {
            ci.cancel();
        }
    }

}

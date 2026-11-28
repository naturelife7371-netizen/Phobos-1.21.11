package me.earth.earthhack.impl.core.mixins.render;

import me.earth.earthhack.api.cache.SettingCache;
import me.earth.earthhack.api.setting.settings.BooleanSetting;
import me.earth.earthhack.impl.managers.thread.GlobalExecutor;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.misc.extratab.ExtraTab;
import net.minecraft.client.texture.PlayerSkinTextureDownloader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Supplier;

/**
 * 1.21.11 port of the old ThreadDownloadImageData thread-start redirect.
 *
 * <p>Texture downloads no longer start a raw Thread. The closest equivalent is
 * the supplyAsync call in downloadAndRegisterTexture, whose executor is
 * replaced by the shared fixed pool when ExtraTab.Download-Threads is on.</p>
 */
@Mixin(PlayerSkinTextureDownloader.class)
public abstract class MixinThreadDownloadImageData implements GlobalExecutor
{
    private static final SettingCache<Boolean, BooleanSetting, ExtraTab>
            DOWNLOAD_THREADS = Caches.getSetting(ExtraTab.class,
                                                 BooleanSetting.class,
                                                 "Download-Threads",
                                                 false);

    @Redirect(
        method = "downloadAndRegisterTexture(Lnet/minecraft/util/Identifier;" +
                 "Ljava/nio/file/Path;Ljava/lang/String;Z)" +
                 "Ljava/util/concurrent/CompletableFuture;",
        at = @At(
            value = "INVOKE",
            target = "Ljava/util/concurrent/CompletableFuture;" +
                     "supplyAsync(Ljava/util/function/Supplier;" +
                     "Ljava/util/concurrent/Executor;)" +
                     "Ljava/util/concurrent/CompletableFuture;",
            remap = false))
    private static <T> CompletableFuture<T> onStart(Supplier<T> supplier,
                                                    Executor executor)
    {
        return CompletableFuture.supplyAsync(
            supplier,
            DOWNLOAD_THREADS.getValue() ? FIXED_EXECUTOR : executor);
    }
}

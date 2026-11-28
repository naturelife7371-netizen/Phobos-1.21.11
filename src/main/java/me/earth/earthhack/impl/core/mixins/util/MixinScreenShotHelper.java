package me.earth.earthhack.impl.core.mixins.util;

import me.earth.earthhack.api.cache.SettingCache;
import me.earth.earthhack.api.setting.settings.BooleanSetting;
import me.earth.earthhack.impl.Earthhack;
import me.earth.earthhack.impl.gui.chat.clickevents.RunnableClickEvent;
import me.earth.earthhack.impl.gui.chat.components.SuppliedComponent;
import me.earth.earthhack.impl.managers.Managers;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.client.management.Management;
import me.earth.earthhack.impl.util.misc.FileUtil;
import me.earth.earthhack.impl.util.render.ScreenShotRunnable;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.text.Text;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.util.function.Consumer;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

@Mixin(ScreenshotRecorder.class)
public abstract class MixinScreenShotHelper
{
    private static final SettingCache<Boolean, BooleanSetting, Management> POOL
        = Caches.getSetting(Management.class, BooleanSetting.class, "Pooled-ScreenShots", false);

    @Inject(
        method = "saveScreenshot(Ljava/io/File;Ljava/lang/String;Lnet/minecraft/client/gl/Framebuffer;ILjava/util/function/Consumer;)V",
        at = @At("HEAD"),
        cancellable = true)
    private static void saveScreenshotHook(File gameDirectory,
                                           @Nullable String name,
                                           net.minecraft.client.gl.Framebuffer buffer,
                                           int scale,
                                           Consumer<Text> textConsumer,
                                           CallbackInfo ci)
    {
        if (!POOL.getValue())
        {
            return;
        }

        ci.cancel();
        ScreenshotRecorder.takeScreenshot(buffer, scale, image ->
        {
            try
            {
                makeScreenShot(image, gameDirectory, name, textConsumer);
            }
            catch (IOException e)
            {
                e.printStackTrace();
                textConsumer.accept(Text.translatable("screenshot.failure",
                                                      e.getMessage()));
            }
            finally
            {
                image.close();
            }
        });
    }

    private static void makeScreenShot(NativeImage image,
                                       File gameDirectory,
                                       @Nullable String name,
                                       Consumer<Text> textConsumer)
            throws IOException
    {
        int width = image.getWidth();
        int height = image.getHeight();
        int[] pixels = image.copyPixelsArgb();

        AtomicBoolean finished = new AtomicBoolean();
        AtomicReference<String> supplier =
                new AtomicReference<>("Creating Screenshot...");
        AtomicReference<File> file =
                new AtomicReference<>();

        Managers.THREAD.submit(new ScreenShotRunnable(supplier,
                                                       file,
                                                       finished,
                                                       width,
                                                       height,
                                                       pixels,
                                                       gameDirectory,
                                                       name));

        SuppliedComponent component = new SuppliedComponent(supplier::get);
        component.setStyle(component.getStyle()
                .withClickEvent(new RunnableClickEvent(() ->
                {
                    File f = file.get();
                    if (f != null)
                    {
                        URI uri = f.toURI();
                        try
                        {
                            FileUtil.openWebLink(uri);
                        }
                        catch (Throwable t)
                        {
                            Throwable cause = t.getCause();
                            Earthhack.getLogger().error("Couldn't open link: {}",
                                cause == null ? "<UNKNOWN>" : cause.getMessage());
                        }
                    }
                }))
                .withUnderline(true));
        textConsumer.accept(component);
    }

}

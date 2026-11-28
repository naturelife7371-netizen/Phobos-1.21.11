package me.earth.earthhack.impl.core.mixins.gui;

import me.earth.earthhack.api.cache.ModuleCache;
import me.earth.earthhack.api.event.bus.instance.Bus;
import me.earth.earthhack.impl.core.ducks.util.IClickEvent;
import me.earth.earthhack.impl.core.ducks.util.IStyle;
import me.earth.earthhack.impl.event.events.render.ToolTipEvent;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.render.norender.NoRender;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ConfirmLinkScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.item.ItemStack;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.io.File;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Mixin(Screen.class)
public abstract class MixinGuiScreen
{
    @Shadow protected MinecraftClient client;
    @Shadow public int width;
    @Shadow public int height;

    @Shadow protected abstract void insertText(String text, boolean overwrite);

    private static final ModuleCache<NoRender> NO_RENDER =
            Caches.getModule(NoRender.class);
    private static final Identifier BLACK_LOC =
            Identifier.of("earthhack", "textures/gui/black.png");
    private static final Logger LOGGER = LogManager.getLogger("Earthhack");
    private static final Set<String> PROTOCOLS =
            new HashSet<>(Arrays.asList("http", "https"));

    private URI clickedLinkURI;

    @Inject(
        method = "getTooltipFromItem(Lnet/minecraft/client/MinecraftClient;" +
                 "Lnet/minecraft/item/ItemStack;)Ljava/util/List;",
        at = @At("HEAD"),
        cancellable = true)
    private static void renderToolTipHook(MinecraftClient client,
                                          ItemStack stack,
                                          CallbackInfoReturnable<List<Text>> info)
    {
        net.minecraft.client.util.Window window = client.getWindow();
        ToolTipEvent event = new ToolTipEvent(
                stack,
                (int) client.mouse.getScaledX(window),
                (int) client.mouse.getScaledY(window));
        Bus.EVENT_BUS.post(event);

        if (event.isCancelled())
        {
            info.setReturnValue(Collections.emptyList());
        }
    }

    @Inject(
        method = "renderBackground(Lnet/minecraft/client/gui/DrawContext;IIF)V",
        at = @At("HEAD"),
        cancellable = true)
    public void renderBackgroundHook(DrawContext context,
                                     int mouseX,
                                     int mouseY,
                                     float delta,
                                     CallbackInfo info)
    {
        if (NO_RENDER.get() == null)
        {
            return;
        }
        if (NO_RENDER.get().isEnabled()
                && NO_RENDER.get().defaultBackGround.getValue())
        {
            context.fill(0, 0, this.width, this.height, 0xFF000000);
            info.cancel();
        }
    }

    /**
     * target = {@link Screen#handleClickEvent(ClickEvent, MinecraftClient, Screen)}
     */
    @Inject(
        method = "handleClickEvent(Lnet/minecraft/text/ClickEvent;" +
                 "Lnet/minecraft/client/MinecraftClient;" +
                 "Lnet/minecraft/client/gui/screen/Screen;)V",
        at = @At("HEAD"),
        cancellable = true)
    private static void handleComponentClick(ClickEvent event,
                                             MinecraftClient client,
                                             Screen screen,
                                             CallbackInfo info)
    {
        IClickEvent custom = (IClickEvent) event;
        if (custom.getRunnable() != null)
        {
            custom.getRunnable().run();
            info.cancel();
        }
    }

    /**
     * Handles clicks for
     * {@link MixinGuiChat#mouseClickedHook(int, int, int, CallbackInfo)}.
     *
     * @param component the component to handle
     * @param button the mouse button.
     * @return <tt>true</tt> if handled successfully
     */
    protected boolean handleClick(Text component, int button)
    {
        if (component == null)
        {
            return false;
        }

        IStyle style = (IStyle) (Object) component.getStyle();
        ClickEvent event = null;

        if (button == 1)
        {
            event = style.getRightClickEvent();
        }
        else if (button == 2)
        {
            event = style.getMiddleClickEvent();
        }

        if (this.client.isShiftPressed())
        {
            String insertion = null;
            if (button == 1)
            {
                insertion = style.getRightInsertion();
            }
            else if (button == 2)
            {
                insertion = style.getMiddleInsertion();
            }

            if (insertion != null)
            {
                this.insertText(insertion, false);
            }
        }
        else if (event != null)
        {
            if (event.getAction() == ClickEvent.Action.OPEN_URL)
            {
                if (!this.client.options.getChatLinks().getValue())
                {
                    return false;
                }

                try
                {
                    URI uri = ((ClickEvent.OpenUrl) event).uri();
                    String value = uri.toString();
                    String scheme = uri.getScheme();

                    if (scheme == null)
                    {
                        throw new URISyntaxException(
                                value, "Missing protocol");
                    }

                    if (!PROTOCOLS.contains(scheme.toLowerCase(Locale.ROOT)))
                    {
                        throw new URISyntaxException(
                                value, "Unsupported protocol: "
                                + scheme.toLowerCase(Locale.ROOT));
                    }

                    if (this.client.options.getChatLinksPrompt().getValue())
                    {
                        this.clickedLinkURI = uri;
                        this.client.setScreen(new ConfirmLinkScreen(
                                accepted ->
                                {
                                    if (accepted)
                                    {
                                        this.openWebLink(uri);
                                    }
                                },
                                value,
                                false));
                    }
                    else
                    {
                        this.openWebLink(uri);
                    }
                }
                catch (URISyntaxException exception)
                {
                    LOGGER.error("Can't open url for {}", event, exception);
                }
            }
            else if (event.getAction() == ClickEvent.Action.OPEN_FILE)
            {
                URI uri = ((ClickEvent.OpenFile) event).file().toURI();
                this.openWebLink(uri);
            }
            else if (event.getAction() == ClickEvent.Action.SUGGEST_COMMAND)
            {
                this.insertText(((ClickEvent.SuggestCommand) event).command(),
                                true);
            }
            else if (event.getAction() == ClickEvent.Action.RUN_COMMAND)
            {
                if (((IClickEvent) event).getRunnable() != null)
                {
                    ((IClickEvent) event).getRunnable().run();
                    return true;
                }

                this.client.getNetworkHandler().sendChatMessage(
                        ((ClickEvent.RunCommand) event).command());
            }
            else
            {
                LOGGER.error("Don't know how to handle {}", event);
            }

            return true;
        }

        return false;
    }

    /* Legacy GuiScreen.drawTooltip(Text,int,int) no longer exists in 1.21.11.
       The equivalent hover-tooltip handling lives in
       vanilla.mixins.draw.MixinDrawContext#handleComponentHoverHook. */

    private void openWebLink(URI uri)
    {
        Util.getOperatingSystem().open(uri);
    }
}

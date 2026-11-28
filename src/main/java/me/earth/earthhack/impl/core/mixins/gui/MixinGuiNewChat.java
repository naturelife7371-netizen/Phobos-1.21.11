package me.earth.earthhack.impl.core.mixins.gui;

import me.earth.earthhack.api.cache.ModuleCache;
import me.earth.earthhack.api.cache.SettingCache;
import me.earth.earthhack.api.event.bus.instance.Bus;
import me.earth.earthhack.api.setting.Setting;
import me.earth.earthhack.api.setting.settings.BooleanSetting;
import me.earth.earthhack.api.setting.settings.EnumSetting;
import me.earth.earthhack.impl.commands.gui.CommandGui;
import me.earth.earthhack.impl.core.ducks.gui.IChatLine;
import me.earth.earthhack.impl.core.ducks.gui.IGuiNewChat;
import me.earth.earthhack.impl.core.ducks.util.IHoverable;
import me.earth.earthhack.impl.event.events.render.ChatEvent;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.client.debug.ConsoleColors;
import me.earth.earthhack.impl.modules.client.debug.Debug;
import me.earth.earthhack.impl.modules.client.media.Media;
import me.earth.earthhack.impl.modules.misc.chat.Chat;
import me.earth.earthhack.impl.util.animation.AnimationMode;
import me.earth.earthhack.impl.util.animation.TimeAnimation;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.client.gui.hud.ChatHudLine;
import net.minecraft.client.gui.hud.MessageIndicator;
import net.minecraft.network.message.MessageSignatureData;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.util.collection.ArrayListDeque;
import net.minecraft.util.math.MathHelper;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.*;

@Mixin(ChatHud.class)
public abstract class MixinGuiNewChat implements IGuiNewChat
{
    private static final ModuleCache<Chat> CHAT
     = Caches.getModule(Chat.class);
    private static final ModuleCache<Media> MEDIA
     = Caches.getModule(Media.class);
    private static final SettingCache<Boolean, BooleanSetting, Chat> TIME_STAMPS
     = Caches.getSetting(Chat.class, BooleanSetting.class, "TimeStamps", false);
    private static final SettingCache<Boolean, BooleanSetting, Chat> RAINBOW
     = Caches.getSetting(Chat.class, BooleanSetting.class, "RainbowTimeStamps", false);
    private static final SettingCache<Boolean, BooleanSetting, Chat> CLEAN
     = Caches.getSetting(Chat.class, BooleanSetting.class, "Clean", false);
    private static final SettingCache<Boolean, BooleanSetting, Chat> INFINITE
     = Caches.getSetting(Chat.class, BooleanSetting.class, "Infinite", false);
    private static final SettingCache<ConsoleColors, Setting<ConsoleColors>, Debug> CONSOLE_COLORS
     = Caches.getSetting(Debug.class, EnumSetting.class, "ConsoleColors", ConsoleColors.Unformatted);

    private ChatHudLine currentHover = null;

    /* ChatHud$1 renders ChatHudLine.Visible records, not ChatHudLine records.
     * Keep an identity map so the renderer can recover the line (and thus its
     * animation and time stamp) for each visible fragment. */
    private static final Map<ChatHudLine.Visible, ChatHudLine> VISIBLE_TO_LINE =
            Collections.synchronizedMap(new IdentityHashMap<>());
    private static ChatHudLine visibleLineBeingAdded = null;

    /* Temporarily swapped Visible records are restored after each ChatHud
     * render pass so vanilla state is never permanently rewritten. */
    private final List<ChatHudLine.Visible> savedVisible = new ArrayList<>();

    @Shadow
    @Final
    private List<ChatHudLine> messages;

    @Shadow
    @Final
    private List<ChatHudLine.Visible> visibleMessages;

    @Shadow
    @Final
    private ArrayListDeque<String> messageHistory;

    @Shadow
    private int scrolledLines;

    @Shadow
    private boolean hasUnreadNewMessages;

    @Final
    @Shadow
    MinecraftClient client;

    @Shadow
    public abstract void clear(boolean sent);

    @Shadow
    public abstract int getVisibleLineCount();

    @Shadow
    protected abstract double getChatScale();

    @Shadow
    public abstract void addMessage(Text message);

    /* 1.21.11 private helpers, shadowed with widened (never reduced) access.
     * They let queued ChatEvent.Send instances be replayed without going
     * through the public addMessage hooks again. */
    @Shadow
    protected abstract void addMessage(ChatHudLine line);

    @Shadow
    protected abstract void addVisibleMessage(ChatHudLine line);

    @Inject(
        method = "addVisibleMessage(Lnet/minecraft/client/gui/hud/ChatHudLine;)V",
        at = @At("HEAD"))
    private void captureVisibleMessageHead(ChatHudLine line, CallbackInfo ci)
    {
        visibleLineBeingAdded = line;
        registerAnimation(line);
    }

    @Redirect(
        method = "addVisibleMessage(Lnet/minecraft/client/gui/hud/ChatHudLine;)V",
        at = @At(
            value = "INVOKE",
            target = "Ljava/util/List;addFirst(Ljava/lang/Object;)V",
            remap = false))
    private void captureVisibleMessage(List list, Object element)
    {
        if (element instanceof ChatHudLine.Visible visible
                && visibleLineBeingAdded != null)
        {
            if (VISIBLE_TO_LINE.size() > 512)
            {
                VISIBLE_TO_LINE.clear();
            }
            VISIBLE_TO_LINE.put(visible, visibleLineBeingAdded);
        }
        list.addFirst(element);
    }

    @Inject(
        method = "addVisibleMessage(Lnet/minecraft/client/gui/hud/ChatHudLine;)V",
        at = @At("RETURN"))
    private void captureVisibleMessageReturn(CallbackInfo ci)
    {
        visibleLineBeingAdded = null;
    }

    /**
     * Real 1.21.11 equivalent of the old drawStringWithShadowHook: swap the
     * content of each Visible record before ChatHud's LineConsumer renders it.
     */
    @Inject(
        method = "render(Lnet/minecraft/client/gui/hud/ChatHud$Backend;IIZ)V",
        at = @At("HEAD"))
    public void renderTextHook(ChatHud.Backend backend,
                               int width,
                               int height,
                               boolean showTimestamp,
                               CallbackInfo ci)
    {
        savedVisible.clear();
        for (int i = 0; i < visibleMessages.size(); i++)
        {
            ChatHudLine.Visible visible = visibleMessages.get(i);
            savedVisible.add(visible);

            OrderedText content = visible.content();
            String plain = orderedTextString(content);
            String converted = MEDIA.returnIfPresent(m -> m.convert(plain), plain);
            if (!plain.equals(converted))
            {
                content = Text.literal(converted).asOrderedText();
            }

            ChatHudLine line = VISIBLE_TO_LINE.get(visible);
            if (line != null)
            {
                TimeAnimation animation = CHAT.get() == null
                        ? null
                        : CHAT.get().animationMap.get(line);
                if (animation != null && visible.endOfEntry())
                {
                    animation.add(MinecraftClient.getInstance()
                            .getRenderTickCounter().getTickProgress(true));
                }

                Object duck = line;
                if (CHAT.isEnabled() && TIME_STAMPS.getValue()
                        && duck instanceof IChatLine)
                {
                    String stamp = ((IChatLine) duck).getTimeStamp();
                    if (stamp != null)
                    {
                        content = OrderedText.concat(
                                Text.literal(stamp).asOrderedText(), content);
                    }
                }
            }

            if (content != visible.content())
            {
                visibleMessages.set(i, new ChatHudLine.Visible(
                        visible.addedTime(), content,
                        visible.indicator(), visible.endOfEntry()));
            }
        }
    }

    @Inject(
        method = "render(Lnet/minecraft/client/gui/hud/ChatHud$Backend;IIZ)V",
        at = @At("RETURN"))
    public void restoreVisibleTextHook(CallbackInfo ci)
    {
        if (savedVisible.size() == visibleMessages.size())
        {
            for (int i = 0; i < savedVisible.size(); i++)
            {
                visibleMessages.set(i, savedVisible.get(i));
            }
        }
        savedVisible.clear();
    }

    // ChatHud#deleteChatLine(int) no longer exists. ChatUtil calls this
    // method reflectively, so keep the public hook on the target.
    public void deleteChatLine(int id)
    {
        messages.removeIf(line -> line.creationTick() == id);
        visibleMessages.removeIf(line -> line.addedTime() == id);
    }

    @Override
    @Accessor(value = "scrolledLines")
    public abstract int getScrollPos();

    @Override
    @Accessor(value = "scrolledLines")
    public abstract void setScrollPos(int pos);

    @Override
    @Accessor(value = "hasUnreadNewMessages")
    public abstract boolean getScrolled();

    @Override
    @Accessor(value = "hasUnreadNewMessages")
    public abstract void setScrolled(boolean scrolled);

    @Override
    public void invokeSetChatLine(Text chatComponent,
                                  int chatLineId,
                                  int updateCounter,
                                  boolean displayOnly)
    {
        if (chatComponent == null)
        {
            return;
        }

        // Replay a deferred Send event by calling the private vanilla helpers
        // directly. Calling addMessage(Text) here would re-enter addMessageHook
        // and re-queue the very same event.
        ChatHudLine line = new ChatHudLine(updateCounter,
                                           chatComponent,
                                           (MessageSignatureData) null,
                                           (MessageIndicator) null);
        this.addVisibleMessage(line);
        if (!displayOnly)
        {
            this.addMessage(line);
        }
    }

    @Override
    public void invokeClearChat(boolean sent)
    {
        VISIBLE_TO_LINE.clear();
        this.visibleMessages.clear();
        this.messages.clear();

        if (sent)
        {
            this.messageHistory.clear();
        }
    }

    @Override
    public Text getChatComponent(int mouseX, int mouseY)
    {
        for (ChatHudLine line : this.messages)
        {
            Text content = line.content();
            if (content instanceof IHoverable hoverable
                    && !hoverable.canBeHovered())
            {
                continue;
            }

            currentHover = line;
            return content;
        }

        return null;
    }

    @Override
    public boolean replace(Text component,
                           int id,
                           boolean wrap,
                           boolean returnFirst)
    {
        boolean set;
        set = setLine(component, id, messages, wrap, returnFirst);
        set = setLine(component,
                      id,
                      visibleMessages.stream()
                          .map(v -> new ChatHudLine(v.addedTime(),
                                                    Text.literal(""),
                                                    null,
                                                    v.indicator()))
                          .collect(java.util.stream.Collectors
                                       .toCollection(ArrayList::new)),
                      wrap,
                      returnFirst) || set;
        return set;
    }

    boolean setLine(Text component,
                    int id,
                    List<ChatHudLine> list,
                    boolean wrap,
                    boolean returnFirst)
    {
        List<Text> wrapped = wrap
                 ? splitText(component, MathHelper.floor(
                         ChatHud.getWidth(this.getChatScale())))
                 : Collections.singletonList(component);

        int last = 0;
        List<Integer> toRemove = new ArrayList<>();
        for (int i = 0; i < list.size(); i++)
        {
            ChatHudLine line = list.get(i);
            if (matchesId(i, id))
            {
                if (wrap)
                {
                    Text itc = wrapped.isEmpty() ? null : wrapped.remove(0);
                    if (itc != null)
                    {
                        list.set(i, withComponent(line, itc));
                        last = i + 1;
                    }
                    else
                    {
                        toRemove.add(i);
                    }
                }
                else
                {
                    list.set(i, withComponent(line, component));
                    if (returnFirst)
                    {
                        return true;
                    }
                }
            }
        }

        if (toRemove.isEmpty())
        {
            boolean infinite = INFINITE.getValue();
            while (infinite && wrap && !wrapped.isEmpty())
            {
                Text itc = wrapped.remove(0);
                if (itc != null)
                {
                    ChatHudLine newLine = new ChatHudLine(
                            this.currentTick(), itc, null, null);
                    CHAT.get().animationMap.put(newLine,
                            new TimeAnimation(CHAT.get().time.getValue(),
                                -(MinecraftClient.getInstance().textRenderer
                                        .getWidth(newLine.content().getString())),
                                0,
                                false,
                                AnimationMode.LINEAR));
                    list.add(last, newLine);
                    last++;
                }
            }
        }
        else
        {
            toRemove.forEach(i -> list.set(i, null));
            list.removeIf(Objects::isNull);
        }

        return false;
    }

    private boolean matchesId(int index, int id)
    {
        return id < 0 || index == id;
    }

    private ChatHudLine withComponent(ChatHudLine line, Text component)
    {
        return new ChatHudLine(line.creationTick(), component,
                               line.signature(), line.indicator());
    }

    private List<Text> splitText(Text component, int maxWidth)
    {
        if (component == null || maxWidth <= 0)
        {
            return Collections.singletonList(component);
        }

        List<Text> lines = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        for (String word : component.getString().split(" "))
        {
            String candidate = current.length() == 0
                    ? word
                    : current + " " + word;
            if (current.length() > 0
                    && this.client.textRenderer.getWidth(candidate) > maxWidth)
            {
                lines.add(Text.literal(current.toString()));
                current.setLength(0);
                current.append(word);
            }
            else
            {
                current.setLength(0);
                current.append(candidate);
            }
        }

        if (current.length() > 0)
        {
            lines.add(Text.literal(current.toString()));
        }

        return lines.isEmpty() ? Collections.singletonList(component) : lines;
    }

    private int currentTick()
    {
        return this.client.world == null ? 0 : (int) this.client.world.getTime();
    }

    private void registerAnimation(ChatHudLine line)
    {
        Chat chat = CHAT.get();
        if (line == null || chat == null || chat.animationMap.containsKey(line))
        {
            return;
        }

        chat.animationMap.put(line, new TimeAnimation(
                chat.time.getValue(),
                -(this.client.textRenderer.getWidth(line.content().getString())),
                0,
                false,
                AnimationMode.LINEAR));
    }

    private static String orderedTextString(OrderedText text)
    {
        StringBuilder builder = new StringBuilder();
        text.accept((index, style, codePoint) ->
        {
            builder.appendCodePoint(codePoint);
            return true;
        });
        return builder.toString();
    }

    @Inject(method = "isChatFocused", at = @At("HEAD"), cancellable = true)
    public void getChatOpenHook(CallbackInfoReturnable<Boolean> info)
    {
        if (client.currentScreen instanceof CommandGui)
        {
            info.setReturnValue(true);
        }
    }

    @Inject(method = "clear", at = @At("HEAD"), cancellable = true)
    public void clearChatMessagesHook(boolean sent, CallbackInfo info)
    {
        ChatEvent.Clear event = new ChatEvent.Clear(this, sent);
        Bus.EVENT_BUS.post(event);

        if (event.isCancelled())
        {
            info.cancel();
        }
    }

    /**
     * In 1.21.11 the background fill for a chat line lives in the private
     * static helper bound as a LineConsumer, not in the public render method.
     * Mixin passes the redirected receiver and its five arguments first,
     * followed by the captured arguments of method_75802.
     */
    @Redirect(
        method = "method_75802(IILnet/minecraft/client/gui/hud/ChatHud$Backend;" +
                 "IFLnet/minecraft/client/gui/hud/ChatHudLine$Visible;IF)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/hud/ChatHud$Backend;fill(IIIII)V",
            ordinal = 0))
    private static void drawRectHook(ChatHud.Backend backend,
                                     int left,
                                     int top,
                                     int right,
                                     int bottom,
                                     int color,
                                     int start,
                                     int lineHeight,
                                     ChatHud.Backend targetBackend,
                                     int y,
                                     float opacity,
                                     ChatHudLine.Visible visible,
                                     int width,
                                     float scale)
    {
        if (CHAT.isEnabled() && CLEAN.getValue())
        {
            return;
        }

        backend.fill(left,
                     top,
                     right + (CHAT.isEnabled() && TIME_STAMPS.getValue()
                                 ? 40
                                 : 0),
                     bottom,
                     color);
    }

    @Inject(method = "getVisibleLineCount", at = @At("HEAD"), cancellable = true)
    public void getChatHeightHook(CallbackInfoReturnable<Integer> info)
    {
        if (client.currentScreen instanceof CommandGui)
        {
            info.setReturnValue(500);
        }
    }

    /**
     * The modern equivalent of the old printChatMessageWithOptionalDeletion
     * tail: cancelling this event suppresses console logging only, the chat
     * line itself must still be added.
     */
    @Inject(
        method = "logChatMessage(Lnet/minecraft/client/gui/hud/ChatHudLine;)V",
        at = @At("HEAD"),
        cancellable = true)
    public void chatLogHook(CallbackInfo ci)
    {
        ChatEvent.Log event = new ChatEvent.Log(this);
        Bus.EVENT_BUS.post(event);
        if (event.isCancelled())
        {
            ci.cancel();
        }
    }

    @Redirect(
        method = "logChatMessage(Lnet/minecraft/client/gui/hud/ChatHudLine;)V",
        at = @At(value = "INVOKE",
                 target = "Lnet/minecraft/text/Text;getString()Ljava/lang/String;"))
    private String getUnformattedTextHook(Text component)
    {
        return CONSOLE_COLORS.getValue().apply(component);
    }

    /**
     * Every message in 1.21.11, including those from addMessage(Text), flows
     * through this three-argument overload. Posting here avoids double-firing
     * the Send event for legacy callers.
     */
    @Inject(
        method = "addMessage(Lnet/minecraft/text/Text;" +
                 "Lnet/minecraft/network/message/MessageSignatureData;" +
                 "Lnet/minecraft/client/gui/hud/MessageIndicator;)V",
        at = @At("HEAD"),
        cancellable = true)
    public void addMessageHook(Text chatComponent,
                               MessageSignatureData signature,
                               MessageIndicator indicator,
                               CallbackInfo info)
    {
        ChatEvent.Send event = new ChatEvent.Send(this,
                                                  chatComponent,
                                                  0,
                                                  currentTick(),
                                                  false);
        Bus.EVENT_BUS.post(event);

        if (event.isCancelled())
        {
            info.cancel();
        }
    }

    /* The old drawStringWithShadowHook is restored above as renderTextHook:
     * media conversion and time stamps are applied to the Visible content
     * before ChatHud$1 renders it, then the original records are restored.
     * The legacy per-line TimeAnimation x-offset cannot be applied here:
     * OrderedText carries no x coordinate and ChatHud$1 is a separate target
     * that is not registered in earthhack.mixins.json. The animation clock is
     * still advanced; only its horizontal offset is omitted. */
}

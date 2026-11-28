package me.earth.earthhack.impl.modules.player.noinventorydesync;

import me.earth.earthhack.api.event.events.Event;
import me.earth.earthhack.api.module.Module;
import me.earth.earthhack.api.module.util.Category;
import me.earth.earthhack.api.setting.Setting;
import me.earth.earthhack.api.setting.settings.BooleanSetting;
import me.earth.earthhack.api.setting.settings.NumberSetting;
import me.earth.earthhack.impl.event.events.misc.PreSlotClickEvent;
import me.earth.earthhack.impl.event.events.misc.TickEvent;
import me.earth.earthhack.impl.event.events.misc.WindowClickEvent;
import me.earth.earthhack.impl.event.listeners.LambdaListener;
import me.earth.earthhack.impl.event.listeners.PostSendListener;
import me.earth.earthhack.impl.event.listeners.ReceiveListener;
import me.earth.earthhack.impl.event.listeners.SendListener;
import me.earth.earthhack.impl.util.client.SimpleData;
import me.earth.earthhack.impl.util.math.StopWatch;
import me.earth.earthhack.impl.util.thread.Locks;
import me.earth.earthhack.pingbypass.event.S2CCustomPacketEvent;
import me.earth.earthhack.pingbypass.protocol.s2c.S2CConfirmTransaction;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.c2s.play.ClickSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.ButtonClickC2SPacket;
import net.minecraft.network.packet.s2c.play.PlayerActionResponseS2CPacket;
import net.minecraft.network.packet.s2c.play.ScreenHandlerSlotUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.InventoryS2CPacket;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class InventorySync extends Module
{
    // TODO: atomic ids in containers?
    private final Setting<Boolean> alwaysConfirm = register(new BooleanSetting("AlwaysConfirm", false));
    private final Setting<Integer> confirmDelay = register(new NumberSetting<>("ConfirmDelay", 0, 0, 10_000));
    private final Setting<Boolean> discard = register(new BooleanSetting("Discard", false));
    private final Setting<Boolean> accept = register(new BooleanSetting("Accept", false));
    private final Setting<Boolean> cancel = register(new BooleanSetting("Cancel", true));
    private final Setting<Boolean> restore = register(new BooleanSetting("Restore", false));

    private final Map<Integer, Map.Entry<Short, Long>> window2Id = new ConcurrentHashMap<>();
    private final List<PacketTimeStamp<ClientPlayPacketListener>> packets = new LinkedList<>();
    private final Set<ClickTimeStamp> clicked = ConcurrentHashMap.newKeySet();
    private final Set<Short> confirmed = ConcurrentHashMap.newKeySet();
    private final Set<Restore> restores = new HashSet<>();
    private final StopWatch timer = new StopWatch();

    public InventorySync()
    {
        super("InventorySync", Category.Player);
        this.setData(new SimpleData(this, "This module is bad and scheduled for removal!"));

        alwaysConfirm.addObserver(e ->
        {
            window2Id.clear();
            confirmed.clear();
        });
        this.listeners.add(new ReceiveListener<>(ScreenHandlerSlotUpdateS2CPacket.class, e ->
                mc.execute(() -> packets.add(new PacketTimeStamp<>(e.getPacket())))));
        this.listeners.add(new ReceiveListener<>(InventoryS2CPacket.class, e ->
                mc.execute(() -> packets.add(new PacketTimeStamp<>(e.getPacket())))));
        this.listeners.add(new LambdaListener<>(WindowClickEvent.class, e ->
        {
            if (!alwaysConfirm.getValue())
            {
                Map.Entry<Short, Long> id = window2Id.get(e.getWindowId());
                if (id != null)
                {
                    e.setCancelled(true);
                }
            }
        }));
        this.listeners.add(new LambdaListener<>(PreSlotClickEvent.class, e ->
        {
            if (restore.getValue())
            {
                List<ItemStack> stacks = mc.player.currentScreenHandler.getStacks()
                                                                .stream()
                                                                .map(ItemStack::copy)
                                                                .collect(Collectors.toList());
                Restore restore = new Restore(stacks,
                        mc.player.currentScreenHandler.getCursorStack().copy(),
                        mc.player.currentScreenHandler.syncId,
                        e.getId(),
                        packets.size());

                restores.add(restore);
            }
        }));
        this.listeners.add(new PostSendListener<>(ClickSlotC2SPacket.class, p ->
        {
            clicked.add(new ClickTimeStamp(p.getPacket().syncId(), (short) p.getPacket().revision()));
            ClientPlayerEntity playerSP;
            if (alwaysConfirm.getValue() && (playerSP = mc.player) != null)
            {
                ClickSlotC2SPacket packet = p.getPacket();
                confirmed.add((short) packet.revision());
                playerSP.networkHandler.sendPacket(new ButtonClickC2SPacket(
                        packet.syncId(), packet.revision()));
            }
            else
            {
                window2Id.put(p.getPacket().syncId(),
                              new AbstractMap.SimpleEntry<>(
                                  (short) p.getPacket().revision(),
                                  System.currentTimeMillis()));
            }
        }));
        this.listeners.add(new ReceiveListener<>(
            PlayerActionResponseS2CPacket.class, p ->
            onConfirmTransaction(p, true, -1, (short) p.getPacket().sequence())));

        this.listeners.add(new LambdaListener<S2CCustomPacketEvent<S2CConfirmTransaction>>(
            S2CCustomPacketEvent.class, S2CConfirmTransaction.class, p ->
            onConfirmTransaction(p, p.getPacket().wasAccepted(), p.getPacket().getWindowId(), p.getPacket().getActionNumber())));

        this.listeners.add(new SendListener<>(
            ButtonClickC2SPacket.class, p ->
        {
            if (!alwaysConfirm.getValue())
            {
                ButtonClickC2SPacket packet = p.getPacket();
                Map.Entry<Short, Long> id = window2Id.get(packet.syncId());
                if (id != null && id.getKey() == packet.buttonId())
                {
                    window2Id.remove(packet.syncId());
                }
            }
        }));
        this.listeners.add(new LambdaListener<>(TickEvent.class, e ->
        {
            if (timer.passed(1000))
            {
                timer.reset();
                packets.removeIf(p -> System.currentTimeMillis() - p.getTimeStamp() > 10_000);
                restores.removeIf(p -> System.currentTimeMillis() - p.getTimeStamp() > 10_000);
                clicked.removeIf(p -> System.currentTimeMillis() - p.getTimeStamp() > 10_000);
            }

            if (mc.player == null
                    && (!confirmed.isEmpty() || window2Id.isEmpty()))
            {
                reset();
            }
            else if (!alwaysConfirm.getValue())
            {
                int delay = confirmDelay.getValue();
                if (delay != 0)
                {
                    for (Map.Entry<Integer, Map.Entry<Short, Long>> entry : window2Id.entrySet())
                    {
                        if (entry.getValue() != null
                                && System.currentTimeMillis() - entry.getValue().getValue() > delay)
                        {
                            ClientPlayerEntity player = mc.player;
                            if (window2Id.remove(entry.getKey(), entry.getValue())
                                    && !discard.getValue()
                                    && player != null)
                            {
                                player.networkHandler.sendPacket(
                                        new ButtonClickC2SPacket(
                                                entry.getKey(),
                                                entry.getValue().getKey()));
                            }
                        }
                    }
                }
            }
        }));
    }

    @Override
    protected void onEnable()
    {
        reset();
    }

    @Override
    protected void onDisable()
    {
        reset();
    }

    private void onConfirmTransaction(Event event, boolean wasAccepted, int windowId, short actionNumber) {
        if (restore.getValue() && !wasAccepted && clicked.remove(
            new ClickTimeStamp(windowId, actionNumber)))
        {
            mc.execute(() ->
                restores.stream()
                        .filter(r -> r.getId() == actionNumber
                            && r.getWindowId() == windowId)
                        .findFirst()
                        .ifPresent(restore -> Locks.acquire(Locks.WINDOW_CLICK_LOCK, () ->
                        {
                            restore.restore(packets);
                            packets.clear();
                            restores.clear();
                        })));
        }

        if (alwaysConfirm.getValue())
        {
            if (cancel.getValue()
                && confirmed.remove(actionNumber))
            {
                event.setCancelled(true);
            }
        }
        else if (wasAccepted)
        {
            window2Id.remove(windowId);
        }
    }

    public void reset()
    {
        confirmed.clear();
        window2Id.clear();
        packets.clear();
        clicked.clear();
    }

}

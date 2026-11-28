package me.earth.earthhack.impl.modules.movement.phase;

import io.netty.util.internal.ConcurrentSet;
import me.earth.earthhack.api.module.util.Category;
import me.earth.earthhack.api.setting.Setting;
import me.earth.earthhack.api.setting.settings.BooleanSetting;
import me.earth.earthhack.api.setting.settings.EnumSetting;
import me.earth.earthhack.api.setting.settings.NumberSetting;
import me.earth.earthhack.impl.event.events.misc.CollisionEvent;
import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.managers.Managers;
import me.earth.earthhack.impl.modules.movement.phase.mode.PhaseMode;
import me.earth.earthhack.impl.util.helpers.render.BlockESPModule;
import me.earth.earthhack.impl.util.math.StopWatch;
import me.earth.earthhack.impl.util.minecraft.InventoryUtil;
import me.earth.earthhack.impl.util.minecraft.MovementUtil;
import me.earth.earthhack.impl.util.thread.Locks;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.BlockPos;

import java.util.Set;

import static net.minecraft.util.math.MathHelper.floor;

public class Phase extends BlockESPModule implements CollisionEvent.Listener
{
    protected final Setting<PhaseMode> mode   =
        register(new EnumSetting<>("Mode", PhaseMode.Sand));
    /** Pearl aim: 90 aims at the legs/feet instead of head level. */
    protected final Setting<Float> pearlPitch =
        register(new NumberSetting<>("Pearl-Pitch", 90.0f, -90.0f, 90.0f));
    protected final Setting<Boolean> autoClip =
        register(new BooleanSetting("AutoClip", false));
    protected final Setting<Double> blocks    =
        register(new NumberSetting<>("Blocks", 0.003, 0.001, 10.0));
    protected final Setting<Double> distance  =
        register(new NumberSetting<>("Distance", 0.2, 0.0, 10.0));
    protected final Setting<Double> speed    =
        register(new NumberSetting<>("Speed", 4.0, 0.1, 10.0));
    protected final Setting<Double> constSpeed    =
            register(new NumberSetting<>("ConstSpeed", 1.0, 0.1, 10.0));
    protected final Setting<Boolean> constStrafe =
            register(new BooleanSetting("ConstStrafe", false));
    protected final Setting<Boolean> constTeleport =
            register(new BooleanSetting("ConstTeleport", false));
    protected final Setting<Boolean> sneakCheck =
            register(new BooleanSetting("SneakCheck", false));
    protected final Setting<Boolean> cancel =
        register(new BooleanSetting("Cancel", false));
    protected final Setting<Boolean> limit =
        register(new BooleanSetting("Limit", true));
    protected final Setting<Integer> skipTime    =
        register(new NumberSetting<>("Skip-Time", 150, 0, 1000));
    protected final Setting<Boolean> onlyBlock =
        register(new BooleanSetting("OnlyInBlock", false));
    protected final Setting<Boolean> cancelSneak =
            register(new BooleanSetting("CancelSneak", false));
    protected final Setting<Boolean> autoSneak =
        register(new BooleanSetting("AutoSneak", false));
    protected final Setting<Boolean> autoClick =
        register(new BooleanSetting("AutoClick", false));
    protected final Setting<Integer> clickDelay    =
        register(new NumberSetting<>("Click-Delay", 250, 0, 1000));
    protected final Setting<Boolean> requireClick =
        register(new BooleanSetting("RequireClick", false));
    protected final Setting<Boolean> clickBB =
        register(new BooleanSetting("Click-BB", false));
    protected final Setting<Boolean> requireForward =
        register(new BooleanSetting("RequireForward", false));
    protected final Setting<Boolean> forwardBB =
        register(new BooleanSetting("Forward-BB", false));
    protected final Setting<Boolean> smartClick =
        register(new BooleanSetting("SmartClick", false));
    protected final Setting<Boolean> esp =
        register(new BooleanSetting("ESP", false));

    protected final ListenerCollision listenerCollision;
    protected final Set<Packet<?>> packets = new ConcurrentSet<>();
    protected final StopWatch clickTimer = new StopWatch();
    protected final StopWatch timer = new StopWatch();
    protected BlockPos pos;
    protected int delay;
    protected Runnable pearlRunnable;

    public Phase()
    {
        super("Phase", Category.Movement);
        this.listenerCollision = new ListenerCollision(this);
        this.listeners.add(new ListenerMotion(this));
        this.listeners.add(new ListenerSuffocation(this));
        this.listeners.add(new ListenerBlockPush(this));
        this.listeners.add(new ListenerInput(this));
        this.listeners.add(new ListenerUpdate(this));
        this.listeners.add(new ListenerRender(this));
        this.listeners.add(new ListenerMove(this));
        this.listeners.add(new ListenerSneak(this));
        this.listeners.add(new ListenerTick(this));
        this.listeners.add(new ListenerPearl(this));
        this.listeners.addAll(new ListenerCPackets(this).getListeners());

        this.mode.addObserver(event ->
        {
            if (event.getValue() == PhaseMode.Pearl && this.isEnabled())
            {
                this.pearlRunnable = this::throwPearl;
            }
            else
            {
                this.pearlRunnable = null;
            }
        });

        this.unregister(super.color);
        this.unregister(super.outline);
        this.unregister(super.lineWidth);
        this.unregister(super.height);
        super.height.addObserver(e ->
            { e.setValue(1.0f); e.setCancelled(true); });

        this.register(super.color);
        this.register(super.outline);
        this.register(super.lineWidth);

        this.setData(new PhaseData(this));
    }

    @Override
    public String getDisplayInfo()
    {
        return mode.getValue().name();
    }

    @Override
    protected void onEnable()
    {
        delay = 0;
        pearlRunnable = mode.getValue() == PhaseMode.Pearl
                ? this::throwPearl
                : null;
        ClientPlayerEntity player = mc.player;
        if (player != null && autoClip.getValue())
        {
            double yawCos =
                    Math.cos(Math.toRadians(player.getYaw() + 90.0f));
            double yawSin =
                    Math.sin(Math.toRadians(player.getYaw() + 90.0f));
            player.setPos(
                    player.getX() + 1.0 * blocks.getValue() * yawCos
                            + 0.0 * blocks.getValue() * yawSin,
                    player.getY(),
                    player.getZ() + (1.0 * blocks.getValue() * yawSin
                            - 0.0 * blocks.getValue() * yawCos));
        }
    }

    @Override
    protected void onDisable()
    {
        pearlRunnable = null;
        Managers.ROTATION.setBlocking(false);
        if (mc.player != null)
        {
            mc.player.noClip = false;
        }
    }

    /**
     * Throws a pearl straight forward without requiring the player to hold
     * one: the hotbar/offhand pearl is selected briefly, used, and the
     * previous slot is restored immediately afterwards.
     */
    protected void throwPearl()
    {
        if (mc.player == null || mc.world == null)
        {
            return;
        }

        int slot = InventoryUtil.findHotbarItem(Items.ENDER_PEARL);
        if (slot == -1)
        {
            return;
        }

        Locks.acquire(Locks.PLACE_SWITCH_LOCK, () ->
        {
            int lastSlot = mc.player.getInventory().getSelectedSlot();
            InventoryUtil.switchTo(slot);
            mc.interactionManager.interactItem(
                    mc.player, InventoryUtil.getHand(slot));
            InventoryUtil.switchTo(lastSlot);
        });
    }

    @Override
    public void onCollision(CollisionEvent event)
    {
        if (this.isEnabled())
        {
            listenerCollision.invoke(event);
        }
    }

    public boolean isPhasing()
    {
        Box bb = mc.player.getBoundingBox();
        for (int x = floor(bb.minX); x < floor(bb.maxX) + 1; x++)
        {
            for (int y = floor(bb.minY); y < floor(bb.maxY) + 1; y++)
            {
                for (int z = floor(bb.minZ); z < floor(bb.maxZ) + 1; z++)
                {
                    if (mc.world.getBlockState(BlockPos.ofFloored(x, y, z))
                                
                                .blocksMovement())
                    {
                        if (bb.intersects(
                               new Box(x, y, z, x + 1, y + 1, z + 1)))
                        {
                            return true;
                        }
                    }
                }
            }
        }

        return false;
    }

    protected void send(Packet<?> packet)
    {
        packets.add(packet);
        mc.player.networkHandler.sendPacket(packet);
    }

    protected void onPacket(PacketEvent.Send<? extends PlayerMoveC2SPacket> event)
    {
        if (mode.getValue() == PhaseMode.ConstantiamNew
                && !MovementUtil.isMoving()
                && mc.player.getY() == mc.player.lastY)
        {
            event.setCancelled(true);
        }
    }

}

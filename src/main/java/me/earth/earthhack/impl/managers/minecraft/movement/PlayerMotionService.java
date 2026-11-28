package me.earth.earthhack.impl.managers.minecraft.movement;

import me.earth.earthhack.api.cache.SettingCache;
import me.earth.earthhack.api.event.bus.SubscriberImpl;
import me.earth.earthhack.api.setting.Setting;
import me.earth.earthhack.api.setting.settings.BooleanSetting;
import me.earth.earthhack.api.util.interfaces.Globals;
import me.earth.earthhack.impl.core.ducks.entity.IEntity;
import me.earth.earthhack.impl.core.ducks.entity.IEntityPlayer;
import me.earth.earthhack.impl.core.ducks.network.ISPacketEntityTeleport;
import me.earth.earthhack.impl.event.events.misc.TickEvent;
import me.earth.earthhack.impl.event.listeners.LambdaListener;
import me.earth.earthhack.impl.event.listeners.ReceiveListener;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.client.management.Management;
import me.earth.earthhack.impl.modules.render.nametags.IEntityNoNametag;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.s2c.play.EntityPositionS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityS2CPacket;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.util.function.Consumer;

/**
 * Calculates velocity for players.
 */
public class PlayerMotionService extends SubscriberImpl implements Globals {
    private static final SettingCache
        <Boolean, BooleanSetting, Management> ACTIVE =
        Caches.getSetting(Management.class, BooleanSetting.class, "MotionService", true);
    private static final SettingCache
        <Double, Setting<Double>, Management> UPDATES =
        Caches.getSetting(Management.class, Setting.class, "EntityTracker-Updates", 2.0);

    public PlayerMotionService() {
        this.listeners.add(new LambdaListener<>(TickEvent.class, e -> {
            if (e.isSafe()) {
                for (PlayerEntity player : mc.world.getPlayers()) {
                    if (!(player instanceof IEntityNoNametag) && !(player instanceof ClientPlayerEntity)) {
                        int ticks = ((IEntityPlayer) player).getTicksWithoutMotionUpdate();
                        if (ticks > UPDATES.getValue() + 1) {
                            player.setVelocity(0.0, 0.0, 0.0);
                        } else {
                            ((IEntityPlayer) player).setTicksWithoutMotionUpdate(ticks + 1);
                        }
                    }
                }
            }
        }));
        this.listeners.add(new ReceiveListener<>(EntityS2CPacket.MoveRelative.class, Integer.MAX_VALUE, e ->
            addPlayerCallback(e.getPacket(), entity -> {
                if (e.getPacket().getDeltaX() == 0 && e.getPacket().getDeltaY() == 0
                        && e.getPacket().getDeltaZ() == 0) {
                    return;
                }

                ((IEntityPlayer) entity).setTicksWithoutMotionUpdate(0);
                // we divide by 4096 instead of 8192 because the entity tracker only updates every 2 ticks
                entity.setVelocity(e.getPacket().getDeltaX() / (4092.0 * UPDATES.getValue()),
                                   e.getPacket().getDeltaY() / (4092.0 * UPDATES.getValue()),
                                   e.getPacket().getDeltaZ() / (4092.0 * UPDATES.getValue()));
            })
        ));
        this.listeners.add(new ReceiveListener<>(EntityS2CPacket.RotateAndMoveRelative.class, Integer.MAX_VALUE, e ->
            addPlayerCallback(e.getPacket(), entity -> {
                if (e.getPacket().getDeltaX() == 0 && e.getPacket().getDeltaY() == 0
                        && e.getPacket().getDeltaZ() == 0) {
                    return;
                }

                ((IEntityPlayer) entity).setTicksWithoutMotionUpdate(0);
                // we divide by 4096 instead of 8192 because the entity tracker only updates every 2 ticks
                entity.setVelocity(e.getPacket().getDeltaX() / (4092.0 * UPDATES.getValue()),
                                   e.getPacket().getDeltaY() / (4092.0 * UPDATES.getValue()),
                                   e.getPacket().getDeltaZ() / (4092.0 * UPDATES.getValue()));
            })
        ));
        this.listeners.add(new ReceiveListener<>(EntityS2CPacket.Rotate.class, Integer.MAX_VALUE, e ->
            addPlayerCallback(e.getPacket(), entity -> {
                ((IEntityPlayer) entity).setTicksWithoutMotionUpdate(0);
                entity.setVelocity(0.0, 0.0, 0.0);
            })
        ));
        this.listeners.add(new ReceiveListener<>(EntityS2CPacket.class, Integer.MAX_VALUE, e ->
            addPlayerCallback(e.getPacket(), entity -> {
                ((IEntityPlayer) entity).setTicksWithoutMotionUpdate(0);
                entity.setVelocity(0.0, 0.0, 0.0);
            })
        ));
        this.listeners.add(new ReceiveListener<>(EntityPositionS2CPacket.class, Integer.MIN_VALUE, e -> {
            if (ACTIVE.getValue()) {
                Vec3d position = e.getPacket().change().position();
                double x = position.x;
                double y = position.y;
                double z = position.z;
                mc.execute(() -> {
                    if (mc.world != null) {
                        Entity entity = mc.world.getEntityById(e.getPacket().entityId());
                        if (entity instanceof PlayerEntity && !(entity instanceof ClientPlayerEntity)) {
                            ISPacketEntityTeleport packet =
                                (ISPacketEntityTeleport) (Object) e.getPacket();
                            long serverPosX = packet.hasBeenSetByPackets()
                                ? ((IEntity) entity).getOldServerPosX()
                                : MathHelper.lfloor(entity.getX() * 4096.0);
                            long serverPosY = packet.hasBeenSetByPackets()
                                ? ((IEntity) entity).getOldServerPosY()
                                : MathHelper.lfloor(entity.getY() * 4096.0);
                            long serverPosZ = packet.hasBeenSetByPackets()
                                ? ((IEntity) entity).getOldServerPosZ()
                                : MathHelper.lfloor(entity.getZ() * 4096.0);

                            ((IEntityPlayer) entity).setTicksWithoutMotionUpdate(0);
                            // we divide by 4096 instead of 8192 because the entity tracker only updates every 2 ticks
                            entity.setVelocity(
                                (MathHelper.lfloor(x * 4096.0) - serverPosX) / (4092.0 * UPDATES.getValue()),
                                (MathHelper.lfloor(y * 4096.0) - serverPosY) / (4092.0 * UPDATES.getValue()),
                                (MathHelper.lfloor(z * 4096.0) - serverPosZ) / (4092.0 * UPDATES.getValue()));
                        }
                    }
                });
            }
        }));
    }

    private void addPlayerCallback(EntityS2CPacket packet, Consumer<Entity> action) {
        if (ACTIVE.getValue()) {
            mc.execute(() -> {
                if (mc.world != null) {
                    Entity entity = packet.getEntity(mc.world);
                    if (entity instanceof PlayerEntity
                        && !(entity instanceof IEntityNoNametag)
                        && !(entity instanceof ClientPlayerEntity)) {
                        action.accept(entity);
                    }
                }
            });
        }
    }

}

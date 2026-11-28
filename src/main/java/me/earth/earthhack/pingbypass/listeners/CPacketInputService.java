package me.earth.earthhack.pingbypass.listeners;

import me.earth.earthhack.api.event.bus.SubscriberImpl;
import me.earth.earthhack.api.event.events.Stage;
import me.earth.earthhack.api.util.interfaces.Globals;
import me.earth.earthhack.impl.event.events.network.MotionUpdateEvent;
import me.earth.earthhack.impl.event.listeners.LambdaListener;
import me.earth.earthhack.impl.modules.client.pingbypass.PingBypassModule;
import me.earth.earthhack.pingbypass.protocol.c2s.C2SRiddenEntityPosition;
import me.earth.earthhack.pingbypass.util.PbPacketUtil;
import net.minecraft.entity.Entity;
import net.minecraft.network.packet.c2s.play.PlayerInputC2SPacket;

public class CPacketInputService extends SubscriberImpl implements Globals {
    private float strafeSpeed;
    private float forwardSpeed;
    private boolean jumping;
    private boolean sneaking;

    public CPacketInputService() {
        // these listeners are only used on the client
        this.listeners.add(new LambdaListener<>(
            MotionUpdateEvent.Riding.class, Integer.MIN_VALUE, e -> {
            if (e.getStage() == Stage.PRE
                && PingBypassModule.CACHE.isEnabled()
                && !PingBypassModule.CACHE.get().isOld()) {
                mc.player.networkHandler.sendPacket(PbPacketUtil.toInputPacket(
                    e.getMoveStrafing(), e.getMoveForward(),
                    e.getJump(), e.getSneak()));
                Entity entity = mc.player.getRootVehicle();
                if (entity != mc.player && entity.canSprintAsVehicle()) {
                    mc.player.networkHandler.sendPacket(new C2SRiddenEntityPosition(
                        entity.getId(), entity.getX(), entity.getY(), entity.getZ()));
                }
            }
        }));
    }

    public void onInput(PlayerInputC2SPacket cPacketInput) {
        this.strafeSpeed = cPacketInput.input().right()
            ? 1.0F : cPacketInput.input().left() ? -1.0F : 0.0F;
        this.forwardSpeed = cPacketInput.input().forward()
            ? 1.0F : cPacketInput.input().backward() ? -1.0F : 0.0F;
        this.jumping = cPacketInput.input().jump();
        this.sneaking = cPacketInput.input().sneak();
    }

    public float getStrafeSpeed() {
        return strafeSpeed;
    }

    public float getForwardSpeed() {
        return forwardSpeed;
    }

    public boolean isJumping() {
        return jumping;
    }

    public boolean isSneaking() {
        return sneaking;
    }

}

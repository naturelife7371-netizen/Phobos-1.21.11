package me.earth.earthhack.impl.modules.movement.reversestep;

import me.earth.earthhack.impl.managers.Managers;

import me.earth.earthhack.api.cache.ModuleCache;
import me.earth.earthhack.api.cache.SettingCache;
import me.earth.earthhack.api.event.events.Stage;
import me.earth.earthhack.api.setting.Setting;
import me.earth.earthhack.api.setting.settings.EnumSetting;
import me.earth.earthhack.impl.event.events.network.MotionUpdateEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.movement.blocklag.BlockLag;
import me.earth.earthhack.impl.modules.movement.longjump.LongJump;
import me.earth.earthhack.impl.modules.movement.packetfly.PacketFly;
import me.earth.earthhack.impl.modules.movement.speed.Speed;
import me.earth.earthhack.impl.modules.movement.speed.SpeedMode;
import me.earth.earthhack.impl.util.math.position.PositionUtil;
import net.minecraft.block.Block;
import net.minecraft.entity.projectile.thrown.EnderPearlEntity;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;

import java.util.List;
import java.util.stream.Collectors;

final class ListenerMotion extends ModuleListener<ReverseStep, MotionUpdateEvent> {
    private static final ModuleCache<PacketFly> PACKET_FLY =
            Caches.getModule(PacketFly.class);
    private static final ModuleCache<BlockLag> BLOCK_LAG =
            Caches.getModule(BlockLag.class);
    private static final ModuleCache<Speed> SPEED =
            Caches.getModule(Speed.class);
    private static final ModuleCache<LongJump> LONGJUMP =
            Caches.getModule(LongJump.class);
    private static final SettingCache<SpeedMode, EnumSetting<SpeedMode>, Speed>
            SPEED_MODE = Caches.getSetting(
                    Speed.class, Setting.class, "Mode", SpeedMode.Instant);

    private boolean reset = false;

    public ListenerMotion(ReverseStep module) {
        super(module, MotionUpdateEvent.class);
    }

    @Override
    public void invoke(MotionUpdateEvent event) {
        if (event.getStage() == Stage.POST) {
            if (PositionUtil.inLiquid(true)
                    || PositionUtil.inLiquid(false)
                    || PACKET_FLY.isEnabled()
                    || BLOCK_LAG.isEnabled()
                    || LONGJUMP.isEnabled()
                    || SPEED.isEnabled()
                        && SPEED_MODE.getValue() != SpeedMode.Instant) {
                reset = true;
                return;
            }
            final List<EnderPearlEntity> pearls = Managers.ENTITIES.getEntities().stream()
                    .filter(EnderPearlEntity.class::isInstance)
                    .map(EnderPearlEntity.class::cast)
                    .collect(Collectors.toList());
            if (!pearls.isEmpty()) {
                module.waitForOnGround = true;
            }
            if (!mc.player.isOnGround()) {
                if (mc.options.jumpKey.isPressed()) {
                    module.jumped = true;
                }
            } else {
                module.jumped = false;
                reset = false;
                module.waitForOnGround = false;
            }

            if (!module.jumped
                    && mc.player.fallDistance < 0.5
                    && mc.player.getY() - module.getNearestBlockBelow() > 0.625
                    && mc.player.getY() - module.getNearestBlockBelow() <= module.distance.getValue()
                    && !reset
                    && !module.waitForOnGround) {
                if (!mc.player.isOnGround()) {
                    module.packets++;
                }

                if (!mc.player.isOnGround() && mc.player.getVelocity().y < 0
                        && !(mc.player.isHoldingOntoLadder()
                        || mc.player.isInsideWall())
                        && (!module.strictLiquid.getValue() || (!mc.player.isInLava() && !mc.player.isTouchingWater()))
                        && !mc.options.jumpKey.isPressed()
                        && module.packets > 0) {

                    mc.player.setVelocity(mc.player.getVelocity().x, -module.speed.getValue(), mc.player.getVelocity().z);
                    module.packets = 0;
                }
            }
        }
    }

    private boolean isLiquid(BlockPos position) {
        Block block = mc.world.getBlockState(position).getBlock();
        return block == Blocks.LAVA || block == Blocks.LAVA || block == Blocks.WATER || block == Blocks.WATER;
    }

}

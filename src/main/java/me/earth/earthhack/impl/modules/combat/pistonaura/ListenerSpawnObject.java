package me.earth.earthhack.impl.modules.combat.pistonaura;

import me.earth.earthhack.impl.core.ducks.network.ICPacketUseEntity;
import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.managers.Managers;
import me.earth.earthhack.impl.modules.combat.pistonaura.util.PistonStage;
import me.earth.earthhack.impl.util.helpers.blocks.modes.Rotate;
import me.earth.earthhack.impl.util.math.rotation.RotationUtil;
import me.earth.earthhack.impl.util.network.PacketUtil;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.s2c.play.EntitySpawnS2CPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;

final class ListenerSpawnObject extends
            ModuleListener<PistonAura, PacketEvent.Receive<EntitySpawnS2CPacket>>
{
    public ListenerSpawnObject(PistonAura module)
    {
        super(module, PacketEvent.Receive.class, EntitySpawnS2CPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Receive<EntitySpawnS2CPacket> event)
    {
        if (module.stage == PistonStage.BREAK
                && module.current != null
                && module.breakTimer.passed(module.breakDelay.getValue())
                && Managers.SWITCH.getLastSwitch() > module.coolDown.getValue())
        {
            EntitySpawnS2CPacket packet = event.getPacket();
            if (packet.getEntityType() == net.minecraft.entity.EntityType.END_CRYSTAL)
            {
                BlockPos pos = BlockPos.ofFloored(packet.getX(),
                                            packet.getY(),
                                            packet.getZ());
                try
                {
                    if (module.current.getCrystalPos().equals(pos.down())
                            || module.current.getStartPos().equals(pos.down())
                            && (module.rotate.getValue() == Rotate.None
                                || RotationUtil.isLegit(pos))
                                || RotationUtil.isLegit(pos.up()))
                    {
                        module.entityId = packet.getEntityId();
                        if (!module.instant.getValue()
                                || !module.explode.getValue())
                        {
                            return;
                        }

                        // Receive is posted before the vanilla handler adds the
                        // crystal to the world, so attack the packet id directly
                        // like the original did. Look at its spawn position.
                        PacketUtil.doRotation(new Vec3d(
                                packet.getX(), packet.getY(), packet.getZ()));
                        mc.player.networkHandler.sendPacket(
                            PacketUtil.attackPacket(packet.getEntityId()));
                        mc.player.networkHandler.sendPacket(
                                new HandSwingC2SPacket(Hand.MAIN_HAND));

                        module.breakTimer.reset();
                    }
                }
                catch (Exception ignored)
                {
                    /* module.current could've been set to null */
                }
            }
        }
    }

}

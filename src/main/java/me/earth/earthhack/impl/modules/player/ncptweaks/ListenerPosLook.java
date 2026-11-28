package me.earth.earthhack.impl.modules.player.ncptweaks;

import me.earth.earthhack.impl.core.ducks.entity.living.IEntityFireworkRocket;
import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import net.minecraft.entity.projectile.FireworkRocketEntity;
import net.minecraft.item.Items;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;

final class ListenerPosLook extends ModuleListener<NCPTweaks, PacketEvent.Receive<PlayerPositionLookS2CPacket>> {
    public ListenerPosLook(NCPTweaks module) {
        super(module, PacketEvent.Receive.class, PlayerPositionLookS2CPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Receive<PlayerPositionLookS2CPacket> event) {
        if (!module.elytraFix.getValue()) {
            return;
        }

        mc.execute(() -> {
            if (mc.player == null || mc.world == null) {
                return;
            }
            ItemStack stack = mc.player.getEquippedStack(EquipmentSlot.CHEST);

            if (stack.getItem() == Items.ELYTRA && stack.getDamage() < stack.getMaxDamage() && mc.player.getPose() == net.minecraft.entity.EntityPose.GLIDING) {
                for (net.minecraft.entity.Entity entity : mc.world.getEntities())
                {
                    if (entity instanceof FireworkRocketEntity
                            && ((IEntityFireworkRocket) entity).getBoostedEntity() == mc.player)
                    {
                        entity.remove(net.minecraft.entity.Entity.RemovalReason.DISCARDED);
                    }
                }
            }
        });
    }

}

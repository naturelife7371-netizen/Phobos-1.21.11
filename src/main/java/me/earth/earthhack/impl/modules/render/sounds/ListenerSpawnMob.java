package me.earth.earthhack.impl.modules.render.sounds;

import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.network.packet.s2c.play.EntitySpawnS2CPacket;
import net.minecraft.util.math.BlockPos;

final class ListenerSpawnMob extends
        ModuleListener<Sounds, PacketEvent.Receive<EntitySpawnS2CPacket>>
{
    public ListenerSpawnMob(Sounds module)
    {
        super(module, PacketEvent.Receive.class, EntitySpawnS2CPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Receive<EntitySpawnS2CPacket> event)
    {
        Entity player = mc.player;
        if (player != null && module.slimes.getValue())
        {
            EntitySpawnS2CPacket p = event.getPacket();
            if (p.getEntityType() == EntityType.SLIME
                    && p.getY() <= 40
                    && !mc.world.getRegistryManager().getOrThrow(RegistryKeys.BIOME).getId(
                                mc.world.getBiome(player.getBlockPos()).value())
                                .getPath().toLowerCase().contains("swamp"))
            {
                BlockPos pos = BlockPos.ofFloored(p.getX(), p.getY(), p.getZ());
                module.log("Slime: " + (pos.getX() >> 4) + "-ChunkX, "
                                     + (pos.getZ() >> 4) + "-ChunkZ.");
            }
        }
    }

}

package me.earth.earthhack.impl.core.mixins.network.server;

import net.minecraft.network.packet.s2c.play.BlockUpdateS2CPacket;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * The old multi-block-change packet became the single-block
 * {@link BlockUpdateS2CPacket}. {@code chunkPos} is derived from its
 * {@code pos} component because it is no longer stored directly.
 */
@Mixin(BlockUpdateS2CPacket.class)
public abstract class ISPacketMultiBlockChange
{
    @Accessor("pos")
    public abstract BlockPos accessPos();

    public ChunkPos getChunkPos()
    {
        BlockPos pos = accessPos();
        return new ChunkPos(pos.getX() >> 4, pos.getZ() >> 4);
    }
}

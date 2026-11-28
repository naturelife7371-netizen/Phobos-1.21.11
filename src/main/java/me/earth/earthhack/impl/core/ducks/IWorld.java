package me.earth.earthhack.impl.core.ducks;

/**
 * Duck interface for {@link net.minecraft.world.World}.
 *
 * <p>The legacy {@code isChunkLoaded(int, int, boolean)} method was removed:
 * no such method exists in 1.21.11 (only
 * {@code WorldAccess.isChunkLoaded(int, int)}), and no code called the duck
 * method. Call sites use {@code mc.world.isChunkLoaded(...)} directly.</p>
 */
public interface IWorld
{
}

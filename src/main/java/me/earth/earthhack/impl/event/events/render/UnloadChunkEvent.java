package me.earth.earthhack.impl.event.events.render;

import net.minecraft.world.chunk.WorldChunk;

public class UnloadChunkEvent
{
    private final WorldChunk chunk;

    public UnloadChunkEvent(WorldChunk chunk)
    {
        this.chunk = chunk;
    }

    public WorldChunk getChunk()
    {
        return chunk;
    }

}

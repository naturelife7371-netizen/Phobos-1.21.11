package me.earth.earthhack.impl.core.mixins.util;

import me.earth.earthhack.impl.core.ducks.util.IChunkProviderClient;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import me.earth.earthhack.api.event.bus.instance.Bus;
import me.earth.earthhack.impl.event.events.render.UnloadChunkEvent;
import net.minecraft.client.world.ClientChunkManager;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.world.chunk.WorldChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicReferenceArray;

@Mixin(ClientChunkManager.class)
public abstract class MixinChunkProviderClient implements IChunkProviderClient
{
    /**
     * 1.21.11 stores client chunks in an AtomicReferenceArray inside the
     * package-private ClientChunkMap instead of a Long2ObjectMap. Build the
     * legacy view from that array so existing callers keep working.
     */
    @Override
    @SuppressWarnings("unchecked")
    public Long2ObjectMap<Chunk> getLoadedChunks()
    {
        Long2ObjectMap<Chunk> chunks = new Long2ObjectOpenHashMap<>();
        try
        {
            Field mapField = ClientChunkManager.class.getDeclaredField("chunks");
            mapField.setAccessible(true);
            Object map = mapField.get(this);
            Field arrayField = map.getClass().getDeclaredField("chunks");
            arrayField.setAccessible(true);
            AtomicReferenceArray<WorldChunk> array =
                (AtomicReferenceArray<WorldChunk>) arrayField.get(map);

            for (int i = 0; i < array.length(); i++)
            {
                WorldChunk chunk = array.get(i);
                if (chunk != null)
                {
                    ChunkPos pos = chunk.getPos();
                    chunks.put(ChunkPos.toLong(pos.x, pos.z), chunk);
                }
            }
        }
        catch (ReflectiveOperationException ignored)
        {
            // Vanilla layout changed: callers simply see an empty view.
        }

        return chunks;
    }

    /** Legacy Long2ObjectMap.remove redirect -> chunk unload. */
    @Inject(
        method = "unload(Lnet/minecraft/util/math/ChunkPos;)V",
        at = @At("HEAD"))
    private void removeHook(ChunkPos pos, CallbackInfo info)
    {
        WorldChunk chunk = ((ClientChunkManager) (Object) this)
            .getChunk(pos.x, pos.z, ChunkStatus.FULL, false);
        if (chunk != null)
        {
            Bus.EVENT_BUS.post(new UnloadChunkEvent(chunk));
        }
    }

}

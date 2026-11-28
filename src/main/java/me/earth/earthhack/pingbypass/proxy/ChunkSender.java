package me.earth.earthhack.pingbypass.proxy;

import me.earth.earthhack.impl.core.ducks.util.IChunkProviderClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.packet.s2c.play.ChunkDataS2CPacket;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.WorldChunk;

import java.util.BitSet;

public class ChunkSender {
    public static void sendChunks(World world, ClientConnection manager) {
        if (world instanceof ClientWorld clientWorld
            && clientWorld.getChunkManager() instanceof IChunkProviderClient provider) {
            for (Chunk chunk : provider.getLoadedChunks().values()) {
                if (chunk instanceof WorldChunk worldChunk) {
                    BitSet sections = new BitSet();
                    sections.set(0, 65535);
                    manager.send(new ChunkDataS2CPacket(
                        worldChunk, world.getLightingProvider(), sections, sections));
                }
            }
        }
    }

}

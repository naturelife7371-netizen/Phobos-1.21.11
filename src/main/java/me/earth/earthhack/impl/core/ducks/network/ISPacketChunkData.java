package me.earth.earthhack.impl.core.ducks.network;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.s2c.play.ChunkDataS2CPacket;

import java.util.List;

public interface ISPacketChunkData {
    ChunkDataS2CPacket copy();

    int getChunkX();

    void setChunkX(int chunkX);

    int getChunkZ();

    void setChunkZ(int chunkZ);

    int getAvailableSections();

    void setAvailableSections(int availableSections);

    byte[] getBuffer();

    void setBuffer(byte[] buffer);

    List<NbtCompound> getTileEntityTags();

    void setTileEntityTags(List<NbtCompound> tileEntityTags);

    boolean isFullChunk();

    void setFullChunk(boolean fullChunk);

}

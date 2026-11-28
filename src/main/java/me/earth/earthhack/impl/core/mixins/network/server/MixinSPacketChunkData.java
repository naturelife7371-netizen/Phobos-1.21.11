package me.earth.earthhack.impl.core.mixins.network.server;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import me.earth.earthhack.impl.core.ducks.network.ISPacketChunkData;
import net.minecraft.client.MinecraftClient;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.packet.s2c.play.ChunkData;
import net.minecraft.network.packet.s2c.play.ChunkDataS2CPacket;
import net.minecraft.registry.DynamicRegistryManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.util.ArrayList;
import java.util.List;

@Mixin(ChunkDataS2CPacket.class)
public abstract class MixinSPacketChunkData implements ISPacketChunkData
{
    @Shadow
    private int chunkX;

    @Shadow
    private int chunkZ;

    @Shadow
    private ChunkData chunkData;

    /**
     * 1.21.11 no longer exposes the mutable legacy fields. A deep copy is
     * therefore made through the packet codec, which is also the only way to
     * clone the registry-aware block-entity data correctly.
     */
    @Override
    public ChunkDataS2CPacket copy()
    {
        DynamicRegistryManager registries = registryManager();
        ByteBuf encoded = Unpooled.buffer();
        try
        {
            ChunkDataS2CPacket.CODEC.encode(
                new RegistryByteBuf(encoded, registries),
                (ChunkDataS2CPacket) (Object) this);

            ByteBuf decoded = encoded.copy();
            try
            {
                return ChunkDataS2CPacket.CODEC.decode(
                    new RegistryByteBuf(decoded, registries));
            }
            finally
            {
                decoded.release();
            }
        }
        finally
        {
            encoded.release();
        }
    }

    private static DynamicRegistryManager registryManager()
    {
        MinecraftClient client = MinecraftClient.getInstance();
        return client.world == null
                ? DynamicRegistryManager.EMPTY
                : client.world.getRegistryManager();
    }

    @Override
    public int getChunkX()
    {
        return chunkX;
    }

    @Override
    public void setChunkX(int chunkX)
    {
        throw unsupported("chunkX");
    }

    @Override
    public int getChunkZ()
    {
        return chunkZ;
    }

    @Override
    public void setChunkZ(int chunkZ)
    {
        throw unsupported("chunkZ");
    }

    /**
     * The old section bitmask was folded into ChunkData's section payload.
     * Return its byte length as the closest available section information.
     */
    @Override
    public int getAvailableSections()
    {
        return getBuffer().length;
    }

    @Override
    public void setAvailableSections(int availableSections)
    {
        throw unsupported("availableSections");
    }

    @Override
    public byte[] getBuffer()
    {
        PacketByteBuf sections = chunkData.getSectionsDataBuf();
        byte[] copy = new byte[sections.readableBytes()];
        sections.readBytes(copy);
        return copy;
    }

    @Override
    public void setBuffer(byte[] buffer)
    {
        throw unsupported("buffer");
    }

    @Override
    public List<NbtCompound> getTileEntityTags()
    {
        List<NbtCompound> tags = new ArrayList<>();
        chunkData.getBlockEntities(0, 0)
                 .accept((pos, type, nbt) -> tags.add(nbt.copy()));
        return tags;
    }

    @Override
    public void setTileEntityTags(List<NbtCompound> tileEntityTags)
    {
        throw unsupported("tileEntityTags");
    }

    /** ChunkDataS2CPacket always carries the complete section array now. */
    @Override
    public boolean isFullChunk()
    {
        return true;
    }

    @Override
    public void setFullChunk(boolean fullChunk)
    {
        throw unsupported("fullChunk");
    }

    private static UnsupportedOperationException unsupported(String field)
    {
        return new UnsupportedOperationException(
            "ChunkDataS2CPacket." + field
                + " is immutable/absent in 1.21.11; use the packet codec");
    }
}

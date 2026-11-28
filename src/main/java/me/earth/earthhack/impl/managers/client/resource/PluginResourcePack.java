package me.earth.earthhack.impl.managers.client.resource;

import net.minecraft.resource.InputSupplier;
import net.minecraft.resource.ResourcePack;
import net.minecraft.resource.ResourcePackInfo;
import net.minecraft.resource.ResourcePackSource;
import net.minecraft.resource.ResourceType;
import net.minecraft.resource.metadata.ResourceMetadataSerializer;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.Optional;
import java.util.Set;

/**
 * Minimal {@link ResourcePack} backing the streams supplied by plugins.
 * The pack exposes only the one resource it was created for; enumeration is
 * intentionally empty because plugin resources are registered explicitly.
 */
public class PluginResourcePack implements ResourcePack
{
    private final String name;
    private final Identifier location;
    private final InputSupplier<InputStream> stream;

    public PluginResourcePack(String name,
                              Identifier location,
                              InputStream stream)
    {
        this(name, location, () -> stream);
    }

    public PluginResourcePack(String name,
                              Identifier location,
                              InputSupplier<InputStream> stream)
    {
        this.name = name;
        this.location = location;
        this.stream = stream;
    }

    @Override
    public InputSupplier<InputStream> openRoot(String... path)
    {
        if (path == null || path.length == 0)
        {
            return stream;
        }

        Identifier root = Identifier.tryParse(String.join("/", path));
        return root != null && root.equals(location) ? stream : null;
    }

    @Override
    public InputSupplier<InputStream> open(ResourceType type,
                                           Identifier identifier)
    {
        return type == ResourceType.CLIENT_RESOURCES && location.equals(identifier)
                ? stream
                : null;
    }

    @Override
    public void findResources(ResourceType type,
                              String prefix,
                              String remainder,
                              ResultConsumer consumer)
    {
        // Plugin resources are registered explicitly; they have no pack listing.
    }

    @Override
    public Set<String> getNamespaces(ResourceType type)
    {
        return type == ResourceType.CLIENT_RESOURCES
                ? Collections.singleton(location.getNamespace())
                : Collections.emptySet();
    }

    @Override
    public <T> T parseMetadata(ResourceMetadataSerializer<T> serializer)
            throws IOException
    {
        return null;
    }

    @Override
    public ResourcePackInfo getInfo()
    {
        return new ResourcePackInfo(name,
                                    Text.literal(name),
                                    ResourcePackSource.NONE,
                                    Optional.empty());
    }

    @Override
    public void close()
    {
        // The supplied stream is owned by the Resource reading it.
    }
}

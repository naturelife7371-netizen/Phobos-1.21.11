package me.earth.earthhack.impl.managers.client.resource;

import net.minecraft.resource.Resource;
import net.minecraft.resource.metadata.ResourceMetadataMap;
import net.minecraft.util.Identifier;

import java.io.InputStream;
import java.util.Objects;

public class PluginResourceSupplier implements ResourceSupplier
{
    private final Identifier location;
    private final String resourcePack;
    private final ResourceMetadataMap metadata;
    private final ClassLoader classLoader;

    public PluginResourceSupplier(Identifier location,
                                  ResourceMetadataMap metadata,
                                  ClassLoader classLoader)
    {
        this(location, "earthhack", metadata, classLoader);
    }

    public PluginResourceSupplier(PluginResourceLocation location,
                                  ResourceMetadataMap metadata,
                                  ClassLoader classLoader)
    {
        this(location.toIdentifier(),
             location.getResourcePack(),
             metadata,
             classLoader);
    }

    private PluginResourceSupplier(Identifier location,
                                   String resourcePack,
                                   ResourceMetadataMap metadata,
                                   ClassLoader classLoader)
    {
        this.location = Objects.requireNonNull(location);
        this.resourcePack = resourcePack == null ? "earthhack" : resourcePack;
        this.metadata = Objects.requireNonNull(metadata);
        this.classLoader = Objects.requireNonNull(classLoader);
    }

    @Override
    public Resource get() throws ResourceException
    {
        String target = String.format("%s/%s/%s",
                                      "assets",
                                      location.getNamespace(),
                                      location.getPath());
        try
        {
            InputStream stream = classLoader.getResourceAsStream(target);
            if (stream == null)
            {
                throw new ResourceException(
                    "PluginResource: " + location + " had no InputStream!");
            }

            return new PluginResource(resourcePack,
                                      location,
                                      stream,
                                      stream,
                                      metadata);
        }
        catch (ResourceException e)
        {
            throw e;
        }
        catch (Exception e)
        {
            throw new ResourceException(e);
        }
    }
}

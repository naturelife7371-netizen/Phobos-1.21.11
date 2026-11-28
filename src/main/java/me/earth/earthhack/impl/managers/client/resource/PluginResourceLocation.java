package me.earth.earthhack.impl.managers.client.resource;

import net.minecraft.resource.Resource;
import net.minecraft.resource.metadata.ResourceMetadataMap;
import net.minecraft.util.Identifier;

import java.io.InputStream;

@SuppressWarnings("unused")
public class PluginResourceLocation
{
    private final Identifier identifier;
    private final String resourcePack;

    protected PluginResourceLocation(int unused,
                                     String resourcePack,
                                     String...resourceName)
    {
        this(resourceName == null || resourceName.length == 0
                ? "minecraft:missingno"
                : resourceName[0], resourcePack);
    }

    public PluginResourceLocation(String resourceName, String resourcePack)
    {
        this.identifier = Identifier.of(resourceName);
        this.resourcePack = resourcePack;
    }

    public PluginResourceLocation(String namespaceIn,
                                  String pathIn,
                                  String resourcePack)
    {
        this.identifier = Identifier.of(namespaceIn, pathIn);
        this.resourcePack = resourcePack;
    }

    public String getNamespace()
    {
        return identifier.getNamespace();
    }

    public String getPath()
    {
        return identifier.getPath();
    }

    public Identifier toIdentifier()
    {
        return identifier;
    }

    public String getResourcePack()
    {
        return resourcePack;
    }

    public Resource toResource(String resourcePackNameIn,
                               Identifier srResourceLocationIn,
                               InputStream resourceInputStreamIn,
                               InputStream mcmetaInputStreamIn,
                               ResourceMetadataMap srMetadataSerializerIn)
    {
        return new PluginResource(resourcePackNameIn,
                                  srResourceLocationIn,
                                  resourceInputStreamIn,
                                  mcmetaInputStreamIn,
                                  srMetadataSerializerIn);
    }

    @Override
    public String toString()
    {
        return identifier.toString();
    }
}

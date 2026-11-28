package me.earth.earthhack.impl.managers.client.resource;

import net.minecraft.resource.Resource;
import net.minecraft.resource.metadata.ResourceMetadataMap;
import net.minecraft.util.Identifier;

import java.io.InputStream;

public class PluginResource extends Resource
{
    public PluginResource(String resourcePackNameIn,
                          Identifier srResourceLocationIn,
                          InputStream resourceInputStreamIn,
                          InputStream mcmetaInputStreamIn,
                          ResourceMetadataMap srMetadataSerializerIn)
    {
        super(new PluginResourcePack(resourcePackNameIn,
                                     srResourceLocationIn,
                                     resourceInputStreamIn),
              () -> resourceInputStreamIn);
    }
}

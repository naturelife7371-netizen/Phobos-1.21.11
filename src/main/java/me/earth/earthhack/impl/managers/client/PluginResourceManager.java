package me.earth.earthhack.impl.managers.client;

import me.earth.earthhack.api.util.interfaces.Globals;
import me.earth.earthhack.impl.Earthhack;
import me.earth.earthhack.impl.managers.client.resource.PluginResourceLocation;
import me.earth.earthhack.impl.managers.client.resource.PluginResourceSupplier;
import me.earth.earthhack.impl.managers.client.resource.ResourceException;
import me.earth.earthhack.impl.managers.client.resource.ResourceSupplier;
import net.minecraft.resource.Resource;
import net.minecraft.resource.metadata.ResourceMetadataMap;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class PluginResourceManager implements Globals
{
    private static final PluginResourceManager INSTANCE =
            new PluginResourceManager();

    private final Map<Identifier, List<ResourceSupplier>> resourceMap;

    private PluginResourceManager()
    {
        this.resourceMap = new ConcurrentHashMap<>();
    }

    public static PluginResourceManager getInstance()
    {
        return INSTANCE;
    }

    public ResourceSupplier getSingleResource(Identifier location)
    {
        List<ResourceSupplier> suppliers = resourceMap.get(location);
        if (suppliers == null || suppliers.size() != 1)
        {
            return null;
        }

        return suppliers.get(0);
    }

    public List<Resource> getPluginResources(Identifier location)
    {
        List<Resource> result;
        List<ResourceSupplier> suppliers = resourceMap.get(location);

        if (suppliers != null)
        {
            Earthhack.getLogger().info("Found "
                + suppliers.size()
                + " custom ResourceLocation"
                + (suppliers.size() == 1 ? "" : "s")
                + " for "
                + location);

            result = new ArrayList<>(suppliers.size());
            for (ResourceSupplier supplier : suppliers)
            {
                if (supplier != null)
                {
                    try
                    {
                        Resource resource = supplier.get();
                        if (resource != null)
                        {
                            result.add(resource);
                        }
                    }
                    catch (ResourceException e)
                    {
                        e.printStackTrace();
                    }
                }
            }
        }
        else
        {
            result = Collections.emptyList();
        }

        return result;
    }

    public void register(PluginResourceLocation r)
    {
        this.register(r.toIdentifier(), r);
    }

    public void register(Identifier location,
                         PluginResourceLocation resourceLocation)
    {
        Earthhack.getLogger().info("Adding custom ResourceLocation: "
                + location + " for: " + resourceLocation);

        ClassLoader loader = PluginManager.getInstance().getPluginClassLoader();
        if (loader == null)
        {
            throw new IllegalStateException("Plugin ClassLoader was null!");
        }

        ResourceSupplier supplier = new PluginResourceSupplier(
                resourceLocation, ResourceMetadataMap.of(), loader);

        register(location, supplier);
    }

    public void register(Identifier location,
                         ResourceSupplier...resourceSuppliers)
    {
        List<ResourceSupplier> suppliers =
                resourceMap.computeIfAbsent(location, v -> new ArrayList<>());

        for (ResourceSupplier supplier : resourceSuppliers)
        {
            if (supplier != null)
            {
                suppliers.add(supplier);
            }
        }
    }
}

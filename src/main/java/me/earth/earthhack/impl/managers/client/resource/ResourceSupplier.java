package me.earth.earthhack.impl.managers.client.resource;

import net.minecraft.resource.Resource;

@FunctionalInterface
public interface ResourceSupplier
{
    Resource get() throws ResourceException;
}

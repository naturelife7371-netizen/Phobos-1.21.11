package me.earth.earthhack.impl.core.mixins.resources;

import me.earth.earthhack.impl.Earthhack;
import me.earth.earthhack.impl.managers.client.PluginManager;
import me.earth.earthhack.impl.managers.client.PluginResourceManager;
import me.earth.earthhack.impl.managers.client.resource.PluginResourceLocation;
import me.earth.earthhack.impl.managers.client.resource.PluginResourceSupplier;
import me.earth.earthhack.impl.managers.client.resource.ResourceException;
import me.earth.earthhack.impl.managers.client.resource.ResourceSupplier;
import net.minecraft.resource.LifecycledResourceManager;
import net.minecraft.resource.ReloadableResourceManagerImpl;
import net.minecraft.resource.Resource;
import net.minecraft.resource.metadata.ResourceMetadataMap;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Mixin(ReloadableResourceManagerImpl.class)
public abstract class MixinSimpleReloadableResourceManager
{
    @Redirect(
        method = "getAllResources",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/resource/LifecycledResourceManager;" +
                     "getAllResources(Lnet/minecraft/util/Identifier;)" +
                     "Ljava/util/List;"))
    private List<Resource> getAllResourcesHook(
            LifecycledResourceManager iResourceManager,
            Identifier location) throws IOException
    {
        List<Resource> list = iResourceManager.getAllResources(location);
        list.addAll(PluginResourceManager.getInstance()
                                         .getPluginResources(location));
        return list;
    }

    @Inject(method = "getResource", at = @At("HEAD"), cancellable = true)
    public void getResourceHook(
            Identifier location,
            CallbackInfoReturnable<Optional<Resource>> cir)
    {
        ResourceSupplier supplier;
        if (location.getNamespace().equals("earthhack"))
        {
            PluginResourceLocation pluginLocation =
                    new PluginResourceLocation(location.getNamespace(),
                                               location.getPath(),
                                               "earthhack");
            ClassLoader classLoader = PluginManager.getInstance()
                                                    .getPluginClassLoader();
            if (classLoader == null)
            {
                // Fabric serves the mod's built-in "earthhack:" assets through
                // the normal resource manager. The legacy Forge plugin path
                // only exists after a plugin class loader was created; failing
                // here leaves ResourceTexture without a GPU view and produces
                // corrupted world pixels.
                return;
            }

            supplier = new PluginResourceSupplier(
                    pluginLocation,
                    ResourceMetadataMap.of(),
                    classLoader);
        }
        else
        {
            supplier = PluginResourceManager.getInstance()
                                            .getSingleResource(location);
        }

        if (supplier != null)
        {
            Earthhack.getLogger().info("Custom Resource detected: " + location);

            try
            {
                Resource resource = supplier.get();
                cir.setReturnValue(Optional.of(resource));
            }
            catch (ResourceException e)
            {
                e.printStackTrace();
            }
        }
    }

    @Inject(method = "getAllNamespaces",
            at = @At("RETURN"),
            cancellable = true)
    public void getAllNamespacesHook(CallbackInfoReturnable<Set<String>> cir)
    {
        Set<String> domains = new HashSet<>(cir.getReturnValue());
        domains.add("earthhack");
        cir.setReturnValue(domains);
    }
}

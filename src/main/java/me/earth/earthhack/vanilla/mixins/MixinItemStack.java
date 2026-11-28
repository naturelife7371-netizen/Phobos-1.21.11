package me.earth.earthhack.vanilla.mixins;

import me.earth.earthhack.api.cache.ModuleCache;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.misc.truedurability.TrueDurability;
import net.minecraft.component.ComponentChanges;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.MergedComponentMap;
import net.minecraft.item.Item;
import net.minecraft.item.ItemConvertible;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.entry.RegistryEntry;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;

@Mixin(ItemStack.class)
public abstract class MixinItemStack
{
    // TODO: find out why???
    /** Static initializer for this doesn't get called. */
    private static ModuleCache<TrueDurability> trueDurability;

    @Shadow
    @Final
    MergedComponentMap components;

    @Inject(
        method = "<init>(Lnet/minecraft/item/ItemConvertible;ILnet/minecraft/component/MergedComponentMap;)V",
        at = @At("RETURN"))
    private void initHook(ItemConvertible itemIn,
                          int amount,
                          MergedComponentMap componentsIn,
                          CallbackInfo ci)
    {
        if (trueDurability == null)
        {
            trueDurability = Caches.getModule(TrueDurability.class);
        }

        // DAMAGE is real 1.21 stack data now. Writing it on every stack would
        // add damage:0 to non-damageable items and to container sync stacks.
        if (trueDurability == null || !trueDurability.isEnabled())
        {
            return;
        }

        int itemDamage = this.components.getOrDefault(
                DataComponentTypes.DAMAGE, 0);
        this.components.set(DataComponentTypes.DAMAGE,
                            this.checkDurability(itemDamage,
                                                 componentsIn.getOrDefault(
                                                     DataComponentTypes.DAMAGE,
                                                     0)));
    }

    @Inject(
        method = "<init>(Lnet/minecraft/registry/entry/RegistryEntry;ILnet/minecraft/component/ComponentChanges;)V",
        at = @At("RETURN"))
    private void initHook1(RegistryEntry<Item> entry,
                           int amount,
                           ComponentChanges compound,
                           CallbackInfo info)
    {
        if (trueDurability == null)
        {
            trueDurability = Caches.getModule(TrueDurability.class);
        }

        if (trueDurability == null || !trueDurability.isEnabled())
        {
            return;
        }

        int itemDamage = this.components.getOrDefault(
                DataComponentTypes.DAMAGE, 0);
        Optional<? extends Integer> damage =
                compound.get(DataComponentTypes.DAMAGE);
        Integer meta = damage == null ? null : damage.orElse(null);
        this.components.set(DataComponentTypes.DAMAGE,
                            this.checkDurability(itemDamage,
                                                 meta == null ? 0 : meta));
    }

    private int checkDurability(int damage, int meta)
    {
        int durability = damage;

        if (trueDurability != null && trueDurability.isEnabled() && meta < 0)
        {
            durability = meta;
        }

        return durability;
    }

}

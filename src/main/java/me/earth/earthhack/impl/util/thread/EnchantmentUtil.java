package me.earth.earthhack.impl.util.thread;

import me.earth.earthhack.api.util.interfaces.Globals;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.DamageTypeTags;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Utility for {@link Enchantment}s.
 */
public class EnchantmentUtil implements Globals
{
    /** Numeric ids used by the original 1.12 enchantment NBT format. */
    private static final Map<Integer, net.minecraft.registry.RegistryKey<
            Enchantment>> LEGACY_IDS = new HashMap<>();

    static
    {
        LEGACY_IDS.put(0, Enchantments.PROTECTION);
        LEGACY_IDS.put(1, Enchantments.FIRE_PROTECTION);
        LEGACY_IDS.put(2, Enchantments.FEATHER_FALLING);
        LEGACY_IDS.put(3, Enchantments.BLAST_PROTECTION);
        LEGACY_IDS.put(4, Enchantments.PROJECTILE_PROTECTION);
        LEGACY_IDS.put(5, Enchantments.RESPIRATION);
        LEGACY_IDS.put(6, Enchantments.AQUA_AFFINITY);
        LEGACY_IDS.put(7, Enchantments.THORNS);
        LEGACY_IDS.put(8, Enchantments.DEPTH_STRIDER);
        LEGACY_IDS.put(9, Enchantments.FROST_WALKER);
        LEGACY_IDS.put(16, Enchantments.SHARPNESS);
        LEGACY_IDS.put(17, Enchantments.SMITE);
        LEGACY_IDS.put(18, Enchantments.BANE_OF_ARTHROPODS);
        LEGACY_IDS.put(19, Enchantments.KNOCKBACK);
        LEGACY_IDS.put(20, Enchantments.FIRE_ASPECT);
        LEGACY_IDS.put(21, Enchantments.LOOTING);
        LEGACY_IDS.put(22, Enchantments.SWEEPING_EDGE);
        LEGACY_IDS.put(32, Enchantments.EFFICIENCY);
        LEGACY_IDS.put(33, Enchantments.SILK_TOUCH);
        LEGACY_IDS.put(34, Enchantments.UNBREAKING);
        LEGACY_IDS.put(35, Enchantments.FORTUNE);
        LEGACY_IDS.put(48, Enchantments.POWER);
        LEGACY_IDS.put(49, Enchantments.PUNCH);
        LEGACY_IDS.put(50, Enchantments.FLAME);
        LEGACY_IDS.put(51, Enchantments.INFINITY);
        LEGACY_IDS.put(70, Enchantments.MENDING);
        LEGACY_IDS.put(71, Enchantments.VANISHING_CURSE);
    }

    /**
     * The part of minecraft's EnchantmentHelper needed
     * to calculate Explosion Damage for AutoCrystal etc..
     * But implemented in a way that allows you to access
     * it from multiple threads at the same time. Still not
     * safe regarding the list of item stacks.
     *
     * @param stacks the stacks to check.
     * @param source the damage source.
     */
    public static int getEnchantmentModifierDamage(Iterable<ItemStack> stacks,
                                                   DamageSource source)
    {
        int modifier = 0;
        for (ItemStack stack : stacks)
        {
            if (stack.isEmpty())
            {
                continue;
            }

            ItemEnchantmentsComponent enchantments =
                    EnchantmentHelper.getEnchantments(stack);
            for (var entry : enchantments.getEnchantmentEntries())
            {
                RegistryEntry<Enchantment> enchantment = entry.getKey();
                int level = entry.getIntValue();
                if (enchantment.matchesKey(Enchantments.PROTECTION))
                {
                    modifier += level;
                }
                else if (source.isIn(DamageTypeTags.IS_EXPLOSION)
                        && enchantment.matchesKey(
                            Enchantments.BLAST_PROTECTION))
                {
                    modifier += level * 4;
                }
                else if (source.isIn(DamageTypeTags.IS_FIRE)
                        && enchantment.matchesKey(
                            Enchantments.FIRE_PROTECTION))
                {
                    modifier += level * 2;
                }
                else if (source.isIn(DamageTypeTags.IS_FALL)
                        && enchantment.matchesKey(
                            Enchantments.FEATHER_FALLING))
                {
                    modifier += level * 3;
                }
                else if (source.isIn(DamageTypeTags.IS_PROJECTILE)
                        && enchantment.matchesKey(
                            Enchantments.PROJECTILE_PROTECTION))
                {
                    modifier += level * 5;
                }
            }
        }

        return modifier;
    }

    /**
     * Enchants the given stack with the enchantment represented
     * by the given legacy id, and the given level.
     *
     * @param stack the stack to enchant.
     * @param id the id for the enchantment (Will be casted to a short).
     * @param level the level for the enchantment (Will be casted to a short).
     * @throws NullPointerException if no Enchantment for the id is found.
     */
    public static void addEnchantment(ItemStack stack, int id, int level)
    {
        stack.addEnchantment(enchantment(id), (short) level);
    }

    private static RegistryEntry<Enchantment> enchantment(int id)
    {
        Registry<Enchantment> registry = mc.world.getRegistryManager()
                .getOrThrow(RegistryKeys.ENCHANTMENT);
        net.minecraft.registry.RegistryKey<Enchantment> key = LEGACY_IDS.get(id);
        if (key != null)
        {
            return Objects.requireNonNull(
                    registry.getEntry(registry.get(key)),
                    "No enchantment for legacy id " + id);
        }

        return registry.getEntry(id).orElseThrow(() ->
                new NullPointerException(
                        "No enchantment for legacy id " + id));
    }

}

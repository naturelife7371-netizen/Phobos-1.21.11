package me.earth.earthhack.impl.util.minecraft.blocks.mine;

import me.earth.earthhack.api.util.interfaces.Globals;
import net.minecraft.block.BlockState;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryKey;
import net.minecraft.util.math.BlockPos;

public class MineUtil implements Globals
{
    public static boolean canHarvestBlock(BlockPos pos, ItemStack stack)
    {
        return canHarvestBlock(mc.world.getBlockState(pos), stack);
    }

    public static boolean canHarvestBlock(BlockState state, ItemStack stack)
    {
        if (!state.isToolRequired())
        {
            return true;
        }

        // ToolComponent replaced the old harvest tool/level system in Yarn.
        return stack.getItem().isCorrectForDrops(stack, state);
    }

    public static int findBestTool(BlockPos pos)
    {
        return findBestTool(pos, mc.world.getBlockState(pos));
    }

    public static int findBestTool(BlockPos pos, BlockState state)
    {
        int result = mc.player.getInventory().getSelectedSlot();
        if (state.getHardness(mc.world, pos) > 0)
        {
            double speed = getSpeed(state, mc.player.getMainHandStack());
            for (int i = 0; i < 9; i++)
            {
                ItemStack stack = mc.player.getInventory().getStack(i);
                double stackSpeed = getSpeed(state, stack);
                if (stackSpeed > speed)
                {
                    speed  = stackSpeed;
                    result = i;
                }
            }
        }

        return result;
    }

    public static double getSpeed(BlockState state, ItemStack stack)
    {
        double str = stack.getMiningSpeedMultiplier(state);
        int effect = getEnchantmentLevel(stack, Enchantments.EFFICIENCY);
        return Math.max(str + (str > 1.0 ? (effect * effect + 1.0) : 0.0), 0.0);
    }

    public static float getDamage(ItemStack stack, BlockPos pos, boolean onGround)
    {
        return getDamage(mc.world.getBlockState(pos), stack, pos, onGround);
    }

    public static float getDamage(ItemStack stack, BlockPos pos,
                                  boolean onGround, boolean isOnGround)
    {
        return getDamage(mc.world.getBlockState(pos), stack, pos,
                         onGround, isOnGround);
    }

    public static float getDamage(BlockState state, ItemStack stack,
                                  BlockPos pos, boolean onGround)
    {
        return getDigSpeed(stack, state, onGround, true)
                / (state.getHardness(mc.world, pos)
                    * (canHarvestBlock(state, stack) ? 30 : 100));
    }

    public static float getDamage(BlockState state, ItemStack stack,
                                  BlockPos pos, boolean onGround,
                                  boolean isOnGround)
    {
        return getDigSpeed(stack, state, onGround, isOnGround)
                / (state.getHardness(mc.world, pos)
                    * (canHarvestBlock(state, stack) ? 30 : 100));
    }

    private static float getDigSpeed(ItemStack stack, BlockState state,
                                     boolean onGround, boolean isOnGround)
    {
        float digSpeed = 1.0F;

        if (!stack.isEmpty())
        {
            digSpeed *= stack.getMiningSpeedMultiplier(state);
        }

        if (digSpeed > 1.0F)
        {
            int i = getEnchantmentLevel(stack, Enchantments.EFFICIENCY);

            if (i > 0 && !stack.isEmpty())
            {
                digSpeed += (float) (i * i + 1);
            }
        }

        if (mc.player.hasStatusEffect(StatusEffects.HASTE))
        {
            //noinspection ConstantConditions
            digSpeed *= 1.0F
                    + (mc.player.getStatusEffect(StatusEffects.HASTE)
                                .getAmplifier() + 1) * 0.2F;
        }

        if (mc.player.hasStatusEffect(StatusEffects.MINING_FATIGUE))
        {
            float miningFatigue;
            //noinspection ConstantConditions
            switch (mc.player
                        .getStatusEffect(StatusEffects.MINING_FATIGUE)
                        .getAmplifier())
            {
                case 0:
                    miningFatigue = 0.3F;
                    break;
                case 1:
                    miningFatigue = 0.09F;
                    break;
                case 2:
                    miningFatigue = 0.0027F;
                    break;
                case 3:
                default:
                    miningFatigue = 8.1E-4F;
            }

            digSpeed *= miningFatigue;
        }

        if (mc.player.isSubmergedInWater()
                && !hasAquaAffinity(
                    mc.player.getEquippedStack(EquipmentSlot.HEAD)))
        {
            digSpeed /= 5.0F;
        }

        if (onGround && (!isOnGround || !mc.player.isOnGround()))
        {
            digSpeed /= 5.0F;
        }

        return (digSpeed < 0 ? 0 : digSpeed);
    }

    public static boolean canBreak(BlockPos pos)
    {
        return canBreak(mc.world.getBlockState(pos), pos);
    }

    public static boolean canBreak(BlockState state, BlockPos pos)
    {
        return state.getHardness(mc.world, pos) != -1
                && !state.isAir()
                && !state.isLiquid();
    }

    private static int getEnchantmentLevel(ItemStack stack,
                                           RegistryKey<Enchantment> enchantment)
    {
        if (stack.isEmpty())
        {
            return 0;
        }

        for (var entry : EnchantmentHelper.getEnchantments(stack)
                .getEnchantmentEntries())
        {
            if (entry.getKey().matchesKey(enchantment))
            {
                return entry.getIntValue();
            }
        }

        return 0;
    }

    private static boolean hasAquaAffinity(ItemStack helmet)
    {
        if (helmet.isEmpty())
        {
            return false;
        }

        for (var entry : EnchantmentHelper.getEnchantments(helmet)
                .getEnchantmentEntries())
        {
            if (entry.getKey().matchesKey(Enchantments.AQUA_AFFINITY))
            {
                return true;
            }
        }

        return false;
    }

}

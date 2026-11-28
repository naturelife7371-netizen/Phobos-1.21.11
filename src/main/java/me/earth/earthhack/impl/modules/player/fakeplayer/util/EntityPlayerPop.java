package me.earth.earthhack.impl.modules.player.fakeplayer.util;

import com.mojang.authlib.GameProfile;
import me.earth.earthhack.impl.util.minecraft.ICachedDamage;
import me.earth.earthhack.impl.util.network.NetworkUtil;
import me.earth.earthhack.impl.util.thread.EnchantmentUtil;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.Items;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.client.world.ClientWorld;

import java.util.Arrays;

public class EntityPlayerPop extends EntityPlayerAttack implements ICachedDamage
{
    @SuppressWarnings("unused")
    public EntityPlayerPop(ClientWorld worldIn)
    {
        super(worldIn);
    }

    public EntityPlayerPop(ClientWorld worldIn, GameProfile gameProfileIn)
    {
        super(worldIn, gameProfileIn);
    }

    @Override
    @SuppressWarnings("NullableProblems")
    public ItemStack getEquippedStack(EquipmentSlot slotIn)
    {
        if (slotIn == EquipmentSlot.OFFHAND)
        {
            ItemStack stack = new ItemStack(Items.TOTEM_OF_UNDYING);
            stack.setCount(1);
            return stack;
        }

        return super.getEquippedStack(slotIn);
    }

    @Override
    public void setHealth(float health)
    {
        if (health <= 0.0f)
        {
            pop();
            return;
        }

        super.setHealth(health);
    }

    public void setDead()
    {
        // Issue with me popping causing FakePlayer to disappear (???)
    }

    public void pop()
    {
        NetworkUtil.receive(new EntityStatusS2CPacket(this, (byte) 35));
        super.setHealth(1.0f);
        this.setAbsorptionAmount(8.0f);
        this.clearStatusEffects();
        this.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 900, 1));
        this.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 100, 1));
    }

    @Override
    public int getArmorValue()
    {
        // shitty fix for now
        return mc.player.getArmor();
    }

    @Override
    public float getArmorToughness()
    {
        // shitty fix for now
        return (float) mc.player
            .getAttributeInstance(EntityAttributes.ARMOR_TOUGHNESS)
            .getValue();
    }

    @Override
    public int getExplosionModifier(DamageSource source)
    {
        return EnchantmentUtil.getEnchantmentModifierDamage(
            Arrays.asList(
                this.getEquippedStack(EquipmentSlot.HEAD),
                this.getEquippedStack(EquipmentSlot.CHEST),
                this.getEquippedStack(EquipmentSlot.LEGS),
                this.getEquippedStack(EquipmentSlot.FEET)), source);
    }

}

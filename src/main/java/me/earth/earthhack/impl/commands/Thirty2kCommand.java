package me.earth.earthhack.impl.commands;

import me.earth.earthhack.impl.commands.abstracts.AbstractStackCommand;
import me.earth.earthhack.impl.commands.util.CommandDescriptions;
import me.earth.earthhack.impl.commands.util.CommandUtil;
import me.earth.earthhack.impl.util.text.ChatUtil;
import me.earth.earthhack.impl.util.text.TextColor;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.TypedEntityData;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.mob.SkeletonEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.storage.NbtWriteView;
import net.minecraft.text.Text;
import net.minecraft.util.ErrorReporter;

import java.util.Arrays;

import static me.earth.earthhack.impl.util.thread.EnchantmentUtil.addEnchantment;

public class Thirty2kCommand extends AbstractStackCommand
{
    public Thirty2kCommand()
    {
        super("32k", "32k");
        CommandDescriptions.register(this, "Gives you a 32k sword.");
    }

    @Override
    protected ItemStack getStack(String[] args)
    {
        if (Arrays.stream(args).anyMatch("-bow"::equalsIgnoreCase))
        {
            ItemStack s = new ItemStack(Items.BOW);
            setName(s, "3\u00B2arthB0w");
            s.setCount(64);

            addEnchantment(s, 48, Short.MAX_VALUE); // Power  32767
            addEnchantment(s, 49, Short.MAX_VALUE); // Punch  32767
            addEnchantment(s, 50, Short.MAX_VALUE); // Flame  32767
            addEnchantment(s, 51, 1);               // Infinity  1

            addEnchantment(s, 34, Short.MAX_VALUE); // Unbreaking  32767
            addEnchantment(s, 70, 1);               // Mending
            addEnchantment(s, 71, 1);               // Curse of Vanishing
            return s;
        }

        if (Arrays.stream(args).anyMatch("-skeleton"::equalsIgnoreCase))
        {
            return getSkeleton();
        }

        if (Arrays.stream(args).anyMatch("-slime"::equalsIgnoreCase)
            || Arrays.stream(args).anyMatch("-magma"::equalsIgnoreCase))
        {
            return getSlime(args);
        }

        if (Arrays.stream(args).anyMatch("-pick"::equalsIgnoreCase))
        {
            ItemStack s = new ItemStack(Items.DIAMOND_PICKAXE);
            setName(s, "3\u00B2arth P1ck");

            addEnchantment(s, 32, Short.MAX_VALUE); // Efficiency 32767
            if (Arrays.stream(args).anyMatch("-fortune"::equalsIgnoreCase))
            {
                addEnchantment(s, 35, Short.MAX_VALUE); // Fortune 32767
            }
            else if (Arrays.stream(args).anyMatch("-silk"::equalsIgnoreCase))
            {
                addEnchantment(s, 33, 1); // Silk touch
            }

            addEnchantment(s, 34, Short.MAX_VALUE); // Unbreaking  32767
            addEnchantment(s, 70, 1);               // Mending
            addEnchantment(s, 71, 1);               // Curse of Vanishing
            return s;
        }

        boolean helmet = Arrays.stream(args).anyMatch("-helmet"::equalsIgnoreCase);
        boolean chest = Arrays.stream(args).anyMatch("-chest"::equalsIgnoreCase);
        boolean legs = Arrays.stream(args).anyMatch("-legs"::equalsIgnoreCase);
        boolean boots = Arrays.stream(args).anyMatch("-boots"::equalsIgnoreCase);

        ItemStack s = null;
        if (helmet) {
            s = new ItemStack(Items.DIAMOND_HELMET);
            setName(s, "3\u00B2arth H3lmet");
        }

        if (chest) {
            s = new ItemStack(Items.DIAMOND_CHESTPLATE);
            setName(s, "3\u00B2arth Ch3stPl4te");
        }

        if (legs) {
            s = new ItemStack(Items.DIAMOND_LEGGINGS);
            setName(s, "3\u00B2arth L3ggings");
            addEnchantment(s, 3, Short.MAX_VALUE); // Blast Prot  32767
        }

        if (boots) {
            s = new ItemStack(Items.DIAMOND_BOOTS);
            setName(s, "3\u00B2arth Bo0ts");
        }

        if (helmet || chest || legs || boots) {
            String dura = CommandUtil.getArgument("--dura", args);
            if (dura != null) {
                try {
                    s.set(DataComponentTypes.DAMAGE, Integer.parseInt(dura));
                } catch (NumberFormatException e) {
                    ChatUtil.sendMessage(TextColor.RED + e.getMessage());
                }
            }

            addEnchantment(s, 0, Short.MAX_VALUE);  // Protection  32767
            addEnchantment(s, 7, Short.MAX_VALUE);  // Thorns  32767
            addEnchantment(s, 34, Short.MAX_VALUE); // Unbreaking  32767
            addEnchantment(s, 70, 1);               // Mending
            addEnchantment(s, 71, 1);               // Curse of Vanishing
            return s;
        }

        return get32kSword();
    }

    private ItemStack get32kSword() {
        ItemStack s = new ItemStack(Items.DIAMOND_SWORD);
        setName(s, "3\u00B2arthbl4de");
        s.setCount(64);

        addEnchantment(s, 16, Short.MAX_VALUE); // Sharpness   32767
        addEnchantment(s, 19, 10);              // Knockback   10
        addEnchantment(s, 20, Short.MAX_VALUE); // Fire Aspect 32767
        addEnchantment(s, 21, 10);              // Looting     10
        addEnchantment(s, 22, 3);               // Sweeping    3
        addEnchantment(s, 34, Short.MAX_VALUE); // Unbreaking  32767
        addEnchantment(s, 70, 1);               // Mending
        addEnchantment(s, 71, 1);               // Curse of Vanishing
        return s;
    }

    private ItemStack getSkeleton() {
        if (mc.world == null)
        {
            return new ItemStack(Items.SKELETON_SPAWN_EGG);
        }

        SkeletonEntity skeleton = new SkeletonEntity(EntityType.SKELETON, mc.world);
        ItemStack s;
        s = new ItemStack(Items.DIAMOND_HELMET);
        setName(s, "3\u00B2arth H3lmet");
        basicArmorEnchants(s);
        skeleton.equipStack(EquipmentSlot.HEAD, s);

        s = new ItemStack(Items.DIAMOND_CHESTPLATE);
        setName(s, "3\u00B2arth Ch3stPl4te");
        basicArmorEnchants(s);
        skeleton.equipStack(EquipmentSlot.CHEST, s);

        s = new ItemStack(Items.DIAMOND_LEGGINGS);
        setName(s, "3\u00B2arth L3ggings");
        addEnchantment(s, 3, Short.MAX_VALUE); // Blast Prot  32767
        basicArmorEnchants(s);
        skeleton.equipStack(EquipmentSlot.LEGS, s);

        s = new ItemStack(Items.DIAMOND_BOOTS);
        setName(s, "3\u00B2arth Bo0ts");
        basicArmorEnchants(s);
        skeleton.equipStack(EquipmentSlot.FEET, s);

        s = get32kSword();
        skeleton.equipStack(EquipmentSlot.MAINHAND, s);

        s = new ItemStack(Items.TOTEM_OF_UNDYING, 1);
        skeleton.equipStack(EquipmentSlot.OFFHAND, s);

        NbtWriteView view = NbtWriteView.create(
                ErrorReporter.EMPTY, mc.world.getRegistryManager());
        skeleton.writeData(view);
        NbtCompound entityTag = view.getNbt();
        entityTag.putString("id", "minecraft:skeleton");

        ItemStack egg = new ItemStack(Items.SKELETON_SPAWN_EGG);
        egg.set(DataComponentTypes.ENTITY_DATA,
                TypedEntityData.create(EntityType.SKELETON, entityTag));
        egg.setCount(64);

        return egg;
    }

    private ItemStack getSlime(String[] args) {
        boolean magma = Arrays.stream(args).anyMatch("-magma"::equalsIgnoreCase);
        ItemStack egg = new ItemStack(magma
                ? Items.MAGMA_CUBE_SPAWN_EGG
                : Items.SLIME_SPAWN_EGG);
        NbtCompound entityTag = new NbtCompound();
        entityTag.putString("id", magma
                ? "minecraft:magma_cube"
                : "minecraft:slime");
        entityTag.putInt("Size", CommandUtil.getInt("--size", 10, args));

        egg.set(DataComponentTypes.ENTITY_DATA,
                TypedEntityData.create(magma
                        ? EntityType.MAGMA_CUBE
                        : EntityType.SLIME, entityTag));
        egg.setCount(64);
        return egg;
    }

    private static void setName(ItemStack stack, String name)
    {
        stack.set(DataComponentTypes.CUSTOM_NAME, Text.literal(name));
    }

    private void basicArmorEnchants(ItemStack s) {
        addEnchantment(s, 0, Short.MAX_VALUE);  // Protection  32767
        addEnchantment(s, 7, Short.MAX_VALUE);  // Thorns  32767
        addEnchantment(s, 34, Short.MAX_VALUE); // Unbreaking  32767
        addEnchantment(s, 70, 1);               // Mending
        addEnchantment(s, 71, 1);               // Curse of Vanishing
    }

}

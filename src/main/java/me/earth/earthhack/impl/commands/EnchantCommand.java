package me.earth.earthhack.impl.commands;

import me.earth.earthhack.api.command.Command;
import me.earth.earthhack.api.command.PossibleInputs;
import me.earth.earthhack.api.util.TextUtil;
import me.earth.earthhack.api.util.interfaces.Globals;
import me.earth.earthhack.impl.commands.util.CommandUtil;
import me.earth.earthhack.impl.util.text.ChatUtil;
import me.earth.earthhack.impl.util.text.TextColor;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.CreativeInventoryActionC2SPacket;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.Objects;

public class EnchantCommand extends Command implements Globals
{
    public EnchantCommand()
    {
        super(new String[][]{ {"enchant"}, {"level"}, {"enchantment"}});
    }

    @Override
    public void execute(String[] args)
    {
        if (args.length == 1)
        {
            ChatUtil.sendMessage(TextColor.RED
                    + "Please specify a level!");
            return;
        }

        if (mc.player == null || mc.world == null)
        {
            ChatUtil.sendMessage(TextColor.RED
                    + "You need to be ingame to use this command!");
            return;
        }

        short level;

        try
        {
            level = (short) Integer.parseInt(args[1]);
        }
        catch (Exception e)
        {
            ChatUtil.sendMessage(TextColor.RED
                    + "Could not parse level "
                    + TextColor.WHITE
                    + args[1]
                    + TextColor.RED
                    + "!");
            return;
        }

        ItemStack stack = mc.player.getMainHandStack();
        if (stack.isEmpty())
        {
            ChatUtil.sendMessage(TextColor.RED
                    + "You need to be holding an item for this command!");
            return;
        }

        if (args.length > 2)
        {
            String conc = CommandUtil.concatenate(args, 2);
            Enchantment enchantment = getEnchantment(conc);
            if (enchantment == null)
            {
                ChatUtil.sendMessage(TextColor.RED
                        + "Could find Enchantment "
                        + TextColor.WHITE
                        + conc
                        + TextColor.RED
                        + "!");
                return;
            }

            stack.addEnchantment(registry().getEntry(enchantment), level);
            setStack(stack);
            return;
        }

        for (Enchantment enchantment : registry())
        {
            RegistryEntry<Enchantment> entry = registry().getEntry(enchantment);
            if (!isCurse(entry))
            {
                stack.addEnchantment(entry, level);
            }
        }

        setStack(stack);
    }

    private void setStack(ItemStack stack)
    {
        int slot = mc.player.getInventory().getSelectedSlot() + 36;
        if (mc.player.isCreative())
        {
            mc.player.networkHandler.sendPacket(
                    new CreativeInventoryActionC2SPacket(slot, stack));
        }
        else if (mc.isInSingleplayer())
        {
            ServerPlayerEntity player = Objects.requireNonNull(
                    mc.getServer())
                    .getPlayerManager()
                    .getPlayer(mc.player.getUuid());
            //noinspection ConstantConditions
            if (player != null)
            {
                player.currentScreenHandler.setStackInSlot(
                        slot, player.currentScreenHandler.nextRevision(), stack);
                player.currentScreenHandler.updateToClient();
            }
        }
        else
        {
            ChatUtil.sendMessage(TextColor.RED
                    + "Not Creative and not Singleplayer: "
                    + "Enchantments are "
                    + TextColor.AQUA
                    + "ghost "
                    + TextColor.RED
                    + "enchantments!");
        }
    }

    @Override
    public PossibleInputs getPossibleInputs(String[] args)
    {
        if (args.length > 1)
        {
            PossibleInputs inputs = PossibleInputs.empty();
            if (args.length == 2)
            {
                inputs.setRest(" <enchantment>");
                if (args[1].isEmpty())
                {
                    return inputs.setRest("<level>");
                }

                return inputs;
            }

            if (args[2].isEmpty())
            {
                return inputs.setRest("<enchantment>");
            }

            String conc = CommandUtil.concatenate(args, 2);
            String s = getEnchantmentStartingWith(conc);
            if (s != null)
            {
                inputs.setCompletion(TextUtil.substring(s, conc.length()));
            }

            return inputs;
        }

        return super.getPossibleInputs(args);
    }

    @SuppressWarnings("deprecation")
    public static String getEnchantmentStartingWith(String prefix)
    {
        if (mc.world == null)
        {
            return null;
        }

        Enchantment enchantment = getEnchantment(prefix);
        if (enchantment != null)
        {
            return getName(mc.world.getRegistryManager()
                    .getOrThrow(RegistryKeys.ENCHANTMENT)
                    .getEntry(enchantment));
        }

        return null;
    }

    @SuppressWarnings("deprecation")
    public static Enchantment getEnchantment(String prefixIn)
    {
        if (mc.world == null)
        {
            return null;
        }

        String prefix = prefixIn.toLowerCase();
        for (Enchantment enchantment : registry())
        {
            String s = getName(registry().getEntry(enchantment));
            if (s.toLowerCase().startsWith(prefix))
            {
                return enchantment;
            }
        }

        return null;
    }

    private static Registry<Enchantment> registry()
    {
        return mc.world.getRegistryManager().getOrThrow(RegistryKeys.ENCHANTMENT);
    }

    private static String getName(RegistryEntry<Enchantment> entry)
    {
        return Enchantment.getName(entry, 1).getString();
    }

    private static boolean isCurse(RegistryEntry<Enchantment> entry)
    {
        return entry.matchesKey(Enchantments.BINDING_CURSE)
                || entry.matchesKey(Enchantments.VANISHING_CURSE);
    }

}

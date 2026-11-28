package me.earth.earthhack.impl.commands;

import me.earth.earthhack.api.command.Command;
import me.earth.earthhack.api.event.bus.EventListener;
import me.earth.earthhack.api.event.bus.instance.Bus;
import me.earth.earthhack.api.util.interfaces.Globals;
import me.earth.earthhack.impl.commands.util.CommandDescriptions;
import me.earth.earthhack.impl.event.events.misc.TickEvent;
import me.earth.earthhack.impl.event.events.network.WorldClientEvent;
import me.earth.earthhack.impl.event.listeners.SendListener;
import me.earth.earthhack.impl.util.text.ChatUtil;
import me.earth.earthhack.impl.util.text.TextColor;
import net.minecraft.entity.Entity;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.VehicleMoveC2SPacket;

import java.lang.reflect.Method;

public class EntityDesyncCommand extends Command implements Globals
{
    private Entity dismounted;

    public EntityDesyncCommand()
    {
        super(new String[][]{{"entitydesync"},
                             {"dismount", "remount", "delete"}});
        CommandDescriptions.register(this,
                "EntityDesync for exploit purposes.");

        Bus.EVENT_BUS.register(new EventListener<WorldClientEvent.Load>
            (WorldClientEvent.Load.class)
            {
                @Override
                public void invoke(WorldClientEvent.Load event)
                {
                    dismounted = null;
                }
            });

        Bus.EVENT_BUS.register(new EventListener<TickEvent>
            (TickEvent.class) // maybe MotionUpdateEvent?
            {
                @Override
                public void invoke(TickEvent event)
                {
                    if (mc.player != null && dismounted != null)
                    {
                        if (mc.player.hasVehicle())
                        {
                            dismounted = null;
                            return;
                        }

                        dismounted.setPosition(
                                mc.player.getX(), mc.player.getY(), mc.player.getZ());
                        mc.player.networkHandler.sendPacket(
                                VehicleMoveC2SPacket.fromVehicle(dismounted));
                    }
                }
            });

        Bus.EVENT_BUS.register(new SendListener<>(
            PlayerMoveC2SPacket.PositionAndOnGround.class, event ->
            {
                if (dismounted != null)
                {
                    event.setCancelled(true);
                }
            }));

        Bus.EVENT_BUS.register(new SendListener<>(
            PlayerMoveC2SPacket.Full.class, event ->
            {
                if (dismounted != null)
                {
                    event.setCancelled(true);
                }
            }));

        /* Bus.EVENT_BUS.register(new ReceiveListener<>(
            VehicleMoveS2CPacket.class, event ->
            {
                ???
            })); */
    }

    @Override
    public void execute(String[] args)
    {
        if (mc.player == null)
        {
            ChatUtil.sendMessage(TextColor.RED
                    + "You need to be ingame to use this command.");
            return;
        }

        if (args.length == 1)
        {
            if (dismounted == null)
            {
                ChatUtil.sendMessage(
                    "You are currently not desynced from any entity.");
            }
            else
            {
                ChatUtil.sendMessage("You are currently dismounted.");
            }

            return;
        }

        if (args[1].equalsIgnoreCase("dismount"))
        {
            Entity entity = mc.player.getVehicle();
            if (entity == null)
            {
                ChatUtil.sendMessage(TextColor.RED
                        + "There's no entity to dismount!");
                return;
            }

            dismounted = entity;
            mc.player.dismountVehicle();
            entity.remove(Entity.RemovalReason.KILLED);
            ChatUtil.sendMessage(TextColor.GREEN + "Dismounted successfully.");
        }
        else if (args[1].equalsIgnoreCase("remount"))
        {
            if (dismounted == null)
            {
                ChatUtil.sendMessage(TextColor.RED
                        + "There's no entity to remount!");
                return;
            }

            unsetRemoved(dismounted);
            mc.world.addEntity(dismounted);
            mc.player.startRiding(dismounted, true, false);
            ChatUtil.sendMessage(TextColor.GREEN + "Remounted successfully.");
        }
        else if (args[1].equalsIgnoreCase("delete"))
        {
            if (dismounted == null)
            {
                ChatUtil.sendMessage(TextColor.RED
                        + "There's no entity to delete!");
                return;
            }

            dismounted = null;
            ChatUtil.sendMessage(TextColor.GREEN
                    + "Deleted dismounted entity.");
        }
        else
        {
            ChatUtil.sendMessage(TextColor.RED
                    + "Unrecognized option, try dis/remount/delete.");
        }
    }

    // Entity.unsetRemoved() is protected in 1.21.11; isDead was assignable in 1.12.2.
    private static void unsetRemoved(Entity entity)
    {
        try
        {
            Method method = Entity.class.getDeclaredMethod("unsetRemoved");
            method.setAccessible(true);
            method.invoke(entity);
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }
    }

}

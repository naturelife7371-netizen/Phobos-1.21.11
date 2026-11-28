package me.earth.earthhack.impl.modules.render.waypoints.mode;

import net.minecraft.registry.RegistryKey;
import net.minecraft.world.World;

public enum WayPointType
{
    OVW,
    End,
    Nether,
    None;

    public static WayPointType fromString(String string)
    {
        switch (string.toLowerCase())
        {
            case "ovw":
                return OVW;
            case "end":
                return End;
            case "nether":
                return Nether;
        }

        return None;
    }

    public static WayPointType fromDimension(RegistryKey<World> type)
    {
        if (World.OVERWORLD.equals(type))
        {
            return OVW;
        }
        if (World.NETHER.equals(type))
        {
            return Nether;
        }
        if (World.END.equals(type))
        {
            return End;
        }

        return None;
    }

}

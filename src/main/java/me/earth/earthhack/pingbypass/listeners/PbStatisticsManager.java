package me.earth.earthhack.pingbypass.listeners;

import me.earth.earthhack.api.event.bus.EventListener;
import me.earth.earthhack.impl.event.events.network.PacketEvent;
import net.minecraft.network.packet.s2c.play.StatisticsS2CPacket;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.minecraft.stat.Stat;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class PbStatisticsManager extends EventListener<PacketEvent.Receive<StatisticsS2CPacket>> {
    private Object2IntMap<Stat<?>> map = new Object2IntOpenHashMap<>();

    public PbStatisticsManager() {
        super(PacketEvent.Receive.class, StatisticsS2CPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Receive<StatisticsS2CPacket> event) {
        //noinspection ConstantConditions
        if (event.getPacket().stats() != null) {
            this.map = new Object2IntOpenHashMap<>(event.getPacket().stats());
        }
    }

    public Object2IntMap<Stat<?>> getMap() {
        return map;
    }

}

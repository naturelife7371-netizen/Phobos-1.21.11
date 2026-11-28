package me.earth.earthhack.impl.core.mixins.network.server;

import me.earth.earthhack.impl.core.ducks.network.ISPacketEntityTeleport;
import net.minecraft.network.packet.s2c.play.EntityPositionS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(EntityPositionS2CPacket.class)
public abstract class MixinSPacketEntityTeleport implements ISPacketEntityTeleport {
    @Unique
    private boolean setByPackets;

    @Override
    public boolean hasBeenSetByPackets() {
        return setByPackets;
    }

    @Override
    public void setSetByPackets(boolean setByPackets) {
        this.setByPackets = setByPackets;
    }

}

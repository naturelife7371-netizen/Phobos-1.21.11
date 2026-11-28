package me.earth.earthhack.impl.core.ducks.network;

import net.minecraft.entity.Entity;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;

/**
 * Duck Interface for {@link CPacketUseEntity}.
 */
public interface ICPacketUseEntity
{
    void setEntityId(int entityId);

    void setAction(Object action);

    void setVec(Vec3d vec3d);

    void setHand(Hand hand);

    int getEntityID();

    Object getAction();

    Vec3d getHitVec();

    Hand getHand();

    Entity getAttackedEntity();

}

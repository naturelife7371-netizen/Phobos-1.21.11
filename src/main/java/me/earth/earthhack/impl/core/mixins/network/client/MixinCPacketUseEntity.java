package me.earth.earthhack.impl.core.mixins.network.client;

import me.earth.earthhack.impl.core.ducks.network.ICPacketUseEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * The mutable {@code action}/{@code hitVec}/{@code hand} triple was replaced
 * by a private {@code InteractTypeHandler} strategy. The duck getters read the
 * strategy through the public {@code Handler} callback instead of missing
 * fields; the setters have no mutable target and are explicitly unsupported.
 */
@Mixin(PlayerInteractEntityC2SPacket.class)
public abstract class MixinCPacketUseEntity implements ICPacketUseEntity
{
    private enum LegacyAction
    {
        ATTACK,
        INTERACT,
        INTERACT_AT
    }

    private static final class InteractionReader
        implements PlayerInteractEntityC2SPacket.Handler
    {
        private LegacyAction action;
        private Hand hand;
        private Vec3d hitVec;

        @Override
        public void interact(Hand hand)
        {
            this.action = LegacyAction.INTERACT;
            this.hand = hand;
        }

        @Override
        public void interactAt(Hand hand, Vec3d pos)
        {
            this.action = LegacyAction.INTERACT_AT;
            this.hand = hand;
            this.hitVec = pos;
        }

        @Override
        public void attack()
        {
            this.action = LegacyAction.ATTACK;
        }
    }

    @Override
    @Accessor("entityId")
    public abstract void setEntityId(int entityId);

    @Override
    public void setAction(Object action)
    {
        throw unsupported("action");
    }

    @Override
    public void setVec(Vec3d vec3d)
    {
        throw unsupported("hitVec");
    }

    @Override
    public void setHand(Hand hand)
    {
        throw unsupported("hand");
    }

    @Override
    @Accessor("entityId")
    public abstract int getEntityID();

    @Override
    public Object getAction()
    {
        return reader().action;
    }

    @Override
    public Vec3d getHitVec()
    {
        Vec3d hitVec = reader().hitVec;
        return hitVec == null ? Vec3d.ZERO : hitVec;
    }

    @Override
    public Hand getHand()
    {
        return reader().hand;
    }

    @Override
    public Entity getAttackedEntity()
    {
        MinecraftClient client = MinecraftClient.getInstance();
        return client.world == null ? null : client.world.getEntityById(getEntityID());
    }

    private InteractionReader reader()
    {
        InteractionReader reader = new InteractionReader();
        ((PlayerInteractEntityC2SPacket) (Object) this).handle(reader);
        return reader;
    }

    private static UnsupportedOperationException unsupported(String field)
    {
        return new UnsupportedOperationException(
            "PlayerInteractEntityC2SPacket." + field
                + " is stored in an immutable InteractTypeHandler in 1.21.11");
    }
}

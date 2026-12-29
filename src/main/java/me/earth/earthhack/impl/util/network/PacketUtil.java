package me.earth.earthhack.impl.util.network;

import it.unimi.dsi.fastutil.ints.Int2ObjectMaps;
import me.earth.earthhack.api.util.interfaces.Globals;
import me.earth.earthhack.impl.core.ducks.network.INetHandlerPlayClient;
import me.earth.earthhack.impl.core.mixins.world.IClientWorldPendingUpdates;
import me.earth.earthhack.impl.managers.Managers;
import me.earth.earthhack.impl.util.math.rotation.RotationUtil;
import me.earth.earthhack.impl.util.minecraft.InventoryUtil;
import me.earth.earthhack.pingbypass.PingBypass;
import net.minecraft.client.network.PendingUpdateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityPosition;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.CommonPackets;
import net.minecraft.network.packet.ConfigPackets;
import net.minecraft.network.packet.HandshakePackets;
import net.minecraft.network.packet.LoginPackets;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.PingPackets;
import net.minecraft.network.packet.PlayPackets;
import net.minecraft.network.packet.StatusPackets;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.ClickSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInputC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.TeleportConfirmC2SPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.screen.sync.ItemStackHash;
import net.minecraft.util.ClickType;
import net.minecraft.util.Hand;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.HashSet;
import java.util.Set;

@SuppressWarnings("unused")
public class PacketUtil implements Globals
{
    private static final Constructor<PlayerInteractEntityC2SPacket>
            ATTACK_CONSTRUCTOR;
    private static final Object ATTACK_TYPE_HANDLER;

    static
    {
        try
        {
            // Field and enum names are remapped in production, so locate the
            // attack handler by its type instead of by reflection on "ATTACK".
            Constructor<?> ctor = null;
            Class<?> handlerType = null;
            for (Constructor<?> candidate :
                    PlayerInteractEntityC2SPacket.class
                            .getDeclaredConstructors())
            {
                Class<?>[] params = candidate.getParameterTypes();
                if (params.length == 3 && params[0] == int.class
                        && params[1] == boolean.class)
                {
                    ctor = candidate;
                    handlerType = params[2];
                    break;
                }
            }

            if (ctor == null || handlerType == null)
            {
                throw new NoSuchMethodException(
                        "PlayerInteractEntityC2SPacket attack constructor");
            }

            // Production mappings make this constructor private. It must be
            // opened before the probe below, otherwise <clinit> fails and
            // every module registered after AntiPackets disappears.
            ctor.setAccessible(true);

            Field attack = null;
            for (Field candidate :
                    PlayerInteractEntityC2SPacket.class.getDeclaredFields())
            {
                if (Modifier.isStatic(candidate.getModifiers())
                        && candidate.getType() == handlerType)
                {
                    // Several handlers share this type in 1.21.11. Probe the
                    // value instead of trusting declaration order so raw-ID
                    // attacks always use the ATTACK strategy.
                    candidate.setAccessible(true);
                    Object value = candidate.get(null);
                    PlayerInteractEntityC2SPacket probe =
                        (PlayerInteractEntityC2SPacket) ctor.newInstance(
                            0, false, value);
                    boolean[] isAttack = new boolean[1];
                    probe.handle(new PlayerInteractEntityC2SPacket.Handler()
                    {
                        @Override
                        public void interact(Hand hand) { }

                        @Override
                        public void interactAt(Hand hand, Vec3d pos) { }

                        @Override
                        public void attack()
                        {
                            isAttack[0] = true;
                        }
                    });
                    if (isAttack[0])
                    {
                        attack = candidate;
                        break;
                    }
                }
            }

            if (attack == null)
            {
                throw new NoSuchFieldException(
                        "PlayerInteractEntityC2SPacket attack handler");
            }

            attack.setAccessible(true);
            ATTACK_TYPE_HANDLER = attack.get(null);
            ATTACK_CONSTRUCTOR =
                    (Constructor<PlayerInteractEntityC2SPacket>) ctor;
            ATTACK_CONSTRUCTOR.setAccessible(true);
        }
        catch (ReflectiveOperationException e)
        {
            throw new ExceptionInInitializerError(e);
        }
    }

    @SuppressWarnings("unchecked")
    public static Set<Class<? extends Packet<?>>> getAllPackets()
    {
        Set<Class<? extends Packet<?>>> result = new HashSet<>();
        for (Class<?> registry : new Class<?>[]{
                PlayPackets.class, CommonPackets.class, ConfigPackets.class,
                HandshakePackets.class, LoginPackets.class,
                PingPackets.class, StatusPackets.class})
        {
            for (Field field : registry.getDeclaredFields())
            {
                if (field.getType() != Packet.class
                        && field.getType() !=
                            net.minecraft.network.packet.PacketType.class)
                {
                    continue;
                }

                Type generic = field.getGenericType();
                if (!(generic instanceof ParameterizedType))
                {
                    continue;
                }

                Type argument = ((ParameterizedType) generic)
                        .getActualTypeArguments()[0];
                if (argument instanceof Class<?>)
                {
                    result.add((Class<? extends Packet<?>>) argument);
                }
            }
        }

        return result;
    }

    public static void handlePosLook(PlayerPositionLookS2CPacket packetIn,
                                     Entity entity,
                                     boolean noRotate)
    {
        handlePosLook(packetIn, entity, noRotate, false);
    }

    public static void handlePosLook(PlayerPositionLookS2CPacket packet,
                                     Entity entity,
                                     boolean noRotate,
                                     boolean event)
    {
        EntityPosition resolved = EntityPosition.apply(
                EntityPosition.fromEntity(entity),
                packet.change(),
                packet.relatives());

        float yaw   = resolved.yaw();
        float pitch = resolved.pitch();

        entity.setVelocity(resolved.deltaMovement());
        entity.setPosition(resolved.position());
        entity.setYaw(noRotate ? entity.getYaw() : yaw);
        entity.setPitch(noRotate ? entity.getPitch() : pitch);

        Packet<?> confirm = new TeleportConfirmC2SPacket(packet.teleportId());
        PlayerMoveC2SPacket posRot = positionRotation(entity.getX(),
                entity.getBoundingBox().minY,
                entity.getZ(),
                yaw,
                pitch,
                false);

        if (event)
        {
            NetworkUtil.send(confirm);
            Managers.ROTATION.setBlocking(true);
            try
            {
                NetworkUtil.send(posRot);
            }
            finally
            {
                Managers.ROTATION.setBlocking(false);
            }
        }
        else
        {
            NetworkUtil.sendPacketNoEvent(confirm);
            NetworkUtil.sendPacketNoEvent(posRot);
        }

        // might be called async
        mc.execute(PacketUtil::loadTerrain);
    }

    /**
     * Builds a digging packet with the sequence required by 1.19+ servers.
     * Vanilla only sequences START/STOP; ABORT and the other actions use the
     * default sequence, so that behaviour is preserved here as well.
     */
    public static PlayerActionC2SPacket actionPacket(
            PlayerActionC2SPacket.Action action,
            BlockPos pos,
            Direction facing)
    {
        if (action == PlayerActionC2SPacket.Action.START_DESTROY_BLOCK
                || action == PlayerActionC2SPacket.Action.STOP_DESTROY_BLOCK)
        {
            return new PlayerActionC2SPacket(action, pos, facing, nextSequence());
        }

        return new PlayerActionC2SPacket(action, pos, facing);
    }

    public static void startDigging(BlockPos pos, Direction facing)
    {
        NetworkUtil.send(actionPacket(
                PlayerActionC2SPacket.Action.START_DESTROY_BLOCK,
                pos, facing));
    }

    public static void stopDigging(BlockPos pos, Direction facing)
    {
        NetworkUtil.send(actionPacket(
                PlayerActionC2SPacket.Action.STOP_DESTROY_BLOCK,
                pos, facing));
    }

    public static void loadTerrain()
    {
        // This might get called asynchronously so better be safe
        mc.execute(() ->
        {
            if (mc.player != null
                    && !((INetHandlerPlayClient) mc.player.networkHandler)
                            .isDoneLoadingTerrain())
            {
                mc.player.lastX = mc.player.getX();
                mc.player.lastY = mc.player.getY();
                mc.player.lastZ = mc.player.getZ();
                ((INetHandlerPlayClient) mc.player.networkHandler)
                        .setDoneLoadingTerrain(true);

                mc.setScreen(null);
            }
        });
    }

    /**
     * Produces a packet that attacks the entity with the given id.
     *
     * @param id the id the packet should attack.
     * @return a packet that will attack the entity when send.
     */
    public static PlayerInteractEntityC2SPacket attackPacket(int id)
    {
        try
        {
            return ATTACK_CONSTRUCTOR.newInstance(id,
                    mc.player != null && mc.player.isSneaking(),
                    ATTACK_TYPE_HANDLER);
        }
        catch (InstantiationException | IllegalAccessException
                | InvocationTargetException e)
        {
            throw new IllegalStateException(
                    "Failed to create an attack packet for id " + id, e);
        }
    }

    public static void sneak(boolean sneak)
    {
        PlayerInput input = mc.player.input.playerInput;
        PingBypass.sendToActualServer(new PlayerInputC2SPacket(
                new PlayerInput(input.forward(),
                                input.backward(),
                                input.left(),
                                input.right(),
                                input.jump(),
                                sneak,
                                input.sprint())));
    }

    public static void attack(Entity entity)
    {
        NetworkUtil.send(PlayerInteractEntityC2SPacket.attack(
                entity, mc.player.isSneaking()));
        NetworkUtil.send(new HandSwingC2SPacket(Hand.MAIN_HAND));
    }

    public static void attack(int id)
    {
        NetworkUtil.send(attackPacket(id));
        NetworkUtil.send(new HandSwingC2SPacket(Hand.MAIN_HAND));
    }

    public static void swing(int slot)
    {
        NetworkUtil.send(new HandSwingC2SPacket(InventoryUtil.getHand(slot)));
    }

    public static void place(BlockPos on,
                             Direction facing,
                             int slot,
                             float x,
                             float y,
                             float z)
    {
        place(on, facing, InventoryUtil.getHand(slot), x, y, z);
    }

    /**
     * Returns the next vanilla interaction sequence. Since 1.19 every
     * block-interaction packet carries one; reusing 0 makes strict servers
     * treat custom placements as duplicate/stale interactions.
     */
    public static int nextSequence()
    {
        if (!(mc.world instanceof IClientWorldPendingUpdates accessor))
        {
            return 0;
        }

        PendingUpdateManager manager = accessor.getPendingUpdateManager();
        synchronized (manager)
        {
            try
            {
                return manager.incrementSequence().getSequence();
            }
            finally
            {
                manager.close();
            }
        }
    }

    public static PlayerInteractBlockC2SPacket placePacket(Hand hand,
                                                           BlockHitResult hit)
    {
        return new PlayerInteractBlockC2SPacket(hand, hit, nextSequence());
    }

    public static void place(BlockPos on,
                             Direction facing,
                             Hand hand,
                             float x,
                             float y,
                             float z)
    {
        Vec3d hit = new Vec3d(on.getX() + x, on.getY() + y, on.getZ() + z);
        NetworkUtil.send(placePacket(hand,
                new BlockHitResult(hit, facing, on, false)));
    }

    public static void teleport(int id)
    {
        NetworkUtil.send(new TeleportConfirmC2SPacket(id));
    }

    public static void sendAction(ClientCommandC2SPacket.Mode action)
    {
        PingBypass.sendToActualServer(
                new ClientCommandC2SPacket(mc.player, action));
    }

    public static void click(int windowIdIn,
                             int slotIdIn,
                             int usedButtonIn,
                             ClickType modeIn,
                             ItemStack clickedItemIn,
                             short actionNumberIn)
    {
        ItemStackHash cursor = clickedItemIn == null
                ? ItemStackHash.EMPTY
                : ItemStackHash.fromItemStack(
                    clickedItemIn, mc.player.networkHandler.getComponentHasher());
        NetworkUtil.send(new ClickSlotC2SPacket(windowIdIn,
                                                mc.player.currentScreenHandler
                                                    .getRevision(),
                                                (short) slotIdIn,
                                                (byte) usedButtonIn,
                                                SlotActionType(modeIn),
                                                Int2ObjectMaps.emptyMap(),
                                                cursor));
    }

    private static net.minecraft.screen.slot.SlotActionType SlotActionType(
            ClickType modeIn)
    {
        // The legacy inventory `ClickType.PICKUP` maps to the modern
        // SlotActionType.PICKUP; the modern util ClickType only distinguishes
        // the physical left/right button used for that action.
        return modeIn == ClickType.RIGHT
                ? net.minecraft.screen.slot.SlotActionType.PICKUP
                : net.minecraft.screen.slot.SlotActionType.PICKUP;
    }

    /*--------------- Utility for creating CPacketPlayers ---------------*/

    public static PlayerMoveC2SPacket onGround(boolean onGround)
    {
        return new PlayerMoveC2SPacket.OnGroundOnly(onGround, false);
    }

    public static PlayerMoveC2SPacket position(double x, double y, double z)
    {
        return position(x, y, z, mc.player.isOnGround());
    }

    public static PlayerMoveC2SPacket position(double x,
                                               double y,
                                               double z,
                                               boolean onGround)
    {
        return new PlayerMoveC2SPacket.PositionAndOnGround(
                x, y, z, onGround, false);
    }

    public static PlayerMoveC2SPacket rotation(float yaw,
                                               float pitch,
                                               boolean onGround)
    {
        return new PlayerMoveC2SPacket.LookAndOnGround(
                yaw, pitch, onGround, false);
    }

    public static PlayerMoveC2SPacket positionRotation(double x,
                                                       double y,
                                                       double z,
                                                       float yaw,
                                                       float pitch,
                                                       boolean onGround)
    {
        return new PlayerMoveC2SPacket.Full(
                x, y, z, yaw, pitch, onGround, false);
    }

    /*--------------- Utility for sending CPacketPlayers ---------------*/

    public static void doY(double y, boolean onGround)
    {
        doY(mc.player, y, onGround);
    }

    public static void doY(Entity entity, double y, boolean onGround)
    {
        doPosition(entity.getX(), y, entity.getZ(), onGround);
    }

    public static void doPosition(double x,
                                  double y,
                                  double z,
                                  boolean onGround)
    {
        PlayerMoveC2SPacket packet = position(x, y, z, onGround);
        PingBypass.mayAuthorize(packet);
        NetworkUtil.send(packet);
    }

    public static void doPositionNoEvent(double x,
                                         double y,
                                         double z,
                                         boolean onGround)
    {
        NetworkUtil.sendPacketNoEvent(position(x, y, z, onGround));
    }

    public static void doRotation(float yaw,
                                  float pitch,
                                  boolean onGround)
    {
        PlayerMoveC2SPacket packet = rotation(yaw, pitch, onGround);
        PingBypass.mayAuthorize(packet);
        NetworkUtil.send(packet);
    }

    /**
     * Sends a real look packet for an interaction target. Strict servers need
     * to see the player looking at the block/entity that is being used; a
     * later motion packet with a spoofed yaw is not enough.
     */
    public static void doRotation(float[] rotations)
    {
        if (mc.player != null && rotations != null && rotations.length >= 2)
        {
            float[] fixed = RotationUtil.fixRotation(new float[]{rotations[0], rotations[1]});
            doRotation(fixed[0], fixed[1], mc.player.isOnGround());
        }
    }

    /** Looks at a world-space point before an interaction. */
    public static void doRotation(Vec3d point)
    {
        if (mc.player != null && point != null)
        {
            doRotation(RotationUtil.getRotations(point));
        }
    }

    /** Looks at the center of a block before an interaction. */
    public static void doRotation(BlockPos pos)
    {
        if (mc.player != null && pos != null)
        {
            doRotation(new Vec3d(pos.getX() + 0.5,
                                 pos.getY() + 0.5,
                                 pos.getZ() + 0.5));
        }
    }

    /** Looks at an entity before attacking or interacting with it. */
    public static void doRotation(Entity entity)
    {
        if (mc.player != null && entity != null)
        {
            doRotation(RotationUtil.getRotations(entity));
        }
    }

    /** Looks at the center of a block face before an interaction. */
    public static void doRotation(BlockPos pos, Direction facing)
    {
        if (mc.player != null && pos != null)
        {
            doRotation(RotationUtil.getRotations(pos, facing));
        }
    }

    /**
     * Sends a look packet that the module's own RotationCanceller must not
     * swallow. Used for the real rotations that precede direct interactions.
     */
    public static void doRotationUncancelled(float[] rotations)
    {
        boolean previous = Managers.ROTATION.isBlocking();
        Managers.ROTATION.setBlocking(true);
        try
        {
            doRotation(rotations);
        }
        finally
        {
            Managers.ROTATION.setBlocking(previous);
        }
    }

    public static void doRotationUncancelled(Vec3d point)
    {
        if (mc.player != null && point != null)
        {
            doRotationUncancelled(RotationUtil.getRotations(point));
        }
    }

    public static void doRotationUncancelled(Entity entity)
    {
        if (mc.player != null && entity != null)
        {
            doRotationUncancelled(RotationUtil.getRotations(entity));
        }
    }

    public static void doPosRot(double x,
                                double y,
                                double z,
                                float yaw,
                                float pitch,
                                boolean onGround)
    {
        PlayerMoveC2SPacket packet =
                positionRotation(x, y, z, yaw, pitch, onGround);
        PingBypass.mayAuthorize(packet);
        NetworkUtil.send(packet);
    }

    public static void doPosRotNoEvent(double x,
                                       double y,
                                       double z,
                                       float yaw,
                                       float pitch,
                                       boolean onGround)
    {
        NetworkUtil.sendPacketNoEvent(
                positionRotation(x, y, z, yaw, pitch, onGround));
    }

}

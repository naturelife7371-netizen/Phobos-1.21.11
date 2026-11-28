package me.earth.earthhack.impl.commands.packet;

import com.mojang.authlib.GameProfile;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import me.earth.earthhack.api.command.Command;
import me.earth.earthhack.api.command.Completer;
import me.earth.earthhack.api.command.PossibleInputs;
import me.earth.earthhack.api.event.bus.instance.Bus;
import me.earth.earthhack.api.util.TextUtil;
import me.earth.earthhack.api.util.interfaces.Globals;
import me.earth.earthhack.impl.Earthhack;
import me.earth.earthhack.impl.commands.packet.arguments.*;
import me.earth.earthhack.impl.commands.packet.array.ByteArrayArgument;
import me.earth.earthhack.impl.commands.packet.array.FunctionArrayArgument;
import me.earth.earthhack.impl.commands.packet.array.IntArrayArgument;
import me.earth.earthhack.impl.commands.packet.array.ShortArrayArgument;
import me.earth.earthhack.impl.commands.packet.exception.ArgParseException;
import me.earth.earthhack.impl.commands.packet.factory.DefaultFactory;
import me.earth.earthhack.impl.commands.packet.factory.PacketFactory;
import me.earth.earthhack.impl.commands.packet.factory.playerlistheaderfooter.SPacketPlayerListHeaderFooterFactory;
import me.earth.earthhack.impl.commands.packet.factory.playerlistitem.SPacketPlayerListItemFactory;
import me.earth.earthhack.impl.commands.packet.generic.*;
import me.earth.earthhack.impl.commands.util.CommandDescriptions;
import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.util.mcp.MappingProvider;
import me.earth.earthhack.impl.util.text.ChatUtil;
import me.earth.earthhack.impl.util.text.TextColor;
import me.earth.earthhack.pingbypass.PingBypass;
import net.minecraft.advancement.Advancement;
import net.minecraft.advancement.AdvancementProgress;
import net.minecraft.block.Block;
import net.minecraft.component.type.MapIdComponent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.damage.DamageTracker;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.decoration.painting.PaintingEntity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerAbilities;
import net.minecraft.util.ClickType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.message.ChatVisibility;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.particle.ParticleType;
import net.minecraft.recipe.Recipe;
import net.minecraft.registry.Registries;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.PlayPackets;
import net.minecraft.network.packet.CommonPackets;
import net.minecraft.network.packet.ConfigPackets;
import net.minecraft.network.packet.HandshakePackets;
import net.minecraft.network.packet.LoginPackets;
import net.minecraft.network.packet.PingPackets;
import net.minecraft.network.packet.StatusPackets;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.listener.ServerPlayPacketListener;
import net.minecraft.network.packet.c2s.play.*;
import net.minecraft.network.packet.c2s.common.*;
import net.minecraft.network.packet.s2c.play.*;
import net.minecraft.network.packet.s2c.common.*;

import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.scoreboard.ScoreboardEntry;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.Team;
import net.minecraft.stat.Stat;
import net.minecraft.util.*;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.*;
import net.minecraft.client.network.*;
import net.minecraft.network.listener.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.message.MessageType;
import net.minecraft.text.Text;
import net.minecraft.world.*;
import net.minecraft.world.border.*;
import net.minecraft.world.chunk.*;
import net.minecraft.world.border.WorldBorder;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.item.map.MapDecoration;
import net.minecraft.item.map.MapState;

import javax.crypto.SecretKey;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.security.PublicKey;
import java.util.*;
import java.util.function.Function;

// TODO: Deobfuscate in VANILLA!!!
public class PacketCommandImpl extends Command implements Globals, PacketCommand
{
    private final Map<Class<? extends Packet<?>>, List<GenericArgument<?>>>
            generics;
    private final Map<Class<? extends Packet<?>>, PacketFactory>
            custom;
    private final Set<Class<? extends Packet<?>>>
            packets;
    private final Map<Class<?>, PacketArgument<?>>
            arguments;
    private final PacketFactory
            default_factory;

    public PacketCommandImpl()
    {
        super(new String[][]{{"packet"}, {"packet"}, {"index"}, {"arguments"}});
        CommandDescriptions.register(this, "Send/receive packets.");
        custom    = new HashMap<>();
        generics  = new HashMap<>();
        arguments = new HashMap<>();
        packets   = new HashSet<>();
        default_factory = new DefaultFactory(this);
        setup();
    }

    @Override
    @SuppressWarnings("unchecked")
    public void execute(String[] args)
    {
        if (args == null || args.length == 1)
        {
            ChatUtil.sendMessage("<PacketCommand> Use this command to" +
                    " send/receive a Packet. Remember to maybe escape your " +
                    "arguments with \", Arrays and Collection arguments are" +
                    " seperated by ], Map.Entries by ). This command should" +
                    " only be used if you know what you are doing!");
            return;
        }

        if (mc.player == null || mc.world == null)
        {
            ChatUtil.sendMessage(TextColor.RED
                    + "This command can only be used while ingame!");
            return;
        }

        Class<? extends Packet<?>> packetType = getPacket(args[1]);
        if (packetType == null)
        {
            ChatUtil.sendMessage(TextColor.RED
                    + "Couldn't find packet: "
                    + TextColor.WHITE
                    + args[1]
                    + TextColor.RED + "!");
            return;
        }

        Type type = getNetHandlerType(packetType);
        if (type != ClientPlayPacketListener.class
                && type != ServerPlayPacketListener.class)
        {
            ChatUtil.sendMessage(TextColor.RED + "Packet "
                    + TextColor.WHITE + packetType.getName()
                    + TextColor.RED + " has unknown NetHandler type: "
                    + TextColor.WHITE + type + TextColor.RED + "!");
            return;
        }

        if (args.length == 2)
        {
            ChatUtil.sendMessage(
                    TextColor.RED + "Please specify a constructor index!");
            return;
        }

        PacketFactory gen = custom.getOrDefault(packetType, default_factory);
        Packet<?> packet;

        try
        {
            packet = gen.create(packetType, args);
        }
        catch (ArgParseException e)
        {
            ChatUtil.sendMessage(TextColor.RED + e.getMessage());
            return;
        }

        if (packet == null)
        {
            ChatUtil.sendMessage(TextColor.RED + "Packet for "
                    + TextColor.WHITE + MappingProvider.simpleName(packetType)
                    + TextColor.RED + " was null?!");
            return;
        }

        if (type == ServerPlayPacketListener.class)
        {
            ChatUtil.sendMessage(TextColor.GREEN + "Sending packet "
                    + TextColor.WHITE + MappingProvider.simpleName(packetType)
                    + TextColor.GREEN + " to server!");
            try
            {
                PingBypass.sendToActualServer(packet);
            }
            catch (Throwable t)
            {
                ChatUtil.sendMessage(TextColor.RED
                        + "An error occurred while sending packet "
                        + TextColor.WHITE
                        + MappingProvider.simpleName(packetType)
                        + TextColor.RED + ": " + t.getMessage());
                t.printStackTrace();
            }
        }
        else
        {
            ChatUtil.sendMessage(TextColor.GREEN
                    + "Attempting to receive packet "
                    + TextColor.WHITE + MappingProvider.simpleName(packetType)
                    + TextColor.GREEN + "!");

            try
            {
                // 1.21.11 packets are immutable codec based classes; there is
                // no writePacketData/readPacketData round trip to normalise
                // the fields constructed by a constructor.
                PacketEvent.Receive<?> event = new PacketEvent.Receive<>(
                        packet, mc.player.networkHandler.getConnection());
                Bus.EVENT_BUS.post(event, packet.getClass());
                if (event.isCancelled())
                {
                    ChatUtil.sendMessage(
                        TextColor.RED + "The packet "
                            + TextColor.WHITE
                            + MappingProvider.simpleName(packetType)
                            + TextColor.RED + " got cancelled!");
                }
                else
                {
                    ((Packet<ClientPlayPacketListener>) packet)
                            .apply(mc.player.networkHandler);
                    for (Runnable runnable : event.getPostEvents())
                    {
                        runnable.run();
                    }
                }
            }
            catch (Throwable t)
            {
                ChatUtil.sendMessage(TextColor.RED
                        + "An error occurred while receiving packet "
                        + TextColor.WHITE
                        + MappingProvider.simpleName(packetType)
                        + TextColor.RED + ": " + t.getMessage());
                t.printStackTrace();
            }
        }
    }

    @Override
    public PossibleInputs getPossibleInputs(String[] args)
    {
        PossibleInputs inputs = PossibleInputs.empty();
        if (mc.world == null || mc.player == null)
        {
            return inputs.setRest(TextColor.RED
                    + " <This command can only be used while ingame!>");
        }

        if (args.length <= 1 || args[1].isEmpty())
        {
            return super.getPossibleInputs(args);
        }

        Class<? extends Packet<?>> packet = getPacket(args[1]);
        if (packet == null)
        {
            return inputs.setRest(TextColor.RED + " not found!");
        }

        PacketFactory factory = custom.getOrDefault(packet, default_factory);
        return factory.getInputs(packet, args);
    }

    @Override
    public Completer onTabComplete(Completer completer)
    {
        String[] args = completer.getArgs();
        if (args != null && args.length >= 2)
        {
            Class<? extends Packet<?>> p = getPacket(args[1]);
            PacketFactory factory = custom.getOrDefault(p, default_factory);
            switch (factory.onTabComplete(completer))
            {
                case PASS:
                    break;
                case RETURN:
                    return completer;
                case SUPER:
                    return super.onTabComplete(completer);
                default:
            }
        }

        if (completer.isSame())
        {
            return completer;
        }

        return super.onTabComplete(completer);
    }

    public void addGeneric(Class<? extends Packet<?>> type,
                           GenericArgument<?> argument)
    {
        generics.computeIfAbsent(type, v -> new ArrayList<>()).add(argument);
    }

    public <T extends Packet<?>> void addCustom(Class<T> type,
                                                PacketFactory factory)
    {
        custom.put(type, factory);
    }

    public <T> void addArgument(Class<T> type, PacketArgument<T> argument)
    {
        arguments.put(type, argument);
    }

    public void addPacket(Class<? extends Packet<?>> packet)
    {
        packets.add(packet);
    }

    @Override
    public Class<? extends Packet<?>> getPacket(String name)
    {
        for (Class<? extends Packet<?>> packet : packets)
        {
            if (TextUtil.startsWith(getName(packet), name))
            {
                return packet;
            }
        }

        return null;
    }

    @Override
    public Map<Class<? extends Packet<?>>,List<GenericArgument<?>>> getGenerics()
    {
        return generics;
    }

    @Override
    public Map<Class<? extends Packet<?>>, PacketFactory> getCustom()
    {
        return custom;
    }

    @Override
    public Set<Class<? extends Packet<?>>> getPackets()
    {
        return packets;
    }

    @Override
    public Map<Class<?>, PacketArgument<?>> getArguments()
    {
        return arguments;
    }

    @Override
    public String getName(Class<? extends Packet<?>> packet)
    {
        String simpleName = MappingProvider.simpleName(packet);
        if (packet.getSuperclass() != Object.class)
        {
            simpleName = MappingProvider.simpleName(packet.getSuperclass())
                    + "-" + simpleName;
        }

        return simpleName;
    }

    @SuppressWarnings("unchecked")
    private void setup()
    {
        addCustom(PlayerListHeaderS2CPacket.class,
                new SPacketPlayerListHeaderFooterFactory(this));
        addCustom(PlayerListS2CPacket.class,
                new SPacketPlayerListItemFactory(this));

        addArgument(boolean.class, new BooleanArgument());
        addArgument(int.class, new IntArgument());
        addArgument(float.class, new FloatArgument());
        addArgument(short.class, new ShortArgument());
        addArgument(long.class, new LongArgument());
        addArgument(double.class, new DoubleArgument());
        addArgument(byte.class, new ByteArgument());

        addArgument(String.class, new StringArgument());
        addArgument(BlockPos.class, new BlockPosArgument());
        addArgument(Vec3d.class, new Vec3dArgument());
        addArgument(Chunk.class, new ChunkArgument());

        addArgument(UUID.class, new UUIDArgument());
        addArgument(GameProfile.class, new GameProfileArgument());
        addArgument(Identifier.class, new ResourceLocationArgument());

        addArgument(NbtCompound.class, new NBTTagCompoundArgument());
        addArgument(World.class, new WorldArgument());
        addArgument(Text.class, new TextComponentArgument());
        addArgument(PacketByteBuf.class, new PacketBufferArgument());
        addArgument(Item.class, new ItemArgument());
        addArgument(ItemStack.class, new ItemStackArgument());
        addArgument(Block.class, new BlockArgument());
        addArgument(StatusEffect.class, new PotionArgument());
        addArgument(StatusEffectInstance.class, new PotionEffectArgument());
        addArgument(SoundEvent.class, new SoundEventArgument());
        addArgument(PlayerAbilities.class, new PlayerCapabilitiesArgument());
        addArgument(Recipe.class, new RecipeArgument());

        addArgument(Entity.class, new EntityArgument());
        addArgument(ExperienceOrbEntity.class, new EntityXPOrbArgument());
        addArgument(PlayerEntity.class, new EntityPlayerArgument());
        addArgument(PaintingEntity.class, new EntityPaintingArgument());
        addArgument(LivingEntity.class, new EntityLivingBaseArgument());
        addArgument(EntityAttributeInstance.class, new AttributeArgument());

        addArgument(PlayerListS2CPacket.Action.class,
                new EnumArgument<>(PlayerListS2CPacket.Action.class));
        addArgument(TeamS2CPacket.Operation.class,
                new EnumArgument<>(TeamS2CPacket.Operation.class));
        addArgument(net.minecraft.network.packet.s2c.play.PositionFlag.class,
                new EnumArgument<>(
                    net.minecraft.network.packet.s2c.play.PositionFlag.class));

        addArgument(EquipmentSlot.class,
                new EnumArgument<>(EquipmentSlot.class));
        addArgument(Difficulty.class,
                new EnumArgument<>(Difficulty.class));
        addArgument(ParticleType.class,
                (PacketArgument) new ParticleTypeArgument());
        addArgument(SoundCategory.class,
                new EnumArgument<>(SoundCategory.class));
        addArgument(EnumConnectionState.class,
                new EnumArgument<>(EnumConnectionState.class));

        addArgument(ClientStatusC2SPacket.Mode.class,
                new EnumArgument<>(ClientStatusC2SPacket.Mode.class));
        addArgument(ClientCommandC2SPacket.Mode.class,
                new EnumArgument<>(ClientCommandC2SPacket.Mode.class));
        addArgument(PlayerActionC2SPacket.Action.class,
                new EnumArgument<>(PlayerActionC2SPacket.Action.class));
        addArgument(net.minecraft.network.packet.c2s.common
                        .ResourcePackStatusC2SPacket.Status.class,
                new EnumArgument<>(net.minecraft.network.packet.c2s.common
                        .ResourcePackStatusC2SPacket.Status.class));
        addArgument(AdvancementTabC2SPacket.Action.class,
                new EnumArgument<>(AdvancementTabC2SPacket.Action.class));

        addArgument(Direction.class,
                new EnumArgument<>(Direction.class));
        addArgument(ClickType.class,
                new EnumArgument<>(ClickType.class));
        addArgument(Hand.class,
                new EnumArgument<>(Hand.class));
        addArgument(ChatVisibility.class,
                new EnumArgument<>(ChatVisibility.class));
        addArgument(Hand.class,
                new EnumArgument<>(Hand.class));
        addArgument(ChatType.class,
                new EnumArgument<>(ChatType.class));
        addArgument(GameMode.class,
                new EnumArgument<>(GameMode.class));
        addArgument(MapDecoration.class, new MapDecorationArgument());
        addArgument(Advancement.class, new AdvancementArgument());

        // Useless Arguments
        addArgument(DefaultedList.class, new NonNullListArgument());
        addArgument(Map.class, new MapArgument());
        addArgument(List.class, new ListArgument());
        addArgument(Collection.class, new CollectionArgument());
        addArgument(Set.class, new SetArgument());
        addArgument(Iterable.class, new IterableArgument());
        addArgument(SecretKey.class, new SecretKeyArgument());
        addArgument(PublicKey.class, new PublicKeyArgument());

        addArgument(WorldBorder.class, new WorldBorderArgument());
        addArgument(BossBar.class, new BossInfoArgument());
        addArgument(ScoreboardObjective.class, new ScoreObjectiveArgument());
        addArgument(DamageTracker.class, new CombatTrackerArgument());
        addArgument(DataTracker.class, new EntityDataMangerArgument());
        addArgument(ScoreboardEntry.class, new ScoreArgument());
        addArgument(Team.class, new ScorePlayerTeamArgument());

        addArgument(ServerInfo.class,
                new ServerStatusResponseArgument());

        arguments.put(int[].class, new IntArrayArgument());
        arguments.put(byte[].class, new ByteArrayArgument());
        arguments.put(short[].class, new ShortArrayArgument());
        arguments.put(String[].class,
            new FunctionArrayArgument<>(
                String[].class, getArgument(String.class), String[]::new));
        arguments.put(Text[].class,
            new FunctionArrayArgument<>(
                Text[].class, getArgument(Text.class),
                    Text[]::new));
        // 1.21.11 packets use different constructors to 1.12.2. Register
        // the same collection/map parsers against the modern constructors.
        registerGeneric(TeamS2CPacket.class,
            new Class<?>[]{String.class, int.class, Optional.class,
                           Collection.class},
            ctr -> new GenericCollectionArgument<>(ctr, 3,
                    getArgument(String.class)));
        registerGeneric(TeamS2CPacket.class,
            new Class<?>[]{String.class, int.class, Optional.class,
                           Collection.class},
            ctr -> new OptionalTeamArgument(ctr, 2,
                    getArgument(Team.class)));

        registerGeneric(AdvancementUpdateS2CPacket.class,
            new Class<?>[]{boolean.class, Collection.class, Set.class,
                           Map.class, boolean.class},
            ctr -> new GenericSetArgument<>(ctr, 2,
                    getArgument(Identifier.class)));
        registerGeneric(AdvancementUpdateS2CPacket.class,
            new Class<?>[]{boolean.class, Collection.class, Set.class,
                           Map.class, boolean.class},
            ctr -> new GenericMapArgument<Identifier, AdvancementProgress,
                        HashMap<Identifier, AdvancementProgress>>(
                    HashMap.class, ctr, 3, new ResourceLocationArgument(),
                    new AdvancementProgressArgument()));

        registerGeneric(EntityAttributesS2CPacket.class,
            new Class<?>[]{int.class, Collection.class},
            ctr -> new GenericCollectionArgument<>(ctr, 1,
                    getArgument(EntityAttributeInstance.class)));

        registerGeneric(PlayerPositionLookS2CPacket.class,
            new Class<?>[]{int.class,
                           net.minecraft.entity.EntityPosition.class,
                           Set.class},
            ctr -> new GenericSetArgument<>(ctr, 2,
                new EnumArgument<>(net.minecraft.network.packet.s2c.play
                        .PositionFlag.class)));

        registerGeneric(InventoryS2CPacket.class,
            new Class<?>[]{int.class, int.class, List.class, ItemStack.class},
            ctr -> new GenericListArgument<>(ctr, 2,
                    getArgument(ItemStack.class)));

        registerGeneric(MapUpdateS2CPacket.class,
            new Class<?>[]{MapIdComponent.class, byte.class, boolean.class,
                           Collection.class, MapState.UpdateData.class},
            ctr -> new GenericCollectionArgument<>(ctr, 3,
                    getArgument(MapDecoration.class)));

        registerGeneric(StatisticsS2CPacket.class,
            new Class<?>[]{Object2IntMap.class},
            ctr -> new GenericMapArgument<Stat, Integer,
                        Object2IntMap<Stat>>(
                    Object2IntMap.class, ctr, 0,
                    new StatBaseArgument(), new IntArgument())
            {
                @Override
                @SuppressWarnings("unchecked")
                protected Object2IntMap<Stat> create()
                {
                    return new Object2IntOpenHashMap<>();
                }
            });

        for (Class<? extends Packet<?>> packet : getAllPackets())
        {
            Type netHandler = getNetHandlerType(packet);
            if (netHandler != ClientPlayPacketListener.class
                    && netHandler != ServerPlayPacketListener.class)
            {
                continue;
            }

            if (!custom.containsKey(packet))
            {
                for (Constructor<?> ctr : packet.getDeclaredConstructors())
                {
                    for (Class<?> type : ctr.getParameterTypes())
                    {
                        if (!arguments.containsKey(type))
                        {
                            Earthhack.getLogger().debug(
                                    "<PacketCommand>" +
                                            " No Argument found for: "
                                            + type.getName()
                                            + " in "
                                            + packet.getName());
                        }
                    }
                }
            }

            for (Class<? extends Packet<?>> alreadyExisting : packets)
            {
                if (alreadyExisting.getSimpleName()
                                   .equals(packet.getSimpleName())
                        && !alreadyExisting.equals(packet))
                {
                    Earthhack.getLogger().warn(alreadyExisting.getName()
                            + " SimpleName clashes with: " + packet.getName());
                }
            }

            addPacket(packet);
        }
    }

    @SuppressWarnings("unchecked")
    private <T> PacketArgument<T> getArgument(Class<T> clazz)
    {
        return (PacketArgument<T>) arguments.get(clazz);
    }

    private void registerGeneric(Class<? extends Packet<?>> packet,
                                 Class<?>[] params,
                                 Function<Constructor<?>, GenericArgument<?>>
                                     factory)
    {
        try
        {
            addGeneric(packet, factory.apply(
                    packet.getDeclaredConstructor(params)));
        }
        catch (NoSuchMethodException e)
        {
            Earthhack.getLogger().warn("<PacketCommand> No constructor "
                    + Arrays.toString(params) + " in " + packet.getName());
        }
    }

    /**
     * Replaces PacketUtil.getAllPackets() which still targets the 1.12.2
     * EnumConnectionState registry. Every registered packet type in
     * 1.21.11 is a static PacketType field on one of the packet registries.
     */
    @SuppressWarnings("unchecked")
    private static Set<Class<? extends Packet<?>>> getAllPackets()
    {
        Set<Class<? extends Packet<?>>> result = new HashSet<>();
        for (Class<?> registry : new Class<?>[]{
                PlayPackets.class, CommonPackets.class, ConfigPackets.class,
                HandshakePackets.class, LoginPackets.class,
                PingPackets.class, StatusPackets.class})
        {
            for (Field field : registry.getDeclaredFields())
            {
                if (field.getType() !=
                        net.minecraft.network.packet.PacketType.class)
                {
                    continue;
                }

                Type generic = field.getGenericType();
                if (generic instanceof ParameterizedType)
                {
                    Type argument = ((ParameterizedType) generic)
                                        .getActualTypeArguments()[0];
                    if (argument instanceof Class<?>)
                    {
                        result.add((Class<? extends Packet<?>>) argument);
                    }
                }
            }
        }

        return result;
    }

    private Type getNetHandlerType(Class<? extends Packet<?>> packet)
    {
        Class<?> clazz = packet;

        do
        {
            Type[] types = clazz.getGenericInterfaces();
            for (Type genericInterface : types)
            {
                if (genericInterface instanceof ParameterizedType
                        && ((ParameterizedType) genericInterface)
                                        .getRawType() == Packet.class)
                {
                    for (Type type : ((ParameterizedType) genericInterface)
                                                .getActualTypeArguments())
                    {
                        return type;
                    }
                }
            }

            clazz = clazz.getSuperclass();
        }
        while (clazz != Object.class);

        return null;
    }

    /**
     * ChatType was an enum in 1.12.2 but is a registry in 1.21.11. Keeping
     * the old names here preserves the legacy packet argument parser.
     */
    private enum ChatType
    {
        CHAT,
        SYSTEM,
        GAME_INFO
    }

    /**
     * EnumConnectionState was replaced by packet registries in 1.21.11.
     * The old constants are retained for the legacy packet argument parser.
     */
    private enum EnumConnectionState
    {
        HANDSHAKING,
        STATUS,
        LOGIN,
        PLAY
    }

    /**
     * EnumParticleTypes became the ParticleType registry. This parser
     * accepts the modern Identifier form while keeping the old argument
     * type key.
     */
    private static final class ParticleTypeArgument
            extends AbstractArgument<ParticleType<?>>
    {
        private ParticleTypeArgument()
        {
            super(ParticleType.class);
        }

        @Override
        @SuppressWarnings("unchecked")
        public ParticleType<?> fromString(String argument)
                throws ArgParseException
        {
            Identifier id = Identifier.tryParse(argument);
            ParticleType<?> type = id == null ? null : Registries.PARTICLE_TYPE
                    .getOptionalValue(id).orElse(null);
            if (type == null)
            {
                throw new ArgParseException(
                        "Couldn't parse ParticleType from "
                                + argument + "!");
            }

            return type;
        }

        @Override
        public PossibleInputs getPossibleInputs(String argument)
        {
            PossibleInputs inputs = PossibleInputs.empty();
            if (argument == null || argument.isEmpty())
            {
                return inputs.setRest("<ParticleType>");
            }

            for (Identifier id : Registries.PARTICLE_TYPE.getIds())
            {
                String name = id.toString();
                if (TextUtil.startsWith(name, argument))
                {
                    return inputs.setCompletion(
                            TextUtil.substring(name, argument.length()));
                }
            }

            return inputs;
        }
    }

    /**
     * TeamS2CPacket no longer exposes its individual team fields. The
     * SerializableTeam is built from a scoreboard Team instead.
     */
    private static final class OptionalTeamArgument
            extends GenericArgument<Optional<TeamS2CPacket.SerializableTeam>>
    {
        private final PacketArgument<Team> teamArgument;

        private OptionalTeamArgument(Constructor<?> ctr,
                                     int argIndex,
                                     PacketArgument<Team> teamArgument)
        {
            super(Optional.class, ctr, argIndex);
            this.teamArgument = teamArgument;
        }

        @Override
        @SuppressWarnings("unchecked")
        public Optional<TeamS2CPacket.SerializableTeam> fromString(
                String argument) throws ArgParseException
        {
            Team team = teamArgument.fromString(argument);
            if (team == null)
            {
                throw new ArgParseException(
                        "Couldn't parse Team from " + argument + "!");
            }

            return Optional.of(new TeamS2CPacket.SerializableTeam(team));
        }

        @Override
        public PossibleInputs getPossibleInputs(String argument)
        {
            return teamArgument.getPossibleInputs(argument);
        }
    }

}

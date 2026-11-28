package me.earth.earthhack.pingbypass.nethandler;

import me.earth.earthhack.pingbypass.protocol.PbCustomPayload;

import me.earth.earthhack.api.util.interfaces.Globals;
import me.earth.earthhack.impl.Earthhack;
import me.earth.earthhack.impl.core.ducks.network.IC00Handshake;
import me.earth.earthhack.impl.modules.client.pbteleport.PbTeleport;
import me.earth.earthhack.impl.util.network.ServerUtil;
import me.earth.earthhack.impl.util.thread.Locks;
import me.earth.earthhack.pingbypass.PingBypass;
import me.earth.earthhack.pingbypass.protocol.ProtocolFactory;
import me.earth.earthhack.pingbypass.protocol.ProtocolFactoryImpl;
import me.earth.earthhack.pingbypass.util.PbPacketUtil;
import me.earth.earthhack.pingbypass.protocol.c2s.C2SActualPos;
import me.earth.earthhack.pingbypass.protocol.s2c.S2CActualServerPacket;
import me.earth.earthhack.pingbypass.proxy.PingBypassWorldSender;
import me.earth.earthhack.pingbypass.proxy.WorldSender;
import me.earth.earthhack.pingbypass.util.MotionUpdateHelper;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.ConnectScreen;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.client.network.CookieStorage;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.DisconnectionInfo;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.common.CustomPayloadC2SPacket;
import net.minecraft.network.packet.c2s.common.KeepAliveC2SPacket;
import net.minecraft.network.packet.c2s.play.ClickSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInputC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.TeleportConfirmC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.network.packet.s2c.common.DisconnectS2CPacket;
import net.minecraft.network.packet.s2c.common.KeepAliveS2CPacket;
import net.minecraft.network.state.PlayStateFactories;
import net.minecraft.registry.Registries;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.text.Text;

import java.util.Map;

public class PbNetHandler extends BaseNetHandler
    implements IPbNetHandler, Globals {
    private final ProtocolFactory factory = new ProtocolFactoryImpl();

    public PbNetHandler(ClientConnection networkManager) {
        super(networkManager);
    }

    @Override
    public void handle(Packet<?> packet) {
        // we need to schedule in order to keep the packet order
        mc.execute(() -> {
            ClientPlayNetworkHandler client = mc.getNetworkHandler();
            if (client != null) {
                send(packet, client);
            }
        });

        timer.reset();
    }

    @Override
    public void onKeepAlive(KeepAliveC2SPacket packetIn) {
        timer.reset();
        networkManager.send(new KeepAliveS2CPacket(ServerUtil.getPingNoPingSpoof()));
    }

    @Override
    public void onPlayerInput(PlayerInputC2SPacket packetIn) {
        // handled by the MotionUpdateHelper
        mc.execute(() -> {
            PingBypass.PACKET_INPUT.onInput(packetIn);
            if (mc.player != null) {
                mc.player.setSneaking(packetIn.input().sneak());
                mc.player.setSprinting(packetIn.input().sprint());
            }
        });
    }

    @Override
    public void onCustomPayload(CustomPayloadC2SPacket packetIn) {
        if ("PingBypass".equalsIgnoreCase(PbCustomPayload.getChannelName(packetIn))) {
            PacketByteBuf buffer = PbCustomPayload.getBuffer(packetIn);
            try {
                factory.handle(buffer, networkManager);
            } finally {
                // The codec copies the incoming data into a buffer owned by
                // the payload, so we have to release it after handling.
                buffer.release();
            }
        } else {
            PacketByteBuf buffer = PbCustomPayload.getBuffer(packetIn);
            try {
                this.handle(packetIn);
            } finally {
                // Non PingBypass channels only get a synthetic copy here.
                buffer.release();
            }
        }
    }

    @Override
    public void onCloseHandledScreen(CloseHandledScreenC2SPacket packetIn) {
        this.handle(packetIn);
        mc.execute(() -> {
            if (mc.player != null) {
                mc.player.closeHandledScreen();
            }
        });
    }

    @Override
    public void onUpdateSelectedSlot(UpdateSelectedSlotC2SPacket packetIn) {
        /* TODO: test this instead of sending the packet?
            Would prevent an unnecessary packet from getting sent
        mc.execute(() -> {
            if (mc.player != null) {
                Locks.acquire(Locks.PLACE_SWITCH_LOCK, () -> {
                    mc.player.getInventory().setSelectedSlot(packetIn.getSelectedSlot());
                    InventoryUtil.syncItem();
                });
            }
        }*/

        this.handle(packetIn);
        mc.execute(() -> {
            if (mc.player != null) {
                Locks.acquire(Locks.PLACE_SWITCH_LOCK,
                              () -> mc.player.getInventory().setSelectedSlot(
                                  packetIn.getSelectedSlot()));
            }
        });
    }

    @Override
    public void onClientCommand(ClientCommandC2SPacket packetIn) {
        mc.execute(() -> {
            ClientPlayerEntity player = mc.player;
            if (mc.player == null) {
                return;
            }

            switch (packetIn.getMode()) {
                case START_SPRINTING:
                    player.setSprinting(true);
                    break;
                case STOP_SPRINTING:
                    player.setSprinting(false);
                    break;
                default:
                    break;
            }
        });

        this.handle(packetIn);
    }

    @Override
    public void onTeleportConfirm(TeleportConfirmC2SPacket packetIn) {
        timer.reset();
        if (!PbTeleport.isBlocking()) {
            this.handle(packetIn);
        }
    }

    @Override
    public void onPlayerMove(PlayerMoveC2SPacket packetIn) {
        timer.reset();
        if (PbTeleport.isBlocking()) {
            if (PbTeleport.shouldPerformMotionUpdate()) {
                MotionUpdateHelper.makeMotionUpdate(
                    PbTeleport.shouldSpoofRotations());
            }

            return;
        }

        mc.execute(() -> {
            C2SActualPos actual = PingBypass.PACKET_SERVICE.getActualPos();
            if (mc.player != null) {
                if (actual == null || !actual.isValid(packetIn)) {
                    this.handle(packetIn);
                    return;
                }

                // TODO: we need some position/rotation manager
                //  will add the PbRotations module to solve this for now
                double x = packetIn.getX(mc.player.getX());
                double y = packetIn.getY(mc.player.getY());
                double z = packetIn.getZ(mc.player.getZ());
                float yaw = packetIn.getYaw(mc.player.getYaw());
                float pit = packetIn.getPitch(mc.player.getPitch());
                boolean onGround = packetIn.isOnGround();
                MotionUpdateHelper.makeMotionUpdate(
                    x, y, z, yaw, pit, onGround, true);
            }
        });
    }

    @Override
    public void onClickSlot(ClickSlotC2SPacket packetIn) {
        timer.reset();
        mc.execute(() -> {
            if (mc.player == null) {
                return;
            }

            ScreenHandler container = packetIn.syncId() == mc.player.currentScreenHandler.syncId ? mc.player.currentScreenHandler : mc.player.playerScreenHandler;
            try {
                int id = container.nextRevision();
                container.onSlotClick(packetIn.slot(), packetIn.button(),
                    packetIn.actionType(), mc.player);
                ClickSlotC2SPacket packet = PbPacketUtil.clickSlot(
                    packetIn.syncId(), packetIn.slot(), packetIn.button(),
                    packetIn.actionType(), packetIn.cursor(), id);
                PingBypass.WINDOW_CLICK.authorize(packet);
                mc.player.networkHandler.sendPacket(packet);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    @Override
    public void onPlayerAction(PlayerActionC2SPacket packetIn) {
        IPbNetHandler.super.onPlayerAction(packetIn);
    }

    @Override
    public void onDisconnected(DisconnectionInfo info) {
        IPbNetHandler.super.onDisconnected(info);
    }

    private void send(Packet<?> packet, ClientPlayNetworkHandler client) {
        PingBypass.PACKET_MANAGER.authorize(packet);
        client.sendPacket(packet);
    }

    @SuppressWarnings("unchecked")
    public static void onLogin(ClientConnection networkManager, IC00Handshake handshake) {
        mc.execute(Locks.wrap(Locks.PINGBYPASS_PACKET_LOCK, () -> {
            if (PingBypass.isConnected()) {
                Text reason = Text.literal("This PingBypass is currently in use!");
                networkManager.send(new DisconnectS2CPacket(reason), o -> networkManager.disconnect(reason));
                return;
            }

            // I think the NetworkManager could get disconnected between
            // scheduling this task and it actually running on the mainThread.
            // With an unlucky timing PingBypass adds a NetworkManager which is
            // not getting ticked anymore and thus will not call onDisconnect
            if (!networkManager.isOpen()) {
                Earthhack.getLogger().warn("Client got disconnected between login threads!");
                return;
            }

            PingBypass.setConnected(true);
            PingBypass.setNetworkManager(networkManager);
            ClientWorld world = mc.world;
            ClientPlayerEntity player = mc.player;
            if (handshake != null && handshake.getIp() != null) {
                try {
                    PingBypass.DISCONNECT_SERVICE.setAllow(true);
                    ServerUtil.disconnectFromMC("Joining other server...");
                } finally {
                    PingBypass.DISCONNECT_SERVICE.setAllow(false);
                }

                String ip = handshake.getIp().contains("\0FML\0") ? handshake.getIp().split("\0")[0] : handshake.getIp();
                int port = handshake.getPort();
                setPlayHandler(networkManager, new PbNetHandler(networkManager));
                networkManager.send(new S2CActualServerPacket(ip));
                Screen screen = mc.currentScreen == null ? new TitleScreen() : mc.currentScreen;
                ServerInfo info = new ServerInfo(ip + ":" + port, ip,
                    ServerInfo.ServerType.OTHER);
                ConnectScreen.connect(screen, mc, new ServerAddress(ip, port),
                    info, false, new CookieStorage(Map.of(), Map.of(), false));
            } else if (world == null || player == null) {
                setPlayHandler(networkManager, new WaitingForJoinHandler(networkManager));
                PingBypassWorldSender.sendWorld(networkManager);
            } else {
                setPlayHandler(networkManager, new PbNetHandler(networkManager));
                ServerInfo data = mc.getCurrentServerEntry();
                if (data != null && data.address != null) {
                    networkManager.send(new S2CActualServerPacket(data.address));
                }

                WorldSender.sendWorld(world, player, networkManager);
            }
        }));
    }

    private static void setPlayHandler(ClientConnection networkManager,
                                       IPbNetHandler handler) {
        networkManager.transitionInbound(
            PlayStateFactories.C2S.bind(
                RegistryByteBuf.makeFactory(
                    DynamicRegistryManager.of(Registries.REGISTRIES)),
                () -> false),
            handler);
    }

}

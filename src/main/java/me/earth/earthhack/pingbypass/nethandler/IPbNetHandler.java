package me.earth.earthhack.pingbypass.nethandler;

import me.earth.earthhack.impl.util.network.ServerUtil;
import me.earth.earthhack.pingbypass.PingBypass;
import net.minecraft.network.DisconnectionInfo;
import net.minecraft.network.listener.ServerPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.common.ClientOptionsC2SPacket;
import net.minecraft.network.packet.c2s.common.CommonPongC2SPacket;
import net.minecraft.network.packet.c2s.common.CookieResponseC2SPacket;
import net.minecraft.network.packet.c2s.common.CustomClickActionC2SPacket;
import net.minecraft.network.packet.c2s.common.CustomPayloadC2SPacket;
import net.minecraft.network.packet.c2s.common.KeepAliveC2SPacket;
import net.minecraft.network.packet.c2s.common.ResourcePackStatusC2SPacket;
import net.minecraft.network.packet.c2s.play.AcknowledgeChunksC2SPacket;
import net.minecraft.network.packet.c2s.play.AcknowledgeReconfigurationC2SPacket;
import net.minecraft.network.packet.c2s.play.AdvancementTabC2SPacket;
import net.minecraft.network.packet.c2s.play.BoatPaddleStateC2SPacket;
import net.minecraft.network.packet.c2s.play.BookUpdateC2SPacket;
import net.minecraft.network.packet.c2s.play.BundleItemSelectedC2SPacket;
import net.minecraft.network.packet.c2s.play.ButtonClickC2SPacket;
import net.minecraft.network.packet.c2s.play.ChangeGameModeC2SPacket;
import net.minecraft.network.packet.c2s.play.ChatCommandSignedC2SPacket;
import net.minecraft.network.packet.c2s.play.ChatMessageC2SPacket;
import net.minecraft.network.packet.c2s.play.ClickSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientStatusC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientTickEndC2SPacket;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.network.packet.c2s.play.CommandExecutionC2SPacket;
import net.minecraft.network.packet.c2s.play.CraftRequestC2SPacket;
import net.minecraft.network.packet.c2s.play.CreativeInventoryActionC2SPacket;
import net.minecraft.network.packet.c2s.play.DebugSubscriptionRequestC2SPacket;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.JigsawGeneratingC2SPacket;
import net.minecraft.network.packet.c2s.play.MessageAcknowledgmentC2SPacket;
import net.minecraft.network.packet.c2s.play.PickItemFromBlockC2SPacket;
import net.minecraft.network.packet.c2s.play.PickItemFromEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInputC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerLoadedC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerSessionC2SPacket;
import net.minecraft.network.packet.c2s.play.QueryBlockNbtC2SPacket;
import net.minecraft.network.packet.c2s.play.QueryEntityNbtC2SPacket;
import net.minecraft.network.packet.c2s.play.RecipeBookDataC2SPacket;
import net.minecraft.network.packet.c2s.play.RecipeCategoryOptionsC2SPacket;
import net.minecraft.network.packet.c2s.play.RenameItemC2SPacket;
import net.minecraft.network.packet.c2s.play.RequestCommandCompletionsC2SPacket;
import net.minecraft.network.packet.c2s.play.SelectMerchantTradeC2SPacket;
import net.minecraft.network.packet.c2s.play.SetTestBlockC2SPacket;
import net.minecraft.network.packet.c2s.play.SlotChangedStateC2SPacket;
import net.minecraft.network.packet.c2s.play.SpectatorTeleportC2SPacket;
import net.minecraft.network.packet.c2s.play.TeleportConfirmC2SPacket;
import net.minecraft.network.packet.c2s.play.TestInstanceBlockActionC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateBeaconC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateCommandBlockC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateCommandBlockMinecartC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateDifficultyC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateDifficultyLockC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateJigsawC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdatePlayerAbilitiesC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSignC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateStructureBlockC2SPacket;
import net.minecraft.network.packet.c2s.play.VehicleMoveC2SPacket;
import net.minecraft.network.packet.c2s.query.QueryPingC2SPacket;
import net.minecraft.text.Text;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@SuppressWarnings("NullableProblems")
public interface IPbNetHandler extends ServerPlayPacketListener {
    Logger LOGGER = LogManager.getLogger(IPbNetHandler.class);

    default void handle(Packet<?> packet) {
    }

    default boolean isConnectionOpen() {
        return true;
    }

    @Override
    default void onDisconnected(DisconnectionInfo info) {
        this.onDisconnect(info.reason());
    }

    default void handleAnimation(HandSwingC2SPacket packetIn) {
        this.handle(packetIn);
    }

    default void processChatMessage(ChatMessageC2SPacket packetIn) {
        this.handle(packetIn);
    }

    default void processClientStatus(ClientStatusC2SPacket packetIn) {
        this.handle(packetIn);
    }

    default void processConfirmTransaction(ButtonClickC2SPacket packetIn) {
        this.handle(packetIn);
    }

    default void processClickWindow(ClickSlotC2SPacket packetIn) {
        this.handle(packetIn);
    }

    default void processEnchantItem(CraftRequestC2SPacket packetIn) {
        this.handle(packetIn);
    }

    default void processCloseWindow(CloseHandledScreenC2SPacket packetIn) {
        this.handle(packetIn);
    }

    default void processUseEntity(PlayerInteractEntityC2SPacket packetIn) {
        this.handle(packetIn);
    }

    default void processPlayer(PlayerMoveC2SPacket packetIn) {
        this.handle(packetIn);
    }

    default void processPlayerAbilities(UpdatePlayerAbilitiesC2SPacket packetIn) {
        this.handle(packetIn);
    }

    default void processPlayerDigging(PlayerActionC2SPacket packetIn) {
        this.handle(packetIn);
    }

    default void processEntityAction(ClientCommandC2SPacket packetIn) {
        this.handle(packetIn);
    }

    default void processInput(PlayerInputC2SPacket packetIn) {
        this.handle(packetIn);
    }

    default void processHeldItemChange(UpdateSelectedSlotC2SPacket packetIn) {
        this.handle(packetIn);
    }

    default void processCreativeInventoryAction(CreativeInventoryActionC2SPacket packetIn) {
        this.handle(packetIn);
    }

    default void processUpdateSign(UpdateSignC2SPacket packetIn) {
        this.handle(packetIn);
    }

    default void processTryUseItemOnBlock(PlayerInteractBlockC2SPacket packetIn) {
        this.handle(packetIn);
    }

    default void processTryUseItem(PlayerInteractItemC2SPacket packetIn) {
        this.handle(packetIn);
    }

    default void handleSpectate(SpectatorTeleportC2SPacket packetIn) {
        this.handle(packetIn);
    }

    default void processSteerBoat(BoatPaddleStateC2SPacket packetIn) {
        this.handle(packetIn);
    }

    default void processVehicleMove(VehicleMoveC2SPacket packetIn) {
        this.handle(packetIn);
    }

    default void processConfirmTeleport(TeleportConfirmC2SPacket packetIn) {
        this.handle(packetIn);
    }

    default void handleRecipeBookUpdate(RecipeBookDataC2SPacket packetIn) {
        this.handle(packetIn);
    }

    default void handleSeenAdvancements(AdvancementTabC2SPacket packetIn) {
        this.handle(packetIn);
    }

    default void processTabComplete(RequestCommandCompletionsC2SPacket packetIn) {
        this.handle(packetIn);
    }

    default void processKeepAlive(KeepAliveC2SPacket packetIn) {
        this.handle(packetIn);
    }

    default void processCustomPayload(CustomPayloadC2SPacket packetIn) {
        this.handle(packetIn);
    }

    default void handleResourcePackStatus(ResourcePackStatusC2SPacket packetIn) {
        this.handle(packetIn);
    }

    default void processClientSettings(ClientOptionsC2SPacket packetIn) {
        this.handle(packetIn);
    }

    default void onDisconnect(Text reason) {
        LOGGER.info("Quitting: " + reason.getString());
        if (!PingBypass.isStaying()) {
            ServerUtil.disconnectFromMC("PingBypass Client has disconnected.");
        }

        PingBypass.setConnected(false);
        PingBypass.setStay(false);
    }

    @Override
    default void onHandSwing(HandSwingC2SPacket packetIn) {
        this.handleAnimation(packetIn);
    }

    @Override
    default void onChatMessage(ChatMessageC2SPacket packetIn) {
        this.processChatMessage(packetIn);
    }

    @Override
    default void onCommandExecution(CommandExecutionC2SPacket packetIn) {
        this.handle(packetIn);
    }

    @Override
    default void onChatCommandSigned(ChatCommandSignedC2SPacket packetIn) {
        this.handle(packetIn);
    }

    @Override
    default void onMessageAcknowledgment(MessageAcknowledgmentC2SPacket packetIn) {
        this.handle(packetIn);
    }

    @Override
    default void onClientStatus(ClientStatusC2SPacket packetIn) {
        this.processClientStatus(packetIn);
    }

    @Override
    default void onButtonClick(ButtonClickC2SPacket packetIn) {
        this.processConfirmTransaction(packetIn);
    }

    @Override
    default void onClickSlot(ClickSlotC2SPacket packetIn) {
        this.processClickWindow(packetIn);
    }

    @Override
    default void onCraftRequest(CraftRequestC2SPacket packetIn) {
        this.processEnchantItem(packetIn);
    }

    @Override
    default void onCloseHandledScreen(CloseHandledScreenC2SPacket packetIn) {
        this.processCloseWindow(packetIn);
    }

    @Override
    default void onPlayerInteractEntity(PlayerInteractEntityC2SPacket packetIn) {
        this.processUseEntity(packetIn);
    }

    @Override
    default void onPlayerMove(PlayerMoveC2SPacket packetIn) {
        this.processPlayer(packetIn);
    }

    @Override
    default void onUpdatePlayerAbilities(UpdatePlayerAbilitiesC2SPacket packetIn) {
        this.processPlayerAbilities(packetIn);
    }

    @Override
    default void onPlayerAction(PlayerActionC2SPacket packetIn) {
        this.processPlayerDigging(packetIn);
    }

    @Override
    default void onClientCommand(ClientCommandC2SPacket packetIn) {
        this.processEntityAction(packetIn);
    }

    @Override
    default void onPlayerInput(PlayerInputC2SPacket packetIn) {
        this.processInput(packetIn);
    }

    @Override
    default void onUpdateSelectedSlot(UpdateSelectedSlotC2SPacket packetIn) {
        this.processHeldItemChange(packetIn);
    }

    @Override
    default void onCreativeInventoryAction(CreativeInventoryActionC2SPacket packetIn) {
        this.processCreativeInventoryAction(packetIn);
    }

    @Override
    default void onUpdateSign(UpdateSignC2SPacket packetIn) {
        this.processUpdateSign(packetIn);
    }

    @Override
    default void onPlayerInteractBlock(PlayerInteractBlockC2SPacket packetIn) {
        this.processTryUseItemOnBlock(packetIn);
    }

    @Override
    default void onPlayerInteractItem(PlayerInteractItemC2SPacket packetIn) {
        this.processTryUseItem(packetIn);
    }

    @Override
    default void onSpectatorTeleport(SpectatorTeleportC2SPacket packetIn) {
        this.handleSpectate(packetIn);
    }

    @Override
    default void onBoatPaddleState(BoatPaddleStateC2SPacket packetIn) {
        this.processSteerBoat(packetIn);
    }

    @Override
    default void onVehicleMove(VehicleMoveC2SPacket packetIn) {
        this.processVehicleMove(packetIn);
    }

    @Override
    default void onTeleportConfirm(TeleportConfirmC2SPacket packetIn) {
        this.processConfirmTeleport(packetIn);
    }

    @Override
    default void onPlayerLoaded(PlayerLoadedC2SPacket packetIn) {
        this.handle(packetIn);
    }

    @Override
    default void onRecipeBookData(RecipeBookDataC2SPacket packetIn) {
        this.handleRecipeBookUpdate(packetIn);
    }

    @Override
    default void onBundleItemSelected(BundleItemSelectedC2SPacket packetIn) {
        this.handle(packetIn);
    }

    @Override
    default void onRecipeCategoryOptions(RecipeCategoryOptionsC2SPacket packetIn) {
        this.handle(packetIn);
    }

    @Override
    default void onAdvancementTab(AdvancementTabC2SPacket packetIn) {
        this.handleSeenAdvancements(packetIn);
    }

    @Override
    default void onRequestCommandCompletions(RequestCommandCompletionsC2SPacket packetIn) {
        this.processTabComplete(packetIn);
    }

    @Override
    default void onUpdateCommandBlock(UpdateCommandBlockC2SPacket packetIn) {
        this.handle(packetIn);
    }

    @Override
    default void onUpdateCommandBlockMinecart(UpdateCommandBlockMinecartC2SPacket packetIn) {
        this.handle(packetIn);
    }

    @Override
    default void onPickItemFromBlock(PickItemFromBlockC2SPacket packetIn) {
        this.handle(packetIn);
    }

    @Override
    default void onPickItemFromEntity(PickItemFromEntityC2SPacket packetIn) {
        this.handle(packetIn);
    }

    @Override
    default void onRenameItem(RenameItemC2SPacket packetIn) {
        this.handle(packetIn);
    }

    @Override
    default void onUpdateBeacon(UpdateBeaconC2SPacket packetIn) {
        this.handle(packetIn);
    }

    @Override
    default void onUpdateStructureBlock(UpdateStructureBlockC2SPacket packetIn) {
        this.handle(packetIn);
    }

    @Override
    default void onSetTestBlock(SetTestBlockC2SPacket packetIn) {
        this.handle(packetIn);
    }

    @Override
    default void onTestInstanceBlockAction(TestInstanceBlockActionC2SPacket packetIn) {
        this.handle(packetIn);
    }

    @Override
    default void onSelectMerchantTrade(SelectMerchantTradeC2SPacket packetIn) {
        this.handle(packetIn);
    }

    @Override
    default void onBookUpdate(BookUpdateC2SPacket packetIn) {
        this.handle(packetIn);
    }

    @Override
    default void onQueryEntityNbt(QueryEntityNbtC2SPacket packetIn) {
        this.handle(packetIn);
    }

    @Override
    default void onSlotChangedState(SlotChangedStateC2SPacket packetIn) {
        this.handle(packetIn);
    }

    @Override
    default void onQueryBlockNbt(QueryBlockNbtC2SPacket packetIn) {
        this.handle(packetIn);
    }

    @Override
    default void onUpdateJigsaw(UpdateJigsawC2SPacket packetIn) {
        this.handle(packetIn);
    }

    @Override
    default void onJigsawGenerating(JigsawGeneratingC2SPacket packetIn) {
        this.handle(packetIn);
    }

    @Override
    default void onUpdateDifficulty(UpdateDifficultyC2SPacket packetIn) {
        this.handle(packetIn);
    }

    @Override
    default void onChangeGameMode(ChangeGameModeC2SPacket packetIn) {
        this.handle(packetIn);
    }

    @Override
    default void onUpdateDifficultyLock(UpdateDifficultyLockC2SPacket packetIn) {
        this.handle(packetIn);
    }

    @Override
    default void onPlayerSession(PlayerSessionC2SPacket packetIn) {
        this.handle(packetIn);
    }

    @Override
    default void onAcknowledgeReconfiguration(AcknowledgeReconfigurationC2SPacket packetIn) {
        this.handle(packetIn);
    }

    @Override
    default void onAcknowledgeChunks(AcknowledgeChunksC2SPacket packetIn) {
        this.handle(packetIn);
    }

    @Override
    default void onDebugSubscriptionRequest(DebugSubscriptionRequestC2SPacket packetIn) {
        this.handle(packetIn);
    }

    @Override
    default void onClientTickEnd(ClientTickEndC2SPacket packetIn) {
        this.handle(packetIn);
    }

    @Override
    default void onKeepAlive(KeepAliveC2SPacket packetIn) {
        this.processKeepAlive(packetIn);
    }

    @Override
    default void onPong(CommonPongC2SPacket packetIn) {
        this.handle(packetIn);
    }

    @Override
    default void onCustomPayload(CustomPayloadC2SPacket packetIn) {
        this.processCustomPayload(packetIn);
    }

    @Override
    default void onResourcePackStatus(ResourcePackStatusC2SPacket packetIn) {
        this.handleResourcePackStatus(packetIn);
    }

    @Override
    default void onClientOptions(ClientOptionsC2SPacket packetIn) {
        this.processClientSettings(packetIn);
    }

    @Override
    default void onCustomClickAction(CustomClickActionC2SPacket packetIn) {
        this.handle(packetIn);
    }

    @Override
    default void onCookieResponse(CookieResponseC2SPacket packetIn) {
        this.handle(packetIn);
    }

    @Override
    default void onQueryPing(QueryPingC2SPacket packetIn) {
        this.handle(packetIn);
    }

}

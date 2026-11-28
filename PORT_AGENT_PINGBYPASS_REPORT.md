# PingBypass Port Agent Report

## Scope

- Source of truth: `3arthh4ck-1.8.5.zip` and the extracted `3arthh4ck-1.8.5\` tree (read-only).
- Modified scope:
  - `src\main\java\me\earth\earthhack\pingbypass\**`
  - `src\main\java\me\earth\earthhack\impl\modules\client\pingbypass\**`
- `src\main\java\me\earth\earthhack\impl\managers\thread\**` was not part of the final scoped remediation; no file there currently has a direct PingBypass reference.
- No changes were made to `build.gradle`, resources, mixin JSON, scripts, the original archive, or the extracted original tree.

## Final scoped javac status

**PASS — 0 scoped javac errors.**

Authoritative command used after the final source edits:

```powershell
& 'C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot\bin\javac.exe' @C:\Users\husey\AppData\Local\Temp\opencode\javac-agent-pb.args 2>&1 | Set-Content -Encoding UTF8 "$env:TEMP\opencode\javac-pb-scoped.txt"
python "$env:TEMP\opencode\count_errors.py"
```

Result:

```text
scoped 0
```

The argfile contains the 151 scoped Java files and uses the ASCII junction
`C:\Users\husey\AppData\Local\Temp\opencode\ws` to avoid the non-ASCII workspace path.
Full-project errors outside the requested scope (for example in render/nametags,
render/skeleton, and render/tracers) were ignored as instructed.

All Minecraft/Fabric API signatures used in this port were checked with `javap`
against `minecraft-merged-1.21.11-net.fabricmc.yarn.1_21_11.1.21.11+build.6-v2.jar`
and against `API_MIGRATION.md` / `PORT_PB_REPORT.md`. No signatures were guessed.

## Key adaptations

- **Network system**: replaced Forge `NetworkManager`/`NetworkRegistry` plumbing with
  Fabric `ClientConnection`, `PayloadTypeRegistry`, `CustomPayload`, and
  `PbCustomPayload`; preserved the legacy PingBypass protocol opcodes and payload
  semantics through custom payload wrappers.
- **State transitions**: replaced legacy `setConnectionState`/`setNetHandler` with
  verified `ClientConnection.transitionInbound(NetworkState<T>, T)` calls using
  Yarn state constants and factories.
- **Net handlers**: `IPbNetHandler` now implements all Yarn
  `ServerPlayPacketListener` callbacks as defaults that route to
  `handle(Packet<?>)`, preserving the original "handle every packet" behavior.
  Handshake, login, status, waiting-for-join, password, and main proxy handlers
  were migrated without removing control-flow branches.
- **Protocol packets**: migrated `PacketBuffer` I/O to `PacketByteBuf`/
  `RegistryByteBuf` codecs and verified Yarn constructors. Legacy custom packets
  (`S2CGameProfile`, `S2CChatPacket`, `S2CPositionPacket`, `S2CWindowClick`,
  `S2CConfirmTransaction`, `S2CWorldTickPacket`, speed/step/no-rotation/open-inventory
  packets, etc.) retain their original fields, ordering, and string literals.
- **Input state**: PingBypass `STATES` still overrides `isKeyDown(int)` and
  `isButtonDown(int)` so injected keyboard/mouse packets drive vanilla input state.
- **GUI**: migrated the password and connecting screens to Fabric/Yarn widget APIs;
  added `GuiPageButtonList` and `PbGuiCompat` to preserve the original GUI behavior
  on modern button-list rendering.
- **Serializers/listeners**: migrated friend/setting serialization, custom payload,
  receive, disconnect, login-success, statistics, resource-pack, renderer, tick,
  slot-update, and packet listeners to Yarn APIs and Fabric events.
- **Proxy senders — final rewrites**:
  - `ChunkSender`: uses `IChunkProviderClient.getLoadedChunks()` on
    `ClientChunkManager` and constructs `ChunkDataS2CPacket` from `WorldChunk`,
    `LightingProvider`, and section bit sets.
  - `TimeAndWeatherSender`: uses `WorldBorderInitializeS2CPacket`,
    `WorldTimeUpdateS2CPacket`, `PlayerSpawnPositionS2CPacket`, and verified
    `GameStateChangeS2CPacket.Reason` constants.
  - `PingBypassWorldSender`: uses `GameJoinS2CPacket`, `CommonPlayerSpawnInfo`,
    `DifficultyS2CPacket`, `PlayerAbilitiesS2CPacket`, brand custom payload,
    `GameMessageS2CPacket`, `PlayerPositionLookS2CPacket`, and direct
    `PlayerListHeaderS2CPacket(Text, Text)` construction.
  - `PlayerListSender`: reads `ClientPlayNetworkHandler.getPlayerList()` and builds
    `PlayerListS2CPacket.Entry` records with verified accessors.
  - `ScoreboardSender`: emits team, objective, display, and score packets through
    `ScoreboardDisplaySlot`, `TeamS2CPacket.updateTeam`,
    `ScoreboardObjectiveUpdateS2CPacket`, `ScoreboardDisplayS2CPacket`, and
    `ScoreboardScoreUpdateS2CPacket`.
  - `WorldSender`: uses verified game-join/spawn-info, difficulty, ability, status
    effect, inventory, screen-handler slot, statistics, metadata, and cursor-stack
    APIs; preserves original packet order and messages.
  - `EntitySender`: replaces all removed `SPacketSpawn*` classes with the verified
    `EntitySpawnS2CPacket` full constructor. Legacy numeric object IDs are no longer
    valid protocol fields, so entity identity is carried by the Yarn `EntityType`;
    only still-meaningful data fields are preserved (owner IDs for projectiles,
    facing index for paintings/item frames, raw block-state ID for falling blocks,
    and zero elsewhere). Weather/lightning entities are collected separately to keep
    the original spawn ordering, equipment uses `com.mojang.datafixers.util.Pair`,
    attributes use `AttributeContainer.getAttributesToSend()`, and entity velocity is
    supplied directly to the spawn packet instead of removed `setSpeedX/Y/Z` calls.

No stubs, bypasses, simplifications, or extra classes were introduced beyond the
small Fabric/Yarn compatibility helpers noted above. Original class names, setting
names, GUI text, protocol opcodes, string literals, and control flow were preserved.

## Changed files

113 scoped Java files differ from the read-only original tree.

### `impl/modules/client/pingbypass` (24)

- `src\main\java\me\earth\earthhack\impl\modules\client\pingbypass\guis\GuiAddPingBypass.java`
- `src\main\java\me\earth\earthhack\impl\modules\client\pingbypass\guis\GuiConnectingPingBypass.java`
- `src\main\java\me\earth\earthhack\impl\modules\client\pingbypass\guis\GuiPageButtonList.java` (added)
- `src\main\java\me\earth\earthhack\impl\modules\client\pingbypass\guis\GuiPasswordField.java`
- `src\main\java\me\earth\earthhack\impl\modules\client\pingbypass\guis\PbGuiCompat.java` (added)
- `src\main\java\me\earth\earthhack\impl\modules\client\pingbypass\ListenerCPacket.java`
- `src\main\java\me\earth\earthhack\impl\modules\client\pingbypass\ListenerCustomPayload.java`
- `src\main\java\me\earth\earthhack\impl\modules\client\pingbypass\ListenerEnablePingBypass.java`
- `src\main\java\me\earth\earthhack\impl\modules\client\pingbypass\ListenerKeepAlive.java`
- `src\main\java\me\earth\earthhack\impl\modules\client\pingbypass\ListenerLogin.java`
- `src\main\java\me\earth\earthhack\impl\modules\client\pingbypass\ListenerNoUpdate.java`
- `src\main\java\me\earth\earthhack\impl\modules\client\pingbypass\ListenerTick.java`
- `src\main\java\me\earth\earthhack\impl\modules\client\pingbypass\packets\PayloadManager.java`
- `src\main\java\me\earth\earthhack\impl\modules\client\pingbypass\packets\PayloadReader.java`
- `src\main\java\me\earth\earthhack\impl\modules\client\pingbypass\PingBypassModule.java`
- `src\main\java\me\earth\earthhack\impl\modules\client\pingbypass\PingBypassSubmodule.java`
- `src\main\java\me\earth\earthhack\impl\modules\client\pingbypass\serializer\friend\FriendSerializer.java`
- `src\main\java\me\earth\earthhack\impl\modules\client\pingbypass\serializer\Serializer.java`
- `src\main\java\me\earth\earthhack\impl\modules\client\pingbypass\serializer\setting\SettingSerializer.java`
- `src\main\java\me\earth\earthhack\impl\modules\client\pingbypass\submodules\sautocrystal\ListenerRenderPos.java`
- `src\main\java\me\earth\earthhack\impl\modules\client\pingbypass\submodules\sautocrystal\ListenerRotations.java`
- `src\main\java\me\earth\earthhack\impl\modules\client\pingbypass\submodules\sautocrystal\ServerAutoCrystal.java`
- `src\main\java\me\earth\earthhack\impl\modules\client\pingbypass\submodules\sautototem\ListenerSetSlot.java`
- `src\main\java\me\earth\earthhack\impl\modules\client\pingbypass\submodules\sautototem\ServerAutoTotem.java`

### `pingbypass` core, protocol, net, and proxy (89)

- `src\main\java\me\earth\earthhack\pingbypass\event\PbDisconnectEvent.java`
- `src\main\java\me\earth\earthhack\pingbypass\event\PbPacketEvent.java`
- `src\main\java\me\earth\earthhack\pingbypass\input\ClientInputService.java`
- `src\main\java\me\earth\earthhack\pingbypass\input\Keyboard.java`
- `src\main\java\me\earth\earthhack\pingbypass\input\Mouse.java`
- `src\main\java\me\earth\earthhack\pingbypass\listeners\ClientDiggingService.java`
- `src\main\java\me\earth\earthhack\pingbypass\listeners\ClientSpeedService.java`
- `src\main\java\me\earth\earthhack\pingbypass\listeners\CPacketInputService.java`
- `src\main\java\me\earth\earthhack\pingbypass\listeners\CPacketPlayerService.java`
- `src\main\java\me\earth\earthhack\pingbypass\listeners\InventoryService.java`
- `src\main\java\me\earth\earthhack\pingbypass\listeners\Pb2bQueueListener.java`
- `src\main\java\me\earth\earthhack\pingbypass\listeners\Pb2SManager.java`
- `src\main\java\me\earth\earthhack\pingbypass\listeners\PbAntiTrollListener.java`
- `src\main\java\me\earth\earthhack\pingbypass\listeners\PbBlockBreakService.java`
- `src\main\java\me\earth\earthhack\pingbypass\listeners\PbCustomPayloadListener.java`
- `src\main\java\me\earth\earthhack\pingbypass\listeners\PbDisconnectListener.java`
- `src\main\java\me\earth\earthhack\pingbypass\listeners\PbLoginSuccessService.java`
- `src\main\java\me\earth\earthhack\pingbypass\listeners\PbPlayerDiggingListener.java`
- `src\main\java\me\earth\earthhack\pingbypass\listeners\PbReceiveListener.java`
- `src\main\java\me\earth\earthhack\pingbypass\listeners\PbRenderer.java`
- `src\main\java\me\earth\earthhack\pingbypass\listeners\PbResourcePackListener.java`
- `src\main\java\me\earth\earthhack\pingbypass\listeners\PbStatisticsManager.java`
- `src\main\java\me\earth\earthhack\pingbypass\listeners\PbTransactionListener.java`
- `src\main\java\me\earth\earthhack\pingbypass\listeners\PbWindowClickService.java`
- `src\main\java\me\earth\earthhack\pingbypass\listeners\UnloadedTickService.java`
- `src\main\java\me\earth\earthhack\pingbypass\nethandler\BaseNetHandler.java`
- `src\main\java\me\earth\earthhack\pingbypass\nethandler\HandshakeHandler.java`
- `src\main\java\me\earth\earthhack\pingbypass\nethandler\IPbNetHandler.java`
- `src\main\java\me\earth\earthhack\pingbypass\nethandler\LoginHandler.java`
- `src\main\java\me\earth\earthhack\pingbypass\nethandler\PasswordHandler.java`
- `src\main\java\me\earth\earthhack\pingbypass\nethandler\PbNetHandler.java`
- `src\main\java\me\earth\earthhack\pingbypass\nethandler\ServerInfo.java`
- `src\main\java\me\earth\earthhack\pingbypass\nethandler\StatusHandler.java`
- `src\main\java\me\earth\earthhack\pingbypass\nethandler\WaitingForJoinHandler.java`
- `src\main\java\me\earth\earthhack\pingbypass\netty\PbNetworkManager.java`
- `src\main\java\me\earth\earthhack\pingbypass\netty\PbNetworkSystem.java`
- `src\main\java\me\earth\earthhack\pingbypass\PingBypass.java`
- `src\main\java\me\earth\earthhack\pingbypass\protocol\c2s\AbstractC2SStringPacket.java`
- `src\main\java\me\earth\earthhack\pingbypass\protocol\c2s\C2SActualPos.java`
- `src\main\java\me\earth\earthhack\pingbypass\protocol\c2s\C2SBindSettingPacket.java`
- `src\main\java\me\earth\earthhack\pingbypass\protocol\c2s\C2SClearFriendsPacket.java`
- `src\main\java\me\earth\earthhack\pingbypass\protocol\c2s\C2SClickBlockPacket.java`
- `src\main\java\me\earth\earthhack\pingbypass\protocol\c2s\C2SCommandPacket.java`
- `src\main\java\me\earth\earthhack\pingbypass\protocol\c2s\C2SConfirmLagBack.java`
- `src\main\java\me\earth\earthhack\pingbypass\protocol\c2s\C2SDamageBlockPacket.java`
- `src\main\java\me\earth\earthhack\pingbypass\protocol\c2s\C2SFriendPacket.java`
- `src\main\java\me\earth\earthhack\pingbypass\protocol\c2s\C2SJoinPacket.java`
- `src\main\java\me\earth\earthhack\pingbypass\protocol\c2s\C2SKeyboardPacket.java`
- `src\main\java\me\earth\earthhack\pingbypass\protocol\c2s\C2SMousePacket.java`
- `src\main\java\me\earth\earthhack\pingbypass\protocol\c2s\C2SNoMotionUpdateEvent.java`
- `src\main\java\me\earth\earthhack\pingbypass\protocol\c2s\C2SNoRotation.java`
- `src\main\java\me\earth\earthhack\pingbypass\protocol\c2s\C2SOpenInventory.java`
- `src\main\java\me\earth\earthhack\pingbypass\protocol\c2s\C2SPostKeyPacket.java`
- `src\main\java\me\earth\earthhack\pingbypass\protocol\c2s\C2SRiddenEntityPosition.java`
- `src\main\java\me\earth\earthhack\pingbypass\protocol\c2s\C2SSettingPacket.java`
- `src\main\java\me\earth\earthhack\pingbypass\protocol\c2s\C2SSpeedPacket.java`
- `src\main\java\me\earth\earthhack\pingbypass\protocol\c2s\C2SStayPacket.java`
- `src\main\java\me\earth\earthhack\pingbypass\protocol\c2s\C2SStepPacket.java`
- `src\main\java\me\earth\earthhack\pingbypass\protocol\C2SPacket.java`
- `src\main\java\me\earth\earthhack\pingbypass\protocol\PbCustomPayload.java` (added)
- `src\main\java\me\earth\earthhack\pingbypass\protocol\PbPacket.java`
- `src\main\java\me\earth\earthhack\pingbypass\protocol\ProtocolFactory.java`
- `src\main\java\me\earth\earthhack\pingbypass\protocol\s2c\S2CActualServerPacket.java`
- `src\main\java\me\earth\earthhack\pingbypass\protocol\s2c\S2CAsyncTotemPacket.java`
- `src\main\java\me\earth\earthhack\pingbypass\protocol\s2c\S2CBindSettingPacket.java`
- `src\main\java\me\earth\earthhack\pingbypass\protocol\s2c\S2CChatPacket.java`
- `src\main\java\me\earth\earthhack\pingbypass\protocol\s2c\S2CConfirmTransaction.java`
- `src\main\java\me\earth\earthhack\pingbypass\protocol\s2c\S2CGameProfile.java`
- `src\main\java\me\earth\earthhack\pingbypass\protocol\s2c\S2CLagBack.java`
- `src\main\java\me\earth\earthhack\pingbypass\protocol\s2c\S2CPasswordPacket.java`
- `src\main\java\me\earth\earthhack\pingbypass\protocol\s2c\S2CPositionPacket.java`
- `src\main\java\me\earth\earthhack\pingbypass\protocol\s2c\S2CRenderPacket.java`
- `src\main\java\me\earth\earthhack\pingbypass\protocol\s2c\S2CSettingPacket.java`
- `src\main\java\me\earth\earthhack\pingbypass\protocol\s2c\S2CSwingPacket.java`
- `src\main\java\me\earth\earthhack\pingbypass\protocol\s2c\S2CUnloadWorldPacket.java`
- `src\main\java\me\earth\earthhack\pingbypass\protocol\s2c\S2CWindowClick.java`
- `src\main\java\me\earth\earthhack\pingbypass\protocol\s2c\S2CWorldTickPacket.java`
- `src\main\java\me\earth\earthhack\pingbypass\protocol\S2CPacket.java`
- `src\main\java\me\earth\earthhack\pingbypass\proxy\ChunkSender.java`
- `src\main\java\me\earth\earthhack\pingbypass\proxy\EntitySender.java`
- `src\main\java\me\earth\earthhack\pingbypass\proxy\PingBypassWorldSender.java`
- `src\main\java\me\earth\earthhack\pingbypass\proxy\PlayerListSender.java`
- `src\main\java\me\earth\earthhack\pingbypass\proxy\ScoreboardSender.java`
- `src\main\java\me\earth\earthhack\pingbypass\proxy\TimeAndWeatherSender.java`
- `src\main\java\me\earth\earthhack\pingbypass\proxy\WorldSender.java`
- `src\main\java\me\earth\earthhack\pingbypass\util\DataManagerUtil.java`
- `src\main\java\me\earth\earthhack\pingbypass\util\MotionUpdateHelper.java`
- `src\main\java\me\earth\earthhack\pingbypass\util\PacketBufferUtil.java`
- `src\main\java\me\earth\earthhack\pingbypass\util\PbPacketUtil.java` (added)

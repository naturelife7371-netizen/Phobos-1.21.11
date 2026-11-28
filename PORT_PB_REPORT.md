# PingBypass / PbGui / PbTeleport / Server Port Report

## Scope and result

All Java sources from the archived PingBypass, PbGui, PbTeleport, server and
`me.earth.earthhack.pingbypass` trees were copied verbatim into the Fabric
target and then mechanically translated from Forge 1.12.2 / MCP names to
Fabric 1.21.11 / Yarn `1.21.11+build.6` names where a faithful type-level
equivalent exists.

**Copied files: 214 / 214.**

| Target root | Files |
|---|---:|
| `src/main/java/me/earth/earthhack/impl/modules/client/pingbypass` | 43 |
| `src/main/java/me/earth/earthhack/impl/modules/client/pbgui` | 1 |
| `src/main/java/me/earth/earthhack/impl/modules/client/pbteleport` | 2 |
| `src/main/java/me/earth/earthhack/impl/modules/client/server` | 61 |
| `src/main/java/me/earth/earthhack/pingbypass` | 107 |
| **Total** | **214** |

The full project target now contains 2,136 Java files; the ported subset is
10,101 lines. 99 of the 214 files required source changes; the other 115 were
pure project/Java code and remain byte-for-byte equivalent apart from the copy.

Gradle was **not** run. The archive and `.zip` were not modified. No files
outside the five owned roots were touched.

## Translation performed

- Applied 318 fully qualified substitutions derived from the already-ported
  code and verified against the Yarn 1.21.11 build.6 merged jar, plus 263
  conservative simple-name substitutions.
- Expanded legacy Minecraft wildcard imports (`network`, `network.play.*`,
  `client.gui`, `entity.item`, `entity.projectile`) into explicit imports.
  Project, `java.*` and `io.netty.*` wildcards were left as in the archive.
- Preserved original package paths, class names, nested type names, field
  names, method names, settings, string literals, and control flow.
- Preserved legacy network plumbing names (`Packet`, `PacketBuffer`,
  `NetworkManager`, `INetHandler*`, `EnumConnectionState`,
  `EnumPacketDirection`, `NetHandlerPlayClient`, text `ITextComponent*`,
  etc.) instead of forcing incompatible Yarn signatures. These are listed as
  blockers below.
- Did not add stubs, simplifications, new bypass logic, or new TODOs. The TODO
  count remains exactly 33, matching the archive.

Mappings learned from the incomplete surrounding port were checked rather than
blindly propagated. In particular, nonexistent targets such as
`net.minecraft.client.gui.DrawableHelper`,
`net.minecraft.network.packet.s2c.play.PlayerSpawnS2CPacket`, and
`net.minecraft.network.handler.PacketDecoder` were not used as fake
replacements; the original names are retained and reported.

## Verification

- 214/214 files exist at the same relative paths as the archive.
- Package declarations and all top-level/nested class, interface and enum
  declarations are identical (0 differences).
- String literals are identical (0 differences), so setting names, commands,
  messages and passwords are unchanged.
- Field identifiers are identical (0 differences).
- Non-import line counts are identical for all 214 files. Eleven whole-file
  line counts differ only because wildcard imports were expanded or duplicate
  imports removed; control-flow keyword sequences, and brace/paren/bracket
  counts, are identical.
- No duplicate imports remain in the ported files.
- Legacy import scan: 29 distinct missing Minecraft classes (191 import
  occurrences) plus `com.mojang.authlib.GameProfile` (2 occurrences, supplied
  by Authlib, not the Minecraft jar). These are the intentional API gaps below.
- Missing project imports in the ported files: 4 distinct / 34 occurrences
  (`Caches` 21, `Earthhack` 11, `gui.click.Click` 1, `gui.click.HideableModule` 1).

## Blockers

Compilation is blocked by external work outside the allowed paths and by Yarn
1.21.11 APIs that have no faithful type-only rename. Gradle was not run, so
this report is based on source and jar inspection, not a compiler log.

1. **Legacy network core retained for signature compatibility.** The ported
   code still imports `net.minecraft.network.Packet` (12),
   `NetworkManager` (60), `PacketBuffer` (50), `EnumConnectionState` (5),
   `EnumPacketDirection` (5), `INetHandler` (4), `INetHandlerPlayServer` (3),
   `NetHandlerPlayClient` (5), `NetHandlerLoginClient` (1), and the
   handshake/login/status handler interfaces. Yarn uses
   `net.minecraft.network.packet.Packet<T extends PacketListener>` with
   `getPacketType()`/`apply(T)`, `ClientConnection`, `PacketByteBuf`,
   `PacketListener` subtypes and enum-to-packet-type registries. Existing
   non-owned files such as `impl/util/network/PacketUtil.java`,
   `impl/util/network/NetworkUtil.java`, `api/util/PingBypassSupport` and the
   core mixins still use the legacy names too, so this migration must be
   coordinated centrally; changing only the ported files would break those
   callers.

2. **Custom packet hierarchy cannot subclass Yarn payload packets.**
   `PbPacket`, `C2SPacket` and `S2CPacket` were preserved verbatim, but
   `CustomPayloadC2SPacket` and `CustomPayloadS2CPacket` are now final records
   taking a `CustomPayload`, not subclassable classes taking
   `(String, PacketBuffer)`. They also expose `CODEC`/`getPacketType()`/`apply()`
   instead of `writePacketData`/`getState().getPacketId(...)`. A faithful port
   needs a `CustomPayload` implementation plus codec registration, which would
   change protocol class structure and is therefore not invented here.

3. **Legacy text/chat API.** `ITextComponent` (12), `TextComponentString`
   (14), `TextComponentTranslation` (2), `ChatType` (1),
   `ChatAllowedCharacters` (1) and `CryptManager` (1) have no direct Yarn
   class equivalents. Yarn uses `Text.literal(...)`, `Text.translatable(...)`,
   `MutableText`, and modern chat-type/session APIs; `LiteralText` and
   `CryptManager` no longer exist in the jar.

4. **Netty pipeline and lazy holders.** `PbNetworkSystem` retains
   `NettyPacketDecoder`, `NettyPacketEncoder`, `NettyVarint21FrameDecoder`,
   `NettyVarint21FrameEncoder`, `NetworkSystem` and `LazyLoadBase` because
   1.21.11 uses `DecoderHandler`/`EncoderHandler`, packet codecs and different
   lazy/deferred holders. The constructor calls and event-loop fields also
   changed; restoring them requires semantic adaptation beyond a rename.

5. **GUI rendering/widget APIs.** `GuiPasswordField` still extends the legacy
   `net.minecraft.client.gui.Gui` and calls static `drawRect`; 1.21.11 uses
   `DrawContext.fill(...)` and a different `render(...)` signature.
   `ButtonWidget`, `TextFieldWidget`, `Screen` and the various `*Screen`
   classes were substituted where possible, but widget constructors,
   `addButton`/`addDrawableChild`, mouse/keyboard callbacks, and
   `drawScreen`/`render` signatures still need adaptation.

6. **Packet field/constructor drift.** Yarn packet classes are records with
   private final components and codec-based serialization.Files such as
   `PbNetHandler`, `IPbNetHandler`, `EntitySender`, `WorldSender`,
   `PingBypassWorldSender`, `ScoreboardSender`, login/status services and
   protocol packets still access MCP fields and constructors. `SPacketSpawnPlayer`
   in particular was merged into `EntitySpawnS2CPacket`, whose constructor
   requires an `EntityTrackerEntry`; no type-only rename preserves the original
   single-argument construction.

7. **Missing project dependencies outside the allowed roots.**
   - `me.earth.earthhack.impl.modules.Caches` — 21 imports in the ported files.
   - `me.earth.earthhack.impl.Earthhack` — 11 imports.
   - `me.earth.earthhack.impl.gui.click.Click` and `HideableModule` — 1 each.
   - `SplashScreenHelper` transitively imports
     `me.earth.earthhack.forge.util.ForgeSplashHelper` and
     `me.earth.earthhack.vanilla.Environment`; several other non-owned files
     also import `vanilla.Environment` or `forge.*`.
   These must be supplied or rewritten by the owning workstreams.

8. **Flat module stubs / bootstrap consistency.** `fabric/Bootstrap.java` and
   the flat stubs under `me/earth/earthhack/modules/**` were left untouched as
   instructed. `Bootstrap` already references `PbTeleport`, and `Managers`
   references `PingBypass.MODULES`/`PingBypass.init()`, so those integrations
   should be checked once the missing project classes above are available.

## Conclusion

The archive's 214 Java files are present in the Fabric target with their
package layout, identifiers, settings, literals and control flow preserved.
Mechanical MCP-to-Yarn type/import translation was applied where unambiguous.
The remaining work is genuine API migration and missing-dependency work, not
missing files or removed features; none of it was faked with stubs or disabled
code.

## Modernization appendix (semantic API migration)

The mechanical translation above was followed by a second, semantic pass against
Fabric 1.21.11 / Yarn `1.21.11+build.6`. This pass was limited to the same five
owned roots. Before it began, all 214 owned files were backed up to
`C:\Users\husey\AppData\Local\Temp\opencode\owned_before_modernize`; that backup
was used as the baseline for the changed-file list below. Signatures were checked
with `javap` against the cached remapped merged jar rather than guessed from
broken surrounding placeholders. Gradle was still not run.

### Result summary

- 106 of the 214 archived owned files were modified by this semantic pass.
- 4 new owned helper files were added, bringing the owned source count to 218.
- No stubs, disabled modules, feature removal, or new bypass logic were added.
- Package paths, class names, public method/field names, settings and string
  literals were retained except where a packet wrapper now carries the original
  literal (for example `PbPacketUtil.chatPacket(...)` and
  `PbCustomPayload.createBrandPacket(...)`).
- The TODO count is 28 (down from 33 in the pre-modernization backup). Five
  resolved comments concerned the GUI duck-interface workaround, the bare
  `Keyboard`/`Mouse` TODOs, a commented-out slot-click equality check, and the
  ability-packet ordering warning; no new TODOs were introduced.
- `S2CPacket.execute(ClientConnection)` remains intentionally empty because the
  archived original was also a no-op.

### New owned helpers

| File | Purpose |
|---|---|
| `src/main/java/me/earth/earthhack/pingbypass/util/PbPacketUtil.java` | Codec-era conversions: `RegistryByteBuf` item/hash codecs, `PlayerInput`, `ClickSlotC2SPacket`, `ChatMessageS2CPacket`, reflective player-list entry restoration, and `encodePlayC2SPacket(...)`. |
| `src/main/java/me/earth/earthhack/pingbypass/protocol/PbCustomPayload.java` | Preserves the legacy `"PingBypass"` channel buffer layout while wrapping it in Yarn `CustomPayload` / custom-payload packets. |
| `src/main/java/me/earth/earthhack/impl/modules/client/pingbypass/guis/PbGuiCompat.java` | Compatibility bridge for the migrated GUI/widget signatures. |
| `src/main/java/me/earth/earthhack/impl/modules/client/pingbypass/guis/GuiPageButtonList.java` | Restores the legacy button-list page behaviour using modern widgets. |

All helper paths above are relative to the project root. The changed-file list
below uses paths relative to `src/main/java/me/earth/earthhack/`.

### Changed files

Changed relative to `src/main/java/me/earth/earthhack/` in the five owned roots:

- `impl/modules/client/pbgui`: 1 file.
- `impl/modules/client/pingbypass`: 15 files.
- `impl/modules/client/server`: 7 files.
- `pingbypass`: 83 files.

<details>
<summary>Full changed-file list (106 archived files)</summary>

```text
impl/modules/client/pbgui/PbGui.java
impl/modules/client/pingbypass/guis/GuiAddPingBypass.java
impl/modules/client/pingbypass/guis/GuiConnectingPingBypass.java
impl/modules/client/pingbypass/guis/GuiPasswordField.java
impl/modules/client/pingbypass/ListenerCPacket.java
impl/modules/client/pingbypass/ListenerCustomPayload.java
impl/modules/client/pingbypass/ListenerEnablePingBypass.java
impl/modules/client/pingbypass/ListenerNoUpdate.java
impl/modules/client/pingbypass/ListenerTick.java
impl/modules/client/pingbypass/packets/PayloadManager.java
impl/modules/client/pingbypass/packets/PayloadReader.java
impl/modules/client/pingbypass/PingBypassSubmodule.java
impl/modules/client/pingbypass/serializer/friend/FriendSerializer.java
impl/modules/client/pingbypass/serializer/setting/SettingSerializer.java
impl/modules/client/pingbypass/submodules/sautocrystal/ListenerRenderPos.java
impl/modules/client/pingbypass/submodules/sautototem/ListenerSetSlot.java
impl/modules/client/server/ListenerCPacket.java
impl/modules/client/server/ListenerStartEating.java
impl/modules/client/server/ListenerStopEating.java
impl/modules/client/server/protocol/CopyPacket.java
impl/modules/client/server/protocol/handlers/PacketHandler.java
impl/modules/client/server/protocol/ProtocolPlayUtil.java
impl/modules/client/server/ServerModule.java
pingbypass/event/PbDisconnectEvent.java
pingbypass/event/PbPacketEvent.java
pingbypass/input/ClientInputService.java
pingbypass/input/Keyboard.java
pingbypass/input/Mouse.java
pingbypass/listeners/ClientSpeedService.java
pingbypass/listeners/CPacketInputService.java
pingbypass/listeners/CPacketPlayerService.java
pingbypass/listeners/InventoryService.java
pingbypass/listeners/Pb2bQueueListener.java
pingbypass/listeners/Pb2SManager.java
pingbypass/listeners/PbAntiTrollListener.java
pingbypass/listeners/PbBlockBreakService.java
pingbypass/listeners/PbCustomPayloadListener.java
pingbypass/listeners/PbDisconnectListener.java
pingbypass/listeners/PbLoginSuccessService.java
pingbypass/listeners/PbReceiveListener.java
pingbypass/listeners/PbRenderer.java
pingbypass/listeners/PbResourcePackListener.java
pingbypass/listeners/PbStatisticsManager.java
pingbypass/listeners/UnloadedTickService.java
pingbypass/nethandler/BaseNetHandler.java
pingbypass/nethandler/HandshakeHandler.java
pingbypass/nethandler/IPbNetHandler.java
pingbypass/nethandler/LoginHandler.java
pingbypass/nethandler/PasswordHandler.java
pingbypass/nethandler/PbNetHandler.java
pingbypass/nethandler/ServerInfo.java
pingbypass/nethandler/StatusHandler.java
pingbypass/nethandler/WaitingForJoinHandler.java
pingbypass/netty/PbNetworkManager.java
pingbypass/netty/PbNetworkSystem.java
pingbypass/PingBypass.java
pingbypass/protocol/c2s/AbstractC2SStringPacket.java
pingbypass/protocol/c2s/C2SActualPos.java
pingbypass/protocol/c2s/C2SBindSettingPacket.java
pingbypass/protocol/c2s/C2SClearFriendsPacket.java
pingbypass/protocol/c2s/C2SClickBlockPacket.java
pingbypass/protocol/c2s/C2SCommandPacket.java
pingbypass/protocol/c2s/C2SConfirmLagBack.java
pingbypass/protocol/c2s/C2SDamageBlockPacket.java
pingbypass/protocol/c2s/C2SFriendPacket.java
pingbypass/protocol/c2s/C2SJoinPacket.java
pingbypass/protocol/c2s/C2SKeyboardPacket.java
pingbypass/protocol/c2s/C2SMousePacket.java
pingbypass/protocol/c2s/C2SNoMotionUpdateEvent.java
pingbypass/protocol/c2s/C2SNoRotation.java
pingbypass/protocol/c2s/C2SOpenInventory.java
pingbypass/protocol/c2s/C2SPostKeyPacket.java
pingbypass/protocol/c2s/C2SRiddenEntityPosition.java
pingbypass/protocol/c2s/C2SSettingPacket.java
pingbypass/protocol/c2s/C2SSpeedPacket.java
pingbypass/protocol/c2s/C2SStayPacket.java
pingbypass/protocol/c2s/C2SStepPacket.java
pingbypass/protocol/C2SPacket.java
pingbypass/protocol/PbPacket.java
pingbypass/protocol/ProtocolFactory.java
pingbypass/protocol/s2c/S2CActualServerPacket.java
pingbypass/protocol/s2c/S2CAsyncTotemPacket.java
pingbypass/protocol/s2c/S2CBindSettingPacket.java
pingbypass/protocol/s2c/S2CChatPacket.java
pingbypass/protocol/s2c/S2CConfirmTransaction.java
pingbypass/protocol/s2c/S2CGameProfile.java
pingbypass/protocol/s2c/S2CLagBack.java
pingbypass/protocol/s2c/S2CPasswordPacket.java
pingbypass/protocol/s2c/S2CPositionPacket.java
pingbypass/protocol/s2c/S2CRenderPacket.java
pingbypass/protocol/s2c/S2CSettingPacket.java
pingbypass/protocol/s2c/S2CSwingPacket.java
pingbypass/protocol/s2c/S2CUnloadWorldPacket.java
pingbypass/protocol/s2c/S2CWindowClick.java
pingbypass/protocol/s2c/S2CWorldTickPacket.java
pingbypass/protocol/S2CPacket.java
pingbypass/proxy/ChunkSender.java
pingbypass/proxy/EntitySender.java
pingbypass/proxy/PingBypassWorldSender.java
pingbypass/proxy/PlayerListSender.java
pingbypass/proxy/ScoreboardSender.java
pingbypass/proxy/TimeAndWeatherSender.java
pingbypass/proxy/WorldSender.java
pingbypass/util/DataManagerUtil.java
pingbypass/util/MotionUpdateHelper.java
pingbypass/util/PacketBufferUtil.java
```

</details>

### API substitutions applied

- **Networking/core:** `NetworkManager` → `ClientConnection`; packet writes use
  `sendPacket(Packet<?>)` / `ClientConnection.send(Packet<?>)`; encryption and
  key generation use `NetworkEncryptionUtils` and `generateKeyPair()`; chat
  sending uses `ClientPlayNetworkHandler.sendChatMessage(String)`.
- **Custom packets:** subclassed custom payload packets were replaced with
  `PbCustomPayload` wrappers around `CustomPayload`,
  `CustomPayloadC2SPacket`/`S2CPacket`, `PayloadTypeRegistry` and codec-based
  registration. The legacy `"PingBypass"` buffer layout is unchanged.
- **Codecs/buffers:** `PacketBuffer` → `PacketByteBuf`/`RegistryByteBuf`; item
  and `ItemStackHash` reads/writes use their `PACKET_CODEC`; `PlayerInput` is the
  modern record; `ClickSlotC2SPacket` uses the modern hash/revision signature;
  `DataManagerUtil` writes `DataTracker.SerializedEntry` values.
- **ListenerCPacket:** removed `NetworkState.getFromPacket(...)` and
  `writePacketData(...)`; packet id plus payload are now emitted in one call via
  `PlayStateFactories.C2S.bind(...)` in `PbPacketUtil.encodePlayC2SPacket(...)`.
- **Text/chat:** `TextComponentString`/`TextComponentTranslation` → `Text.literal`
  / `Text.translatable`; S2C chat uses the 1.21.11 `ChatMessageS2CPacket` record
  through `PbPacketUtil.chatPacket(Text)`; simple notices use
  `GameMessageS2CPacket(Text, boolean)`.
- **Login/world:** `SPacketJoinGame` → `GameJoinS2CPacket` with
  `CommonPlayerSpawnInfo`; spawn position uses
  `PlayerSpawnPositionS2CPacket(WorldProperties.SpawnPoint)`; abilities,
  difficulty, held slot, player position/flags and player-list header/footer
  use their modern packet records.
- **Time/weather:** `WorldBorderInitializeS2CPacket(WorldBorder)`,
  `WorldTimeUpdateS2CPacket`, `GameStateChangeS2CPacket.RAIN_STARTED`,
  `RAIN_GRADIENT_CHANGED`, `THUNDER_GRADIENT_CHANGED`,
  `World.getRainGradient(float)` and `World.getThunderGradient(float)`.
  Because `ClientWorld` no longer exposes `GameRules`, the daylight-cycle flag
  is read reflectively from `ClientWorld.shouldTickTimeOfDay`, defaulting to
  `true` when the field is unavailable.
- **Player list:** `getPlayerInfoMap()` → `ClientPlayNetworkHandler.getPlayerList()`;
  `PlayerListEntry` accessors → `getProfile().id()`, `getLatency()`,
  `getGameMode()`, `getDisplayName()`, `shouldShowHat()`, `getListOrder()`;
  entries are `PlayerListS2CPacket.Entry`. Because the packet no longer exposes a
  mutable entry list, `PlayerListSender` restores the `entries` field through
  `ReflectionUtil`.
- **Scoreboard:** `TeamS2CPacket.updateTeam(team, true)`,
  `ScoreboardDisplaySlot.values()`, `getObjectiveForSlot(slot)`,
  `getScoreboardEntries(objective)` and
  `ScoreboardScoreUpdateS2CPacket(String, String, int, Optional<Text>, Optional<NumberFormat>)`.
- **Chunks:** `ClientWorld.getChunkManager()` plus the existing non-owned
  `IChunkProviderClient.getLoadedChunks()` mixin accessor, filtering to
  `WorldChunk`, and `ChunkDataS2CPacket(WorldChunk, LightingProvider, BitSet, BitSet)`
  with all section bits enabled.
- **Entities:** `World.loadedEntityList` → `ClientWorld.getEntities()`;
  lightning is filtered as `LightningEntity`; `EntitySpawnS2CPacket` constructors
  and a local `spawn(Entity, int)` helper replace the old per-type spawn packets;
  equipment uses `EntityEquipmentUpdateS2CPacket(int, List<Pair<...>>)`;
  attributes use `EntityAttributesS2CPacket(int, Collection<EntityAttributeInstance>)`
  with `AttributeContainer.getAttributesToSend()`; falling blocks use
  `Block.getRawIdFromState(...)`; attached decorations use
  `BlockAttachedEntity.getAttachedBlockPos()` and `Direction.getIndex()`;
  projectile owners use `ProjectileEntity.getOwner()`.
- **Modern entity names:** `IAnimals` → `MobEntity`, `EntityMinecart` →
  `AbstractMinecartEntity`, `EntitySpectralArrow` → `SpectralArrowEntity`,
  `EntityTippedArrow` → `ArrowEntity`, `EntitySnowball` → `SnowballEntity`,
  `EntityLlamaSpit` → `LlamaSpitEntity`, `EntityPotion` → `PotionEntity`,
  `EntityEnderPearl` → `EnderPearlEntity`, `EntityEnderEye` → `EyeOfEnderEntity`,
  `EntitySmallFireball`/`EntityDragonFireball`/`EntityWitherSkull` → the modern
  `ExplosiveProjectileEntity` subclasses, `EntityEgg` → `EggEntity`,
  `EntityTNTPrimed` → `TntEntity`, `EntityArmorStand` → `ArmorStandEntity`,
  `EntityItemFrame` → `ItemFrameEntity`, and `LightningBoltEntity` →
  `LightningEntity`.
- **GUI:** `DrawableHelper` static draws → `DrawContext.fill(...)`, modern
  `Screen.render(...)` signatures, `ButtonWidget`/`TextFieldWidget` constructors
  and `addDrawableChild(...)`; `GuiPageButtonList` and `PbGuiCompat` bridge the
  remaining signature differences without changing settings or labels.
- **Listener interface:** `IPbNetHandler` was regenerated from `javap` listener
  dumps with 65 default `on...` methods / 532 lines (63 packet handlers plus
  `onDisconnected` and `onDisconnect`), including `onCookieResponse(...)` and
  `onQueryPing(...)`.

### Verification

- Standalone `javac --release 21` harness: `jars 34`, `missing patterns []`,
  `sources 218`, `exit 1`, `diagnostic lines 7833`.
- Owned diagnostic filter: **0 diagnostic lines, 0 files, 0 errors**. The
  summarizer independently reports `files 0 errors 0 lines 0`.
- The nonzero compiler exit code is caused only by non-owned files. The full
  project still has 1,657 errors in 98 files; the largest non-owned offenders
  are `ListenerRender.java` (192), `ListenerModelPre.java` (179), `ESP.java`
  (153), `MixinMinecraft.java` (122), `MixinEntity.java` (103),
  `MixinItemRenderer.java` (99), `MixinGuiNewChat.java` (83),
  `CrystalChams.java` (65), `MixinPlayerControllerMP.java` (62),
  `MixinEntityLivingBase.java` (59), `Weather.java` (47) and
  `MixinEntityRenderer.java` (44).
- The harness uses a compile-only `PayloadTypeRegistry` shim so the owned sources
  can be checked without building the Fabric API; project sources still import
  the real `net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry`.
- Cached `datafixerupper-9.0.19.jar` was added to the harness classpath because
  `EntityEquipmentUpdateS2CPacket` requires `com.mojang.datafixers.util.Pair`.
  No project build files were changed.
- Gradle was never run. The archive and `.zip` were not modified. All edits
  stayed inside the five owned roots.

### Remaining blockers

- The 1,657 errors above are outside the allowed roots and belong to the wider
  port. In particular, `SplashScreenHelper` still imports
  `me.earth.earthhack.forge.util.ForgeSplashHelper` and
  `me.earth.earthhack.vanilla.Environment`, and several rendering files still
  depend on missing Fabric `v1.world` rendering APIs.
- `PlayerListS2CPacket.entries` is private in 1.21.11. Reflection preserves the
  legacy behaviour without changing the packet protocol; a future upstream API
  that exposes the collection would allow the reflection to be removed.
- `ClientWorld.shouldTickTimeOfDay` is also private and is read reflectively by
  `TimeAndWeatherSender`, with a `true` fallback. This is a client-side
  substitute for the removed `GameRules` lookup and matches the proxy's
  fake-world behaviour.
- `ChunkSender` depends on the non-owned mixin accessor
  `me.earth.earthhack.impl.core.mixins.util.IChunkProviderClient`. It compiles
  in the standalone harness, but that mixin must remain available in the final
  Fabric build.
- A full Gradle build must be run only after the non-owned workstreams resolve
  their errors; standalone `javac` cannot validate annotation processing,
  mixin refs, resource generation, or runtime Fabric wiring.

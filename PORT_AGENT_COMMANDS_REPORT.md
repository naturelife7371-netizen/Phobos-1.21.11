# Commands / Chat / Client Manager Port Report

Scope: `src/main/java/me/earth/earthhack/impl/commands/**`,
`src/main/java/me/earth/earthhack/impl/managers/chat/**`, and
`src/main/java/me/earth/earthhack/impl/managers/client/**`.

Target: Fabric/Yarn 1.21.11, Java 21. The read-only `3arthh4ck-1.8.5.zip`
and extracted `3arthh4ck-1.8.5\` were used only as the source of truth and were
not modified. No files outside the requested scope were changed.

## Changed files

### Chat, client and resource managers

- `impl/managers/chat/CommandManager.java`
- `impl/managers/chat/ChatManager.java`
- `impl/managers/chat/WrapManager.java`
- `impl/managers/client/PlayerManager.java`
- `impl/managers/client/macro/MacroManager.java`
- `impl/managers/client/PluginResourceManager.java`
- `impl/managers/client/resource/ResourceSupplier.java`
- `impl/managers/client/resource/PluginResource.java`
- `impl/managers/client/resource/PluginResourceLocation.java`
- `impl/managers/client/resource/PluginResourceSupplier.java`
- `impl/managers/client/resource/PluginResourcePack.java` (new)

### Commands and command GUI

- `impl/commands/util/CommandUtil.java`
- `impl/commands/ModuleListCommand.java`
- `impl/commands/PeekCommand.java`
- `impl/commands/QuitCommand.java`
- `impl/commands/HelpCommand.java`
- `impl/commands/LastCommand.java`
- `impl/commands/ConnectCommand.java`
- `impl/commands/EnchantCommand.java`
- `impl/commands/GameModeCommand.java`
- `impl/commands/GiveCommand.java`
- `impl/commands/KitCommand.java`
- `impl/commands/EntityDesyncCommand.java`
- `impl/commands/abstracts/AbstractStackCommand.java`
- `impl/commands/gui/CommandChatGui.java`
- `impl/commands/gui/CommandGui.java`
- Hidden `ChatScreen` callers: `HModulesCommand.java`, `HSettingCommand.java`,
  `HListSettingCommand.java`, `HMacroFlowCommand.java`,
  `HMacroCombineCommand.java`, `PhobosDotConfirmCommand.java`, `FailCommand.java`

### Packet command

- `impl/commands/packet/PacketCommandImpl.java`
- `impl/commands/packet/arguments/AbstractEntityArgument.java`
- `impl/commands/packet/arguments/AbstractEntityPlayerArgument.java`
- `impl/commands/packet/arguments/AdvancementArgument.java`
- `impl/commands/packet/arguments/AdvancementProgressArgument.java`
- `impl/commands/packet/arguments/AttributeArgument.java`
- `impl/commands/packet/arguments/BlockArgument.java`
- `impl/commands/packet/arguments/ChunkArgument.java`
- `impl/commands/packet/arguments/CombatTrackerArgument.java`
- `impl/commands/packet/arguments/EntityArgument.java`
- `impl/commands/packet/arguments/EntityDataMangerArgument.java`
- `impl/commands/packet/arguments/EntityPaintingArgument.java`
- `impl/commands/packet/arguments/EntityXPOrbArgument.java`
- `impl/commands/packet/arguments/ItemArgument.java`
- `impl/commands/packet/arguments/ItemStackArgument.java`
- `impl/commands/packet/arguments/MapDecorationArgument.java`
- `impl/commands/packet/arguments/NBTTagCompoundArgument.java`
- `impl/commands/packet/arguments/NonNullListArgument.java`
- `impl/commands/packet/arguments/PlayerCapabilitiesArgument.java`
- `impl/commands/packet/arguments/PotionArgument.java`
- `impl/commands/packet/arguments/PotionEffectArgument.java`
- `impl/commands/packet/arguments/RecipeArgument.java`
- `impl/commands/packet/arguments/ResourceLocationArgument.java`
- `impl/commands/packet/arguments/ScoreArgument.java`
- `impl/commands/packet/arguments/SoundEventArgument.java`
- `impl/commands/packet/arguments/StatBaseArgument.java`
- `impl/commands/packet/generic/GenericNonNullListArgument.java`
- `impl/commands/packet/factory/playerlistitem/SPacketPlayerListItemFactory.java`
- `impl/commands/packet/factory/playerlistitem/AddPlayerDataArgument.java`
- `impl/commands/packet/factory/playerlistheaderfooter/SPacketPlayerListHeaderFooterFactory.java`
- `impl/commands/packet/util/DummyBossInfo.java`
- `impl/commands/packet/util/DummyEntity.java`
- `impl/commands/packet/util/DummyPlayer.java`
- `impl/commands/packet/util/DummyScore.java`
- `impl/commands/packet/util/DummyScoreObjective.java`
- `impl/commands/packet/util/DummyScorePlayerTeam.java`
- `impl/commands/packet/util/DummyServer.java`
- `impl/commands/packet/util/DummyServerStatusResponse.java`

## Key adaptations

- Replaced legacy scheduler/thread calls with `mc.execute(Runnable)` and
  `mc.isOnThread()`; singleplayer server lookups now use `mc.getServer()`.
- Replaced legacy `GameProfile.getName()` with `GameProfile.name()`.
- Migrated inventory slot writes to
  `ScreenHandler.setStackInSlot(int slot, int revision, ItemStack stack)` and
  reads to `ScreenHandler.getSlot(int).getStack()`.
- Migrated player movement packets to nested
  `PlayerMoveC2SPacket.PositionAndOnGround` / `PlayerMoveC2SPacket.Full` and
  `VehicleMoveC2SPacket(Vec3d, float, float, boolean)`.
- Kept `renderCommandGui(String, int, int)` unchanged for existing
  `MixinGuiChat` callers; rendering now uses `TextRenderer` with `Matrix4f`
  and `VertexConsumerProvider`.
- Chat sending and deletion use the modern `ChatUtil` helper. `ChatHud` has no
  public delete-by-id API in 1.21.11, so deletion goes through the
  mixin-added `deleteChatLine` hook with a `replace` fallback.
- `Style` is final; `IStyle` casts were replaced with
  `Style.withInsertion(...)`. The old immutable-style middle-click duck
  behavior cannot survive without out-of-scope mixin changes.
- Resource loading moved from custom `ResourceLocation` / `Resource` legacy
  shapes to `Identifier`, `Resource`, `ResourceMetadataMap`,
  `ResourcePackInfo` and a new minimal `PluginResourcePack`. `Identifier` is
  final, so `PluginResourceLocation` no longer attempts to extend it.
- Registry lookups now use `Registries.<TYPE>` plus `Identifier`,
  `RegistryEntry`, `getEntry(...)`, `getRawId(...)`, and `getIds()` instead of
  removed static `REGISTRY` fields and numeric-ID helpers.
- `AdvancementProgress` uses its `CODEC` with `JsonOps`; `NbtCompound`
  arguments use `StringNbtReader.readCompound(String)` and codec conversion.
- `ItemStack` uses components, `getMaxCount()`, and modern constructors;
  legacy damage/metadata and `setTagCompound(...)` were removed.
- `DefaultedList.create()` became `DefaultedList.of()`.
- `MapDecoration` is now a record with a `RegistryEntry<MapDecorationType>`
  and `Optional<Text>` name; command argument syntax was preserved.
- `StatusEffectInstance` now requires `RegistryEntry<StatusEffect>`; potion
  and sound arguments use `RegistryEntry` values and `Identifier` names.
- Recipe lookup uses the server recipe manager reflectively because
  `RecipeManager.getRecipeById(int)` was removed in 1.21.11.
- Packet dummy classes were migrated to 1.21.11 constructors/abstract
  methods: `Entity(EntityType, World)` with data/storage overrides,
  `PlayerEntity.getGameMode()`, `BossBar.Style`, record-based
  `ScoreboardEntry`, full `ScoreboardObjective` construction, `ServerInfo`
  construction, `QueryableServer` overrides, and Fabric's
  `DataResourceStore.Key` contract on `DummyServer`.
- Packet event listeners keep existing command names and arguments while
  using `new EventListener<PacketEvent.Send<T>>(PacketEvent.Send.class,
  priority, T.class)`.

## Verification

API signatures were verified with `javap` against the Fabric Loom merged
1.21.11 jar and the remapped Fabric API jars, and cross-checked against
`API_MIGRATION.md` and `PORT_PB_REPORT.md`.

Final scoped compile:

```text
powershell -NoProfile -ExecutionPolicy Bypass -File
  C:\Users\husey\AppData\Local\Temp\opencode\compile-scoped.ps1
all=8263 scoped=2 errors=0
```

The filtered argfile was used because the original `javac.args` references
ten missing mixin sources owned by other workstreams. Temporary patched
copies were used for three out-of-scope syntax-error files
(`ListenerRender.java` in `nametags`/`skeleton` and `tracers/Tracers.java`)
so they did not mask scoped diagnostics. No out-of-scope source was edited.

All edited files were kept UTF-8 without a BOM.

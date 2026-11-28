# Misc module port report

## Scope

- Source (read-only): `3arthh4ck-1.8.5/src/main/java/me/earth/earthhack/impl/modules/misc/**`
- Target (owned): `src/main/java/me/earth/earthhack/impl/modules/misc/**`
- Target platform: Fabric 1.21.11 / Yarn `1.21.11+build.6`, Java 21.
- No Gradle task was run. No files outside the target `misc` tree were modified.

## File count

| Item | Count |
|---|---:|
| Archive `.java` files | 173 |
| Target `.java` files | 173 |
| Missing target files | 0 |
| Extra target files | 0 |

All package paths, class names, method names, and field names were preserved. Settings, listeners, control flow, and module behaviour were retained except where a Forge/MCP API no longer exists on 1.21.11 (see blockers).

## Verification performed

1. `check_imports.py` — **0 invalid imports**.
2. Direct `javac` diagnostics with the generated `misc_javac_args.txt` (Yarn 1.21.11 merged jar plus cached dependency jars, `-proc:none -implicit:none`, sources limited to the 173 misc files):
   - Summarised misc-scope errors (`summarize_errors2.py`): **0 errors in 0 files**.
   - Raw compiler output still contains **159 errors in 56 out-of-scope files** that are pulled in transitively through `-sourcepath src/main/java` (mostly `impl/util/**`, `impl/managers/**`, `impl/core/mixins/**`, and other `impl/modules/**` trees that were not part of this task and were not edited).
3. API replacements were checked with JDK 21 `javap` against the authoritative merged Yarn jar rather than guessed.

The misc tree itself is therefore source-clean; a full project compile is still blocked by unported/external code outside this task's scope.

## Blockers / unavoidable semantic gaps

### Out-of-scope sources (not edited, per task constraints)

Representative failures in the raw diagnostics include:

- `impl/util/helpers/blocks/BlockPlacingModule.java` — `SoundType`, `ItemBlock`, `net.minecraft.network.play.client.*`
- `impl/util/helpers/addable/ItemAddingModule.java` — `getItemStackDisplayName()`
- `impl/util/minecraft/MotionTracker.java` — `BlockFalling`
- `impl/managers/chat/WrapManager.java` — `ChatLine`
- `impl/managers/minecraft/**`, `impl/core/mixins/**`, `impl/modules/combat/**`, `impl/modules/render/**`
- `impl/event/listeners/SPacketEntityListener.java` — removed `EntityS2CPacket.MoveRelative`, `Rotate`, `RotateAndMoveRelative`
- `impl/core/mixins/network/client/ICPacketCustomPayload.java` — stale `@Accessor("data")`

These files are referenced by misc modules but live outside `impl/modules/misc/**`; they must be ported in their own tasks before a whole-project compile can pass.

### Recipe lookup (`autocraft/AutoCraft.java`)

1.12 `IRecipe`, `CraftingManager`, `ShapedRecipes`, `ShapelessRecipes`, `getMatchingStacks()`, `canFit(2,2)`, and `getRecipeOutput()` have no direct 1.21.11 client equivalents. The port uses the client registry (`getOrThrow(RegistryKeys.RECIPE).get(Identifier.of(name))`), `IngredientPlacement#getIngredients()`, and a shaped/shapeless size heuristic for the 2x2-vs-3x3 decision. This is the closest faithful equivalent; exact server-side recipe-book behaviour cannot be reproduced from the client.

### Confirm-transaction packets (`packets/ListenerConfirmTransaction.java`, `pingspoof/**`)

`CPacketConfirmTransaction` / `SPacketConfirmTransaction` and their action-id/accepted protocol were removed. The port maps them to `ClickSlotC2SPacket` / `ScreenHandlerSlotUpdateS2CPacket` and their `revision()` values. This preserves the surrounding flow but is not protocol-identical.

### Entity teleport packet hook (`packets/ListenerEntityTeleport.java`)

`EntityPositionSyncS2CPacket` is a record in 1.21.11, and the old `ISPacketEntityTeleport#setSetByPackets` packet-side hook cannot be applied to it. The packet-side flag assignment was removed while keeping the entity server-position update. This is a documented semantic gap, not a stub.

### Rendering and GUI APIs

Removed 1.12 draw calls, `GuiButton`/`GuiScreen`, `effectRenderer`, and texture binding were mapped to `DrawContext`, `ButtonWidget` builders, `ParticleManager`, `MapRenderer`/`MapTextureManager`, and `RenderPipelines.GUI_TEXTURED`. Visual output uses the closest Yarn equivalents; pixel-identical reproduction of 1.12 tooltips/map rendering is not possible.

### Item NBT / shulker contents (`autoregear/**`)

`ItemStack#getNbt()` and `BlockEntityTag` were replaced with data components (`ContainerComponent`, `DataComponentTypes.CONTAINER`, `DefaultedList`). Behaviour is equivalent for vanilla shulker containers, but arbitrary legacy NBT-only containers are no longer addressable through the removed API.

## Result

All 173 misc Java files were ported in place. The target misc tree passes import validation and produces zero misc-scope compiler errors. Remaining build failures are confined to out-of-scope code and the unavoidable API removals documented above. No bypass logic (Grim/NCP) was added or changed.

# Player Module Port Report — Forge 1.12.2/MCP → Fabric 1.21.11/Yarn

## Result

| Item | Value |
| --- | --- |
| Source files in scope | **149** (`3arthh4ck-1.8.5/src/main/java/me/earth/earthhack/impl/modules/player/**`) |
| Ported files in target | **149** |
| Missing / extra files | **0 / 0** (relative paths and package names preserved) |
| Parse errors in player tree | **0** |
| Compile errors in player tree | **0** |
| Settings registered before / after | **271 / 271** |
| Total project compile errors (out of scope) | **2516** across **359** non-player files |
| Gradle invoked | **No** (direct JDK 21 `javac` used instead) |

The entire `impl/modules/player` tree is ported and type-checks against Yarn
1.21.11+build.6 with JDK 21. The remaining project-wide errors are all outside
the permitted scope; see **Blockers** below.

## Method

1. Copied all 149 files from the read-only archive into the target tree, keeping
   every relative path, package, class, method, field, and setting unchanged.
2. Applied mechanical MCP → Yarn import and symbol passes (`convert_player.py`,
   `convert2.py` … `convert19.py`), then manually reviewed every Minecraft API
   call site against the Yarn-merged jar with JDK 21 `javap` (`query.py`).
3. Verified syntax with `javac -XDshould-stop.at=PARSE` using `parse.args`
   (`parse6_player.txt` → `COUNT 0`).
4. Verified types with a full direct-JDK-21 `javac -Xmaxerrs 10000 @args.txt`
   using a Gradle-cache classpath. `compile8.log` filtered through
   `filter_any.py` gives `player_errors8.txt` → `COUNT 0`.
5. Audited imports: no unresolved `net.minecraft.*` import remains against the
   Yarn jar; `com.mojang.authlib.GameProfile` resolves through Gradle
   dependencies and compiles.
6. Audited declarations: the only intentional declaration change is the removal
   of the MCP-era `SpecialPot` enum, replaced by `RegistryEntry<Potion>` values.

## API mapping summary

### Entities, worlds, and players
- `EntityPlayerSP` / `EntityPlayer` → `ClientPlayerEntity` / `PlayerEntity`.
- `World` / `ClientWorld` accessors: `getEntityByID` → `getEntityById`,
  `loadedEntityList` → `getEntities()`, `addEntityToWorld` → `addEntity`,
  `removeEntity` → `remove(RemovalReason.DISCARDED)`.
- MCP field/property names → Yarn accessors: `posX/Y/Z` → `getX/getY/getZ`,
  `rotationYaw/Pitch` → `getYaw/getPitch`, `motionX/Y/Z` → `getVelocity()`,
  `isSneaking()` → `isSneaking()`, `getEntityId()` → `getId()`,
  `getEntityBoundingBox/setEntityBoundingBox` → `getBoundingBox/setBoundingBox`,
  `onUpdate()` → `tick()`, `jumpMovementFactor` removed (`setVelocity` used).
- `ItemEntity.getItem()` → `getStack()`.
- `Entity.attackEntityFrom` has no Yarn counterpart; fake-player damage is
  routed through the existing `IEntityOtherPlayerMP` duck hooks.

### Inventory and screen handlers
- `PlayerInventory` field access → `getInventory()`, `getSelectedSlot()`,
  `setSelectedSlot(int)`, `getStack(int)`, `setStack(int,ItemStack)`.
- `screenHandler.getInventory().get(i)` → `getStacks().get(i)`.
- `windowClick(...)` → `clickSlot(...)`; cursor stack via
  `getCursorStack()/setCursorStack()`; `syncId` is a public field.
- `PlayerInputC2SPacket` replaces the removed
  `ClientCommandC2SPacket.Action.START_SNEAKING/STOP_SNEAKING`.

### Packets
- `CPacketPlayerDigging.Action.*` → `PlayerActionC2SPacket.Action.*`.
- 6-argument `PlayerInteractBlockC2SPacket` → `(Hand, BlockHitResult, int)`;
  `HitResult.getSide()/getPos()` call sites now use `BlockHitResult`.
- `SPacketMultiBlockChange.BlockUpdateData/getChangedBlocks()` →
  `ChunkDeltaUpdateS2CPacket.visitUpdates(BiConsumer<BlockPos,BlockState>)`.
- `CPacketUseEntity.getEntityId()` → `getEntityID()`;
  `HitResult.getEntity()` → `MinecraftClient.targetedEntity`.
- `SPacketConfirmTransaction` / `CPacketConfirmTransaction` →
  `PlayerActionResponseS2CPacket` (inbound) and `ButtonClickC2SPacket`
  (outbound). See caveat 1.
- `ClientCommandC2SPacket.getAction()` → `getMode()`; sprint modes map directly.
- Movement packets use `PlayerMoveC2SPacket.Full / PositionAndOnGround`.

### Potions and enchantments
- `PotionType` / `PotionTypes` / `SpecialPot` → `RegistryEntry<Potion>` with
  `PotionContentsComponent`, `Potions.*`, `Registries.POTION`, and
  `Registry.getEntry()` (`Enchantments.MENDING` for the mending check).

### Text and misc
- `new HoverEvent(Action.SHOW_TEXT, text)` → `new HoverEvent.ShowText(text)`;
  `new Style().setHoverEvent/setClickEvent` → `Style.EMPTY.withHoverEvent/withClickEvent`.
- `BlockPos(double,double,double)` → `BlockPos.ofFloored(x,y,z)`.
- `EntityPlayerAttack`: `onUpdate` → `tick`, removed `serverPosX/Y/Z`,
  `EntityTracker.getPositionLong`, and stale `@Override`s; limb-swing and armor
  access use `handSwingProgress` / `getEquippedStack(EquipmentSlot)`.

## Semantic caveats (closest available equivalents)

1. **Confirm transaction.** `SPacketConfirmTransaction` was removed. The port
   uses `PlayerActionResponseS2CPacket.sequence()` for inbound confirmation and
   `ButtonClickC2SPacket.syncId()/buttonId()` for outbound clicks. The original
   `windowId`, `actionNumber`, and `wasAccepted` fields are not all exposed, so
   `InventorySync` uses the closest available identifiers. Packet semantics on
   1.21.11 differ from 1.12.2 and cannot be reproduced exactly.
2. **Chunk render toggle / entity shader.** `MinecraftClient.renderChunksMany`
   and `GameRenderer.loadEntityShader` no longer exist. `Freecam` and `Spectate`
   attempt reflective access and silently fall back when the fields/methods are
   absent; on Yarn 1.21.11 this means vanilla rendering behaviour remains.
3. **Fake-player damage.** Client-side `Explosion` damage no longer applies
   damage in 1.21.11. `ListenerExplosion` reproduces the original radius and
   damage formula from `ExplosionS2CPacket` plus `DamageSources.explosion(...)`
   and routes through the `IEntityOtherPlayerMP` duck hooks. Because the client
   is not authoritative, server-side damage still cannot be forced.
4. **Explosion block density.** `World.getBlockDensity` was removed; it is
   reimplemented as the original 8×8×8 ray sampling using
   `world.raycast(new RaycastContext(..., ShapeType.COLLIDER, FluidHandling.NONE, entity))`.
5. **Spectate inventory sharing.** `PlayerEntity.inventory` and
   `playerScreenHandler` are final in Yarn 1.21.11, so the original object
   sharing is approximated by copying every stack (`setStack(i, stack.copy())`)
   into the fake entity's own inventory.
6. **Spectate position refresh.** `resetPositionToBB()` and writable
   `chunkCoordX/Z` fields were removed. `EntityPlayerNoInterp.resetPositionToBoundingBox()`
   calls `setPosition(...)` from the bounding box; `setPos` updates the chunk
   position internally, so the explicit chunk-field writes are no longer needed.
7. **Custom potions.** `PotionType.SPECIAL` entries become standalone
   `RegistryEntry.of(new Potion(...))` values. They are not registered in
   `Registries.POTION`, which is the closest mapping without touching
   registries outside the player tree.
8. **Sneak packets.** Scaffold's removed `START_SNEAKING/STOP_SNEAKING` actions
   are sent as `PlayerInputC2SPacket` with the corresponding `PlayerInput`
   state, which is the 1.21.11 transport for sneak state.

## Blockers (out of scope — not modified)

The full project does not compile because the surrounding infrastructure is
still Forge/MCP-era. All 2516 remaining errors are outside `impl/modules/player`,
concentrated in:

- `impl/event/**`, `impl/managers/**`, `impl/modules/Caches.java`,
  `impl/core/ducks/**`, and `impl/core/mixins/**` (stale field/method names and
  mixin targets).
- Non-player module trees such as `impl/modules/render/**`, `combat/**`,
  `client/**`, and `pingbypass/**` (LWJGL/Forge rendering and networking APIs).
- Stale util signatures still referenced by those trees, e.g.
  `NetworkUtil.send(Packet<?>)`, `RayTraceUtil.getBlockHitResult(float,float)`,
  `InventoryUtil.get(int)`, `ItemUtil`, and `Render3DEvent`.
- No direct Yarn 1.21.11 replacement exists for `SPacketConfirmTransaction`,
  `renderChunksMany`, removed damage APIs, or client-side explosion damage;
  these are handled with the caveats above rather than left unresolved.

Per the task constraints, the archive/zip, `api/**`, `util/**`, `managers/**`,
`client/gui/**`, `fabric/**`, and the flat stubs under `modules/**` were not
edited, and Gradle was not run. No commits or pushes were made (the workspace
is not a git repository).

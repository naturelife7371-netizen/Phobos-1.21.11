# Port Agent Report — util/network, util/math, util/helpers, util/thread, util/text, util/ncp, util/discord, managers/thread

## Objective

Port the 3arthh4ck 1.8.5 utility and thread code to Fabric/Yarn 1.21.11 / Java 21 with behavior-preserving adaptations. The read-only source of truth was `3arthh4ck-1.8.5.zip` and the extracted `3arthh4ck-1.8.5\` directory; neither was modified.

## Changed files

### `impl/util/network`
- `src/main/java/me/earth/earthhack/impl/util/network/CustomPacket.java`
- `src/main/java/me/earth/earthhack/impl/util/network/WrappedPacket.java`
- `src/main/java/me/earth/earthhack/impl/util/network/PacketUtil.java`
- `src/main/java/me/earth/earthhack/impl/util/network/NetworkUtil.java`
- `src/main/java/me/earth/earthhack/impl/util/network/ServerUtil.java`
- `src/main/java/me/earth/earthhack/impl/util/network/PhysicsUtil.java`

### `impl/util/text` and `impl/util/thread`
- `src/main/java/me/earth/earthhack/impl/util/text/ChatUtil.java`
- `src/main/java/me/earth/earthhack/impl/util/thread/EnchantmentUtil.java`
- `src/main/java/me/earth/earthhack/impl/util/thread/LookUpUtil.java`

### `impl/util/math`
- `src/main/java/me/earth/earthhack/impl/util/math/RotationUtil.java`
- `src/main/java/me/earth/earthhack/impl/util/math/rotation/RotationSmoother.java`
- `src/main/java/me/earth/earthhack/impl/util/math/RayTraceUtil.java`
- `src/main/java/me/earth/earthhack/impl/util/math/raytrace/RayTracer.java`
- `src/main/java/me/earth/earthhack/impl/util/math/raytrace/RayTraceFactory.java`
- `src/main/java/me/earth/earthhack/impl/util/math/raytrace/CollisionFunction.java`
- `src/main/java/me/earth/earthhack/impl/util/math/position/PositionUtil.java`
- `src/main/java/me/earth/earthhack/impl/util/math/path/PathFinder.java`
- `src/main/java/me/earth/earthhack/impl/util/math/path/PathCache.java`
- `src/main/java/me/earth/earthhack/impl/util/math/geocache/Sphere.java`
- `src/main/java/me/earth/earthhack/impl/util/math/geocache/SphereCache.java`
- `src/main/java/me/earth/earthhack/impl/util/math/geocache/AbstractSphere.java`
- `src/main/java/me/earth/earthhack/impl/util/math/DistanceUtil.java`

### `impl/util/helpers`
- `src/main/java/me/earth/earthhack/impl/util/helpers/disabling/DisablingModule.java`
- `src/main/java/me/earth/earthhack/impl/util/helpers/blocks/BlockPlacingModule.java`
- `src/main/java/me/earth/earthhack/impl/util/helpers/blocks/ObbyModule.java`
- `src/main/java/me/earth/earthhack/impl/util/helpers/blocks/ObbyUtil.java`
- `src/main/java/me/earth/earthhack/impl/util/helpers/blocks/ObbyListener.java`
- `src/main/java/me/earth/earthhack/impl/util/helpers/blocks/modes/Pop.java`
- `src/main/java/me/earth/earthhack/impl/util/helpers/blocks/attack/InstantAttackListener.java`
- `src/main/java/me/earth/earthhack/impl/util/helpers/blocks/attack/GlobalAttackHelper.java`
- `src/main/java/me/earth/earthhack/impl/util/helpers/addable/ItemAddingModule.java`
- `src/main/java/me/earth/earthhack/impl/util/helpers/addable/BlockAddingModule.java`
- `src/main/java/me/earth/earthhack/impl/util/helpers/addable/setting/component/SimpleRemovingComponent.java`
- `src/main/java/me/earth/earthhack/impl/util/helpers/gui/GuiModule.java`

### `impl/util/ncp`
- `src/main/java/me/earth/earthhack/impl/util/ncp/Visible.java`
- `src/main/java/me/earth/earthhack/impl/util/ncp/NcpInteractTrace.java`

### `impl/managers/thread`
- `src/main/java/me/earth/earthhack/impl/managers/thread/connection/ConnectionManager.java`
- `src/main/java/me/earth/earthhack/impl/managers/thread/scheduler/Scheduler.java`
- `src/main/java/me/earth/earthhack/impl/managers/thread/safety/SafetyRunnable.java`
- `src/main/java/me/earth/earthhack/impl/managers/thread/safety/SafetyManager.java`
- `src/main/java/me/earth/earthhack/impl/managers/thread/safety/ListenerSpawnObject.java`
- `src/main/java/me/earth/earthhack/impl/managers/thread/holes/HoleManager.java`
- `src/main/java/me/earth/earthhack/impl/managers/thread/holes/HoleRunnable.java`
- `src/main/java/me/earth/earthhack/impl/managers/thread/EntityProvider.java`

## Key adaptations

- **Packet system**
  - Kept existing Yarn-oriented public helper signatures used by callers: `PacketUtil.sendAction(ClientCommandC2SPacket.Mode)`, `PacketUtil.attackPacket(int)` → `PlayerInteractEntityC2SPacket`, and the existing `doPosition` / `doRotation` / `doPosRot*` APIs.
  - `CustomPacket.getState()` returns raw Yarn `NetworkState` and defaults via `PlayStateFactories.S2C.bind(RegistryByteBuf.makeFactory(DynamicRegistryManager.EMPTY))`.
  - `WrappedPacket` implements `Packet<ServerPlayPacketListener>`, returns `PlayStateFactories.C2S.bind(...)`, and delegates `getPacketType()` / `apply(...)` to the wrapped packet.
  - `ClientCommandC2SPacket.Mode` has no sneak modes; legacy `START_SNEAKING` / `STOP_SNEAKING` behavior was preserved with `PacketUtil.sneak(boolean)` using `PlayerInputC2SPacket`.
  - Placement sends use `PlayerInteractBlockC2SPacket`, `HandSwingC2SPacket`, `PlayerMoveC2SPacket.LookAndOnGround`, and actual `PingBypass.sendToActualServer(Packet<?>)`.

- **Chat / server / physics**
  - `ChatUtil` invokes the optional ping-bypass chat hook reflectively via `PingBypassSupport.class.getMethod("sendPacket", S2CChatPacket.class)`; a missing hook is silently ignored.
  - `ServerUtil`, `ConnectionManager`, `EnchantmentUtil`, `LookUpUtil`, and `PhysicsUtil` were ported to current Yarn APIs.

- **Math and ray tracing**
  - Preserved rotation/distance semantics with `Vec3d`, `Vec3i.getSquaredDistance(...)`, `Vec3i.getSquaredDistanceFromCenter(...)`, `Box.getAverageSideLength()`, and `BlockPos.ofFloored(...)`.
  - `RayTracer` entity ray traces return `net.minecraft.util.hit.HitResult` / `EntityHitResult`, not `BlockHitResult`.
  - Replaced legacy `hitVec` with `BlockHitResult.getPos()` and added `RayTraceUtil.getRayTraceResultWithEntity(float, float, Entity)` as a compatibility alias.
  - `SimpleOption#getValue()` replaced `.get()` where required by Yarn 1.21.11.

- **Placement / obby helpers**
  - `BlockItem` replaced `ItemBlock`; placement now uses `ItemPlacementContext`, `Block#getPlacementState`, `Block.NOTIFY_ALL`, `BlockState#isReplaceable`, `BlockSoundGroup`, and `ItemStack#decrement`.
  - Inventory access moved to `PlayerInventory#getSelectedSlot()`, `getStack(int)`, and `PlayerEntity#getOffHandStack()`.
  - Entity queries moved to `World#getOtherEntities(...)` / `getEntitiesByClass(...)`; `preventEntitySpawning` became `Entity#canAvoidTraps()`.
  - Crystal attack packets became `PlayerInteractEntityC2SPacket` via `PacketUtil.attackPacket(entity.getId())`.
  - Spawn listeners were ported from `SPacketSpawnObject` to `EntitySpawnS2CPacket`, with `EntityType.END_CRYSTAL` and `BlockPos.ofFloored(...)`.
  - `NcpInteractTrace` now uses `BlockState#isSolid`, `isLiquid`, collision shapes, and `VoxelShape#getBoundingBox()`.

- **Thread / GUI helpers**
  - `MinecraftClient#execute` / `isOnThread()` replaced Forge scheduler calls.
  - `Lists.newArrayList(Iterable)` is used where `World#getEntities()` returns `Iterable<Entity>`, not `Collection`.
  - `BlockPos.Mutable#set(...)` replaced `setPos(...)`.
  - `GuiModule` uses Yarn `Screen` and `MinecraftClient#setScreen(...)`.

## Verification

All signatures were checked against the cached Yarn 1.21.11 merged jar with `javap`, plus `API_MIGRATION.md` and available Fabric API sources. No API signatures were guessed.

### Scoped javac

- Argfile: `C:\Users\husey\AppData\Local\Temp\opencode\utilnet-javac.args`
- Log: `C:\Users\husey\AppData\Local\Temp\opencode\utilnet-javac.log`
- Scoped log: `C:\Users\husey\AppData\Local\Temp\opencode\utilnet-scoped.log`
- Final result: `total_error_lines=570 scoped_blocks=0`
- Scoped error count went from 118 error blocks to 0.

### Full javac attempt

- Argfile: `C:\Users\husey\AppData\Local\Temp\opencode\utilnet-full-javac.args`
- Log: `C:\Users\husey\AppData\Local\Temp\opencode\utilnet-full-javac.log`
- Scoped log: `C:\Users\husey\AppData\Local\Temp\opencode\utilnet-full-scoped.log`
- Result: `total_error_lines=723 scoped_blocks=0`
- Remaining errors are outside this agent's scope (mixins, render, and other module packages owned by other agents).

### Encoding check

- 44 changed Java files were checked for a UTF-8 BOM: `checked=44 bom=0`.

## Notes / out-of-scope observations

- `S2CChatPacket.java` remains out of scope and still contains legacy `MessageType.SYSTEM`, `MessageType.byId(...)`, and `type.getId()`.
- `PingBypassSupport` remains out of scope and still lacks `sendPacket(S2CChatPacket)`; the reflective chat hook therefore becomes a no-op when that method is absent.
- `build.gradle` has no Discord RPC dependency and was not modified; the Discord RPC jar was only added to temporary javac argfiles.
- No files in `3arthh4ck-1.8.5.zip`, `3arthh4ck-1.8.5\`, `build.gradle`, resources, mixin JSON, or scripts were modified.

## Status

Scoped compile errors: **0**. Full javac was attempted and contains only unrelated, out-of-scope errors.

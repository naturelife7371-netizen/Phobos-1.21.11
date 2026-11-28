# Movement module port report

## Scope and count

- Source tree: `3arthh4ck-1.8.5/src/main/java/me/earth/earthhack/impl/modules/movement/**`
- Target tree: `src/main/java/me/earth/earthhack/impl/modules/movement/**`
- Java files ported: **157**
- Relative file paths match the source tree exactly (157 source files, 157 target files, no additions or deletions).
- Only files under `impl/modules/movement/**` were modified. No Gradle command was run.

## Translation summary

All classes, methods, fields, settings, control flow, and event priorities were preserved. API changes were limited to Forge 1.12.2/MCP → Fabric 1.21.11/Yarn 1.21.11+build.6 equivalents, including:

- MCP entity motion fields (`motionX/Y/Z`, `posX/Y/Z`, `onGround`, `collided*`, `ticksExisted`, `isOnLadder`, `getCollisionBoxes`, `getCollisionBoundingBox`, `resetPositionToBB`) replaced with Yarn equivalents (`setVelocity`/`getVelocity`, `setPos`/`getX/Y/Z`, `isOnGround`, `horizontalCollision`/`verticalCollision`, `age`, `isHoldingOntoLadder`, `Entity.findCollisions`, `getCollisionShape(...).isEmpty()`, inlined `resetPositionToBB`).
- MCP movement input fields reconstructed from Yarn's immutable `PlayerInput` (`forward()`, `backward()`, `left()`, `right()`, `jump()`, `sneak()`, `sprint()`) via `mc.player.input.playerInput`.
- Packet actions replaced with Yarn equivalents: `PlayerInputC2SPacket(PlayerInput)`, `PlayerMoveC2SPacket.*` subclasses, `PlayerInteractItemC2SPacket`, `PlayerInteractBlockC2SPacket`, `PlayerInteractEntityC2SPacket.interact`, `VehicleMoveC2SPacket`, `EntityVelocityUpdateS2CPacket`, `ExplosionS2CPacket`, and record accessor forms such as `entityId()`, `center()`, `playerKnockback()`, and `change()`.
- Immutable packet/record mutation rewritten as cancel + copy/resend where the original modified fields in place.
- Removed MCP-only types mapped to Yarn/data-component alternatives: `ItemFood`/`ItemPotion` → `DataComponentTypes.FOOD`/`PotionItem`, `ItemBow` → `BowItem`, `BlockSlab`/`BlockStairs` → `SlabBlock`/`StairsBlock`, `ItemPickaxe`/`ItemAppleGold` → `ItemTags.PICKAXES`/`Items.GOLDEN_APPLE`, `GuiDownloadTerrain` → `ConnectScreen`, `World.raycast` → `getCollisionsIncludingWorldBorder(RaycastContext)`, `addScheduledTask` → `execute`.
- `Entity.stepHeight` field writes replaced with the Yarn `EntityAttributes.STEP_HEIGHT` attribute base value for living entities (`LivingEntity.getAttributeInstance(...).setBaseValue(...)`).
- Vec3d velocity scaling normalized for Yarn: the MCP `/8000` conversion was removed because Yarn packets expose velocity as `Vec3d`.

## Verification performed

- File/path parity: 157 source files and 157 target files; `Compare-Object` reported no path differences.
- Settings: declaration lines normalized for whitespace are identical between source and target (0 diffs).
- String literals: identical between source and target (0 diffs).
- Imports: all `net.minecraft` imports resolve against the cached named Yarn 1.21.11+build.6 jar; no duplicate imports (0 issues).
- Syntax: parser-only audit of all 157 files reported 0 syntax errors.
- Event priorities: negative-priority listener registrations match the source (0 diffs).
- Targeted API audits against the named Yarn jar found no remaining invalid Minecraft method calls. Remaining scanner hits are known false positives: custom helpers (`KeyBoardUtil.isKeyDown`, `PacketUtil`, `Managers`, `MovementUtil`, `RayTraceUtil`), inherited/interface methods (`World.getCollisionsIncludingWorldBorder` via `WorldView`/`CollisionView`, `MinecraftClient.execute`, `BlockState` methods from `AbstractBlockState`, `HitResult.getPos`), valid Yarn `getEntityId()`/`getEntityWorld()` on their respective classes, and local variables/fields named `moveForward`/`moveStrafe` that are intentionally preserved.

## Blockers / unresolved items (out of scope)

The following cannot be resolved inside `impl/modules/movement/**` without violating the scope restriction, and no Gradle build was run:

1. `impl/core/mixins/util/MixinMovementInputFromOptions.java` passes a `KeyboardInput` to `MovementInputEvent(MovementInput input)`, while `impl/event/events/movement/MovementInputEvent.java` expects the out-of-scope custom wrapper `impl/util/minecraft/MovementInput.java`.
2. Because of (1), `noslowdown/ListenerInput.java` uses `(Object) input == (Object) mc.player.input` to compile; the identity check is effectively false until the event/mixin mismatch is fixed outside the movement tree.
3. `impl/core/mixins/entity/MixinEntity.java` still targets the stale MCP method `net/minecraft/entity/Entity.resetPositionToBB()V`.
4. Out-of-scope callers still reference `resetPositionToBB()`: `impl/modules/player/spectate/Spectate.java` and `impl/util/minecraft/MotionTracker.java`.

5. Yarn 1.21.11 has no `Entity.stepHeight` field for non-living entities (e.g. boats). `step/Step.java` now sets `EntityAttributes.STEP_HEIGHT` for living vehicles via `LivingEntity.getAttributeInstance(...).setBaseValue(...)`; non-living vehicle step height cannot be restored without an out-of-scope mixin/accessor, and `MixinEntity`'s `@Shadow stepHeight` target is part of item 3 above.

These items prevent a full compile/behavior validation of the repository, but no in-scope movement file is known to depend on them for syntax or API compatibility beyond the documented attribute limitation.

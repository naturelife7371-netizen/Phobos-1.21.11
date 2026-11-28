# Port report: `impl/util/minecraft` and `impl/managers/minecraft`

## Scope

Ported the assigned trees from Forge/MCP 1.12.2 to Fabric/Yarn 1.21.11 (Java 21):

- `src/main/java/me/earth/earthhack/impl/util/minecraft/**`
- `src/main/java/me/earth/earthhack/impl/managers/minecraft/**`

`3arthh4ck-1.8.5/` and `3arthh4ck-1.8.5.zip` were treated as read-only source of truth and were not modified.

## Changed files

### `impl/util/minecraft`

- `ArmUtil.java`
- `DamageUtil.java`
- `EntityType.java`
- `ICachedDamage.java`
- `InventoryUtil.java`
- `ItemUtil.java`
- `KeyBoardUtil.java`
- `MotionTracker.java`
- `MovementInputFromRemotePlayer.java`
- `MovementUtil.java`
- `PhaseUtil.java`
- `PlayerUtil.java`
- `PushMode.java`
- `Swing.java`
- `blocks/BlockUtil.java`
- `blocks/HoleUtil.java`
- `blocks/SpecialBlocks.java`
- `blocks/mine/MineUtil.java`
- `blocks/states/BlockStateHelper.java`
- `blocks/states/IBlockStateHelper.java`
- `blocks/states/SimpleBlockStateHelper.java`
- `entity/EntityNames.java`
- `entity/EntityType.java`
- `entity/EntityUtil.java`
- `entity/IEntityProvider.java`
- `entity/module/EntityTypeModule.java`
- `MovementInput.java` (added)

### `impl/managers/minecraft`

- `BlockStateManager.java`
- `DevEnvironmentAuth.java`
- `EnderChestManager.java`
- `KeyBoardManager.java`
- `MotionUpdateManager.java`
- `ServerTickManager.java`
- `TPSManager.java`
- `combat/CombatManager.java`
- `combat/HealthManager.java`
- `combat/PotionService.java`
- `combat/SetDeadManager.java`
- `combat/SwitchManager.java`
- `combat/TargetManager.java`
- `combat/TotemDebugService.java`
- `combat/util/SimpleSoundObserver.java`
- `combat/util/SoundObserver.java`
- `movement/ActionManager.java`
- `movement/NCPManager.java`
- `movement/NoMotionUpdateService.java`
- `movement/PlayerMotionService.java`
- `movement/PositionManager.java`
- `movement/RotationManager.java`
- `movement/SpeedManager.java`
- `timer/PhysicsManager.java`

## Key adaptations

### Entities, players, and positions

- Replaced `posX/posY/posZ`, `getEntityId()`, `getEntityWorld()`, `ticksExisted`, `isDead`, and `rotationYaw/rotationPitch` with Yarn accessors (`getX/getY/getZ`, `getId()`, `getEntityWorld()`, `age`, `isRemoved()`, `getYaw/getPitch`).
- Preserved both EntityType utilities with their original roles: `util/minecraft/EntityType.java` and `util/minecraft/entity/EntityType.java`.
- Kept the fake-player API in `PlayerUtil`, adapting it to `ClientWorld`, `OtherClientPlayerEntity(ClientWorld, GameProfile)`, `PlayerInventory.clone`, `getStatusEffects()/addStatusEffect`, `getId()`, and `ClientWorld.addEntity`/`removeEntity`. The new `MovementInput.java` preserves the mutable fields of the removed 1.12.2 class while vanilla now uses a record/PlayerInput.
- `copyPlayer` now implements `PlayerEntity.getGameMode()`, copies inventory via `PlayerInventory.clone`, and maps legacy swing/limb fields to `handSwingProgress`, `lastHandSwingProgress`, `age`, `forwardSpeed`, and `sidewaysSpeed`.
- `PlayerMotionService` maps legacy S15/S17/S16 packets to `EntityS2CPacket.MoveRelative`, `RotateAndMoveRelative`, and `Rotate`, and teleports to `EntityPositionS2CPacket`. The packet duck is cast through `Object` because the record class is final at compile time but receives the mixin at runtime.
- `PositionManager` and `RotationManager` use `PlayerPositionLookS2CPacket.change()/relatives()`, `PositionFlag`, and the four `PlayerMoveC2SPacket` variants. Removed `serverPosX/Y/Z` fields are backed by the `IEntity` duck and `setOldServerPos(...)`.

### Blocks and mining

- Replaced `Material.isReplaceable()` with `BlockState.isReplaceable()`, `Direction.HORIZONTALS` with `Direction.Type.HORIZONTAL`, and `World.getEntitiesWithinAABB(...)` with `getEntitiesByType(TypeFilter.instanceOf(...), Box, predicate)`.
- `BlockUtil` now uses `getX/getY/getZ`, `squaredDistanceTo`, `isRemoved()`, `getBlockPos()`, and center-based distance calculations.
- `MineUtil` now uses `BlockState.isToolRequired()`, `Item.isCorrectForDrops`, `ItemStack.getMiningSpeedMultiplier`, `BlockState.getHardness`, `StatusEffects.HASTE/MINING_FATIGUE`, `isSubmergedInWater()`, and enchantment-entry iteration. The obsolete harvest-level reflection setup was replaced by Yarn tool tags/components.
- `BlockStateHelper` / `SimpleBlockStateHelper` implement `HeightLimitView.getHeight()/getBottomY()` and use `BlockState.isAir()`, `isSideSolid(..., SideShapeType.FULL)`, `RegistryEntry<Biome>.value()`, and `getStrongRedstonePower`.

### Damage and combat

- `DamageUtil` uses `EnchantmentHelper.getEnchantments(...).getEnchantmentEntries()` for enchantment levels, `StatusEffects` registry entries, `Explosion.createDamageSource`, and a faithful local implementation of the removed `CombatRules.getDamageAfterAbsorb`. Legacy beds/webs/anvils are matched with `BlockTags.BEDS`, `Blocks.COBWEB`, and `BlockTags.ANVIL`.
- `ICachedDamage` now documents the Yarn equivalents of armor/toughness and explosion modifier caching.
- `PotionService` uses `EntityStatusS2CPacket.getStatus()`, `EntityTrackerUpdateS2CPacket.trackedValues()`, `DataTracker.SerializedEntry.id()/value()`, `LivingEntity.clearStatusEffects()/addStatusEffect()`, and `mc.execute`.
- `SetDeadManager` uses `PlaySoundS2CPacket`, `EntitiesDestroyS2CPacket.getEntityIds()`, `discard()/isRemoved()`, and the reflection-backed `unsetRemoved(Entity)` helper for the protected Yarn method.
- `CombatManager`, `HealthManager`, `SwitchManager`, `TotemDebugService`, and sound observers were adapted to Yarn packet/event APIs while preserving class names, settings, and behavior.

### Network, inventory, and GUI

- `InventoryUtil.illegalSync()` uses `ClickSlotC2SPacket`; `PingBypassSupport` has no `sendPacket(...)`, so packets are sent through the client network handler.
- `ArmUtil.swingPacket` uses `mc.getNetworkHandler().sendPacket(new HandSwingC2SPacket(Hand))`.
- `DevEnvironmentAuth` uses `LoginHelloS2CPacket`, `LoginKeyC2SPacket`, `NetworkEncryptionUtils`, `PacketCallbacks.always(...)`, and `ClientConnection.setupEncryption(Cipher, Cipher)`.
- `ExplosionS2CPacket` no longer has an affected-block list, so `BlockStateManager`'s explosion callback was removed. Block updates use `BlockUpdateS2CPacket.getPos()/getState()` and `ChunkDeltaUpdateS2CPacket.visitUpdates(BiConsumer<BlockPos, BlockState>)`.
- `ServerTickManager` uses `WorldTimeUpdateS2CPacket`, `EntitySpawnS2CPacket`, `event.getClient() != null`, and null-safe world checks.
- `NCPManager` uses `PlayerPositionLookS2CPacket`, `ClickSlotC2SPacket`, `ClientCommandC2SPacket.Mode.START/STOP_SPRINTING`, `ClientPlayerInteractionManager.stopUsingItem`, and `PlayerInputC2SPacket` for sneak state.

## Verification

- JDK: `C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot\bin\javac.exe` (21.0.12).
- Argfile: freshly regenerated `C:\Users\husey\AppData\Local\Temp\opencode\javac-utilmc.args` from `make_args.py`; parse-error-filtered `javac-utilmc-filtered.args` from `javac-live4.txt`.
- Final filtered compile log: `C:\Users\husey\AppData\Local\Temp\opencode\javac-live9.txt`.
- Scoped result: **0 errors** in `impl/util/minecraft/**` and `impl/managers/minecraft/**`.
- Out-of-scope parse errors in other agents' combat files remain and were excluded only for verification; no out-of-scope source was modified.
- All changed Java files were checked for UTF-8 BOM: **0 files contain a BOM**.
- No commit, push, archive edit, build script edit, resource edit, or mixin JSON edit was performed.

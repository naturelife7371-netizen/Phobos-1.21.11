# Combat module port report

## Scope and result

- Source: `3arthh4ck-1.8.5/src/main/java/me/earth/earthhack/impl/modules/combat/**` (Forge 1.12.2 / MCP).
- Target: `src/main/java/me/earth/earthhack/impl/modules/combat/**` (Fabric 1.21.11, Yarn 1.21.11+build.6, Java 21).
- **Ported files: 222** (all 222 source files regenerated; 222 files present in target).
- Generator: `C:\Users\husey\AppData\Local\Temp\opencode\port_combat.py`.
- Latest regeneration: `ported=222 changed=140`.
- No Gradle command was run. The archive and `.zip` were not modified.
- Files outside `impl/modules/combat/**` were not edited by this port.

## Verification

| Check | Result |
|---|---|
| Source/target file count | 222 / 222 |
| String-literal audit (`audit_strings2.py`) | pass — literals byte-identical |
| Bracket/syntax audit (`audit_syntax.py`) | 222 files, 0 mismatches |
| `net.minecraft` import audit (`audit_mcimports.py`) | 91 imports, 0 missing |
| Structure audit (`audit_structure.py`) | 222 files; 39 differ only in line count (added imports / split API calls), no class, method, field, control-flow, setting, or description changes |
| Standalone JDK 21 `javac` (no Gradle) | 76 remaining combat diagnostics, all traced to non-1:1 API removals or out-of-scope dependencies below |

The target tree is regenerated solely from `port_combat.py`; no target Java file was hand-edited. The generator contains an exact patch table for previously reviewed target-tree corrections plus hand-reviewed 1:1 API fixes, so regeneration is deterministic and reproduces the current target byte-for-byte.

## 1:1 mappings applied

- MCP packet names → Yarn `net.minecraft.network.packet.s2c.play.*` / `c2s.play.*`; `PlayerMoveC2SPacket` nested classes mapped to `PositionAndOnGround`, `LookAndOnGround`, `Full` with `horizontalCollision`.
- `new BlockPos(...)`, `BlockPos.distanceSq(...)`, and entity/Vec3d distance calls → `BlockPos.ofFloored(...)`, `getSquaredDistance(...)`, `squaredDistanceTo(...)`. Earthhack helpers such as `BlockUtil.getDistanceSq` and `DistanceUtil.distanceSq` were preserved.
- `new Box(BlockPos, BlockPos)` → Vec3d corners via `toCenterPos()`.
- `ResourceLocation` → `Identifier.of(String)` with the original single string literal preserved.
- `getTotalArmorValue()` → `getArmor()`; `setActiveHand(Hand)` → `setCurrentHand(Hand)`; `getMaxItemUseDuration()` → `getMaxUseTime(LivingEntity)`; `getItemInUseCount()`/`getItemUseRemainingTime()` → `getItemUseTimeLeft()`; `getOpCode()` → `getStatus()`; `canEntityBeSeen(...)` → `canSee(...)`.
- `BlockState.getMaterial()` / `Material.CLOTH` → `BlockState.isSolid()` / `BlockTags.WOOL`; `Material.LAVA` → `FluidState.getFluid() == Fluids.LAVA`.
- Removed item classes → `ItemTags.*`, `Items.*`, `DataComponentTypes.EQUIPPABLE`/`FOOD`, `isOf(...)`; `ItemArmor.damageReduceAmount` → `ATTRIBUTE_MODIFIERS` component; `EntityAttributes.GENERIC_ARMOR` → `EntityAttributes.ARMOR`.
- `BlockSlab` → `SlabBlock`; `EnumHalf`/`EnumShape` → `BlockHalf`/`StairShape`; `BlockWorkbench` → `CraftingTableBlock`; `BlockFence` → `FenceBlock`; `BlockFarmland` → `FarmlandBlock`; `BlockState.getValue(...)`/`getProperties()` → `get(...)`/`getEntries()`.
- `Direction.getFacingFromVector(float,float,float)` → `Direction.fromVector(BlockPos.ofFloored(...), Direction.UP)`; `byHorizontalIndex` → `fromHorizontalQuarterTurns`; `RaycastContext` ambiguity resolved with `ShapeContext.absent()`.
- `ClientCommandC2SPacket.Mode.START_SNEAKING/STOP_SNEAKING` → `PacketUtil.sneak(true/false)` (see non-1:1 note below).
- Forge `Entity.getArmorInventoryList()` → `LivingEntity.getEquippedStack(EquipmentSlot)` array (feet, legs, chest, head), with an empty array for non-living entities.
- Entity ray-trace results → `EntityHitResult` with `getEntity()`; `BlockHitResult.sideHit` writes → `withSide(...)`.
- Several `ChunkDeltaUpdateS2CPacket` loops were converted to `visitUpdates(...)`; `EntitySpawnS2CPacket.getType() == 51` → `getEntityType() == EntityType.END_CRYSTAL`; `WorldEventS2CPacket.getEntityId()` → `getEventId()`; `EntityPositionS2CPacket.getX/Y/Z()` → `change().position()`.

## Blockers — non-1:1 API removals

These are left as-is rather than rewritten, because a faithful conversion would require changing behavior or adding bypass logic. They account for the remaining `javac` diagnostics.

### Packets and entity state

- `PlayerInteractEntityC2SPacket.Action`, `getAction()`, its no-arg constructor, and duck-interface `setAction`/`setId` have no Yarn equivalent (`ServerTimeHelper`, `criticals/ListenerUseEntity`, `pistonaura/ListenerSpawnObject`).
- `ExperienceOrbSpawnS2CPacket` and `PlayerSpawnS2CPacket` no longer exist; those spawn types now arrive through `EntitySpawnS2CPacket`.
- `PlayerInteractEntityC2SPacket.getEntityFromWorld(ClientWorld)` is server-side only in Yarn.
- `EntityS2CPacket` has no public entity-id getter; duck-interface `getId()` cannot be mapped.
- `PlayerEntity.serverPosX/Y/Z`, tracker `posX/Y/Z`, `EntityTracker.updateServerPosition`, and `Entity.preventEntitySpawning` were removed. Where the old code used `preventEntitySpawning`, the previously reviewed target used `isAlive()`; this is an approximation, not a 1:1 replacement.
- `ExplosionS2CPacket.getAffectedBlockPositions()` removed; only `center()`, `radius()`, and particle/sound data remain.
- `ChunkDeltaUpdateS2CPacket.getChangedBlocks()` and nested `BlockUpdateData`/`UpdateData` removed; one `pistonaura/ListenerMultiBlockChange` loop remains unconverted because `visitUpdates` would alter iteration order.

### Rendering and input

- `MouseFilter` was removed (`autocrystal/ListenerMotion`); removing the smoothing fields would change aim behavior.
- Legacy `RenderSystem` matrix/state methods (`pushMatrix`, `popMatrix`, `loadIdentity`, `translate`, `rotate`, `scale`, `enableBlend`, `disableBlend`, `enableAlpha`, `disableAlpha`, `enablePolygonOffset`, `disablePolygonOffset`, `doPolygonOffset`, `enableDepth`, `disableDepth`, `disableLighting`, `color`, `bindTexture`) have no direct 1:1 replacement in 1.21.11.
- `RenderHelper.enableStandardItemLighting()`, `GL11.glNormal3f`, `Gui.drawModalRectWithCustomSizedTexture`, `entityRenderer`, and `EntityRenderManager.renderEntityStatic(...)` are legacy render-path APIs (`autocrystal/ListenerRender`, `FakeCrystalRender`).
- `PacketUtil.sneak(...)` replaced `START_SNEAKING`/`STOP_SNEAKING` control packets; this is the closest available helper but is not a literal one-to-one packet mapping.

### Items, NBT, and entities

- `ItemStack.getTagCompound()`, `tagCount()`, `getCompoundTagAt(int)`, and `getInteger(String)` were removed with NBT on stacks; `Auto32k.is32k` requires a component-based enchantment check instead.
- `ItemStack.getAttributeModifiers(...)` multimap and `EntityAttribute.getName()` were removed in favor of `ATTRIBUTE_MODIFIERS` components and `getTranslationKey()`; the remaining `killaura/ListenerMotion` call still needs a component rewrite.
- `DamageUtil.getDamageAfterAbsorb`, `updateController`, `getTicksSinceLastSwing`, `getExplosionResistance(ClientPlayerEntity)`, `collidedVertically`, and `EntitySpawnS2CPacket.getType() == 51` have no 1:1 mapping.

### Blocks, helpers, and ray tracing

- `Block.mayPlace(...)`, `getBoundingBox(BlockStateHelper, BlockPos)`, and the `BlockStateHelper`/`IBlockStateHelper` mismatch require out-of-scope utility changes (`AnvilResult`, `HelperObby`).
- `BlockCompressedPowered` has no Yarn class (`AnvilResult`).
- `RayTraceUtil.getRayTraceResult(...)` overloads are out-of-scope utility APIs (`ListenerAntiTrap`, `ListenerAnvilAura`, `CrystalBomber`, `ListenerMotion`).
- `BlockState.isTopSolid()` / `isFullBlock()` were mapped to `isSolid()` / `isFullCube(...)`; these are nearest equivalents, not exact semantic matches.
- `getActualState(...)` was dropped where Yarn block states are already complete.

## Out-of-scope dependencies

Full compilation cannot be cleanly verified until these non-combat target files are fixed. They were not touched by this port:

- Missing classes: `me.earth.earthhack.impl.Earthhack`, `impl.gui.visibility.PageBuilder`, `impl.gui.visibility.Visibilities`, `impl.modules.Caches`, `impl.gui.chat.factory.ComponentFactory`, `impl.gui.click.HideableModule`.
- Existing MCP/stubbed/broken target files: `impl/managers/minecraft/MotionUpdateManager.java`, `impl/util/helpers/blocks/ObbyModule.java`, `impl/util/helpers/blocks/BlockPlacingModule.java`, `impl/managers/minecraft/movement/RotationManager.java`, `impl/managers/minecraft/movement/PositionManager.java`, `impl/commands/util/CommandUtil.java`, `impl/commands/gui/YesNoNonPausing.java`, `impl/modules/player/speedmine/CrystalHelper.java`.
- An earlier `apply_scope.py` run rewrote 14 movement files without a clean pre-run baseline; movement files were not modified further.

No Grim/NCP bypass, stubs, module removals, setting removals, or behavior simplifications were added.

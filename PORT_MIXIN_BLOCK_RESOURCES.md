# Port notes: block / resource mixins (MC 1.21.11 Yarn, build 6)

All targets below were verified with `javap -p` against:

```
C:\Users\husey\.gradle\caches\fabric-loom\minecraftMaven\net\minecraft\minecraft-merged\
1.21.11-net.fabricmc.yarn.1_21_11.1.21.11+build.6-v2\
minecraft-merged-1.21.11-net.fabricmc.yarn.1_21_11.1.21.11+build.6-v2.jar
```

## Changes made

### `block/MixinBlock.java`
Reduced to the harvest-tool maps only. Removed the invalid `@Shadow addCollisionBoxToList`,
the obsolete `addCollisionBoxToListHook*` injections and the obsolete `isFullCube` /
`getAmbientOcclusionLightValue` injections. `getStateManager()` is still declared on
`net.minecraft.block.Block` and remains the only shadow.

### `block/MixinAbstractBlockHooks.java` (new, registered in `earthhack.mixins.json`)
Targets `net.minecraft.block.AbstractBlock`, where the 1.21.11 methods actually live:

| Hook | Target descriptor | At |
|---|---|---|
| `getCollisionShapeHook` | `getCollisionShape(Lnet/minecraft/block/BlockState;Lnet/minecraft/world/BlockView;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/ShapeContext;)Lnet/minecraft/util/shape/VoxelShape;` | RETURN, cancellable |
| `isShapeFullCubeHook` | `isShapeFullCube(Lnet/minecraft/block/BlockState;Lnet/minecraft/world/BlockView;Lnet/minecraft/util/math/BlockPos;)Z` | HEAD, cancellable |
| `ambientValueHook` | `getAmbientOcclusionLightLevel(Lnet/minecraft/block/BlockState;Lnet/minecraft/world/BlockView;Lnet/minecraft/util/math/BlockPos;)F` | HEAD, cancellable |

Collision hook notes:
- No `@Shadow` is called from the hook, so there is no recursion.
- Entity: `context instanceof EntityShapeContext esc ? esc.getEntity() : null`.
- Block: `(Object) this instanceof Block b ? b : null` (needed because `this` is
  statically the mixin class).
- `VoxelShape.getBoundingBox()` **throws `UnsupportedOperationException` for empty
  shapes** (verified in bytecode). Fluid blocks therefore get a fallback
  `new Box(pos)` so Jesus can still replace it and make the fluid solid.
- `setReturnValue` is only called when the event actually changed the box
  (`edited != bb`). Always replacing the shape with `VoxelShapes.cuboid(bb)` would
  destroy multi-box shapes (stairs, fences, etc.).
- `BlockPos.negate()` does not exist in 1.21.11 (checked `BlockPos` and `Vec3i`);
  the inverse offset is done with `edited.offset(-pos.getX(), -pos.getY(), -pos.getZ())`.

### `resources/MixinSimpleReloadableResourceManager.java`
- Removed `@Shadow rmMetadataSerializer` and `@Shadow setResourceDomains` (neither
  field exists on `ReloadableResourceManagerImpl`). Metadata now uses
  `ResourceMetadataMap.of()`, matching `PluginResourceManager.register(...)`.
- `getResource` now returns `Optional<Resource>`; the hook uses
  `CallbackInfoReturnable<Optional<Resource>>` and `Optional.of(resource)`.
- `getResourceDomains` renamed to `getAllNamespaces`; hook moved to RETURN and
  returns a mutable copy with `"earthhack"` added (the delegate may be immutable).
- Also fixed the `@Redirect` target in `getAllResources`: the bytecode invokes
  `LifecycledResourceManager.getAllResources(Identifier)List`, not
  `ResourceManager.getAllResources(...)`, so the old target never matched. The
  handler parameter type was updated to `LifecycledResourceManager` accordingly.

### `MixinWorld.java`
`@Shadow public boolean isRemote` -> `@Shadow @Final private boolean isClient`
(the real field is `private final boolean isClient` on `World`); usage updated.
`getRainStrength` -> `getRainGradient(F)F`, with `CallbackInfoReturnable<Float>`.
The obsolete hooks below were moved to real 1.21.11 targets in new mixins
(registered in `earthhack.mixins.json`); `MixinWorld` now only keeps
`getRainGradientHook` and `getBlockStateHook`.

### `gui/MixinGuiPlayerTabOverlay.java`
`@Shadow private MinecraftClient mc` -> `client` (field on `PlayerListHud` is
`private final MinecraftClient client`); all four usages updated.

### `earthhack.mixins.json`
Added `"block.MixinAbstractBlockHooks"` directly after `"block.MixinAbstractBlock"`.
JSON re-parsed successfully (132 mixin entries).

## Follow-up: the eight obsolete `MixinWorld` targets (ported)

All targets below were re-checked with `javap -p -c -s`; none were left as
invalid annotations.

| Legacy target | 1.21.11 target | Mixin |
|---|---|---|
| `World.handleMaterialAcceleration` / `Entity.isPushedByWater()` | `Entity.updateMovementInFluid(TagKey;D)Z` calls `isPushedByFluids()Z` at bytecode offset 85 | `entity/MixinEntityFluidPush` - `@Redirect` posts `WaterPushEvent`, keeps push only when not cancelled |
| `World.checkLightFor(LightType,BlockPos)` | `WorldView.getLightLevel(BlockPos,I)I` (combined read). No sky-only propagation check survives; the hook strips the sky component by returning `getLightLevel(LightType.BLOCK,pos)` | `world/MixinWorldViewLight` - `RETURN`, applies when `NoRender.noSkyLight()`; propagation untouched |
| `World.getRainStrength` | `World.getRainGradient(float)F` | `MixinWorld.getRainGradientHook` - `HEAD`, sets 0 for `NoRender.noWeather()` |
| `World.spawnParticle(ParticleType;DDDDDD[I)V` | `ClientWorld.addParticleClient(ParticleEffect;DDDDDD)V` + `addImportantParticleClient(ParticleEffect;DDDDDD)V` | `world/MixinClientWorldHooks` - compares `particle.getType()` to `ParticleTypes.EXPLOSION`, `LARGE_SMOKE`, `EXPLOSION_EMITTER`, `FIREWORK` |
| `World.getEntityByID` / `Int2ObjectBiMap.get(I)` | `ClientWorld.getEntityById(I)Entity` and `ServerWorld.getEntityById(I)Entity`, each invoking `EntityLookup.get(I)EntityLike` | `world/MixinClientWorldHooks`, `world/MixinServerWorldEntityLookup` - `@Redirect` falls back to `Managers.SET_DEAD.getEntity(id)` |
| `World.updateEntities` | `ClientWorld.tickEntities()V` (no profiler `endStartSection` equivalent remains) | `world/MixinClientWorldHooks` - posts `UpdateEntitiesEvent` client-only |
| `World.canPlace(...ShapeContext;)Z` | `CollisionView.canPlace(...)` default method calling `CollisionView.doesNotIntersectEntities(Entity,VoxelShape)` | `world/MixinCollisionView` - `@Redirect` preserves IgnoreFalling filtering |
| `@Invoker isChunkLoaded(int,int,boolean)` | only `WorldAccess.isChunkLoaded(int,int)` exists; no callers used the 3-arg duck method | removed from `IWorld` and `MixinWorld` |

No hook was disabled as unportable. `getRainGradient` and `getBlockState` remain
on `MixinWorld`; the rest were moved to their verified concrete owners. New
mixin entries: `entity.MixinEntityFluidPush`, `world.MixinWorldViewLight`,
`world.MixinClientWorldHooks`, `world.MixinCollisionView`,
`world.MixinServerWorldEntityLookup`.

MixinBlock's `IBlock.setSlipperiness` is still supplied by the existing
`MixinAbstractBlock`, so making `MixinBlock` abstract without that method is fine.

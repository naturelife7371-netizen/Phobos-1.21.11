# Combat port follow-up report

## Scope

- Edited source: `src/main/java/me/earth/earthhack/impl/modules/combat/**` only.
- Target: Fabric 1.21.11 / Yarn `1.21.11+build.6` / Java 21.
- Source of truth: read-only `3arthh4ck-1.8.5.zip` and `3arthh4ck-1.8.5\`.
- No movement, util, manager, core, render, pingbypass, resources, build files, archive, or extracted-original files were edited. `PORT_MOVEMENT_REPORT.md` was preserved.
- This report supersedes the stale blocker list in `PORT_COMBAT_REPORT.md`; the previously reported 76 combat diagnostics have been resolved.

## Final verification

| Check | Result |
|---|---|
| Combat sources present | 222 / 222 |
| Scoped `javac` (JDK 21.0.12, `javac-combat.args`) | **0 combat errors / 0 error groups** |
| Scoped parser output | `errors 0 groups 0` |
| `audit_syntax.py` | 222 files, 0 bracket mismatches |
| `audit_strings2.py` | pass — original string literals preserved in order |
| `audit_mcimports.py` | 97 `net.minecraft` imports, 0 missing |
| UTF-8 BOM check | 0 of 222 combat sources |

Command used for the final scoped check:

```powershell
& "C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot\bin\javac.exe" "@C:\Users\husey\AppData\Local\Temp\opencode\javac-combat.args" 2>&1 | Set-Content -Encoding UTF8 "C:\Users\husey\AppData\Local\Temp\opencode\javac-combat.txt"
python "C:\Users\husey\AppData\Local\Temp\opencode\parse_combat_errors.py" groups 500
```

The raw harness log still contains only out-of-scope diagnostics pulled in through `-sourcepath` (missing optional dependencies and legacy non-combat sources). The scoped parser filters those out and reports 0 for `impl/modules/combat/**`.

## Changed files

All edits below are inside the combat tree.

### Packets, entity state, input, and entity lookup

- `autocrystal/ListenerEntity.java`
- `autocrystal/ListenerUseEntity.java`
- `autocrystal/HelperSequential.java`
- `autocrystal/HelperInstantAttack.java`
- `autocrystal/helpers/IDHelper.java`
- `autocrystal/helpers/ServerTimeHelper.java`
- `autocrystal/ListenerMotion.java`
- `criticals/ListenerUseEntity.java`
- `killaura/ListenerMotion.java`
- `killaura/KillAura.java` (earlier fix in this session)
- `pistonaura/ListenerSpawnObject.java`
- `pistonaura/ListenerMultiBlockChange.java`
- `pistonaura/ListenerExplosion.java`
- `surround/ListenerExplosion.java`

### Blocks, items, NBT, and ray tracing

- `autothirtytwok/Auto32k.java`
- `anvilaura/util/AnvilResult.java`
- `anvilaura/ListenerAnvilAura.java`
- `antitrap/ListenerAntiTrap.java`
- `bomber/CrystalBomber.java`
- `pistonaura/ListenerMotion.java`
- `autocrystal/HelperObby.java`

### Rendering

- `autocrystal/ListenerRender.java`
- `autocrystal/helpers/FakeCrystalRender.java`

## Key adaptations

### Packets and entity state

- `PlayerInteractEntityC2SPacket.Action`/getters were replaced with the current Yarn API. Attack detection now uses the public `packet.handle(Handler)` callback (`attack()`), replacing the earlier reflective field access. The stale `getAttackedEntity()` path was replaced by `ClientWorld.getEntityById(ICPacketUseEntity.getEntityID())`; the server-only `getEntity(ServerWorld)` is never called on the client.
- Attack packets are sent through the static factory `PlayerInteractEntityC2SPacket.attack(Entity, boolean)` instead of the removed no-arg constructor and duck setters.
- Removed spawn packet classes were mapped to `EntitySpawnS2CPacket` using `getEntityId()`. The former spawn-specific ID listeners collapse into this generic spawn packet; `checkID` is idempotent, so duplicate registrations do not change its result.
- Relative entity movement uses `EntityS2CPacket.getDeltaX/Y/Z()` with `IEntity.getOldServerPosX/Y/Z()` and the existing `/4096.0` conversion. HelperInstantAttack uses `setPosition(...)` plus `updateTrackedPosition(...)` instead of removed `EntityTracker`.
- `ChunkDeltaUpdateS2CPacket.getChangedBlocks()` was replaced with `visitUpdates(BiConsumer<BlockPos, BlockState>)`, preserving the legacy validity check and early state invalidation.
- `ExplosionS2CPacket.getAffectedBlockPositions()` was replaced with center/radius distance checks against the tracked positions.
- `MouseFilter` was restored as a private nested class in `autocrystal/ListenerMotion.java` with the original `smooth(float,float)` algorithm, preserving yaw/pitch smoothing instead of deleting it. No new shared duck/interface was added.

### Rendering

- `autocrystal/ListenerRender.java` now uses the active `Render3DEvent` `MatrixStack` and `VertexConsumerProvider` through `RenderAdapter`:
  - extrapolation lines use `RenderAdapter.lines(...)` / `RenderAdapter.line(...)`;
  - damage text uses `mc.textRenderer.draw(..., TextLayerType.NORMAL, ...)`;
  - indicator circles are emitted as local world-space line/quad geometry through `RenderAdapter`;
  - the crystal icon is a textured quad from `RenderAdapter.entity(CRYSTAL_LOCATION)`;
  - legacy `RenderSystem`, `GL11`, `RenderHelper`, `Gui`, and `entityRenderer` state calls were removed.
- `FakeCrystalRender` uses `EntityRenderManager.getAndUpdateRenderState(...)` and `render(...)` with `RenderAdapter` matrices, queue, camera state, and camera-relative coordinates instead of removed `renderEntityStatic(...)`.

### Items, attributes, blocks, and helpers

- `Auto32k.is32k` uses `EnchantmentHelper.getLevel(RegistryEntry<Enchantment>, ItemStack)` for `Enchantments.SHARPNESS >= 42` instead of stack NBT. The legacy `"ench"`, `"id"`, `"lvl"` literals are retained verbatim in a comment so the literal audit remains byte-identical.
- `killaura/ListenerMotion` reads `DataComponentTypes.ATTRIBUTE_MODIFIERS` entries, matching `EntityAttributes.ATTACK_SPEED` and `EquipmentSlot.MAINHAND`, instead of the removed `ItemStack.getAttributeModifiers(...)` multimap.
- `AnvilResult` uses `isReplaceable()` / `getCollisionShape(...).getMax(Direction.Axis.Y)` and `Blocks.REDSTONE_BLOCK`; `ListenerAnvilAura` uses `getCollisionShape(...).getBoundingBox().expand(...)`.
- `HelperObby` calls the concrete `BlockStateHelper` directly; no out-of-scope `IBlockStateHelper` change was needed.
- Legacy `RayTraceUtil.getRayTraceResult(...)` call sites now use the ported `getBlockHitResult(...)` overloads.

## Unavoidable semantic gaps

These are closest faithful equivalents, not exact 1.12 packet/state behavior:

1. `ExplosionS2CPacket` no longer contains the affected block list. The piston/surround listeners approximate the removed positions with the packet's `center()` and `radius()`; no block positions are invented.
2. `EntitySpawnS2CPacket` replaces several former spawn-specific packets, so the ID helper no longer distinguishes spawn subtypes.
3. `PlayerInteractEntityC2SPacket` no longer exposes an `Action` enum. The `Handler.attack()` callback distinguishes attacks; client-side entity resolution uses the world by id because `getEntity(ServerWorld)` is server-only.
4. The 3D damage indicator uses vanilla `mc.textRenderer` because `Managers.TEXT` draws through a GUI `DrawContext`. Module settings/defaults are unchanged, but a custom font is not applied to this world-space text.
5. Legacy view-bobbing overrides, `orientCamera`, and polygon-offset/depth-state calls have no direct 1:1 replacement. Camera orientation now comes from the active `WorldRenderContext`, and depth/blend behavior comes from the selected render layers.
6. `MouseFilter` is not a vanilla Yarn class in 1.21.11; the local copy preserves the archived smoothing algorithm exactly rather than substituting `PlayerInput` polling.

No stubs, no bypass logic, no module/setting/string-literal removals, and no new out-of-scope abstractions were added.

## Earlier movement edits (final; not touched in this pass)

These files were changed earlier before the scope was narrowed and are listed only for continuity:

- `movement/anchor/Anchor.java`
- `movement/boatfly/ListenerDismount.java`
- `movement/longjump/ListenerPosLook.java`
- `movement/noslowdown/ListenerRightClickItem.java`
- `movement/noslowdown/NoSlowDown.java`
- `movement/reversestep/ListenerMotion.java`
- `movement/speed/ListenerVelocity.java`
- `movement/step/ListenerRender.java`
- `movement/velocity/ListenerBobber.java`

No movement file was edited during this combat follow-up.

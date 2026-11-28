# Module residue port report

## Scope and verification

Only the requested 16 Java files were edited; the archive and extracted legacy
sources were left untouched. The authoritative check was the supplied full-source
standalone JDK 21 `javac` response file:

```powershell
powershell -ExecutionPolicy Bypass -File `
  'C:\Users\husey\AppData\Local\Temp\opencode\compile_module_residue.ps1'
python 'C:\Users\husey\AppData\Local\Temp\opencode\show_module_residue.py'
```

- Baseline: `javac_exit=1 errors=125`, with 27 scoped error blocks.
- Final: `javac_exit=1 errors=46`, with **0 scoped error blocks**. The remaining
  46 errors are pre-existing, out-of-scope render/mixin/discord issues.
- The scoped filter was extended to include `modules\movement\noslowdown\`, so the
  `ListenerInput` cleanup is covered by the same compile check.

## Changes made

### Shared/client APIs

- `impl/managers/Managers.java` and `impl/util/client/SettingUtil.java` now use
  the actual ported API, `me.earth.earthhack.pingbypass.PingBypass`:
  `MODULES`, `isServer()`, and `init()`. No pingbypass source was changed.
- `modules/client/management/ListenerTick.java` uses `GameProfile.name()` and
  `GameProfile.id()` for the record accessors.
- `impl/gui/chat/AbstractTextComponent.java`: removed the stale `@Override` on
  `getText()`, which no longer matches a supertype method.

### Movement

- All scoped `Entity.findCollisions(...)` calls were replaced with the closest
  Yarn 1.21.11 equivalents:
  - non-null entity: `mc.world.getCollisions(entity, box)`;
  - null entity: `mc.world.getEntityCollisions(null, box)`.
  The former returns `Iterable<VoxelShape>`, so `isEmpty()` / `size() > 0`
  checks became `iterator().hasNext()` / `!iterator().hasNext()`.
  Affected: `Speed.java`, `SpeedMode.java`, flight `ListenerMotion.java`,
  and longjump `ListenerMove.java`.
- `movement/flight/ListenerMotion.java` uses
  `MovementUtil.setMoveSpeed(0.7F)` / `MovementUtil.setMoveSpeed(0.01f)` for the
  Jump mode velocity changes that previously wrote `jumpMovementFactor`.
  `flight/Flight.java` no longer attempts to reset that removed field; the
  velocity-based mapping has no persistent factor state to reset.
- `movement/nofall/ListenerMotion.java` supplies the required yaw and pitch to
  `PlayerInteractItemC2SPacket(Hand, int, float, float)`, using the motion
  event's yaw/pitch so the PRE-stage pitch spoof is preserved.
- `movement/speed/ListenerExplosion.java` uses
  `mc.player.squaredDistanceTo(Vec3d.ofCenter(pos))`.
- `movement/step/ListenerStep.java` sets `EntityAttributes.STEP_HEIGHT` on a
  `LivingEntity` vehicle, matching the existing `Step.onDisable()` mapping.
  The vehicle null check became an `instanceof LivingEntity` guard.
- `movement/icespeed/IceSpeed.java` and its `ListenerTick.java` keep the exact
  old values (`0.98f` reset, configured speed while enabled) through an in-file
  reflective setter for the protected final `AbstractBlock.slipperiness` field.
  This avoids an out-of-scope duck/mixin while preserving the field-based
  behavior for `Block.getSlipperiness()`.
- `movement/noslowdown/ListenerInput.java` replaces the identity check
  `(Object) input == (Object) mc.player.input` with `event.isPlayerInput()`.
  The guard order and all mutation behavior are unchanged.

No setting values, user-facing strings, or listener registrations were changed.
Control flow was preserved except for the documented API adaptations and the
`instanceof LivingEntity` vehicle guard. No stubs or bypass code were added.

## Semantic gaps and exact out-of-scope follow-ups

1. **`jumpMovementFactor` is only approximated by direct velocity.**
   `PlayerEntity.getOffGroundSpeed()` is the 1.21.11 successor to the old
   off-ground factor, but it is not settable from module code. For exact legacy
   semantics, add `void setJumpMovementFactor(float)` and
   `void resetJumpMovementFactor()` to
   `impl/core/ducks/entity/IEntityPlayer.java`; implement them in
   `impl/core/mixins/entity/living/player/MixinEntityPlayer.java` with an
   `@Unique Float jumpMovementFactor` and an `@Inject` at the `RETURN` of
   `PlayerEntity.getOffGroundSpeed()` that overrides the return value when the
   field is non-null. Then the Jump-mode sites can restore persistent-factor
   behavior and `Flight.onDisable()` can reset it to the `0.02F` default.
   Until that out-of-scope duck/mixin exists, the in-scope velocity mapping is
   the closest faithful compile-safe equivalent.

2. **`stepHeight` is only restored for living vehicles.**
   Yarn 1.21.11 has no mutable `Entity.stepHeight` field; `LivingEntity` derives
   its value from `EntityAttributes.STEP_HEIGHT`. Non-living vehicles can no
   longer be adjusted in scope. For exact behavior for every vehicle, add
   `setStepHeight(float)` / `resetStepHeight()` to `IEntity`, store an
   `@Unique Float stepHeightOverride` in `MixinEntity`, and return that override
   from the existing `getStepHeight()` injection; also clear the override in
   `Step.onDisable()`. The current change is consistent with the already-ported
   living-entity attribute mapping in `Step.java`.

3. **IceSpeed reflection is behavior-preserving but not the cleanest accessor.**
   If reflection on a final instance field is disallowed by project policy,
   add `setSlipperiness(float)` to `impl/core/ducks/block/IBlock.java` and
   implement it in a `Block`/`AbstractBlock` mixin that overrides or injects
   `getSlipperiness()` with a nullable `@Unique` override. The scoped calls can
   then use the duck instead of reflection with no value changes.

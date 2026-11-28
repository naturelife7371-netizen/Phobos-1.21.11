# Port agent fidelity report

## Scope

Closed the three semantic gaps recorded in `PORT_AGENT_MODULE_RESIDUE_REPORT.md`.
Only the owned files below plus the new mixin registration and this report were
changed. No stubs, bypass code, settings, strings, listener registrations, event
timing, or cancellation behaviour were introduced or altered.

## Changes

### 1. `jumpMovementFactor`

- `src/main/java/me/earth/earthhack/impl/core/ducks/entity/IEntityPlayer.java`
  - Added `setJumpMovementFactor(float)` and `resetJumpMovementFactor()`.
- `src/main/java/me/earth/earthhack/impl/core/mixins/entity/living/player/MixinEntityPlayer.java`
  - Added nullable `@Unique Float jumpMovementFactor`.
  - Implemented the duck setter and the reset to the legacy default `0.02F`.
  - Added a cancellable `RETURN` injection into
    `PlayerEntity.getOffGroundSpeed()` that overrides the result when the
    nullable factor is non-null.
- `src/main/java/me/earth/earthhack/impl/modules/movement/flight/ListenerMotion.java`
  - Jump mode now calls `((IEntityPlayer) mc.player).setJumpMovementFactor(...)`
    with the original `0.7F` / `0.01f` values instead of mutating velocity via
    `MovementUtil.setMoveSpeed(...)`.
- `src/main/java/me/earth/earthhack/impl/modules/movement/flight/Flight.java`
  - Jump-mode disable path now calls `resetJumpMovementFactor()` in addition to
    the unchanged `counter = 0`.

### 2. `stepHeight`

- `src/main/java/me/earth/earthhack/impl/core/ducks/entity/IEntity.java`
  - Added `setStepHeight(float)` and `resetStepHeight()`.
- `src/main/java/me/earth/earthhack/impl/core/mixins/entity/MixinEntity.java`
  - Added nullable `@Unique Float stepHeightOverride`, the duck setter/reset,
    and an override at the start of the existing `getStepHeight()` `RETURN`
    injection. The `StepEvent` is still posted with the effective value and
    still wins for the client player, so event timing and `prevHeight`/
    `Stage.POST` behaviour are unchanged.
- `src/main/java/me/earth/earthhack/impl/modules/movement/step/ListenerStep.java`
  - Caches the vehicle, preserves the existing `LivingEntity` attribute mapping
    (`256.0f` / `1.0f`), and additionally applies the duck override to any
    non-null vehicle.
- `src/main/java/me/earth/earthhack/impl/modules/movement/step/Step.java`
  - Keeps the living-vehicle and player attribute resets, clears the duck
    override on any vehicle and on the player, and leaves timer/reset flow
    untouched.

### 3. `slipperiness`

- `src/main/java/me/earth/earthhack/impl/core/ducks/block/IBlock.java`
  - Added `setSlipperiness(float)`.
- `src/main/java/me/earth/earthhack/impl/core/mixins/block/MixinAbstractBlock.java` (new)
  - Nullable `@Unique Float slipperinessOverride`, duck setter, and a
    cancellable `RETURN` injection into `Block.getSlipperiness()`. In Yarn
    1.21.11 the backing field lives on `AbstractBlock` while the accessor is
    declared on `Block`, so the mixin targets `Block` to cover `IceBlock` and
    its subclasses.
- `src/main/resources/earthhack.mixins.json`
  - Registered `impl.core.mixins.block.MixinAbstractBlock`. `BlockLayerOverride`
    remains unlisted.
- `src/main/java/me/earth/earthhack/impl/modules/movement/icespeed/IceSpeed.java`
  - Replaced the reflective final-field write with a cast to `IBlock` and a
    duck call. The helper signature and the `0.98f` reset values are unchanged.
- `src/main/java/me/earth/earthhack/impl/modules/movement/icespeed/ListenerTick.java`
  - No logic change; the existing configured-speed calls now flow through the
    duck.

## Verification

Standalone JDK 21 `javac` (Adoptium 21.0.12), using the supplied
`C:\Users\husey\AppData\Local\Temp\opencode\javac-check.args`:

```text
javac_exit=1 errors=45
owned_file_errors=0
```

The 45 remaining errors are pre-existing, out-of-scope project errors. Because
the supplied argfile predates the new mixin, a derived argfile
(`javac-check-fidelity.args`) was also run with the same options/classpath and
`MixinAbstractBlock.java` appended:

```text
javac_exit=1 errors=45
owned_file_errors=0
```

Logs: `fidelity-javac-supplied.log` and `fidelity-javac.log` in the same temp
directory. All changed files were checked for a UTF-8 BOM (none present), and
`earthhack.mixins.json` parses as valid JSON with the new mixin registered.

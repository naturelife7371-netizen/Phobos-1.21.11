# PORT_AGENT_MIXIN_DUCK_B_REPORT

Fixed the class-targeted interface ducks that failed Mixin PREPARE with
`@Mixin target type mismatch: ... is not an interface`. Every owned `I...`
duck is now a plain interface; all instance `@Accessor` / `@Invoker`
implementations live in class mixins targeting the same Yarn class. No
bypass/evasion code or stubs were introduced; method names, annotation
values, and control flow were preserved. See the static-accessor note below
for the one item that needs a central decision.

## Changed files

### Converted ducks (plain interfaces now)
- `src/main/java/me/earth/earthhack/impl/core/mixins/entity/IEntityArrow.java`
  - removed `@Mixin(ArrowEntity.class)` and Mixin/Invoker imports; kept
    `boolean isInGround();` and its comment.
- `src/main/java/me/earth/earthhack/impl/core/mixins/entity/living/IEntityFireworkRocket.java`
  - removed `@Mixin(FireworkRocketEntity.class)` and Mixin/Accessor imports;
    kept `LivingEntity getBoostedEntity();`.
- `src/main/java/me/earth/earthhack/impl/core/mixins/entity/living/IEntityWolf.java`
  - removed `@Mixin(WolfEntity.class)` and Mixin/Accessor imports; kept
    `getIsWet()` / `setIsWet(boolean)` and the `furWet` comment.
- `src/main/java/me/earth/earthhack/impl/core/mixins/entity/living/player/IEntityPlayer.java`
  - removed `@Mixin(PlayerEntity.class)` and Mixin import; kept the static
    `getAbsorption()` helper (with its `@Accessor("ABSORPTION_AMOUNT")`) and
    the `getGameProfile()` / `setGameProfile(GameProfile)` signatures.
  - This is the **mixins-package** duck, kept separate from
    `impl/core/ducks/entity/IEntityPlayer.java`.
- `src/main/java/me/earth/earthhack/impl/core/mixins/item/IITemFood.java`
  - removed `@Mixin(FoodComponent.class)` and Mixin/Accessor imports; kept
    `StatusEffectInstance getPotionId();`.
- `src/main/java/me/earth/earthhack/impl/core/mixins/item/IItemTool.java`
  - removed `@Mixin(Item.class)` and Mixin/Accessor imports; kept
    `getAttackDamage()` / `getToolMaterial()` signatures.

### Existing class mixins adapted
- `src/main/java/me/earth/earthhack/impl/core/mixins/entity/living/player/MixinEntityPlayer.java`
  - now also implements the *mixins-package* `IEntityPlayer` (fully qualified,
    because the ducks-package `IEntityPlayer` is imported for the pre-existing
    `implements` clause). No method-name collisions: the ducks duck supplies
    motion-tracker/jump-factor methods, the mixins duck supplies the profile
    methods.
  - moved `@Accessor("gameProfile")` implementations here with `@Override`:
    `getGameProfile()` and `setGameProfile(GameProfile)`.
- `src/main/java/me/earth/earthhack/impl/core/mixins/item/MixinItemFood.java`
  - `implements IITemFood`; added `@Override @Accessor("potionId")
    public abstract StatusEffectInstance getPotionId();`.
  - Existing `EatEvent` injection was not touched.

### New class mixins (same packages, same targets as the old ducks)
- `src/main/java/me/earth/earthhack/impl/core/mixins/entity/MixinArrowEntity.java`
  - `@Mixin(ArrowEntity.class) implements IEntityArrow`;
    `@Override @Invoker("isInGround") public abstract boolean isInGround();`
- `src/main/java/me/earth/earthhack/impl/core/mixins/entity/living/MixinFireworkRocketEntity.java`
  - `@Mixin(FireworkRocketEntity.class) implements IEntityFireworkRocket`;
    `@Override @Accessor("shooter") public abstract LivingEntity getBoostedEntity();`
- `src/main/java/me/earth/earthhack/impl/core/mixins/entity/living/MixinWolfEntity.java`
  - `@Mixin(WolfEntity.class) implements IEntityWolf`;
    `@Override @Accessor("furWet")` getter/setter for `getIsWet()` / `setIsWet(boolean)`.
- `src/main/java/me/earth/earthhack/impl/core/mixins/item/MixinItem.java`
  - `@Mixin(Item.class) implements IItemTool`;
    `@Override @Accessor(value = "attackDamage") float getAttackDamage();` and
    `@Override @Accessor(value = "toolMaterial") ToolMaterial getToolMaterial();`.

## Mixin registration (central agent required)

`src/main/resources/earthhack.mixins.json` was **not** edited.

**NEW mixin FQNs to add to `mixins`:**
- `me.earth.earthhack.impl.core.mixins.entity.MixinArrowEntity`
- `me.earth.earthhack.impl.core.mixins.entity.living.MixinFireworkRocketEntity`
- `me.earth.earthhack.impl.core.mixins.entity.living.MixinWolfEntity`
- `me.earth.earthhack.impl.core.mixins.item.MixinItem`

**Existing mixin FQNs to remove from `mixins`** (now plain interfaces, no
longer mixins; leaving them registered reproduces the PREPARE crash):
- `me.earth.earthhack.impl.core.mixins.entity.IEntityArrow`
- `me.earth.earthhack.impl.core.mixins.entity.living.IEntityFireworkRocket`
- `me.earth.earthhack.impl.core.mixins.entity.living.IEntityWolf`
- `me.earth.earthhack.impl.core.mixins.entity.living.player.IEntityPlayer`
- `me.earth.earthhack.impl.core.mixins.item.IITemFood`
- `me.earth.earthhack.impl.core.mixins.item.IItemTool`

`MixinItemFood` and `MixinEntityPlayer` are already registered; no config
change needed for them.

**Note for central:** `IEntityPlayer.getAbsorption()` remains a static
`@Accessor` helper in the plain interface (per "static helpers may stay in
the interface"). Mixin no longer rewrites that static method once the
interface is removed from the config, so `PotionService`'s
`IEntityPlayer.getAbsorption()` call needs a central decision if that path
must keep working. No instance accessor exists for `ABSORPTION_AMOUNT` in
the owned files because a Java static interface method cannot be overridden.

## Verification

- Baseline `@%TEMP%\opencode\javac-status.args` had 9 pre-existing errors, all
  in `impl/util/discord/DiscordPresence.java` (missing `java-discord-rpc` on
  the supplied classpath).
- Created a derived argfile at `%TEMP%\opencode\javac-duck-b.args` from the
  supplied one, adding only the four new source files and the cached
  `java-discord-rpc-2.0.1.jar` to the classpath. The original argfile was not
  modified.
- JDK 21 (`C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot\bin\javac.exe`)
  compile with that argfile: **0 errors** (2 pre-existing warnings only:
  missing `j2objc` annotation class, `finalize()` deprecation).
  Log: `%TEMP%\opencode\duck-b-verify.log`.
- All 12 owned/new files verified UTF-8 **without BOM**; CRLF preserved in
  `IITemFood.java` and `MixinItemFood.java`.

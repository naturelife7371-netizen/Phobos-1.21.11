# Port Agent C — Mixin duck fix report

## Goal
Removed the `PREPARE` failure caused by `@Mixin` **interface** ducks targeting **classes**.
Each owned duck is now a plain interface; the accessor/invoker surface is implemented by a
class mixin targeting the same Yarn class. No bypass/evasion code, no stubs, no method
renames, and no event-timing or cancellation changes were introduced.

## Changed files

### GUI ducks
- `src/main/java/me/earth/earthhack/impl/core/mixins/gui/IGuiContainer.java`
  - Plain interface; `getHoveredSlot()` signature preserved.
- `src/main/java/me/earth/earthhack/impl/core/mixins/gui/MixinGuiContainer.java` **(new)**
  - `@Mixin(HandledScreen.class)`, implements `IGuiContainer`.
  - `getHoveredSlot()` resolves to 1.21.11 `focusedSlot`.
- `src/main/java/me/earth/earthhack/impl/core/mixins/gui/IGuiShulkerBox.java`
  - Plain interface; both signatures preserved.
- `src/main/java/me/earth/earthhack/impl/core/mixins/gui/MixinShulkerBoxScreen.java` **(new)**
  - `@Mixin(ShulkerBoxScreen.class)`, implements `IGuiShulkerBox`.
  - `getInventory()` / `getPlayerInventory()` resolve through the handler's exact slot
    inventories (slot 0 = shulker inventory, slot 27 = player inventory).
- `src/main/java/me/earth/earthhack/impl/core/mixins/gui/util/IGuiDisconnected.java`
  - Plain interface; all four signatures preserved.
- `src/main/java/me/earth/earthhack/impl/core/mixins/gui/util/MixinDisconnectedScreen.java` **(new)**
  - `@Mixin(DisconnectedScreen.class)`, implements `IGuiDisconnected`.
  - `getParentScreen()` -> `parent`; `getReason()` -> screen title string;
    `getMessage()` -> `DisconnectionInfo.reason()`;
    `getMultilineMessage()` -> message split on line breaks.

### Render ducks and existing class mixins
- `src/main/java/me/earth/earthhack/impl/core/mixins/render/IActiveRenderInfo.java`
  - Plain interface; Camera accessor signatures preserved.
- `src/main/java/me/earth/earthhack/impl/core/mixins/render/MixinActiveRenderInfo.java`
  - Now implements `IActiveRenderInfo`.
  - Existing Camera methods (`getCameraPos`, `getFocusedEntity`, `getCameraYaw`,
    `isThirdPerson`) are `@Shadow`ed; `getCameraPitch`/`getCameraRotation` are `@Accessor`s.
  - All original redirects and event/posting behaviour unchanged.
- `src/main/java/me/earth/earthhack/impl/core/mixins/render/entity/IEntityRenderer.java`
  - Plain interface; all GameRenderer accessor/invoker signatures preserved.
- `src/main/java/me/earth/earthhack/impl/core/mixins/render/entity/MixinEntityRenderer.java`
  - Now implements both the owned `IEntityRenderer` and the existing
    `impl.core.ducks.entity.IEntityRenderer` (fully qualified) so legacy methods remain.
  - Existing GameRenderer-named methods are `@Shadow`s; private targets are `@Invoker`s;
    field readers are concrete `@Override`s over `@Shadow` fields.
  - No injection, event post, or cancellation logic was moved or altered.
- `src/main/java/me/earth/earthhack/impl/core/mixins/render/entity/IRenderEnderCrystal.java`
  - Plain interface; both model signatures preserved.
- `src/main/java/me/earth/earthhack/impl/core/mixins/render/entity/MixinRenderEnderCrystal.java`
  - Now implements `IRenderEnderCrystal`; both accessors resolve to the single 1.21.11
    `EndCrystalEntityModel` (base visibility is state-driven in 1.21.11).
  - Render/event hooks unchanged.
- `src/main/java/me/earth/earthhack/impl/core/mixins/render/entity/IRenderPlayer.java`
  - Plain marker interface (still empty).
- `src/main/java/me/earth/earthhack/impl/core/mixins/render/entity/MixinRenderPlayer.java`
  - Now implements `IRenderPlayer`; hooks unchanged.

## NEW mixin FQNs — register centrally

`earthhack.mixins.json` was intentionally NOT edited. Please add these three class mixins:

1. `me.earth.earthhack.impl.core.mixins.gui.MixinGuiContainer`
2. `me.earth.earthhack.impl.core.mixins.gui.MixinShulkerBoxScreen`
3. `me.earth.earthhack.impl.core.mixins.gui.util.MixinDisconnectedScreen`

The following already-registered class mixins were adapted in place and need no new entry:

- `me.earth.earthhack.impl.core.mixins.render.MixinActiveRenderInfo`
- `me.earth.earthhack.impl.core.mixins.render.entity.MixinEntityRenderer`
- `me.earth.earthhack.impl.core.mixins.render.entity.MixinRenderEnderCrystal`
- `me.earth.earthhack.impl.core.mixins.render.entity.MixinRenderPlayer`

The old interface duck entries must be removed from the config to avoid re-arming the
class-target-interface failure:

- `impl.core.mixins.gui.IGuiContainer`
- `impl.core.mixins.gui.IGuiShulkerBox`
- `impl.core.mixins.gui.util.IGuiDisconnected`
- `impl.core.mixins.render.entity.IEntityRenderer`
- `impl.core.mixins.render.entity.IRenderPlayer`
- `impl.core.mixins.render.entity.IRenderEnderCrystal` (currently under `client`)

`impl.core.mixins.render.IActiveRenderInfo` was not registered in the config, so there is
nothing to remove for it.

## Verification

Standalone JDK 21 compile with the supplied argfile, including the three new sources:

```
"C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot\bin\javac.exe" ^
  @"%TEMP%\opencode\javac-status.args" ^
  <new MixinGuiContainer.java MixinShulkerBoxScreen.java MixinDisconnectedScreen.java>
```

Result:

- **0 errors in every owned file** (all 14 changed/new files compile).
- The only remaining compiler errors are the 9 **pre-existing, unrelated** errors in
  `impl/util/discord/DiscordPresence.java` (missing `club.minnced.discord.rpc` classes),
  identical to the baseline run before these changes.
- 2 pre-existing warnings (j2objc annotation class missing; `finalize()` deprecation).
- All owned files verified UTF-8 **without BOM**.

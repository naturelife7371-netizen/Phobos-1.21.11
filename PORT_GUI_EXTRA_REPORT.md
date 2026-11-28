# GUI Extra Port Report

## Scope

Ported all non-`click/**` Java sources from:

`3arthh4ck-1.8.5/src/main/java/me/earth/earthhack/impl/gui`

into:

`src/main/java/me/earth/earthhack/impl/gui`

Target platform: Fabric `1.21.11`, Yarn `1.21.11+build.6`, Java 21.

No Gradle command was run.

## File count

**37 Java files ported.**

Package breakdown:

| Package | Files |
|---|---:|
| `buttons` | 1 |
| `chat` | 1 |
| `chat/clickevents` | 3 |
| `chat/components` | 4 |
| `chat/components/setting` | 8 |
| `chat/components/values` | 2 |
| `chat/factory` | 2 |
| `chat/util` | 5 |
| `font` | 3 |
| `module` | 2 |
| `module/impl` | 1 |
| `visibility` | 5 |
| **Total** | **37** |

## API mapping applied

- `GuiButton` -> `ButtonWidget` with `DrawContext` texture drawing.
- `ResourceLocation` -> `Identifier` using `Identifier.of(...)` (the 1.21.11 constructor is private).
- `GL11` immediate-mode glyph quads -> `DrawContext.drawTexture(...)` with tinted, textured GUI quads.
- `DynamicTexture` -> `NativeImageBackedTexture` registered through `TextureManager`.
- `FontRenderer` text APIs -> `DrawContext`/`TextRenderer` equivalents where required.
- `TextComponent*` -> `Text`/`MutableText` with a delegate for custom components.
- Mutable `Style` patching -> immutable `Style.EMPTY.withClickEvent(...)` / `withHoverEvent(...)`, with `SmartClickEvent` and `OffsetHoverEvent` preserving duck behavior.

## Static checks performed

- Verified the named Yarn `1.21.11+build.6` jar with `javap` for `Text`, `MutableText`, `Style`, `ClickEvent`, `HoverEvent`, `ButtonWidget`, `ClickableWidget`, `DrawContext`, `RenderPipelines`, `NativeImage`, `NativeImageBackedTexture`, `TextureManager`, `Identifier`, `Matrix3x2f`, and related types.
- Confirmed the destination contains exactly 37 `.java` files and no `click/**` files were touched.
- Scanned the ported tree for forbidden legacy imports/APIs (`GuiScreen`, MCP renderer packages, `ResourceLocation`, `org.lwjgl`, `GL11`, `GlStateManager`, `DynamicTexture`, `new Style()`, `TextComponentString`) and found none.

## Blockers / unresolved integration issues

These are outside the requested `impl/gui` scope and prevent a whole-project compile check:

1. **No compile validation was run.** Gradle execution was explicitly forbidden, so verification was limited to source enumeration, API inspection with `javap`, and static scans.
2. **Out-of-scope consumers still use 1.12.2/MCP APIs**, including but not limited to:
   - `impl/managers/render/TextRenderer.java`
   - `impl/managers/chat/WrapManager.java`
   - `impl/util/text/ChatUtil.java`
   - `impl/core/ducks/util/ITextComponentBase.java`
   - `impl/core/mixins/gui/MixinGuiScreen.java`
   - `impl/core/mixins/gui/MixinGuiMainMenu.java`
   - `impl/core/mixins/util/MixinClickEvent.java`
   - `impl/core/mixins/util/MixinStyle.java`
   - `impl/core/mixins/gui/MixinGuiNewChat.java`
   - `impl/commands/gui/**`
3. **`MutableText` and `Style` are final in 1.21.11.** The archive relied on subclassing/patching them. `AbstractTextComponent` therefore implements `Text` and delegates to `MutableText`; custom click/hover data is carried by interface implementations instead of mixin-added fields.
4. **`ClickEvent` and `HoverEvent` are interfaces in 1.21.11.** Custom `SmartClickEvent`, `RunnableClickEvent`, `SuppliedRunnableClickEvent`, and `OffsetHoverEvent` implement those interfaces and retain the original `getValue()` / `Runnable` / offset behavior. Existing mixins that add fields to these types are out of scope and invalid against the target API.
5. **`CustomFontRenderer` draw entry points now require a `DrawContext`.** The archive's context-free draw methods cannot draw in 1.21.11. `TextRenderer` and legacy GUI callers must be updated outside this port to pass `DrawContext` and to use the new text-rendering path.
6. **`ButtonWidget` no longer exposes the old `id`, `x`, `y`, `width`, `height`, and custom render hook.** `SimpleButton` preserves `id` and its texture drawing behavior through `DrawContext`, but out-of-scope mixins still reference `ButtonWidget.id` / `button.x` / `getButtonWidth()` and must be ported separately.
7. **Raw GL state and immediate mode were removed.** No `glBegin`/`glVertex*` or `GlStateManager` calls remain in the ported tree; any out-of-scope code depending on those side effects must be adapted.

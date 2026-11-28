# Ported archive mixins (Forge 1.12.2 / Vanilla -> Fabric Yarn 1.21.11)

This report covers every mixin class found in the archive trees
`3arthh4ck-1.8.5/src/main/java/me/earth/earthhack/forge/mixins/**` (13 classes)
and `3arthh4ck-1.8.5/src/main/java/me/earth/earthhack/vanilla/mixins/**` (9 classes).

All emitted Java lives under the owned root
`src/main/java/me/earth/earthhack/mixin/**`. No Gradle task was run, and no
resource, config, Gradle, or non-owned package file was changed.

## Final mixin config values for the parent

The two archive mixin configs (`mixins.forge.json`, `mixins.vanilla.json`) are
collapsed into the existing single Fabric config. Use these exact values in
`earthhack.mixins.json` (parent-owned; intentionally not edited here):

```json
"package": "me.earth.earthhack.mixin",
"mixins": [
  "forge.mixins.gui.MixinGuiConnectingThread",
  "vanilla.mixins.MixinActiveRenderInfo",
  "vanilla.mixins.MixinGuiScreen",
  "vanilla.mixins.MixinItemBlock",
  "vanilla.mixins.MixinMinecraft",
  "vanilla.mixins.MixinPlayerControllerMP",
  "vanilla.mixins.MixinRenderChunk",
  "vanilla.mixins.MixinRenderGlobal",
  "vanilla.mixins.MixinWorld",
  "vanilla.mixins.draw.MixinDrawContext"
]
```

`me.earth.earthhack.mixin.vanilla.mixins.BlockLayerOverride` is a plain helper
class, not a mixin, and must **not** be added to the mixin list.

## Exact final FQCN list

### Emitted mixin classes

1. `me.earth.earthhack.mixin.forge.mixins.gui.MixinGuiConnectingThread`
2. `me.earth.earthhack.mixin.vanilla.mixins.MixinActiveRenderInfo`
3. `me.earth.earthhack.mixin.vanilla.mixins.MixinGuiScreen`
4. `me.earth.earthhack.mixin.vanilla.mixins.MixinItemBlock`
5. `me.earth.earthhack.mixin.vanilla.mixins.MixinMinecraft`
6. `me.earth.earthhack.mixin.vanilla.mixins.MixinPlayerControllerMP`
7. `me.earth.earthhack.mixin.vanilla.mixins.MixinRenderChunk`
8. `me.earth.earthhack.mixin.vanilla.mixins.MixinRenderGlobal`
9. `me.earth.earthhack.mixin.vanilla.mixins.MixinWorld`
10. `me.earth.earthhack.mixin.vanilla.mixins.draw.MixinDrawContext` (supporting mixin required by `MixinGuiScreen`)

### Emitted non-mixin helper

- `me.earth.earthhack.mixin.vanilla.mixins.BlockLayerOverride`

### Archive classes intentionally not emitted

These are documented below rather than emitted as empty/stub mixins.

- `me.earth.earthhack.forge.mixins.MixinWorld`
- `me.earth.earthhack.forge.mixins.block.MixinBlock`
- `me.earth.earthhack.forge.mixins.entity.MixinPlayerControllerMP`
- `me.earth.earthhack.forge.mixins.item.MixinItemBlock`
- `me.earth.earthhack.forge.mixins.item.MixinItemStack`
- `me.earth.earthhack.forge.mixins.minecraftforge.MixinFMLClientHandler`
- `me.earth.earthhack.forge.mixins.minecraftforge.MixinForgeHooks`
- `me.earth.earthhack.forge.mixins.minecraftforge.MixinGameData`
- `me.earth.earthhack.forge.mixins.minecraftforge.MixinGuiUtils`
- `me.earth.earthhack.forge.mixins.network.MixinNethandlerPlayClient`
- `me.earth.earthhack.forge.mixins.render.MixinActiveRenderInfo`
- `me.earth.earthhack.forge.mixins.render.MixinRenderGlobal`
- `me.earth.earthhack.vanilla.mixins.MixinItemStack`

## Archive class-by-class disposition

| Archive class | Final disposition | Reason / mapped equivalent |
|---|---|---|
| `forge.MixinWorld` | Not emitted; behavior in `vanilla.mixins.MixinWorld` | Both branches posted the same `BlockStateChangeEvent`. Kept one vanilla branch to avoid duplicate events. |
| `forge.block.MixinBlock` | Not emitted; behavior in `vanilla.mixins.MixinRenderChunk` | Forge `Block.canRenderInLayer` does not exist in 1.21.11. The real per-block layer selection now happens through `BlockRenderLayers.getBlockLayer(BlockState)` during `SectionBuilder.build`, which is where the vanilla branch's override was moved. |
| `forge.entity.MixinPlayerControllerMP` | Not emitted; behavior in `vanilla.mixins.MixinPlayerControllerMP` | Both branches posted PRE/POST `BlockDestroyEvent`. Kept one mapped branch to avoid duplicate events. |
| `forge.gui.MixinGuiConnectingThread` | Emitted as `forge.mixins.gui.MixinGuiConnectingThread` | PingBypass disconnect is Forge-specific behavior but the mapped client target exists: `ConnectScreen$1.method_36879`. |
| `forge.item.MixinItemBlock` | Not emitted; behavior in `vanilla.mixins.MixinItemBlock` | Both branches implemented NoGlitchBlocks placement suppression. Kept one mapped branch. |
| `forge.item.MixinItemStack` | Not emitted (unportable) | See "Unportable targets / injections". |
| `forge.minecraftforge.MixinFMLClientHandler` | Not emitted (unportable) | See "Unportable targets / injections". Initialization is covered by `vanilla.mixins.MixinMinecraft`. |
| `forge.minecraftforge.MixinForgeHooks` | Not emitted (unportable) | See "Unportable targets / injections". |
| `forge.minecraftforge.MixinGameData` | Not emitted (unportable) | See "Unportable targets / injections". |
| `forge.minecraftforge.MixinGuiUtils` | Not emitted; behavior in `vanilla.mixins.MixinGuiScreen` + `draw.MixinDrawContext` | Forge `RenderTooltipEvent.PostText` has no Fabric equivalent; the vanilla tooltip draw path carries the same `ToolTipEvent.Post`. |
| `forge.network.MixinNethandlerPlayClient` | Not emitted (unportable) | See "Unportable targets / injections". |
| `forge.render.MixinActiveRenderInfo` | Not emitted; behavior in `vanilla.mixins.MixinActiveRenderInfo` | `ActiveRenderInfo` / `MinecraftForgeClient.getRenderPass()` are gone. The camera update hook is target-neutral. |
| `forge.render.MixinRenderGlobal` | Not emitted; behavior in `vanilla.mixins.MixinRenderGlobal` | 1.21.11 has no Forge render pass; kept the vanilla pass value `0`. |
| `vanilla.MixinActiveRenderInfo` | Emitted as `vanilla.mixins.MixinActiveRenderInfo` | `ActiveRenderInfo.updateRenderInfo` -> `Camera.update(...)` HEAD. |
| `vanilla.MixinGuiScreen` | Emitted as `vanilla.mixins.MixinGuiScreen` (+ helper) | `GuiScreen.drawHoveringText` -> `HandledScreen.drawMouseoverTooltip`; first-line text coordinate capture -> `DrawContext.drawTooltipImmediately` / `TooltipComponent.drawText`. |
| `vanilla.MixinItemBlock` | Emitted as `vanilla.mixins.MixinItemBlock` | `ItemBlock.onItemUse`/`placeBlockAt` -> `BlockItem.place(ItemPlacementContext)` / private `BlockItem.place(ItemPlacementContext, BlockState)`. |
| `vanilla.MixinItemStack` | Not emitted (unportable) | See "Unportable targets / injections". |
| `vanilla.MixinPlayerControllerMP` | Emitted as `vanilla.mixins.MixinPlayerControllerMP` | `PlayerControllerMP.onPlayerDestroyBlock` -> `ClientPlayerInteractionManager.breakBlock`. |
| `vanilla.MixinRenderChunk` | Emitted as `vanilla.mixins.MixinRenderChunk` | `RenderChunk.rebuildChunk`/`Block.getRenderLayer()` -> `SectionBuilder.build` / `BlockRenderLayers.getBlockLayer`. |
| `vanilla.MixinRenderGlobal` | Emitted as `vanilla.mixins.MixinRenderGlobal` | `RenderGlobal.renderEntities` -> `WorldRenderer.renderMain`, after `RenderDispatcher.render()`. |
| `vanilla.MixinWorld` | Emitted as `vanilla.mixins.MixinWorld` | 3-arg `World.setBlockState` -> 4-arg `World.setBlockState`, captured at `WorldChunk.setBlockState`. |
| `vanilla.MixinMinecraft` | Emitted as `vanilla.mixins.MixinMinecraft` | `Minecraft.init` -> `MinecraftClient.onFinishedLoading(MinecraftClient$LoadingContext)`. |

## Mapping decisions and removed Forge-only constructs

### `World` block-state event

- `isRemote` shadow removed; 1.21.11 uses `World.isClient()`.
- `IBlockState`, `Chunk`, and Forge `BlockSnapshot` locals removed. The mapped
  local is `net.minecraft.world.chunk.WorldChunk`, which is what
  `BlockStateChangeEvent` expects via `IChunk`.
- The original `getLightOpacity` injection anchor has no 1.21.11 counterpart.
  The event is posted immediately after
  `WorldChunk.setBlockState(BlockPos, BlockState, int)`, which is the closest
  equivalent point after the state change and before the remaining
  light/render bookkeeping.
- Injecting the 4-arg `setBlockState` also covers the 3-arg overload because the
  3-arg method delegates to the 4-arg method in 1.21.11.

### Block destroy event

- `PlayerControllerMP` -> `ClientPlayerInteractionManager`.
- `Block.removedByPlayer` / `Block.onPlayerDestroy` anchors removed; nearest
  equivalents are `World.setBlockState` (PRE, cancellable) and `Block.onBroken`
  (POST) inside `breakBlock`.
- Cancellation still returns `false` from `breakBlock`.

### Place suppression

- `ItemBlock.placeBlockAt` and `onItemUse` replaced with
  `BlockItem.place(ItemPlacementContext, BlockState)`.
- Returning `true` from the redirect skips the actual block placement but lets
  the surrounding `BlockItem.place` continue, preserving the original sound,
  stack decrement, and `ActionResult.SUCCESS`.
- `NO_GLITCH_BLOCKS.returnIfPresent(NoGlitchBlocks::noPlace, false)` preserves
  the vanilla branch's null-safe module check.

### Block render layer / XRay

- `Block.canRenderInLayer(boolean)` no longer exists. 1.21.11 returns a
  `BlockRenderLayer` from `BlockRenderLayers.getBlockLayer(BlockState)`.
- The per-block override is applied in `SectionBuilder.build`, the replacement
  for `RenderChunk.rebuildChunk`.
- `BlockLayerEvent` still supplies a `RenderLayer`. Because the target method
  returns `BlockRenderLayer`, `BlockLayerOverride.fromEvent(RenderLayer)` maps
  the event layer to the `BlockRenderLayer` with the same `RenderPipeline`.
  If no match exists, the original layer is returned.
- `BlockLayerOverride.original(...)` is a non-woven helper so the redirect never
  recurses into itself.

### Camera matrices

- `ActiveRenderInfo.updateRenderInfo` -> `Camera.update(World, Entity,
  boolean, boolean, float)`.
- `RenderUtil.updateMatrices()` is still invoked at method HEAD.

### Tooltip post event

- `GuiScreen.drawHoveringText` -> `HandledScreen.drawMouseoverTooltip`.
- `FontRenderer.drawStringWithShadow` coordinate capture ->
  `TooltipComponent.drawText(DrawContext, TextRenderer, int, int)` inside
  `DrawContext.drawTooltipImmediately`. `MixinDrawContext` redirects that
  interface call and delegates to `MixinGuiScreen.captureTooltipText` so the
  redirect cannot recurse.
- The captured first-line position is still `(x, y + 1)`, matching the original.
- `IGuiContainer.getHoveredSlot()` is reused unchanged. The existing target
  duck must be updated by its owner to the 1.21.11 `hoveredSlot`/`focusedSlot`
  name if Yarn has not already done so.
- `GlStateManager.enableLighting()` anchor removed; event posting now happens at
  `HandledScreen.drawMouseoverTooltip` TAIL.

### Post-render-entities event

- `RenderGlobal.renderEntities` and
  `BlockPos$PooledMutableBlockPos.release()` anchor removed.
- Event is posted after `RenderDispatcher.render()` in
  `WorldRenderer.renderMain`, which is the 1.21.11 point where entity render
  commands have been submitted/executed.
- `partialTicks` is `RenderTickCounter.getTickProgress(false)`.
- Forge `MinecraftForgeClient.getRenderPass()` removed; pass is `0` as in the
  vanilla branch (no Forge render pass exists in Fabric/1.21.11).

### Client initialization

- `Minecraft.init` and Forge `FMLClientHandler.finishMinecraftLoading` both
  mapped to `MinecraftClient.onFinishedLoading(MinecraftClient$LoadingContext)`.
- Only one hook is emitted so `Earthhack.init()` / `Earthhack.postInit()` are
  not called twice.

### PingBypass disconnect on connect failure

- `GuiConnecting$1.run()` / `new TextComponentTranslation` ->
  `ConnectScreen$1.method_36879(MinecraftClient, String)` /
  `Text.translatable(String, Object...)`.
- `TextComponentString` -> `Text.literal`.
- `PingBypass.disconnect` is expected to accept `net.minecraft.text.Text` after
  the parent-owned PingBypass port. With the archive signature
  `disconnect(ITextComponent)` this file cannot compile; the 1.21.11-correct
  type is used here as required by the target version.

## Unportable targets / injections

These have no faithful 1.21.11/Fabric equivalent and were **not** stubbed.

1. **`forge.item.MixinItemStack` and `vanilla.MixinItemStack`**
   - Removed: `@Shadow int itemDamage`; removed both constructor injections:
     `<init>(Item, int, int, NBTTagCompound)` and
     `<init>(NBTTagCompound)`.
   - Reason: 1.12 NBT/meta constructors and the negative-metadata
     "unbreakable" damage convention do not exist. 1.21.11 uses data
     components, and `ItemStack.setDamage` clamps to
     `0..getMaxDamage()`, so negative meta cannot be preserved. `TrueDurability`
     has no equivalent behavior without changing module semantics.

2. **`forge.minecraftforge.MixinFMLClientHandler`**
   - Removed: `FMLClientHandler.finishMinecraftLoading` and
     `SplashProgress.finish()` ordinal anchor.
   - Reason: Forge-only classes absent from 1.21.11/Fabric. Initialization is
     covered by `vanilla.mixins.MixinMinecraft`.

3. **`forge.minecraftforge.MixinForgeHooks`**
   - Removed: `ForgeHooks.onPickBlock`, `InventoryPlayer.currentItem` field
     redirect, and `Locks.PLACE_SWITCH_LOCK` write.
   - Reason: no `ForgeHooks` class and no client-side current-slot write in
     1.21.11 pick-block; the client sends `PickItemFromBlockC2SPacket` and the
     server chooses the slot.

4. **`forge.minecraftforge.MixinGameData`**
   - Removed: `GameData.injectSnapshot`, `List<ResourceLocation>` size
     redirect, `IgnoreForgeRegistries` setting/log message.
   - Reason: Forge registry injection does not exist in Fabric/1.21.11.

5. **`forge.minecraftforge.MixinGuiUtils`**
   - Removed: `GuiUtils.drawHoveringText` and
     `RenderTooltipEvent.PostText` cast.
   - Reason: Forge-only GUI/event bus classes. Equivalent tooltip event is
     emitted by the vanilla tooltip mixin path.

6. **`forge.network.MixinNethandlerPlayClient`**
   - Removed: `NetworkDispatcher.get`, `FMLNetworkHandler.fmlClientHandshake`,
     and `ReplaceNetworkDispatcher` fallback.
   - Reason: all Forge networking types are absent in 1.21.11/Fabric; there is
     no faithful replacement.

7. **`forge.render.MixinActiveRenderInfo` / `forge.render.MixinRenderGlobal`**
   - Removed: `ActiveRenderInfo`, `RenderGlobal`, `ICamera`,
     `MinecraftForgeClient.getRenderPass()`.
   - Reason: no Forge render-pass concept in 1.21.11. Vanilla replacements are
     emitted once.

8. **Exact anchor removals with mapped replacements**
   - `IBlockState.getLightOpacity` -> `WorldChunk.setBlockState` after-call.
   - `Block.canRenderInLayer` -> `BlockRenderLayers.getBlockLayer`.
   - `Block.removedByPlayer` / `Block.onPlayerDestroy` ->
     `World.setBlockState` / `Block.onBroken` in
     `ClientPlayerInteractionManager.breakBlock`.
   - `GuiScreen.drawStringWithShadow` / `GlStateManager.enableLighting()` ->
     `TooltipComponent.drawText` / `HandledScreen.drawMouseoverTooltip` TAIL.
   - `PooledMutableBlockPos.release()` -> `RenderDispatcher.render()`.
   - `Minecraft.checkGLError` ordinal 2 -> `onFinishedLoading` RETURN.
   - `ItemBlock.onItemUse` -> `BlockItem.place(ItemPlacementContext)`.
   - `ActiveRenderInfo.updateRenderInfo` -> `Camera.update`.
   - `RenderChunk.rebuildChunk` -> `SectionBuilder.build`.
   - `new TextComponentTranslation` in `GuiConnecting$1.run()` ->
     `Text.translatable` in `ConnectScreen$1.method_36879`.

## Parent-owned dependencies relied on by the port

These files are not owned by this task and were not modified, but the emitted
mixins import them exactly as the archive did:

- `me.earth.earthhack.impl.Earthhack` (`init()`, `postInit()`, `getLogger()`).
- `me.earth.earthhack.impl.modules.Caches`, `ModuleCache`, `SettingCache`,
  `BooleanSetting`.
- `me.earth.earthhack.impl.modules.player.noglitchblocks.NoGlitchBlocks`
  (the nested implementation with `noPlace()`; the flat
  `me.earth.earthhack.modules.NoGlitchBlocks` shell does not have it).
- `me.earth.earthhack.pingbypass.PingBypass.disconnect(net.minecraft.text.Text)`
  (still `ITextComponent` in the current target tree).
- `me.earth.earthhack.impl.core.mixins.gui.IGuiContainer` (already targets
  `HandledScreen`; its accessor name must match Yarn 1.21.11).
- `me.earth.earthhack.impl.event.events.render.BlockLayerEvent` and
  `ListenerBlockLayer`: the event/listener must use a single consistent 1.21.11
  layer type for the conversion in `BlockLayerOverride.fromEvent` to compile
  and behave correctly.

## Verification note

No Gradle build was executed per instruction. Bytecode signatures were checked
against the mapped jar:
`minecraft-merged-1.21.11-net.fabricmc.yarn.1_21_11.1.21.11+build.6-v2.jar`
using JDK 21 `javap` for `World`, `ClientPlayerInteractionManager`, `BlockItem`,
`ItemStack`, `Camera`, `WorldRenderer`, `HandledScreen`, `DrawContext`,
`SectionBuilder`, `BlockRenderLayers`, `ConnectScreen$1`, and related types.

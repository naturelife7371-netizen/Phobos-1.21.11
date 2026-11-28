# Project-root port report (archive 3arthh4ck 1.8.5 -> Fabric 1.21.11 / Yarn build.6)

## Scope

Ported only the owned paths:

- `src/main/java/me/earth/earthhack/impl/Earthhack.java`
- `src/main/java/me/earth/earthhack/impl/modules/Caches.java`
- `src/main/java/me/earth/earthhack/vanilla/**`

No Gradle task was run. No resource, Gradle, fabric config, `api/**`, `impl/managers/**`,
`impl/util/**`, `impl/event/**`, `impl/core/**`, `forge/**`, `client/gui/**`,
`impl/gui/**`, `fabric/**`, `modules/**`, archive file, or the pre-existing parallel
`mixin/vanilla/mixins/**` port was modified.

## Ported files

### Project root

| Archive file | Owned target | Change |
|---|---|---|
| `impl/Earthhack.java` | `src/main/java/me/earth/earthhack/impl/Earthhack.java` | Only `org.lwjgl.opengl.Display.setTitle(...)` -> `mc.getWindow().setTitle(...)`; `Display` import removed. |
| `impl/modules/Caches.java` | `src/main/java/me/earth/earthhack/impl/modules/Caches.java` | Verified byte-for-byte identical to the archive copy. No Forge/MCP API was present. |

### `vanilla/**`

| Archive class | Owned target | Notes |
|---|---|---|
| `vanilla.Environment` | `src/main/java/me/earth/earthhack/vanilla/Environment.java` | Enum constants, `environment`, `forge`, `getEnvironment()`, `hasForge()` and `loadEnvironment()` preserved. |
| `vanilla.mixins.MixinActiveRenderInfo` | `src/main/java/me/earth/earthhack/vanilla/mixins/MixinActiveRenderInfo.java` | `ActiveRenderInfo.updateRenderInfo` -> `Camera.update(World, Entity, boolean, boolean, float)` HEAD. |
| `vanilla.mixins.MixinGuiScreen` | `src/main/java/me/earth/earthhack/vanilla/mixins/MixinGuiScreen.java` | `GuiScreen.drawHoveringText` -> `HandledScreen.drawMouseoverTooltip(DrawContext, int, int)`. |
| `vanilla.mixins.MixinItemBlock` | `src/main/java/me/earth/earthhack/vanilla/mixins/MixinItemBlock.java` | `ItemBlock.onItemUse` -> `BlockItem.place(ItemPlacementContext)`; suppression moved to the private placement call. |
| `vanilla.mixins.MixinItemStack` | `src/main/java/me/earth/earthhack/vanilla/mixins/MixinItemStack.java` | Closest achievable component-era mapping; see blocker 1. |
| `vanilla.mixins.MixinMinecraft` | `src/main/java/me/earth/earthhack/vanilla/mixins/MixinMinecraft.java` | `Minecraft.init` -> `MinecraftClient.onFinishedLoading(MinecraftClient$LoadingContext)` RETURN. |
| `vanilla.mixins.MixinPlayerControllerMP` | `src/main/java/me/earth/earthhack/vanilla/mixins/MixinPlayerControllerMP.java` | `PlayerControllerMP.onPlayerDestroyBlock` -> `ClientPlayerInteractionManager.breakBlock(BlockPos)`. |
| `vanilla.mixins.MixinRenderChunk` | `src/main/java/me/earth/earthhack/vanilla/mixins/MixinRenderChunk.java` | `RenderChunk.rebuildChunk` / `Block.getRenderLayer()` -> `SectionBuilder.build` / `BlockRenderLayers.getBlockLayer(BlockState)`. |
| `vanilla.mixins.MixinRenderGlobal` | `src/main/java/me/earth/earthhack/vanilla/mixins/MixinRenderGlobal.java` | `RenderGlobal.renderEntities` -> `WorldRenderer.renderMain`, after `RenderDispatcher.render()`. |
| `vanilla.mixins.MixinWorld` | `src/main/java/me/earth/earthhack/vanilla/mixins/MixinWorld.java` | 3-arg `World.setBlockState` -> 4-arg overload; event posted after `WorldChunk.setBlockState`. |
| Support (no archive counterpart) | `src/main/java/me/earth/earthhack/vanilla/mixins/draw/MixinDrawContext.java` | Redirects `TooltipComponent.drawText` inside `DrawContext.drawTooltipImmediately`; delegates to `MixinGuiScreen.drawHoveringTextHook`. |
| Support (no archive counterpart) | `src/main/java/me/earth/earthhack/vanilla/mixins/BlockLayerOverride.java` | Non-woven helper used by `MixinRenderChunk` so its redirect cannot call itself. |

## Forge/MCP -> Fabric/Yarn substitutions

| Archive API | Owned port API |
|---|---|
| `org.lwjgl.opengl.Display.setTitle(String)` | `MinecraftClient.getInstance().getWindow().setTitle(String)` via `Globals.mc` |
| `net.minecraft.launchwrapper.Launch.classLoader.getClassBytes(String)` | `Environment.class.getClassLoader().getResourceAsStream(name.replace('.', '/') + ".class")` + `InputStream.readAllBytes()` |
| Forge detection through LaunchWrapper class bytes | `net.minecraftforge.common.ForgeHooks` class-resource presence; no Forge class on Fabric => `forge = false` |
| `EarthhackTweaker.acceptOptions(...)` reflective call to `Environment.loadEnvironment()` | Static initializer in `Environment` calls `loadEnvironment()` (see blocker 2) |
| `ActiveRenderInfo` | `net.minecraft.client.render.Camera` |
| `GuiScreen` | `net.minecraft.client.gui.screen.ingame.HandledScreen` |
| `FontRenderer` / `drawStringWithShadow` coordinate capture | `TooltipComponent.drawText(DrawContext, TextRenderer, int, int)` redirected from `DrawContext.drawTooltipImmediately` |
| `GlStateManager.enableLighting()` event anchor | `HandledScreen.drawMouseoverTooltip` TAIL |
| `ItemBlock` / `onItemUse` / `shrink` | `BlockItem` / `place(ItemPlacementContext)` redirect of the private `place(ItemPlacementContext, BlockState)`; stack handling stays in the surrounding 1.21.11 method |
| `SoundType`, `EnumActionResult.SUCCESS` manual sound/decrement path | Not needed: private `place` redirect returns `true` and the surrounding vanilla method keeps its own sound and stack decrement |
| `PlayerControllerMP` | `net.minecraft.client.network.ClientPlayerInteractionManager` |
| `Block.removedByPlayer` / `Block.onPlayerDestroy` anchors | `World.setBlockState` PRE and POST around `breakBlock` |
| `RenderChunk` | `net.minecraft.client.render.chunk.SectionBuilder` |
| `net.minecraft.util.BlockRenderLayer` / `Block.getRenderLayer()` | `net.minecraft.client.render.BlockRenderLayer` / `BlockRenderLayers.getBlockLayer(BlockState)` |
| `RenderLayer` from `BlockLayerEvent` | Converted to `BlockRenderLayer` by matching `RenderLayer.getRenderPipeline()` to `BlockRenderLayer.getPipeline()`; original layer used if no match |
| `RenderGlobal.renderEntities` | `WorldRenderer.renderMain(FrameGraphBuilder, Frustum, Matrix4f, GpuBufferSlice, boolean, WorldRenderState, RenderTickCounter, Profiler)` |
| `PooledMutableBlockPos.release()` anchor | `RenderDispatcher.render()` after-shift |
| Forge `getRenderPass()` | `0` (vanilla branch) |
| `Minecraft.init` / `checkGLError` ordinal 2 | `MinecraftClient.onFinishedLoading(MinecraftClient$LoadingContext)` RETURN |
| `World.isRemote` shadow field | `World.isClient()` shadow method |
| Forge `Chunk` in `BlockStateChangeEvent` | `net.minecraft.world.chunk.WorldChunk` |
| `ItemStack.itemDamage` shadow + NBT constructors | `MergedComponentMap components` shadow + `DataComponentTypes.DAMAGE` (partial; see blocker 1) |

All other constants, method names, handler names (`initHook`, `initHook1`,
`checkDurability`, `drawHoveringTextHook`, `getRenderLayerHook`, `renderEntitiesHook`,
`setBlockStateHook`, `onSetBlockState`, `onPlaceHook`), control flow, log messages,
and static field names from the archive are preserved wherever the 1.21.11 target
still offers an equivalent injection point.

## Blockers / parent-owned follow-up

1. **`vanilla.mixins.MixinItemStack` cannot be ported behaviorally exactly.**
   The archive hooks `ItemStack(Item, int, int, NBTTagCompound)` and
   `ItemStack(NBTTagCompound)`. Neither constructor exists in 1.21.11. The port
   keeps the archive class/method names and the `meta < 0` condition by injecting
   into the remaining component-carrying constructors
   `<init>(ItemConvertible, int, MergedComponentMap)` and
   `<init>(RegistryEntry<Item>, int, ComponentChanges)`, and maps `itemDamage`
   to `DataComponentTypes.DAMAGE` in `MergedComponentMap`. However:
   - NBT `"Damage"` deserialization no longer has a direct constructor hook.
   - 1.21.11 damage is a validated data component; `ItemStack.setDamage` clamps
     to `0..getMaxDamage()`, so the 1.12 negative-meta "unbreakable" convention
     cannot be guaranteed.
   This is a closest structural mapping, not a claim of identical runtime
   semantics. The parallel port documented this class as unportable; this task
   emits the closest faithful attempt instead of a stub, as requested.

2. **`Environment.loadEnvironment()` has no Fabric call site in the archive flow.**
   `EarthhackTweaker` (Forge LaunchWrapper) is not present on Fabric and the
   target `tweaker/` tree has no call to `loadEnvironment()`. An explicit static
   initializer now performs the original initialization at class load. This
   preserves every original public member and the original detection logic while
   replacing only the LaunchWrapper byte lookup and Forge class check. On Fabric,
   `hasForge()` is `false` and `getEnvironment()` resolves to `VANILLA` (Yarn
   `World` has no `loadedEntityList` field).

3. **The new mixins are not registered in `src/main/resources/earthhack.mixins.json`.**
   That resource is parent-owned and was intentionally not edited. Current
   entries point at the parallel `mixin.vanilla.mixins.*` port. To activate this
   port, the parent must replace those entries with:
   `vanilla.mixins.MixinActiveRenderInfo`, `vanilla.mixins.MixinGuiScreen`,
   `vanilla.mixins.MixinItemBlock`, `vanilla.mixins.MixinItemStack`,
   `vanilla.mixins.MixinMinecraft`, `vanilla.mixins.MixinPlayerControllerMP`,
   `vanilla.mixins.MixinRenderChunk`, `vanilla.mixins.MixinRenderGlobal`,
   `vanilla.mixins.MixinWorld`, and `vanilla.mixins.draw.MixinDrawContext`.
   `vanilla.mixins.BlockLayerOverride` is a plain helper and must not be listed.
   Do not leave both mixin sets enabled at once: duplicated events/hooks would
   be posted twice.

4. **Full-project compile is still blocked outside owned paths.**
   `src/main/java/me/earth/earthhack/impl/modules/misc/truedurability/TrueDurability.java`
   imports the nonexistent `me.earth.earthhack.forge.mixins.item.MixinItemStack`.
   If this port is selected, that parent-owned import should become
   `me.earth.earthhack.vanilla.mixins.MixinItemStack`. Several other non-owned
   files still contain MCP-style imports; they were not touched.

5. **Two support files are new relative to the archive.**
   `MixinDrawContext` and `BlockLayerOverride` exist only because the 1.21.11
   draw/render call graph differs. They contain no new behavior: the former
   delegates to the original coordinate-capture handler, the latter calls the
   mapped original layer method or converts the existing `BlockLayerEvent`.

## Verification

Standalone `javac` 21 was used against the cached remapped jars; no Gradle task
was executed.

- JDK: `C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot\bin\javac.exe`
- Minecraft jars (Yarn 1.21.11+build.6):
  - `minecraft-merged-1.21.11-net.fabricmc.yarn.1_21_11.1.21.11+build.6-v2.jar`
  - `minecraft-clientonly-1.21.11-net.fabricmc.yarn.1_21_11.1.21.11+build.6-v2.jar`
- Support jars: `sponge-mixin-0.17.5+mixin.0.8.7.jar`, `asm-9.9.jar`,
  `asm-tree-9.9.jar`, `log4j-api-2.24.2.jar`, `gson-2.13.2.jar`, `joml-1.10.8.jar`
- Non-owned project dependencies were represented by temporary compile stubs in
  `%TEMP%\opencode\port-roots-verify\src`, outside the workspace.

Result: `javac` exit code `0`, 44 generated class files. `Caches.java` was also
hash-compared with the archive copy and is identical.

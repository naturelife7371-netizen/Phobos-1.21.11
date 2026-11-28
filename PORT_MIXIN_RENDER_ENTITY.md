# Port report: `impl/core/mixins/render/**` and `impl/core/mixins/entity/**`

Target: Fabric 1.21.11, Yarn `1.21.11+build.6`, Java 21.
Comparison source: `3arthh4ck-1.8.5/src/main/java/me/earth/earthhack/impl/core` (read-only).

No Gradle run was performed. `build.gradle`, `fabric.mod.json`, `earthhack.mixins.json`, resources, ducks, events, util, modules, and archives were left untouched.

## Final state

All owned class and file names/packages were preserved. The only files edited in this pass after the main port were:

- `src/main/java/me/earth/earthhack/impl/core/mixins/entity/MixinArrowEntity.java`
  - `@Mixin(ArrowEntity.class)` -> `@Mixin(PersistentProjectileEntity.class)`.
  - `@Invoker("isInGround")` now resolves: `PersistentProjectileEntity.isInGround()` exists; `ArrowEntity` does not declare it.
- `src/main/java/me/earth/earthhack/impl/core/mixins/entity/MixinEntity.java`
  - `move` `@ModifyVariable(index = 2)`, because for an instance method Mixin compares `index` against the JVM local-slot index (`this` is slot 0, `MovementType` slot 1, `Vec3d` slot 2).
- `src/main/java/me/earth/earthhack/impl/core/mixins/render/MixinBufferBuilder.java`
  - `color(int)` `@ModifyVariable(index = 1)`.
  - `color(int,int,int,int)` alpha `@ModifyVariable(index = 4)`.
- `src/main/java/me/earth/earthhack/impl/core/mixins/render/MixinFontRenderer.java`
  - `draw(String,float,float,...)` text/x/y `@ModifyVariable` indices `1/2/3`.
  - `getWidth(String)` text `@ModifyVariable(index = 1)`.

The Mixin 0.17.5 `LocalVariableDiscriminator` source confirms that `argsOnly = true` limits candidates to arguments but does **not** renumber `index`; slot 1 is still the first argument of an instance method.

## Poster changes and exact call sites

### Fabric frame callbacks

`src/main/java/me/earth/earthhack/impl/core/mixins/render/entity/MixinEntityRenderer.java`, `registerFabricRenderEvents()`:

| Line | Callback | Post / effect |
|---:|---|---|
| 212-216 | `WorldRenderEvents.AFTER_ENTITIES` | `new Render3DEvent(context)` then `new RenderEntitiesEvent()` |
| 219 | `WorldRenderEvents.BEFORE_TRANSLUCENT` | `renderWeatherFabric(context)` -> `WEATHER.get().render(context.gameRenderer().getCamera().getLastTickProgress())` |
| 223-224 | `WorldRenderEvents.BeforeBlockOutline` | returns `BLOCK_HIGHLIGHT.isEnabled()`; `false` suppresses the vanilla outline, replacing the old `drawSelectionBox` redirect |
| 227-235 | `WorldRenderEvents.END_MAIN` | saves GUI scale, sets it to `1`, posts `new WorldRenderEvent()`, restores scale in `finally` |
| 239-246 | `HudRenderCallback.EVENT` | `new PreRenderHudEvent()`, then `new Render2DEvent(drawContext, client.textRenderer, client.getWindow(), tickCounter.getTickProgress(true))` |

`Render3DEvent` uses `net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext` (the `...v1.world` package, not the stale `...v1.WorldRenderContext`). Camera access is `context.gameRenderer().getCamera()`; world access in listeners remains `MinecraftClient.getInstance().world`. The final constructors in use are:

- `new Render3DEvent(WorldRenderContext context)`
- `new Render3DEvent(WorldRenderContext context, float partialTicks)`
- `new Render2DEvent(DrawContext context, TextRenderer textRenderer, Window window, float partialTicks)`

### Other retained posters

| File | Line(s) | Hook / site | Event |
|---|---:|---|---|
| `render/MixinRenderGlobal.java` | 69-77 | redirect `EntityRenderManager.render(...)` inside `WorldRenderer.pushEntityRenders(...)` | `RenderEntityInWorldEvent.Pre`; cancellation skips that entity; `Post` intentionally not posted because the archive constructed but never posted it |
| `render/MixinRenderGlobal.java` | 111 | `WorldRenderer.renderSky(FrameGraphBuilder, Camera, GpuBufferSlice)` TAIL | `RenderSkyEvent` |
| `render/MixinRenderManager.java` | 101-126 | `EntityRenderManager.render(...)` and state lookup | `RenderEntityEvent.Pre/Post` |
| `render/MixinItemRenderer.java` | 197-204 | redirect `HeldItemRenderer.renderItem(...)` inside `renderFirstPersonItem` | `RenderItemInFirstPersonEvent` PRE/POST |
| `render/MixinLayerArmorBase.java` | 120-141 | private `ArmorFeatureRenderer.renderArm(...)` HEAD/TAIL | `RenderArmorEvent.Pre/Post` |
| `render/MixinRenderLivingBase.java` (`render/`) | 58-81 | `LivingEntityRenderer` render-state path | `RenderLayersEvent` PRE/POST |
| `render/entity/MixinRenderLivingBase.java` | 170-207 | `LivingEntityRenderer` render-state path | `ModelRenderEvent.Post` |
| `render/entity/MixinRenderEnderCrystal.java` | 100-128 | `EndCrystalEntityRenderer.render(...)` | `CrystalRenderEvent.Pre/Post` |
| `render/model/MixinModelEnderCrystal.java` | 60-80 | `ModelPart.render(...)` | `RenderCrystalCubeEvent` |
| `render/MixinBlockRendererDispatcher.java` | 32 | `BlockRenderManager.renderBlock` | `BlockRenderEvent` |
| `entity/MixinEntity.java` | 245, 276, 299, 316, 356 | `move`, step height, push-away, targeting margin, remove | movement/collision events |
| `entity/living/MixinEntityLivingBase.java` | 258-289 | `tick`, knockback, item-use paths | `DeathEvent` and movement/use events |
| `entity/living/player/MixinEntityPlayerSP.java` | 147-368 | `tick`, `sendMovementPackets`, `isCamera`, etc. | `UpdateEvent`, `PreMotionUpdateEvent`, motion/riding/rotation events |
| `entity/living/player/MixinPlayerControllerMP.java` | 125-291 | `attackBlock`, `interactBlock`, `interactItem`, `clickSlot`, breaking progress | click damage/slot events |
| `render/entity/MixinEntityRenderer.java` | 279, 303, 369, 590-596 | fog, reach/trace, hurt cam, hand render | reach/fog/hand events |

`IRenderPlayer` is intentionally empty with no callers; nametags are suppressed by cancelling `PlayerEntityRenderer.renderLabelIfPresent(...)` in `render/entity/MixinRenderPlayer.java`.

All owned line drawing goes through `RenderAdapter.lineVertex(...)`; there are no direct `.vertex(...)` chains in the owned mixins. `RenderAdapter.lineVertex(...)` emits `.normal(0F,1F,0F).lineWidth(width)` as required.

## Semantic-change table

| Area | Legacy 1.8.5 hook | 1.21.11 implementation | Semantic impact |
|---|---|---|---|
| Camera state | `ActiveRenderInfo` mutable modelview/projection | `MixinActiveRenderInfo` targets `Camera`, redirects `Entity.getX/getY/getZ` in `Camera.update`, merges camera clip into `Camera.clipToSpace(F)F`; removed duplicate clip from `MixinEntityRenderer` | Same fade/clip intent; `IActiveRenderInfo` no longer exposes matrices |
| Frame posters | `EntityRenderer.renderWorldPass/renderHand/setupOverlayRendering` | Fabric `WorldRenderEvents.AFTER_ENTITIES`, `BEFORE_TRANSLUCENT`, `BeforeBlockOutline`, `END_MAIN`, and `HudRenderCallback.EVENT` | Hook site changed, event types/constructors preserved |
| Totem | overlay cancel | redirect `InGameOverlayRenderer.setFloatingItem(ItemStack, Random)` inside `GameRenderer.showFloatingItem` | Suppression preserved without cancelling HEAD |
| Chunk rebuild | `RenderChunk` rebuild flag | `ChunkBuilder$BuiltChunk.scheduleRebuild(boolean)` demotes `important` when `Debug.SlowUpdates` is on | Same delay behavior |
| VisGraph | `getVisibleFacings`, `setOpaqueCube` | `ChunkOcclusionDataBuilder.build()` -> `new ChunkOcclusionData().fill(true)`; `markClosed(BlockPos)` | Facing API removed; fill-all is closest equivalent |
| Texture counters | direct counter map | private local map + `TextureManager.registerTexture(Identifier, AbstractTexture)` | `mapTextureCounters` no longer exists |
| Skin download threads | threading hook | redirect `CompletableFuture.supplyAsync(Supplier, Executor)` in `PlayerSkinTextureDownloader.downloadAndRegisterTexture(...)` to `GlobalExecutor.FIXED_EXECUTOR` when `Download-Threads` is enabled | Equivalent executor override |
| Arrows | `ArrowEntity.isInGround()` invoker | `PersistentProjectileEntity` target and invoker | Required by 1.21.11 hierarchy |
| Horse steering/jump | `getHorseJumpStrength`, `canBeSteered`, `isHorseSaddled` | `ModifyVariable` on `jump(FLnet/minecraft/util/math/Vec3d;)V` slot 1, `getControllingPassenger()` HEAD, `hasSaddleEquipped()` HEAD | Event values mapped from modern state |
| Living render | `doRender/renderModel/renderLayers/setBrightness` | `updateRenderState`, `render`, `submitModel`/`getRenderLayer`, `shouldRenderFeatures`, `hasLabel` | Render-state pipeline; brightness APIs removed |
| Block model render | `renderModelSmooth/Flat` | `BlockModelRenderer.render(BlockRenderView, List<BlockModelPart>, BlockState, BlockPos, MatrixStack, VertexConsumer, boolean, int)` | Same six-face render path, new signature |
| Colors | `RenderSystem.color/setShaderColor` | `RenderUtil.color(...)` plus available GL polygon-offset/wireframe state | Old fixed-function color stack unavailable |
| NoFire | handled in `MixinItemRenderer` | `MixinProfile` targets `InGameOverlayRenderer.renderFireOverlay(...)` HEAD | `HeldItemRenderer.renderFireInFirstPerson` no longer exists |
| First-person item | old `renderItem` in `RenderItem` | `HeldItemRenderer.renderItem(...)`, view-model `@ModifyArgs`/redirects, no-sway redirect of `applySwingOffset(...)` | Swing/equip progress are argument slots 4 and 6 in `renderItem(float, MatrixStack, OrderedRenderCommandQueue, ClientPlayerEntity, int)` |
| Armor chams | `ModelBase.render` | private `ArmorFeatureRenderer.renderArm(...)` HEAD/TAIL; values from `EntityRenderState` | Event data reconstructed from render state |
| XRay | `GLStateManager` alpha | `BufferBuilder.color(int)` / `color(int,int,int,int)` | Must account for packed ABGR -> RGBA byte order |
| Inventory scroll | `Mouse` scroll into `Sorter` | slot delta from `PlayerInventory.setSelectedSlot(int)` with wrap handling and a `ThreadLocal` guard | Wheel direction is inferred, not injected |
| PlayerController packets | old packet flags | `normalDigging = true` on every `PlayerActionC2SPacket`; `clientSideBreaking = true` for `STOP_DESTROY_BLOCK` | Preserved packet behavior |
| Font rendering | mutable per-glyph `FontRenderer` | `TextRenderer.draw(...)`, private `method_37297(...)`, `Style.withColor(int)`, `getWidth(String)` | Gradient is approximated from draw origin; per-glyph position unavailable |
| Entity death time | entity death tick field | `MixinEntity.getDeathTime()` returns `0` | No `Entity` death counter in 1.21.11 |
| Shaders/framebuffer | `ShaderGroup`/`IFramebuffer` | `PostEffectProcessor` with `framebuffers`/`passes`; `MixinFramebuffer` has no `IFramebuffer` | Old duck interfaces removed |
| ESP suppression | legacy render hooks | private static `GuardianEntityRenderer.renderBeam(...)`, `AbstractMinecartEntityRenderer.renderBlock(...)`, static `EnderDragonEntityRenderer.renderCrystalBeam(...)`, plus leash/label redirects in `MixinRender` | Suppression preserved at available hooks |
| Ambience lightmap | mutable `lightmapColors[]` | redirect `ColorHelper.toRgbVector(int)` in `LightmapTextureManager.update(float)` | Same tint mixing, including legacy z-component quirk |
| Worldborder | old `RenderGlobal` hook | redirect `WorldBorderRendering.render(WorldBorderRenderState, Vec3d, double, double)` in `WorldRenderer.method_62216(...)` with `remap = false` | Suppression preserved |

Line/vertex requirement: no owned mixin calls `.vertex(...)` directly; all line rendering is routed through `RenderAdapter.lineVertex(...)`, which already calls `.normal(0F,1F,0F).lineWidth(width)`.

## `earthhack.mixins.json` removals

`src/main/resources/earthhack.mixins.json` was **not edited**. After this port, **no owned entry needs removal from the current file**: every owned entry in `mixins`/`client` maps to an existing class with a valid `@Mixin`, including the newly active `entity.MixinArrowEntity`, `entity.living.MixinFireworkRocketEntity`, and `entity.living.MixinWolfEntity`.

If applying the port onto an older 1.8.5-derived config that still registers duck interfaces as mixins, remove exactly these owned entries:

```json
"entity.IEntityArrow",
"entity.living.IEntityFireworkRocket",
"entity.living.IEntityWolf",
"entity.living.player.IEntityPlayer",
"render.entity.IEntityRenderer",
"render.entity.IRenderEnderCrystal",
"render.entity.IRenderPlayer"
```

The current `src/main/resources/earthhack.mixins.json` already omits all seven. No other owned removal is required. Out-of-scope duplicate `mixins`/`client` entries (for example `gui.MixinGuiConnecting`) were left untouched.

## Blockers / known non-equivalences

- `impl/core/ducks/**` cannot be changed: `IEntityPlayer.setGameProfile(GameProfile)` targets final `PlayerEntity.gameProfile`; a behaviorally correct setter is impossible in 1.21.11 without editing out-of-scope consumers.
- `IEntityRenderer` fake defaults remain because out-of-scope consumers call `invokeSetupCameraTransform(float,int)`, `invokeOrientCamera(float)`, and `invokeRenderHand(float,int)`. `getRenderTickCounter()`, `getRainXCoords()`, `getRainYCoords()`, `isDebugView()`, `getFovModifierHand()`, and `getFovModifierHandPrev()` are unavailable.
- Out-of-scope `impl/modules/render/weather/Weather.java` is still legacy (`GlStateManager`, `Tessellator`, rain array accessors). The `BEFORE_TRANSLUCENT` post cannot render correctly until that module is ported.
- Out-of-scope `vanilla/mixins/MixinGuiSubtitleOverlay.java` still posts `new Render2DEvent()`; `vanilla/mixins/MixinRenderGlobal.java` still posts `PostRenderEntitiesEvent`; `vanilla/mixins/MixinActiveRenderInfo.java` still calls `RenderUtil.updateMatrices()` from `Camera.update` HEAD.
- Out-of-scope `impl/core/mixins/gui/MixinGuiPlayerTabOverlay.java` still has unresolved `GameProfile.name()` errors.
- Out-of-scope `RayTracer.traceTri(...)` returns `BlockHitResult`, not legacy `RayTraceResult`; liquid-crystal/phase tracing was adapted, but `RayTracer.java` itself still has compile errors.
- Compile sourcepath still pulls diagnostics from out-of-scope sources including `ExtraTab`, `Management`, `ConnectionManager`, `BlockPlacingModule`, `MotionTracker`, `ModelRenderBridge`, `LookUpUtil`, `MCF`, `LoginHandler`, `AsmUtilCompat`, `ListenerTick`, `PeekCommand`, `S2CGameProfile`, `ListenerEntityChunk`, `ListenerLatency`, `ListenerJoin`, `AddPlayerDataArgument`, and `PlayerListSender`.
- `MixinEntity.getDeathTime()` returns `0`; exact death-tick behavior cannot be restored from `Entity` in 1.21.11.
- `MixinInventoryPlayer` wheel direction is reconstructed from slot delta; exact wheel direction cannot be injected from the owned `PlayerInventory` mixin without adding an unregistered class.
- Gradient hand chams preserve white/0.5-alpha vanilla arm plus two translucent rainbow-style passes; exact legacy GL texture-matrix animation is unavailable.
- Ambience lightmap keeps the legacy z-component quirk because 1.21.11 builds the lightmap UBO through `ColorHelper.toRgbVector(int)`.

## Verification

Standalone JDK 21 compile harness (no Gradle):

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File "$env:TEMP\opencode\port-compile-sp.ps1" -OwnedOnly -Out "$env:TEMP\port-owned-sp20" -Quiet
```

Exit code `1` is caused only by out-of-scope sourcepath diagnostics; `port-javac-log.txt` contains no diagnostics from `impl/core/mixins/entity/**` or `impl/core/mixins/render/**`.

Mixin annotation processor signal check:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File "$env:TEMP\opencode\port-ap-check.ps1" -OwnedOnly -Out "$env:TEMP\port-ap-out3" -Quiet
```

Exit code `1`; the log still contains `Invalid descriptor:` and `Unable to locate obfuscation mapping ...` messages caused by the temporary `-AignoreTargetChecks=true -AdefaultObfuscationEnv=named` setup/refmap noise. After the arrow fix there are no `Could not locate @Invoker`, `Could not locate @Accessor`, or `Could not locate @Shadow` diagnostics. Authoritative checks were done with `javap` against `minecraft-merged-1.21.11-net.fabricmc.yarn.1_21_11.1.21.11+build.6-v2.jar`.

No Gradle run was performed.

# EVENT_BRIDGE_PLAN — 3arthh4ck 1.8.5 → Fabric 1.21.11

## Scope / absolute roots

- Archive events: `C:\Users\husey\OneDrive\Desktop\Yeni klasör\3arthh4ck-1.8.5\src\main\java\me\earth\earthhack\impl\event\events`
- Archive post-site code: `C:\Users\husey\OneDrive\Desktop\Yeni klasör\3arthh4ck-1.8.5\src\main\java\me\earth\earthhack`
- Target source: `C:\Users\husey\OneDrive\Desktop\Yeni klasör\src\main\java\me\earth\earthhack`
- Target mixin config: `C:\Users\husey\OneDrive\Desktop\Yeni klasör\src\main\resources\earthhack.mixins.json`
- Deliverable path: `C:\Users\husey\OneDrive\Desktop\Yeni klasör\EVENT_BRIDGE_PLAN.md`

Verified toolchain: Minecraft `1.21.11`, Yarn `1.21.11+build.6:v2`, Fabric Loader `0.20.1`, Fabric API `0.141.6+1.21.11`, Java 21.

Legend:

- `BUS` = `me.earth.earthhack.api.event.bus.instance.Bus.EVENT_BUS`.
- Every archive post is plain `BUS.post(...)` unless marked `typed`, `reversed`, `direct`, `inactive`, or `none`.
- There are **0** archive `postCancellable(...)` calls; cancellation is consumed manually by mixins/managers.
- `API` = public Fabric callback with matching semantics.
- `PARTIAL API` = callback covers part of the lifecycle but not the exact archive event object/arguments/cancellation.
- `MIXIN` = no public Fabric callback with equivalent semantics; use the stated 1.21.11 Yarn target/method.
- `KEEP` = post stays in its non-mixin manager/protocol path; do not invent a vanilla mixin for it.

Bus semantics to preserve:

- `SimpleBus.post(Object)` dispatches by `object.getClass()`.
- `SimpleBus.post(Object, Class<?>)` filters listeners by `Listener.getType()`.
- `postReversed(Object, Class<?>)` reverses listener order; preserve this at the four reversed sites.
- `Event implements ICancellable`; plain `post` does not stop dispatch.

---

## Public Fabric callbacks vs mixin-only hooks

### Use exact public callbacks where semantics match

- `net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents`
  - `START_CLIENT_TICK`
  - `END_CLIENT_TICK`
  - `END_WORLD_TICK`
- `net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents`
  - `CLIENT_STOPPING`
- `net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents`
  - `INIT`, `JOIN`, `DISCONNECT`
- `net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents`
  - `BEFORE_ENTITIES`
  - `AFTER_ENTITIES`
  - `END_MAIN`
  - Other fields exist, but only use where the archive stage matches.
- `net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientEntityEvents`
  - `ENTITY_LOAD`, `ENTITY_UNLOAD`
- `net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents`
  - `CHUNK_UNLOAD`
- `net.fabricmc.fabric.api.client.screen.v1.ScreenEvents.BEFORE_INIT`
  - Required if registering per-screen `ScreenKeyboardEvents` / `ScreenMouseEvents`; those APIs are instance-scoped.
- `net.fabricmc.fabric.api.event.player.*`
  - `AttackBlockCallback`, `UseBlockCallback`, `UseItemCallback`, `UseEntityCallback`, `AttackEntityCallback`
  - Partial only: these are narrower than the archive’s whole click/use events.
- `net.fabricmc.fabric.api.event.client.player.ClientPlayerBlockBreakEvents.AFTER`
  - Client after-break only; partial for `BlockDestroyEvent.Post`.
- `PlayerBlockBreakEvents` is server-side and must not be used for the client bridge.

### Do not use as exact replacements

- `net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback` is deprecated and fires after the whole HUD; it does not match `PreRenderHudEvent`.
- `net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry` can only be used if an equivalent render layer is acceptable; it does not preserve archive cancellation/stage semantics.
- `ClientPlayNetworkHandler.onPacketReceived` does not exist in Yarn `1.21.11`; use `ClientConnection` hooks.
- `ScreenKeyboardEvents` / `ScreenMouseEvents` are not global raw input callbacks; use mixins for archive `KeyboardEvent`/`MouseEvent`.

---

## Full event mapping — 78 archive event files

Archive locations below use short class-plus-line notation under the absolute archive root listed above.

| # | Archive event FQN | Archive post location(s) | Fabric 1.21.11 bridge |
|---:|---|---|---|
| 1 | `me.earth.earthhack.impl.event.events.audio.PlaySoundEvent` | `impl.core.mixins.audio.MixinSoundManager` line 24, active; cancellation suppresses sound | `MIXIN`: `net.minecraft.client.sound.SoundManager.play(SoundInstance) method_4873` and `play(SoundInstance,int) method_4872`, HEAD cancellable |
| 2 | `me.earth.earthhack.impl.event.events.client.InitEvent` | `impl.managers.Managers` line 130 | `KEEP`: post in `Managers.init()`; no exact Fabric callback |
| 3 | `me.earth.earthhack.impl.event.events.client.PostInitEvent` | `impl.managers.client.ModuleManager` line 364 | `KEEP`: post after module init; no exact Fabric callback |
| 4 | `me.earth.earthhack.impl.event.events.client.ShutDownEvent` | `impl.core.mixins.MixinMinecraft.shutdownMinecraftAppletHook` line 466 | `API`: `ClientLifecycleEvents.CLIENT_STOPPING` |
| 5 | `me.earth.earthhack.impl.event.events.keyboard.ClickLeftEvent` | `MixinMinecraft.clickMouseHook` line 416, cancellable, cooldown read/written | `MIXIN`: `net.minecraft.client.MinecraftClient.doAttack() method_1536`, HEAD cancellable; preserve `attackCooldown field_1771` write-back |
| 6 | `me.earth.earthhack.impl.event.events.keyboard.ClickMiddleEvent` | `MixinMinecraft.middleClickMouseHook` line 296, cancellable | `MIXIN`: `MinecraftClient.doItemPick() method_1511`, HEAD cancellable. Preserve that archive checks `isCancelled()`, not `moduleCancelled` |
| 7 | `me.earth.earthhack.impl.event.events.keyboard.ClickRightEvent` | `MixinMinecraft.rightClickMouseHook` line 311, cancellable, delay read/written | `MIXIN`: `MinecraftClient.doItemUse() method_1583`, HEAD cancellable; preserve `itemUseCooldown field_1752` write-back |
| 8 | `me.earth.earthhack.impl.event.events.keyboard.KeyboardEvent` and `KeyboardEvent$Post` | `MixinMinecraft.runTickKeyboardHook` line 253; `.Post` at line 270 guarded by `!PingBypass.isServer()` | `MIXIN`: `net.minecraft.client.Keyboard.onKey(JILnet/minecraft/class_11908;)V method_1466` plus `onChar(JLnet/minecraft/class_11905;)V method_1457` for character; `.Post` from `MinecraftClient.tick() method_1574` at the corresponding late-tick point |
| 9 | `me.earth.earthhack.impl.event.events.keyboard.MouseEvent` | `MixinMinecraft.runTickMouseHook` line 241 | `MIXIN`: `net.minecraft.client.Mouse.onMouseButton(JLnet/minecraft/class_11910;I)V method_1601`; button/state derive from Yarn action |
| 10 | `me.earth.earthhack.impl.event.events.misc.AbortEatingEvent` | `MixinMinecraft.onStoppedUsingItemHook` line 562 | `MIXIN`: `net.minecraft.entity.LivingEntity.stopUsingItem() method_6075` reached from `MinecraftClient.handleInputEvents() method_1508` |
| 11 | `me.earth.earthhack.impl.event.events.misc.AIEvent` | `impl.core.mixins.entity.living.MixinEntityPig.travelHook` line 49 | `MIXIN`: `net.minecraft.entity.LivingEntity.travel(Vec3d) method_6091` with `instanceof PigEntity`; cancellation suppresses vanilla travel |
| 12 | `me.earth.earthhack.impl.event.events.misc.BlockDestroyEvent` | `forge.mixins.entity.MixinPlayerControllerMP` lines 41 PRE / 57 POST; `vanilla.mixins.MixinPlayerControllerMP` lines 32 PRE / 41 POST | `MIXIN`: `ClientPlayerInteractionManager.breakBlock(BlockPos) method_2899` PRE/TAIL. `ClientPlayerBlockBreakEvents.AFTER` is only partial for POST |
| 13 | `me.earth.earthhack.impl.event.events.misc.BlockStateChangeEvent` | `forge.mixins.MixinWorld` line 44; `vanilla.mixins.MixinWorld` line 41 | `MIXIN`: `net.minecraft.world.World.setBlockState(BlockPos,BlockState) method_8501`, client-world guard preserved |
| 14 | `me.earth.earthhack.impl.event.events.misc.ClickBlockEvent` and `ClickBlockEvent$Right` | `MixinPlayerControllerMP.clickBlockHook` lines 102 / 155 | `MIXIN`: `ClientPlayerInteractionManager.attackBlock(BlockPos,Direction) method_2910` and `interactBlock(PlayerEntity,ClientWorld,Hand,BlockHitResult) method_2896`. `AttackBlockCallback` / `UseBlockCallback` are partial only |
| 15 | `me.earth.earthhack.impl.event.events.misc.CollisionEvent` | `impl.core.mixins.block.MixinBlock` lines 133–136 / 171–180, direct listener calls only | `MIXIN`: block collision-shape path; call `CollisionEvent.Listener.onCollision` directly. **Do not bus-post**; `CollisionEvent.Listener` is not bridgeable |
| 16 | `me.earth.earthhack.impl.event.events.misc.DamageBlockEvent` | `MixinPlayerControllerMP.onPlayerDamageBlock` line 175; PingBypass `C2SDamageBlockPacket` line 56 | `MIXIN`: `ClientPlayerInteractionManager.updateBlockBreakingProgress(BlockPos,Direction) method_2902`; keep PingBypass protocol post |
| 17 | `me.earth.earthhack.impl.event.events.misc.DeathEvent` | `MixinEntityLivingBase` line 345 | `MIXIN`: `net.minecraft.entity.LivingEntity.onDeath(DamageSource) method_6078`, HEAD |
| 18 | `me.earth.earthhack.impl.event.events.misc.EatEvent` | `MixinItemFood` line 28 | `MIXIN`: `net.minecraft.item.ItemStack.finishUsing(Level,LivingEntity) method_7910` / `use(Level,PlayerEntity,Hand) method_7913` for food stacks |
| 19 | `me.earth.earthhack.impl.event.events.misc.GameLoopEvent` | `MixinMinecraft.post_ScheduledTasks` line 199 | `MIXIN`: `MinecraftClient.run() method_1514`, after the `Profiler.pop() method_15407` corresponding to scheduled tasks |
| 20 | `me.earth.earthhack.impl.event.events.misc.PreSlotClickEvent` | `MixinPlayerControllerMP.postGetTransactionId` line 275 | `MIXIN`: `ClientPlayerInteractionManager.clickSlot(IIILClickType;PlayerEntity) method_2906`; preserve transaction `short` via `@Local` |
| 21 | `me.earth.earthhack.impl.event.events.misc.ProcessRightClickItemEvent` | **No construction / no post found** | `none`: preserve class only; do not add a new post |
| 22 | `me.earth.earthhack.impl.event.events.misc.ReachEvent` | `render.entity.MixinEntityRenderer.getBlockReachDistanceHook` line 322; `entity.MixinEntity.getCollisionBorderSizeHook` line 497 | `MIXIN`: block reach via `ClientPlayerEntity.getCrosshairTarget(F) method_76762` / `checkCrosshairTargetRange(HitResult,Vec3d,D) method_76764`; hitbox via `Entity.getTargetingMargin() method_5871`. Preserve `getHitBox()` return on cancel. Keep **both** post sites |
| 23 | `me.earth.earthhack.impl.event.events.misc.ResetBlockEvent` | `MixinPlayerControllerMP.resetBlockRemovingHook` line 117 | `MIXIN`: `ClientPlayerInteractionManager.cancelBlockBreaking() method_2925` |
| 24 | `me.earth.earthhack.impl.event.events.misc.RightClickItemEvent` | `MixinPlayerControllerMP` line 134 | `MIXIN`: `ClientPlayerInteractionManager.interactItem(LivingEntity,Hand) method_2919`; `UseItemCallback` is partial only |
| 25 | `me.earth.earthhack.impl.event.events.misc.SpeedmineEvent` | **No construction / no post found** | `none`: preserve class only; do not add a new post |
| 26 | `me.earth.earthhack.impl.event.events.misc.TickEvent`, `TickEvent$PostWorldTick`, `TickEvent$Post` | `MixinMinecraft` lines 212 / 223 / 231 | `API`: `ClientTickEvents.START_CLIENT_TICK`, `END_WORLD_TICK`, `END_CLIENT_TICK` respectively |
| 27 | `me.earth.earthhack.impl.event.events.misc.TotemPopEvent` | `impl.managers.minecraft.combat.CombatManager` line 87 | `KEEP`: post where totem pop is detected; adapt packet type checks only |
| 28 | `me.earth.earthhack.impl.event.events.misc.UpdateEntitiesEvent` | `MixinWorld` line 160 | `MIXIN`: `net.minecraft.client.world.ClientWorld.tickEntities() method_18116`, TAIL |
| 29 | `me.earth.earthhack.impl.event.events.misc.UpdateEvent` | `MixinEntityPlayerSP.onUpdateHook` line 322; PingBypass `MotionUpdateHelper` line 39 | `MIXIN`: `net.minecraft.client.network.ClientPlayerEntity.tick()`; keep PingBypass `UpdateEvent(true)` post |
| 30 | `me.earth.earthhack.impl.event.events.misc.WindowClickEvent` | `MixinPlayerControllerMP.windowClickHook` line 259 | `MIXIN`: `ClientPlayerInteractionManager.clickSlot(IIILClickType;PlayerEntity) method_2906` |
| 31 | `me.earth.earthhack.impl.event.events.movement.BlockPushEvent` | `MixinEntityPlayerSP.pushOutOfBlocksHook` line 508 | `MIXIN`: `ClientPlayerEntity.pushOutOfBlocks(DD) method_30673`; cancellation prevents push |
| 32 | `me.earth.earthhack.impl.event.events.movement.ControlEvent` | `MixinAbstractHorse` line 37; `MixinEntityLlama` line 21; `MixinEntityPig` line 30 | `MIXIN`: steering checks on `AbstractHorseEntity`, `LlamaEntity`, `PigEntity`; prefer `AbstractHorseEntity.getControlledRotation(LivingEntity) method_49489` where applicable. 1.21.11 Yarn does not expose all 1.8.5 steer/saddle names; use the generated refmap for unmapped methods |
| 33 | `me.earth.earthhack.impl.event.events.movement.HorseEvent` | `MixinAbstractHorse` lines 22 / 52 | `MIXIN`: `AbstractHorseEntity` jump-strength check via `field_6976` / attribute logic and saddle check; `AbstractHorseEntity.jump(F,Vec3d) method_45343` where movement is applied |
| 34 | `me.earth.earthhack.impl.event.events.movement.LiquidJumpEvent` | `MixinEntityLivingBase` lines 359 / 375 | `MIXIN`: `LivingEntity.jump() method_6043` and `swimUpward(FluidState) method_6010`; cancel suppresses jump |
| 35 | `me.earth.earthhack.impl.event.events.movement.MoveEvent` | `MixinEntity` line 278 | `MIXIN`: `net.minecraft.entity.Entity.move(MovementType,Vec3d) method_5784`; cancellation skips movement |
| 36 | `me.earth.earthhack.impl.event.events.movement.MovementInputEvent` | `MixinMovementInputFromOptions.sneakHook` line 24 | `MIXIN`: `net.minecraft.client.input.Input.tick() method_3129` / `movementVector field_55868`; preserve input mutation/cancel |
| 37 | `me.earth.earthhack.impl.event.events.movement.OnGroundEvent` | `MixinEntity` line 389 | `MIXIN`: `Entity.setOnGround(boolean) method_24830` / `onGround field_5952`; cancellation writes the event-provided ground state |
| 38 | `me.earth.earthhack.impl.event.events.movement.SprintEvent` | `MixinEntityPlayer` line 160 | `MIXIN`: `Entity.setSprinting(boolean) method_5728` / `isSprinting() method_5624` |
| 39 | `me.earth.earthhack.impl.event.events.movement.StepEvent` | `MixinEntity` lines 343 PRE / 366 PRE / 419 POST reversed / 438 POST reversed | `MIXIN`: `LivingEntity.getStepHeight() method_49476` or `collectStepHeights(Box,List<Float>,float,float) method_59921`. Preserve `STEP_COMP` branch and `postReversed` order for both POST sites |
| 40 | `me.earth.earthhack.impl.event.events.movement.WaterPushEvent` | `MixinWorld.isPushedByWaterHook` line 58 | `MIXIN`: `Entity.isPushedByFluids() method_5675`; cancellation forces false |
| 41 | `me.earth.earthhack.impl.event.events.network.ConnectionEvent`, `Join`, `Leave` | `impl.managers.thread.connection.ConnectionManager` lines 84 / 98 / 119 / 133 | `PARTIAL API`: `ClientPlayConnectionEvents.JOIN` / `DISCONNECT` for real server connections; keep manager posts for PingBypass/name/UUID/player semantics |
| 42 | `me.earth.earthhack.impl.event.events.network.DisconnectEvent` | `MixinNetworkManager.getDisconnect(component)` line 248 | `MIXIN`: `ClientConnection.disconnect(Text) method_10747` / `disconnect(DisconnectionInfo) method_60924`; `ClientPlayConnectionEvents.DISCONNECT` is partial because it lacks the same reason object |
| 43 | `me.earth.earthhack.impl.event.events.network.EntityChunkEvent` | `MixinWorldClient` lines 45 load / 52 unload | `API`: `ClientEntityEvents.ENTITY_LOAD` / `ENTITY_UNLOAD`; mixin fallback `ClientWorld.addEntity(Entity) method_53875` / `removeEntity(int,RemovalReason) method_2945`. Preserve stage |
| 44 | `me.earth.earthhack.impl.event.events.network.IntegratedDisconnectEvent` | Constructed by `impl.core.ducks.network.INetworkManager`, no bus post found | `none`: no vanilla bridge; preserve only if PingBypass protocol explicitly posts it |
| 45 | `me.earth.earthhack.impl.event.events.network.IntegratedPacketEvent`, `Send`, `NoEvent`, `Receive`, `Post` | Constructed by `INetworkManager`, no `Bus.EVENT_BUS.post(...)` found | `none`: no vanilla bridge; do not add posts |
| 46 | `me.earth.earthhack.impl.event.events.network.MotionUpdateEvent`, `Riding` | `MixinEntityPlayerSP` lines 215 / 306 PRE-POST riding, 345 / 373 PRE, 497 POST reversed; `MotionUpdateHelper` lines 61 / 74 / 88 / 102 | `MIXIN`: `ClientPlayerEntity.sendMovementPackets() method_3136` and `LivingEntity.tickMovement() method_6007` with riding guard. Preserve `postReversed` at line 497 and cancellation propagation `event.setCancelled(motionEvent.isCancelled())`. Keep PingBypass helper posts |
| 47 | `me.earth.earthhack.impl.event.events.network.NoMotionUpdateEvent` | `NoMotionUpdateService` line 48 | `KEEP`: post in the service; preserve send behavior when uncancelled and PingBypass is enabled/non-old |
| 48 | `me.earth.earthhack.impl.event.events.network.PacketEvent`, `Send`, `NoEvent`, `Receive`, `Post` | `MixinNetworkManager` lines 88 `NoEvent`, 163 `Send`, 181 `Post`, 204 `Receive`; all typed by packet class | `MIXIN`: `ClientConnection.send(Packet) method_10743` for Send/NoEvent/Post; `ClientConnection.handlePacket(Packet,PacketListener) method_10759` or `channelRead0(ChannelHandlerContext,Object)` for Receive. Preserve typed posts and receive cancellation, including skipped queued post-runnables |
| 49 | `me.earth.earthhack.impl.event.events.network.PreMotionUpdateEvent` | `MixinEntityPlayerSP.onUpdateWalkingPlayerPre` line 333 | `MIXIN`: `ClientPlayerEntity.sendMovementPackets() method_3136`, HEAD |
| 50 | `me.earth.earthhack.impl.event.events.network.WorldClientEvent`, `Load`, `Unload` | `MixinWorldClient` line 27 Load; `MixinMinecraft.loadWorldHook` line 514 Unload | `MIXIN`: `ClientWorld.<init>` RETURN for Load; `MinecraftClient.setWorld(ClientWorld,boolean) method_18097` / `setWorld(ClientWorld) method_76796` HEAD for Unload. `ClientWorldEvents.AFTER_CLIENT_WORLD_CHANGE` is partial only |
| 51 | `me.earth.earthhack.impl.event.events.render.AspectRatioEvent` | `render.entity.MixinEntityRenderer` lines 146 / 158 / 180 | `MIXIN`: `GameRenderer.getFov(Camera,F,Z) method_3196`, `getBasicProjectionMatrix(F) method_22973`, `getProjectionMatrix(F) method_74751` |
| 52 | `me.earth.earthhack.impl.event.events.render.BeginRenderEvent` | `MixinMinecraft.preRenderHook` line 286 | `MIXIN`: `GameRenderer.render(DeltaTracker,boolean) method_3192` HEAD / `MinecraftClient.render(boolean) method_1523` early |
| 53 | `me.earth.earthhack.impl.event.events.render.BeginRenderHandEvent` | `render.entity.MixinEntityRenderer.drHook` line 545 | `MIXIN`: `GameRenderer.renderHand(F,Z,Matrix4f) method_3172`, HEAD |
| 54 | `me.earth.earthhack.impl.event.events.render.BlockLayerEvent` | `forge.mixins.block.MixinBlock` line 29; `vanilla.mixins.MixinRenderChunk` line 24 | `MIXIN`: `BlockRenderLayers.getBlockLayer(BlockState) method_23679`. `BlockRenderLayerMap` is registration, not this event |
| 55 | `me.earth.earthhack.impl.event.events.render.BlockRenderEvent` | `render.MixinBlockRendererDispatcher` line 27 | `MIXIN`: `net.minecraft.client.render.block.BlockRenderManager.renderBlock(BlockState,BlockPos,BlockView,PoseStack,VertexConsumer,boolean,List) method_3355` |
| 56 | `me.earth.earthhack.impl.event.events.render.ChatEvent`, `Clear`, `Log`, `Send` | `gui.MixinGuiNewChat` lines 289 / 364 / 398 | `MIXIN`: `ChatHud.clear(boolean) method_1808`, `addMessage(Text) method_1812`, `addVisibleMessage(ChatMessage) method_1815`. `ClientReceiveMessageEvents` is partial only |
| 57 | `me.earth.earthhack.impl.event.events.render.CrosshairEvent` | `gui.MixinGuiIngame.renderAttackIndicator` line 83 | `MIXIN`: `InGameHud.renderCrosshair(GuiGraphics,DeltaTracker) method_1736`; cancellation suppresses crosshair |
| 58 | `me.earth.earthhack.impl.event.events.render.CrystalRenderEvent`, `Pre`, `Post` | `render.entity.MixinRenderEnderCrystal` lines 94 / 99 / 129 | `MIXIN`: `EntityRenderer.render(EntityRenderState,PoseStack,SubmitNodeCollector,RenderState?) method_3936` for `EndCrystalEntityRenderer`; cancel Pre skips render |
| 59 | `me.earth.earthhack.impl.event.events.render.GuiScreenEvent<T>` | `MixinMinecraft.displayGuiScreenHook` line 452, **typed** by `screen.getClass()`, cancellable | `MIXIN`: `MinecraftClient.setScreen(Screen) method_1507`, HEAD cancellable; preserve typed dispatch and the archive’s `GuiChat`/null-player guard |
| 60 | `me.earth.earthhack.impl.event.events.render.ModelRenderEvent`, `Pre`, `Post` | `render.entity.MixinRenderLivingBase` lines 165 / 167 / 188 | `MIXIN`: `LivingEntityRenderer` model-render/setup path and `EntityModel` render; cancel Pre skips model render |
| 61 | `me.earth.earthhack.impl.event.events.render.PostRenderEntitiesEvent` | `forge.mixins.render.MixinRenderGlobal` line 29; `vanilla.mixins.MixinRenderGlobal` line 27 | `PARTIAL API`: `WorldRenderEvents.AFTER_ENTITIES`; use `WorldRenderer.render(...)` mixin if `partialTicks`/`pass` arguments must be preserved exactly |
| 62 | `me.earth.earthhack.impl.event.events.render.PreRenderHandEvent` | `render.entity.MixinEntityRenderer.preRenderHandHook` line 572 | `MIXIN`: `GameRenderer.renderHand(F,Z,Matrix4f) method_3172` at hand setup |
| 63 | `me.earth.earthhack.impl.event.events.render.PreRenderHudEvent` | `render.entity.MixinEntityRenderer.nurseHook` line 560 | `MIXIN`: `InGameHud.render(GuiGraphics,DeltaTracker) method_1753`, HEAD. Do **not** use deprecated `HudRenderCallback`; `HudElementRegistry` is partial only |
| 64 | `me.earth.earthhack.impl.event.events.render.Render2DEvent` | `gui.MixinGuiSubtitleOverlay.renderSubtitlesHook` line 21 | `MIXIN`: `SubtitlesHud.render(GuiGraphics) method_1957` or `InGameHud.renderSubtitlesHud(GuiGraphics,boolean) method_70839` |
| 65 | `me.earth.earthhack.impl.event.events.render.Render3DEvent` | `render.entity.MixinEntityRenderer` line 212 | `MIXIN`: `GameRenderer.renderWorld(DeltaTracker) method_3188` |
| 66 | `me.earth.earthhack.impl.event.events.render.RenderArmorEvent`, `Pre`, `Post` | `render.MixinLayerArmorBase` lines 36 / 55 | `MIXIN`: `ArmorFeatureRenderer.renderArmor(PoseStack,SubmitNodeCollector,ItemStack,EquipmentSlot,int,EquipmentModelData) method_4169`; cancel Pre skips armor |
| 67 | `me.earth.earthhack.impl.event.events.render.RenderCrystalCubeEvent` | `render.model.MixinModelEnderCrystal` active redirects lines 97–163; commented `renderHook` block lines 36–94 is **inactive** | `MIXIN`: `EndCrystalEntityModel` part renders (base/glass/glassTwo/cube) for the active redirects only. Do not activate the commented hook. `RenderCrystalCubeEvent.Model` is a helper, not a posted event |
| 68 | `me.earth.earthhack.impl.event.events.render.RenderEntitiesEvent` | `render.entity.MixinEntityRenderer.renderEntitiesHook` line 229 | `API`: `WorldRenderEvents.BEFORE_ENTITIES` |
| 69 | `me.earth.earthhack.impl.event.events.render.RenderEntityEvent`, `Pre`, `Post` | `render.MixinRenderManager` lines 158 Pre / 161 Post-on-cancel / 203 Post | `MIXIN`: `EntityRenderManager.render(EntityRenderState,CameraState,double,double,double,PoseStack,SubmitNodeCollector) method_72975` HEAD/TAIL; cancel Pre skips render |
| 70 | `me.earth.earthhack.impl.event.events.render.RenderEntityInWorldEvent`, `Pre`, `Post` | `render.MixinRenderGlobal` line 81 active Pre; line 90 constructs `Post` but **never posts it** | `MIXIN`: `WorldRenderer`/`EntityRenderManager.method_72975` HEAD for Pre only. Do not bridge `Post` |
| 71 | `me.earth.earthhack.impl.event.events.render.RenderItemActivationEvent` | `render.entity.MixinEntityRenderer.renderItemHook` line 594 | `MIXIN`: `ItemRenderer.render(ItemStack,ItemDisplayContext,PoseStack,SubmitNodeCollector,int,int,...) method_62476` / special block render path |
| 72 | `me.earth.earthhack.impl.event.events.render.RenderItemInFirstPersonEvent` | `render.MixinItemRenderer.captainHook` lines 159 / 165 active; `mrsHook` lines 136–150 commented/inactive | `MIXIN`: `HeldItemRenderer.renderFirstPersonItem(AbstractClientPlayerEntity,F,F,Hand,F,ItemStack,F,PoseStack,SubmitNodeCollector,int) method_3228`; active hook only |
| 73 | `me.earth.earthhack.impl.event.events.render.RenderLayersEvent` | `render.MixinRenderLivingBase` lines 38 PRE / 58 POST | `MIXIN`: `LivingEntityRenderer.getRenderLayer(LivingEntityRenderState,boolean,boolean,boolean) method_24302` / feature-renderer list; preserve stage |
| 74 | `me.earth.earthhack.impl.event.events.render.RenderSkyEvent` | `render.MixinRenderGlobal.renderSkyHook` line 104 | `MIXIN`: `WorldRenderer.renderSky(FrameGraphBuilder,Camera,GpuBufferSlice) method_62200` |
| 75 | `me.earth.earthhack.impl.event.events.render.SuffocationEvent` | `entity.living.player.MixinEntityPlayer.isEntityInsideOpaqueBlockHook` line 139 | `MIXIN`: `Entity.isInsideWall() method_5757`; cancellation returns false |
| 76 | `me.earth.earthhack.impl.event.events.render.ToolTipEvent`, `Post` | `gui.MixinGuiScreen.renderToolTipHook` line 101; `Post` in `forge.mixins.minecraftforge.MixinGuiUtils` line 25 and `vanilla.mixins.MixinGuiScreen` line 81 | `MIXIN`: `GuiGraphics.renderItemDecorations(...)` / `Screen.renderWithTooltip(GuiGraphics,int,int,F) method_47413` around tooltip drawing. `TooltipComponentCallback` is registration, not this event |
| 77 | `me.earth.earthhack.impl.event.events.render.UnloadChunkEvent` | `util.MixinChunkProviderClient` line 26 | `API`: `ClientChunkEvents.CHUNK_UNLOAD`; mixin fallback `ClientChunkManager.unload(ChunkPos) method_2859` |
| 78 | `me.earth.earthhack.impl.event.events.render.WorldRenderEvent` | `render.entity.MixinEntityRenderer.renderWorldHook` line 580 | `MIXIN`: `GameRenderer.renderWorld(DeltaTracker) method_3188` / `WorldRenderer.render(...)`; `WorldRenderEvents.END_MAIN` is partial only |

---

## Non-postable / helper nested types

Do not create Fabric bridge registrations for these:

- `me.earth.earthhack.impl.event.events.misc.CollisionEvent$Listener` — listener interface, not an event.
- `me.earth.earthhack.impl.event.events.render.RenderCrystalCubeEvent$Model` — payload helper, not posted.
- `RenderEntityInWorldEvent.Post` — constructed at `render.MixinRenderGlobal.java:90`, never posted.
- `ProcessRightClickItemEvent` — no construction/post found.
- `SpeedmineEvent` — no construction/post found.
- `IntegratedDisconnectEvent` and all `IntegratedPacketEvent` stages — constructed by `INetworkManager`, but no bus post found.

---

## Required exact preservation rules

- Preserve all four reversed posts:
  - `entity.MixinEntity` lines 419 and 438.
  - `entity.living.player.MixinEntityPlayerSP` line 497.
  - `pingbypass.util.MotionUpdateHelper` line 102.
- Preserve typed posts:
  - `PacketEvent` family: `post(event, packet.getClass())`.
  - `GuiScreenEvent<T>`: `post(event, screen == null ? null : screen.getClass())`.
  - `S2CCustomPacketEvent` in `ListenerCustomPayload`: typed by packet class; keep with PingBypass/custom-payload handling.
- Preserve cancellation effects already present in the archive:
  - `PlaySoundEvent`, `MoveEvent`, `ClickLeftEvent`, `ClickMiddleEvent`, `ClickRightEvent`, `GuiScreenEvent`, `CrosshairEvent`, `RenderEntityEvent.Pre`, `ModelRenderEvent.Pre`, `CrystalRenderEvent.Pre`, `WaterPushEvent`, `OnGroundEvent`, `MovementInputEvent`, `NoMotionUpdateEvent`, `NetworkUtil.receive`, `ListenerCustomPayload`.
  - `ReachEvent` must return `event.getHitBox()` when cancelled.
  - `MixinEntityPlayerSP` line 496 and `MotionUpdateHelper` line 100 must continue copying cancellation between motion events.
- Preserve PingBypass guards and posts:
  - `!PingBypass.isServer()` for `KeyboardEvent.Post`.
  - `!PingBypass.isConnected()` guards in `MixinEntityPlayerSP`.
  - `MotionUpdateHelper` posts remain in PingBypass, not vanilla mixins.
  - `C2SKeyboardPacket`, `C2SMousePacket`, `C2SPostKeyPacket`, `C2SClickBlockPacket`, `C2SDamageBlockPacket` posts remain scheduled/protocol-side.
- Preserve active/inactive states:
  - Active `RenderItemInFirstPersonEvent`: `MixinItemRenderer.captainHook`.
  - Inactive `RenderItemInFirstPersonEvent`: commented `mrsHook`.
  - Active `RenderCrystalCubeEvent`: `MixinModelEnderCrystal` redirects after line 97.
  - Inactive `RenderCrystalCubeEvent`: commented `renderHook` lines 36–94.
  - `RenderEntityInWorldEvent.Post` is not posted.

---

## Implementation checklist

1. Register exact Fabric callbacks in `me.earth.earthhack.fabric.EarthHackClient`:
   - `ClientTickEvents.START_CLIENT_TICK`, `END_CLIENT_TICK`, `END_WORLD_TICK`.
   - `ClientLifecycleEvents.CLIENT_STOPPING`.
   - `ClientPlayConnectionEvents.JOIN`, `DISCONNECT`.
   - `WorldRenderEvents.BEFORE_ENTITIES`, `AFTER_ENTITIES`.
   - `ClientEntityEvents.ENTITY_LOAD`, `ENTITY_UNLOAD`.
   - `ClientChunkEvents.CHUNK_UNLOAD`.
2. Add mixin-only bridge mixins for all `MIXIN` rows; do not translate the legacy 1.12 class names in the target mixins verbatim.
3. Verify every proposed Yarn selector against `1.21.11+build.6:v2` before compiling; some 1.8.5 horse/steer/saddle methods are not exposed as named 1.21.11 Yarn methods and may require refmap/intermediary targeting.
4. Add the new bridge mixins to `C:\Users\husey\OneDrive\Desktop\Yeni klasör\src\main\resources\earthhack.mixins.json`.
5. Do not post any event that the archive only constructs or leaves commented out.
6. Do not add new bypass behavior; this plan only restores archive event timing, stage, typing, cancellation, priority/reversed order, and active/inactive state.

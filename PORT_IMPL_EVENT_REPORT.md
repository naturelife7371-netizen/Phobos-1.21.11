# `impl/event` Port Report

## Summary

- **Ported files:** 86 / 86 Java files.
- **Source:** `3arthh4ck-1.8.5/src/main/java/me/earth/earthhack/impl/event/**` (read-only).
- **Target:** `src/main/java/me/earth/earthhack/impl/event/**`.
- **Gradle:** not run, per instruction.
- **Scope:** only `impl/event/**` was modified. The archive, `api/**`, `util/**`, `managers/**`, `core/**`, `gui/**`, `modules/**`, `fabric/**`, resources, and `build.gradle` were not modified.
- **Result:** class names, package paths, fields, method names, control flow, and listener registrations were preserved. Only Forge/MCP 1.12.2 Minecraft API identifiers were replaced with Fabric/Yarn 1.21.11 equivalents.

### Counts by package

| Package | Files |
|---|---:|
| `events/audio` | 1 |
| `events/client` | 3 |
| `events/keyboard` | 5 |
| `events/misc` | 21 |
| `events/movement` | 10 |
| `events/network` | 10 |
| `events/render` | 28 |
| `listeners` | 8 |
| **Total** | **86** |

## Port transformations applied

The port used a clean recopy followed by curated, word-boundary replacements. The earlier broad substring script was not reused.

Representative mappings:

| Archive / MCP 1.12.2 | Target / Yarn 1.21.11 |
|---|---|
| `Minecraft` | `MinecraftClient` |
| `GuiScreen` | `Screen` |
| `EntityPlayer` | `PlayerEntity` |
| `EntityPlayerSP` | `ClientPlayerEntity` |
| `ScaledResolution` | `Window` via `MinecraftClient#getWindow()` |
| `ModelBase` | `EntityModel` |
| `MovementInput` | `me.earth.earthhack.impl.util.minecraft.MovementInput` |
| `Packet` / `INetHandler` generics | `Packet<? extends PacketListener>` |
| `CPacketPlayer.Position` | `PlayerMoveC2SPacket.PositionAndOnGround` |
| `CPacketPlayer.Rotation` | `PlayerMoveC2SPacket.LookAndOnGround` |
| `CPacketPlayer.PositionRotation` | `PlayerMoveC2SPacket.Full` |
| `SPacketEntity.S15PacketEntityRelMove` | `EntityS2CPacket.MoveRelative` |
| `SPacketEntity.S16PacketEntityLook` | `EntityS2CPacket.Rotate` |
| `SPacketEntity.S17PacketEntityLookMove` | `EntityS2CPacket.RotateAndMoveRelative` |
| `Text#getString()` | used for `ConnectionEvent#getName()` |

Corrections applied during audit:

- `ModelBase` was initially converted to `Model`; corrected to `net.minecraft.client.render.entity.model.EntityModel` in `CrystalRenderEvent`, `ModelRenderEvent`, and `RenderArmorEvent`.
- Stale Javadoc links were updated to Yarn names (`tick`, `tickMovement`, `setScreen`, `getStackInHand`).
- Ducks used by the ported events were confirmed present: `IGuiNewChat` and `IChunk`.
- No remaining case-sensitive MCP identifiers such as `Minecraft#runTick`, `displayGuiScreen`, `getLowestRidingEntity`, `ScaledResolution`, or `client.model.Model` exist in the ported tree.

The expected class-declaration differences are limited to:

- `GuiScreenEvent<T extends Screen>` (archive: `GuiScreenEvent<T extends GuiScreen>`).
- `PacketEvent<T extends Packet<? extends PacketListener>>` (archive: `PacketEvent<T extends Packet<? extends INetHandler>>`).

## Follow-up: render context contract

The resolved 1.21.11 Fabric rendering API available to this project exposes `WorldRenderContext` under `net.fabricmc.fabric.api.client.rendering.v1.world`. The requested `net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext` class is not present in the cached `fabric-rendering-v1` module, so the implemented signatures use the real package. This is the only deliberate deviation from the requested import text; all requested getters are present.

The new API also does not expose `context.camera()` or `context.world()`. The event getters derive those from the supplied context/runtime objects:

- `camera()` -> `context.gameRenderer().getCamera()`.
- `world()` -> `MinecraftClient.getInstance().world`.
- Single-argument `Render3DEvent` derives `partialTicks` from `context.gameRenderer().getCamera().getLastTickProgress()`.

### `Render3DEvent`

File: `src/main/java/me/earth/earthhack/impl/event/events/render/Render3DEvent.java`

Imports:

```java
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
```

Exact final signatures:

```java
public Render3DEvent(WorldRenderContext context)
public Render3DEvent(WorldRenderContext context, float partialTicks)

public WorldRenderContext context()
public WorldRenderContext getContext()

public MatrixStack matrices()
public MatrixStack getMatrices()

public VertexConsumerProvider consumers()
public VertexConsumerProvider getConsumers()

public Camera camera()
public Camera getCamera()

public ClientWorld world()
public ClientWorld getWorld()

public float partialTicks()
public float getPartialTicks()
```

`matrices()` and `consumers()` delegate directly to `context.matrices()` and `context.consumers()`. `getPartialTicks()` is preserved from the original event.

### `Render2DEvent`

File: `src/main/java/me/earth/earthhack/impl/event/events/render/Render2DEvent.java`

Imports:

```java
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.Window;
```

Exact final signatures:

```java
public Render2DEvent(DrawContext context, TextRenderer textRenderer, Window window, float partialTicks)

public DrawContext context()
public DrawContext getContext()

public TextRenderer textRenderer()
public TextRenderer getTextRenderer()

public Window window()
public Window getWindow()

public float partialTicks()
public float getPartialTicks()

public Window getResolution()
```

`getResolution()` is unchanged and still returns `MinecraftClient.getInstance().getWindow()`.

### Required poster updates

These posting sites are outside the owned scope and must be updated by their owners:

- `impl/core/mixins/render/entity/MixinEntityRenderer.java`: replace `new Render3DEvent(partialTicks)` with `new Render3DEvent(context)` or `new Render3DEvent(context, partialTicks)`.
- `impl/core/mixins/gui/MixinGuiSubtitleOverlay.java`: replace `new Render2DEvent()` with the four-argument constructor above.

Old context-free constructors were intentionally removed; no stub or null-context path was added.

## Required Fabric / mixin event registration

No files outside `impl/event/**` were changed. The following wiring is still required for the ported events to fire at runtime.

| Area | Events that need posting | Current owner / hook needed |
|---|---|---|
| Client lifecycle | `GameLoopEvent`, `TickEvent`, `TickEvent.PostWorldTick`, `TickEvent.Post`, `ShutDownEvent`, `InitEvent`, `PostInitEvent` | `impl.core.mixins.MixinMinecraft`, `Managers`, `ModuleManager`; Fabric `ClientTickEvents` / lifecycle callbacks if replacing the mixin. `EarthHackClient` currently only registers `ClientTickEvents.END_CLIENT_TICK` for GUI/key handling. |
| Input | `KeyboardEvent`, `KeyboardEvent.Post`, `MouseEvent`, `ClickLeftEvent`, `ClickMiddleEvent`, `ClickRightEvent` | `MixinMinecraft` input injections or Fabric mouse/keyboard callbacks. |
| Network / packets | `PacketEvent`, `PacketEvent.NoEvent`, `ConnectionEvent`, `DisconnectEvent`, `WorldClientEvent`, `IntegratedPacketEvent`, `IntegratedDisconnectEvent`, all four `CPacketPlayerListener`, `CPacketPlayerPostListener`, and `SPacketEntityListener` registrations | `MixinNetworkManager`, Netty decoder/encoder mixins, connection manager; Fabric play-connection and packet hooks. Preserve all four listener registrations in each affected listener class. |
| Player / movement | `MotionUpdateEvent`, `MotionUpdateEvent.Riding`, `PreMotionUpdateEvent`, `NoMotionUpdateEvent`, `MoveEvent`, `OnGroundEvent`, `StepEvent`, `SprintEvent`, `ControlEvent`, `HorseEvent`, `LiquidJumpEvent`, `WaterPushEvent`, `BlockPushEvent`, `MovementInputEvent` | `MixinEntityPlayerSP`, `MixinEntity`, `MixinEntityLivingBase`, horse/movement mixins, `NoMotionUpdateService`. |
| Interaction / misc | `BlockDestroyEvent`, `BlockStateChangeEvent`, `ClickBlockEvent`, `DamageBlockEvent`, `PreSlotClickEvent`, `ResetBlockEvent`, `WindowClickEvent`, `RightClickItemEvent`, `ProcessRightClickItemEvent`, `EatEvent`, `AbortEatingEvent`, `AIEvent`, `DeathEvent`, `TotemPopEvent`, `SpeedmineEvent` | Player controller, world, item, and combat mixins/managers. |
| Rendering | `Render2DEvent`, `Render3DEvent`, `WorldRenderEvent`, `RenderEntitiesEvent`, `PostRenderEntitiesEvent`, `BeginRenderEvent`, `BeginRenderHandEvent`, `PreRenderHandEvent`, `PreRenderHudEvent`, `AspectRatioEvent`, `BlockRenderEvent`, `BlockLayerEvent`, `RenderCrystalCubeEvent`, `CrystalRenderEvent`, `ModelRenderEvent`, `RenderArmorEvent`, `RenderLayersEvent`, `RenderItemActivationEvent`, `RenderItemInFirstPersonEvent`, `RenderSkyEvent`, `RenderEntityEvent`, `RenderEntityInWorldEvent`, `GuiScreenEvent`, `UnloadChunkEvent` | Render mixins plus Fabric `WorldRenderEvents` / HUD `DrawContext` callbacks. `Render2DEvent` and `Render3DEvent` need the new constructors documented above. |
| GUI / chat | `ChatEvent`, `ToolTipEvent`, `CrosshairEvent`, `GuiScreenEvent` | `MixinGuiNewChat`, `MixinGuiScreen`, `MixinGuiIngame`, chat/overlay mixins. |
| Audio | `PlaySoundEvent` | `impl.core.mixins.audio.MixinSoundManager`. |

Registration gaps observed while auditing:

- `src/main/java/me/earth/earthhack/mixin/vanilla/mixins/draw/MixinDrawContext.java` exists but is not listed in `earthhack.mixins.json`.
- `src/main/java/me/earth/earthhack/mixin/forge/mixins/gui/MixinGuiConnectingThread.java` exists but is not listed in `earthhack.mixins.json`.
- Most `impl.core.mixins.*` and `mixin.vanilla.mixins.*` posting classes are listed in `earthhack.mixins.json`, but being listed is not sufficient until their injections are valid on Yarn 1.21.11.

Events not detected as posted outside `impl/event` by the automated scan (`Clear`, `Post`, `Pre`, `Receive`, etc. are nested/ambiguous names and were ignored where appropriate): `ChatEvent`, `CollisionEvent`, `ConnectionEvent`, `CPacketPlayerPostListener`, `CrystalRenderEvent`, `DisconnectEvent`, `GuiScreenEvent`, `IntegratedDisconnectEvent`, `IntegratedPacketEvent`, `ModelRenderEvent`, `NoEvent`, `PacketEvent`, `ProcessRightClickItemEvent`, `RenderArmorEvent`, `RenderEntityEvent`, `RenderEntityInWorldEvent`, `SPacketEntityListener`, `SpeedmineEvent`, `WorldClientEvent`.

## Blockers / unverified items

1. **No compile verification:** Gradle was not run, so no full compilation result is available.
2. **Out-of-scope MCP references remain:** other source roots still contain 1.12.2-style APIs and mixin targets. A repository-wide build cannot be validated from `impl/event/**` alone.
3. **Event hooks are not fully wired:** event classes and listeners are present, but Fabric callbacks / mixin injections must be completed outside the owned scope for events to fire.
4. **Render poster updates are required:** the two new render constructors must be adopted by the owning mixin agents.
5. **Requested context package corrected:** Fabric API 1.21.11 exposes `net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext`, not `net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext`. Using the requested package would not resolve against the cached dependency.

## Verification performed

- Confirmed exactly 86 `.java` files in both source and target trees, with identical relative paths.
- Regenerated archive-vs-target diff at `C:\Users\husey\AppData\Local\Temp\opencode\event-diff.txt`.
- Case-sensitive scans found no remaining old MCP type identifiers in the ported tree.
- Class declarations, field names, and method names were compared against the archive; differences are limited to documented Minecraft API replacements.
- Verified Yarn 1.21.11 mappings for packet subtypes, `GameOptions#pickItemKey`, `getRootVehicle()`, `Text#getString()`, `MatrixStack`, `VertexConsumerProvider`, `Camera`, `ClientWorld`, `DrawContext`, and `TextRenderer`.
- Verified the Fabric `WorldRenderContext` package and method names from the cached `fabric-rendering-v1` sources.

## Appendix: ported file manifest

```text
impl/event/events/audio/PlaySoundEvent.java
impl/event/events/client/InitEvent.java
impl/event/events/client/PostInitEvent.java
impl/event/events/client/ShutDownEvent.java
impl/event/events/keyboard/ClickLeftEvent.java
impl/event/events/keyboard/ClickMiddleEvent.java
impl/event/events/keyboard/ClickRightEvent.java
impl/event/events/keyboard/KeyboardEvent.java
impl/event/events/keyboard/MouseEvent.java
impl/event/events/misc/AbortEatingEvent.java
impl/event/events/misc/AIEvent.java
impl/event/events/misc/BlockDestroyEvent.java
impl/event/events/misc/BlockStateChangeEvent.java
impl/event/events/misc/ClickBlockEvent.java
impl/event/events/misc/CollisionEvent.java
impl/event/events/misc/DamageBlockEvent.java
impl/event/events/misc/DeathEvent.java
impl/event/events/misc/EatEvent.java
impl/event/events/misc/GameLoopEvent.java
impl/event/events/misc/PreSlotClickEvent.java
impl/event/events/misc/ProcessRightClickItemEvent.java
impl/event/events/misc/ReachEvent.java
impl/event/events/misc/ResetBlockEvent.java
impl/event/events/misc/RightClickItemEvent.java
impl/event/events/misc/SpeedmineEvent.java
impl/event/events/misc/TickEvent.java
impl/event/events/misc/TotemPopEvent.java
impl/event/events/misc/UpdateEntitiesEvent.java
impl/event/events/misc/UpdateEvent.java
impl/event/events/misc/WindowClickEvent.java
impl/event/events/movement/BlockPushEvent.java
impl/event/events/movement/ControlEvent.java
impl/event/events/movement/HorseEvent.java
impl/event/events/movement/LiquidJumpEvent.java
impl/event/events/movement/MoveEvent.java
impl/event/events/movement/MovementInputEvent.java
impl/event/events/movement/OnGroundEvent.java
impl/event/events/movement/SprintEvent.java
impl/event/events/movement/StepEvent.java
impl/event/events/movement/WaterPushEvent.java
impl/event/events/network/ConnectionEvent.java
impl/event/events/network/DisconnectEvent.java
impl/event/events/network/EntityChunkEvent.java
impl/event/events/network/IntegratedDisconnectEvent.java
impl/event/events/network/IntegratedPacketEvent.java
impl/event/events/network/MotionUpdateEvent.java
impl/event/events/network/NoMotionUpdateEvent.java
impl/event/events/network/PacketEvent.java
impl/event/events/network/PreMotionUpdateEvent.java
impl/event/events/network/WorldClientEvent.java
impl/event/events/render/AspectRatioEvent.java
impl/event/events/render/BeginRenderEvent.java
impl/event/events/render/BeginRenderHandEvent.java
impl/event/events/render/BlockLayerEvent.java
impl/event/events/render/BlockRenderEvent.java
impl/event/events/render/ChatEvent.java
impl/event/events/render/CrosshairEvent.java
impl/event/events/render/CrystalRenderEvent.java
impl/event/events/render/GuiScreenEvent.java
impl/event/events/render/ModelRenderEvent.java
impl/event/events/render/PostRenderEntitiesEvent.java
impl/event/events/render/PreRenderHandEvent.java
impl/event/events/render/PreRenderHudEvent.java
impl/event/events/render/Render2DEvent.java
impl/event/events/render/Render3DEvent.java
impl/event/events/render/RenderArmorEvent.java
impl/event/events/render/RenderCrystalCubeEvent.java
impl/event/events/render/RenderEntitiesEvent.java
impl/event/events/render/RenderEntityEvent.java
impl/event/events/render/RenderEntityInWorldEvent.java
impl/event/events/render/RenderItemActivationEvent.java
impl/event/events/render/RenderItemInFirstPersonEvent.java
impl/event/events/render/RenderLayersEvent.java
impl/event/events/render/RenderSkyEvent.java
impl/event/events/render/SuffocationEvent.java
impl/event/events/render/ToolTipEvent.java
impl/event/events/render/UnloadChunkEvent.java
impl/event/events/render/WorldRenderEvent.java
impl/event/listeners/CPacketPlayerListener.java
impl/event/listeners/CPacketPlayerPostListener.java
impl/event/listeners/LambdaListener.java
impl/event/listeners/ModuleListener.java
impl/event/listeners/PostSendListener.java
impl/event/listeners/ReceiveListener.java
impl/event/listeners/SendListener.java
impl/event/listeners/SPacketEntityListener.java
```

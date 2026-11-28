# Render Mixin Port Report — Fabric 1.21.11

## Final fix
- Corrected `MixinLayerArmorBase.java` import from the stale
  `net.minecraft.client.render.entity.EquipmentModel` to the 1.21.11 Yarn type
  `net.minecraft.client.render.entity.equipment.EquipmentModel`.
- `EquipmentModel.LayerType` is resolved from that same nested type; no other
  source changes were made after this fix.

## Changed render-scope files
- `src/main/java/me/earth/earthhack/impl/core/mixins/render/MixinRenderManager.java`
- `src/main/java/me/earth/earthhack/impl/core/mixins/render/entity/MixinRenderEnderCrystal.java`
- `src/main/java/me/earth/earthhack/impl/core/mixins/render/model/MixinModelEnderCrystal.java`
- `src/main/java/me/earth/earthhack/impl/core/mixins/render/entity/MixinRenderItem.java`
- `src/main/java/me/earth/earthhack/impl/core/mixins/render/MixinItemRenderer.java`
- `src/main/java/me/earth/earthhack/impl/core/mixins/render/MixinLayerArmorBase.java`
- `src/main/java/me/earth/earthhack/impl/core/mixins/render/MixinRenderGlobal.java`
- `src/main/java/me/earth/earthhack/impl/core/mixins/render/MixinProfile.java`
- `src/main/java/me/earth/earthhack/impl/core/mixins/render/entity/MixinEntityRenderer.java`

`PORT_AGENT_RENDER_MIXIN_REPORT.md` is the only non-render-scope file written.

## API substitutions
- `ItemRenderer.renderItemInFirstPerson` → `HeldItemRenderer.renderFirstPersonItem(...)`,
  with `MatrixStack` / `OrderedRenderCommandQueue` replacing fixed-function GL.
- `GlStateManager.pushMatrix` / `GL11.glScalef` / `GL11.glRotatef` →
  `MatrixStack.push()`, `MatrixStack.scale(...)` and `Quaternionf` rotation.
- `RenderItem.renderItemSide` → `HeldItemRenderer.renderItem(LivingEntity,
  ItemStack, ItemDisplayContext, MatrixStack, OrderedRenderCommandQueue, int)`.
- `LayerArmorBase` `ModelBase.render` → `EquipmentRenderer.render(...)` with
  `net.minecraft.client.render.entity.equipment.EquipmentModel`,
  `net.minecraft.client.render.entity.model.EntityModel`, `BipedEntityRenderState`
  and `MixinRenderManager.entityFor(state)`.
- `RenderManager.renderEntityStatic` → `EntityRenderManager.render(EntityRenderState,
  CameraRenderState, double, double, double, MatrixStack, OrderedRenderCommandQueue)`.
- `RenderGlobal.renderSky` → `WorldRenderer.renderSky(FrameGraphBuilder, Camera,
  GpuBufferSlice)`; sky post remains on the world-render path.
- `ItemRenderer.renderFireInFirstPerson` → `InGameOverlayRenderer.renderFireOverlay(...)`
  on the already-registered `MixinProfile` entry.
- `EntityRenderState` → source `Entity` mapping via the thread-local map exposed by
  `MixinRenderManager.entityFor(state)`.
- Chams/armor rendering uses `ModelRenderBridge` / `RenderAdapter` with
  `VertexConsumer`, `RenderLayers`, `RenderPipelines` and `OrderedRenderCommandQueue`.

## Event/timing preservation
- Active `RenderItemInFirstPersonEvent`: `MixinItemRenderer.captainHook`; PRE is
  cancelled before the item render, POST uses the original stack/transform.
  Commented `mrsHook` remains inactive.
- Active `RenderCrystalCubeEvent`: `MixinModelEnderCrystal` redirects after the
  original line 97; commented `renderHook` remains inactive.
- `RenderArmorEvent.Pre/Post`, `NoRender` slot cancellation, and armor chams wrap
  the `EquipmentRenderer.render` submission.
- `RenderEntityInWorldEvent.Pre` is posted from `WorldRenderer.pushEntityRenders`;
  `Post` is deliberately not posted (archive constructed it only).
- `RenderSkyEvent` remains the world sky post from `MixinRenderGlobal`.
- No settings, strings, module behavior, reversed/typed posts, or review state changed.

## Verification
- JDK 21 standalone javac command:
  `& "C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot\bin\javac.exe" "@$env:TEMP\opencode\javac-status.args"`
- Render-scope errors (`src/main/java/me/earth/earthhack/impl/core/mixins/render/**`): **0**
- Total standalone errors: 9, all confined to
  `impl/util/discord/DiscordPresence.java` because
  `club.minnced:java-discord-rpc:2.0.1` is absent from the standalone harness
  classpath; it is supplied by Gradle, where `compileJava` succeeded.
- UTF-8 BOM scan of all 33 render-scope `.java` files: **0** files with a BOM.
- No `GL11`, `GlStateManager`, `Tessellator`, or legacy framebuffer APIs remain in
  the rewritten target mixins.
- All changes remain uncommitted; nothing was pushed and no review state changed.

## Unavoidable semantic gaps
- First-person hand chams cannot use `ModelRenderBridge.consumers()` outside the
  world-entity pass. The current bridge supplies a valid `VertexConsumerProvider`
  only between `WorldRenderEvents.BEFORE_ENTITIES` and `AFTER_ENTITIES`; the
  hand/item pass runs later. The code therefore preserves the hook and falls back
  to the vanilla arm render when that provider is unavailable, rather than adding
  an out-of-scope bridge or legacy GL state calls.
- `RenderSkyEvent` is posted from the current `WorldRenderer.renderSky` path; the
  exact 1.8.5 `GlStateManager.rotate` ordinal no longer exists after the
  FrameGraph refactor.
- XRay opacity and NoRender entity hiding stay in their existing dedicated
  bridges; `setupTerrain` and `countEntitiesRendered` were removed in 1.21.11.

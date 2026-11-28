# Render module port report

## Scope

- **Source (read-only):** `3arthh4ck-1.8.5/src/main/java/me/earth/earthhack/impl/modules/render/**`
- **Target (owned):** `src/main/java/me/earth/earthhack/impl/modules/render/**`
- No files under `api/**`, `util/**`, `managers/**`, `client/gui/**`, `fabric/**`, or the flat `modules/**` stubs were modified.
- Gradle was not run; the archive and `.zip` were not modified.

## Result

| Check | Value |
| --- | ---: |
| Source `.java` files | 152 |
| Target `.java` files | 152 |
| Missing relative paths | 0 |
| Extra relative paths | 0 |
| Files with mechanical Yarn/token rewrites | 48 |
| Source lines (all files) | 12,034 |
| Target lines (all files) | 12,034 |

All 152 archive files exist in the target with their original relative paths, package declarations, class/method/field names, settings, and control flow. Line-for-line count is identical. Only name-level renames were applied; no module, listener, setting, or behaviour was removed or simplified.

### Applied mechanical renames

Import path rewrites included:

- `net.minecraft.client.multiplayer.WorldClient` → `net.minecraft.client.world.ClientWorld`
- `net.minecraft.client.renderer.culling.Frustum` → `net.minecraft.client.render.Frustum`
- `net.minecraft.block.state.IBlockState` → `net.minecraft.block.BlockState`
- `net.minecraft.entity.item.EntityEnderCrystal` → `net.minecraft.entity.decoration.EndCrystalEntity`
- `net.minecraft.entity.player.EntityPlayer` → `net.minecraft.entity.player.PlayerEntity`
- `net.minecraft.entity.EntityLivingBase` → `net.minecraft.entity.LivingEntity`
- `net.minecraft.init.Blocks/Items/Enchantments/MobEffects` → `net.minecraft.block.Blocks`, `net.minecraft.item.Items`, `net.minecraft.enchantment.Enchantments`, `net.minecraft.entity.effect.StatusEffects`
- `net.minecraft.nbt.NBTTagCompound/NBTTagList` → `NbtCompound/NbtList`
- `net.minecraft.potion.PotionEffect` → `net.minecraft.entity.effect.StatusEffectInstance`
- `net.minecraft.tileentity.TileEntity` → `net.minecraft.block.entity.BlockEntity`
- `net.minecraft.util.EnumFacing/EnumHand` → `net.minecraft.util.math.Direction` / `net.minecraft.util.Hand`
- `net.minecraft.util.math.AxisAlignedBB` → `net.minecraft.util.math.Box`
- `net.minecraft.util.math.RayTraceResult` → `net.minecraft.util.hit.BlockHitResult`
- `net.minecraft.world.IBlockAccess` → `net.minecraft.world.BlockView`
- `com.mojang.realmsclient.gui.ChatFormatting` → `net.minecraft.util.Formatting`
- `me.earth.earthhack.pingbypass.PingBypass` → `me.earth.earthhack.api.util.PingBypassSupport`

Token rewrites followed the same style (`AxisAlignedBB`→`Box`, `EntityPlayer`→`PlayerEntity`, `getEntityBoundingBox`→`getBoundingBox`, etc.).

## Blockers — rendering API modernization is incomplete

The majority of modules ported cleanly, but the direct rendering calls could not be converted without changing behaviour. **27 of 152 files still contain legacy rendering APIs** (553 matching lines). They are:

`skeleton/ListenerRender.java` (105), `esp/ESP.java` (61), `nametags/StackRenderer.java` (42), `weather/Weather.java` (31), `chams/ListenerModelPre.java` (25), `crystalchams/CrystalChams.java` (25), `newchunks/ListenerRender.java` (24), `tracers/ListenerRender.java` (22), `nametags/ListenerRender.java` (21), `chams/ListenerRender.java` (20), `nametags/ListenerRender2D.java` (15), `lagometer/ListenerRender.java` (15), `itemchams/ListenerRenderWorld.java` (14), `popchams/ListenerRender.java` (13), `logoutspots/ListenerRender.java` (13), `search/ListenerRender.java` (11), `chams/Chams.java` (7), `esp/ListenerModel.java` (4), `chams/ListenerModelPost.java` (4), `esp/ListenerRenderCrystal.java` (4), `lagometer/LagOMeter.java` (3), `esp/ListenerRender.java` (3), `lagometer/ListenerTick.java` (2).

### 1. No drop-in replacement for the legacy render calls

Remaining APIs include `GL11.*`, `GlStateManager.*`, `org.lwjgl.opengl.GL13`, `EXTFramebufferObject`, `EXTPackedDepthStencil`, `org.lwjgl.util.glu.Cylinder/Sphere/GLU`, `org.lwjgl.util.vector.Vector4f`, `org.lwjgl.opengl.Display`, `Tessellator`, `BufferBuilder`, `DefaultVertexFormats`, `ScaledResolution`, `FontRenderer`, `Gui.draw*`, and immediate-mode `glBegin/glVertex/glEnd`.

In Minecraft 1.21.11 (Yarn build 6):

- `RenderSystem` no longer exposes `enableBlend`, `disableBlend`, `depthMask`, `color`, `lineWidth`, `matrixMode`, `ortho`, or the old attrib stack.
- `Tessellator` no longer has `draw()`; drawing goes through `BuiltBuffer`, `RenderPipeline`, `RenderPass`, and `GpuBuffer`.
- `RenderLayer.of(...)` is package-private and no usable public static layers were found.
- `RenderPipeline` has no public draw method.
- `ScaledResolution`, `FontRenderer`, and `Gui.draw*` were replaced by `Window`/`TextRenderer`/`DrawContext` with different method signatures and different lifecycle requirements.
- GLU and the EXT framebuffer/packed-stencil extensions used by the chams modules are not available as direct equivalents.

Converting these sites one-for-one would require reimplementing the rendering logic, which would violate the "no simplification / no behaviour change" requirement.

### 2. Existing render events do not provide a 1.21.11 render context

- `impl/event/events/render/Render3DEvent.java` exposes only `getPartialTicks()`.
- `impl/event/events/render/Render2DEvent.java` exposes only `getResolution()` returning `net.minecraft.client.util.Window`.
- Neither event supplies a `MatrixStack`, `VertexConsumerProvider`, `DrawContext`, or `RenderPass`, so there is no safe context in which to issue 1.21.11 world/geometry/text draws from the ported listeners.
- `impl/core/mixins/render/entity/MixinEntityRenderer.java`, which posts these events, still uses legacy 1.8-style rendering itself (13 legacy lines across 12 render mixin files).

Event/mixin changes are outside the owned target tree and were not made.

### 3. Out-of-scope helpers are still legacy

The ported modules call helpers in `impl/util/render/**`, which is explicitly out of scope. That tree contains 53 files and 774 legacy render API lines (e.g. `RenderUtil`, `BBRender`, `ColorHelper` usage). Even fully modernized listeners would not compile or render until these helpers, and the render mixins/events described above, are migrated as a coordinated change.

### 4. Verification

Gradle execution was explicitly forbidden, so compilation and runtime rendering could not be verified. No stubs or placeholder implementations were introduced.

## Recommended next step (requires scope expansion)

1. Modernize `impl/event/events/render/**` and the render mixins to carry a `MatrixStack`/`DrawContext`/`RenderPass` (and camera matrices) into listeners.
2. Modernize `impl/util/render/**` helpers and add an owned adapter for lines/quads/text using `RenderPipelines.LINES`, `VertexFormats.POSITION_COLOR_NORMAL_LINE_WIDTH`, and `DrawContext`. Every line vertex chain must end with `.normal(0F, 1F, 0F).lineWidth(width)`.
3. Then convert the 27 files above to the adapter, preserving each module's control flow and settings, and run a compile check.

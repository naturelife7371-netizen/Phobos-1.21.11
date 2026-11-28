# Port report: `impl/util/render/**` modern render bridge

Scope: `src/main/java/me/earth/earthhack/impl/util/render/**` only.
Target: Fabric 1.21.11, Yarn `1.21.11+build.6`, Java 21.
Source: read-only `3arthh4ck-1.8.5/` archive.
No Gradle run was performed; verification used standalone `javac 21.0.12`.

## Result

- Render tree contains **55 Java sources** (54 archived helpers plus the new
  `shader/ModernShader.java` bridge).
- Full render-tree harness compile: **0 errors**. Only compiler notes remain
  (`Render2DUtil.java` deprecated API usage, `GlShader.java` `finalize()
  removal).
- No `org.lwjgl.opengl`, `GLU`, `GlStateManager`, `OpenGlHelper`, `Tessellator`,
  `VertexBuffer`, `ScaledResolution`, `ShaderGroup`, `ARBShaderObjects`,
  `IOUtils` or legacy `Framebuffer` GL calls remain in executable code. The only
  matches are explanatory comments.
- Public names, constructors and signatures were preserved for all archived
  helpers. No stubs were added to the project; verification stubs exist only in
  the temporary harness.

## Shared context bridge

`RenderAdapter` is the single owner of the currently active Fabric render
contexts:

- Thread-local `Render3DEvent` / `Render2DEvent` bindings.
- Self-registration on `Bus.EVENT_BUS` with four `EventListener`s:
  bind at priority `10000`, unbind at priority `-10000`. `SimpleBus` inserts
  higher priorities first, so every default-priority module listener sees the
  contexts bound and they are cleared after the last listener.
- World geometry is emitted through `WorldRenderContext.matrices()`,
  `.consumers()` and `RenderLayers.lines()` / `linesTranslucent()` / other Yarn
  layers. Every line endpoint writes
  `.color(color).normal(0F, 1F, 0F).lineWidth(width)`.
- GUI helpers use the bound `DrawContext` and `TextRenderer`, with a `Window`
  fallback for size queries.
- Added `drawTextureView(GpuTextureView, ...)`, which registers one
  non-owning `AbstractTexture` with the texture manager and draws it through
  `DrawContext` + `RenderPipelines.GUI_TEXTURED`. This replaced a placeholder
  in `Render2DUtil.drawFramebuffer(TextureFramebuffer, ...)` and de-duplicated
  `FramebufferWrapper`.

## Rewritten helpers

### Modernized in this pass

- `shader/ModernShader.java` (new): runtime bridge for the archived GLSL 120
  sources. It splits the legacy `.shader` file, translates fragment code to
  GLSL 330 (`gl_FragColor` -> `fragColor`, `texture2D` -> `texture`,
  `varying` -> `in`, `gl_TexCoord[0]` -> `tex_coord`), packs scalar/vector/matrix
  uniforms into a std140 `GpuBuffer`, maps `sampler2D` declarations to
  `RenderPass.bindTexture`, uses `#moj_import` for the vanilla transform /
  projection / globals UBOs, and precompiles via
  `RenderSystem.getDevice().precompilePipeline(pipeline, sourceGetter)`.
- `GlShader.java`, `Shader.java`, `FramebufferShader.java`, `ItemShader.java`,
  `RainbowGlowShader.java`, `RainbowChamsShader.java`, `shader/Shader.java`:
  kept the archived constructors and uniform setter signatures; compilation and
  uniform storage now delegate to `ModernShader`. `GlShader.createUniform()`
  returns the std140 slot, `bind()/unbind()` track the current shader, and the
  legacy `Color` setter still passes R/B/G/A in the archived order.
- `framebuffer/TextureFramebuffer.java`: backed by vanilla
  `SimpleFramebuffer`; clearing and region clears use `CommandEncoder`;
  `getTexture()`/`getFBO()` derive GL names from `GlTexture` and `GlBackend`.
- `framebuffer/Framebuffer.java`, `SimpleFramebuffer.java`,
  `DepthFramebuffer.java`: allocation delegated to vanilla
  `SimpleFramebuffer` with the depth attachment enabled where needed; the
  archived `checkSetupFramebuffer()` and texture-id getters are preserved.
- `image/EfficientTexture.java`: extends `NativeImageBackedTexture`, uploads
  pixels with `NativeImage.setColorArgb()` and exposes `GlTexture.getGlId()`.
- `image/ImageUtil.java`: image transforms/hashing unchanged; uploads now use
  `NativeImageBackedTexture`, `bindImage()` records the registered identifier
  for `DrawContext` callers, and `bufferedImageToByteBuffer()` returns the
  buffer instead of the archived unconditional `null`.
- `image/MultisampledTexture.java`: `GpuDevice.createTexture(...)` with the
  requested sample count; bind/unbind track the current `GpuTextureView`.
- `entity/StaticModelPlayer.java`: rebuilt from
  `PlayerEntityModel.getTexturedModelData(Dilation, smallArms)`, rendered with
  `MatrixStack`, `VertexConsumer` and `PlayerEntityRenderState` fields
  (`bodyYaw`, `relativeHeadYaw`, `pitch`, limb-swing values). Constructor,
  `disableArmorLayers()`, `render(float)` and all getters/setters preserved.
- `entity/StaticCubeRenderer.java`: raw GL15 VBO replaced with a `GpuBuffer`
  uploaded once and drawn in a `RenderPass`; the legacy GL mode is mapped to
  `VertexFormat.DrawMode`.
- `entity/RenderPlayerCustom.java`: removed `glPushMatrix`/attrib/bender
  calls; the `MatrixStack` from the bound render event is push/popped and the
  archived `IRenderable` is still invoked.

### Modernized earlier in this follow-up

`RenderUtil.java`, `Render2DUtil.java`, `Interpolation.java`,
`GLUProjection.java`, `VectorUtil.java`, `WorldRenderUtil.java`,
`OutlineUtil.java`, `BBRender.java`, `SplashScreenHelper.java` and
`ScreenShotRunnable.java` were already converted to `WorldRenderContext`,
`MatrixStack`, `VertexConsumerProvider`, `DrawContext`, `TextRenderer`,
`PostEffectProcessor` and JOML matrices. `OutlineUtil` now keeps the archived
pass state machine and line width without fixed-function stencil calls.

## Verification

- Harness: `%TEMP%\opencode\renderverify`, refreshed from the live render tree
  by `refresh.ps1`.
- Classpath: cached named Minecraft 1.21.11 jars plus remapped Fabric
  `fabric-rendering-v1` (`WorldRenderContext` signatures).
- Command:
  `javac @compile-full.arg` using the Eclipse Adoptium JDK 21 binary.
- Result: `compiler.err` count = **0**; output contains only deprecation notes.
- API signatures were checked with `javap` against the named jar (`GpuDevice`,
  `CommandEncoder`, `RenderPass`, `RenderPipeline.Builder`, `SimpleFramebuffer`,
  `Framebuffer`, `NativeImage`, `NativeImageBackedTexture`, `GlTexture`,
  `DrawContext`, `TextureManager`, `RenderPipelines`, `PlayerEntityModel`,
  `PlayerEntityRenderState`, `VertexFormat.DrawMode`).

## Remaining blockers outside the scoped tree

These are recorded rather than changed because the files are off-limit:

1. `impl/core/mixins/gui/MixinGuiSubtitleOverlay.java` still posts
   `new Render2DEvent()`, but the finalized event requires
   `(DrawContext, TextRenderer, Window, float)`.
2. `impl/core/mixins/render/entity/MixinEntityRenderer.java` posts the render
   events correctly, but the event bus has no current-event accessor, so the
   `RenderAdapter` self-registration relies on static initialization occurring
   before the first helper call.
3. `impl/modules/render/logoutspots/ListenerRender.java` and
   `impl/modules/render/popchams/ListenerRender.java` still wrap
   `StaticModelPlayer` with `GlStateManager`/`GL11` calls.
4. `Chams` / `ItemChams` still reference legacy GL uniform names and
   `AbstractTexture.getGlTextureId()`; `ModernShader` preserves the API but
   cannot map a raw GL texture unit from `SettingShader.updateUniforms(int)`
   to a `GpuTextureView` without changing those modules.
5. `CommandEncoder` has no stencil-clear value parameter, so
   `TextureFramebuffer.clearStencil(int)` clears the region through
   `clearColorAndDepthTextures(...)` and ignores the legacy value.
6. Archived shader resource files are still GLSL 120/130. `resources/**` is
   off-limit, so translation is performed in memory by `ModernShader`.
7. `RenderPipeline.Builder#withSnippet` is package-private in 1.21.11.
   `StaticCubeRenderer` therefore uses the fully declared vanilla
   `RenderPipelines.LINES` pipeline; it has no project call sites.

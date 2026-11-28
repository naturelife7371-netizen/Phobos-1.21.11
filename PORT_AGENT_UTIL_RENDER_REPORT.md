# Port report: render utilities and render managers

Scope: `me.earth.earthhack.impl.util.render/**` and `me.earth.earthhack.impl.managers.render/**`.
Target: Fabric / Yarn 1.21.11, Java 21. Source: 3arthh4ck 1.8.5 Forge/MCP 1.12.2 archive (read-only reference).

## Result

- All scoped javac errors were resolved: **0 scoped errors**.
- Final fresh scoped compile: `arglines=2046 loglines=12698 scoped=0`.
- Errors in other packages remain expected and were not touched.
- No UTF-8 BOM was introduced in any modified scoped source.
- Archive, build files, resources, mixin JSON and scripts were not modified.

## Modified files (39)

Managers:
- `src/main/java/me/earth/earthhack/impl/managers/render/FrameBufferManager.java`
- `src/main/java/me/earth/earthhack/impl/managers/render/HandRenderManager.java`
- `src/main/java/me/earth/earthhack/impl/managers/render/TextRenderer.java`

Render root:
- `ARBFramebufferShader.java`, `FramebufferShader.java`, `GLUProjection.java`, `GlShader.java`, `Interpolation.java`, `ItemShader.java`, `OutlineUtil.java`, `RainbowChamsShader.java`, `RainbowGlowShader.java`, `Render2DUtil.java`, `RenderAdapter.java`, `RenderUtil.java`, `ScreenShotRunnable.java`, `Shader.java`, `SplashScreenHelper.java`, `VectorUtil.java`, `WorldRenderUtil.java`

Subpackages:
- `entity/CustomModelBase.java`, `entity/CustomModelRenderer.java`, `entity/PlainQuad.java`, `entity/RenderPlayerCustom.java`, `entity/StaticCubeRenderer.java`, `entity/StaticModelPlayer.java`, `entity/layer/CosmeticLayer.java`
- `framebuffer/DepthFramebuffer.java`, `framebuffer/Framebuffer.java`, `framebuffer/SimpleFramebuffer.java`, `framebuffer/TextureFramebuffer.java`
- `image/EfficientTexture.java`, `image/GifImage.java`, `image/ImageUtil.java`, `image/MultisampledTexture.java`
- `mutables/BBRender.java`, `mutables/MutableBB.java`
- `shader/FramebufferWrapper.java`, `shader/SettingShader.java`

(All paths are relative to `src/main/java/me/earth/earthhack/impl/...` as listed above.)

## Major API adaptations

- **Framebuffers**: replaced Forge `Framebuffer.framebufferClear/deleteFramebuffer/bindFramebuffer/framebufferTexture` and `OpenGlHelper`/`TextureUtil` calls with `TextureFramebuffer` plus direct `GL11`/`GL30` calls (`glGenFramebuffers`, `glBindFramebuffer`, `glFramebufferTexture2D`, `glGenTextures`). Replaced `GLContext.getCapabilities()` with `GL.getCapabilities()`.
- **Window/display state**: replaced `Minecraft.displayWidth/displayHeight`, `ScaledResolution`, `Display.isActive/isVisible` and `Window.isActive()` with `Window.getWidth/getHeight/getScaledWidth/getScaledHeight/getScaleFactor` and GLFW focus/visible queries.
- **Text rendering**: switched from `mc.fontRenderer`/`FONT_HEIGHT`/`getStringWidth`/`listFormattedStringToWidth`/`GlStateManager` matrices to `mc.textRenderer`, `fontHeight`, `getWidth`, `TextHandler.wrapLines`, `DrawContext`, `MatrixStack` and `Matrix3x2fStack`.
- **Font renderer**: `CustomFontRenderer` calls now receive the active `DrawContext`; a cached `DrawContext` is used outside GUI events.
- **Models and entity rendering**: migrated `ModelPlayer`/`ModelBiped`/`ModelBase` and `RenderLivingBase`/`LayerRenderer` to `PlayerEntityModel`, `EntityModel`, `ModelPart`, render states (`PlayerEntityRenderState`), `MatrixStack`, `VertexConsumer` and current render-layer lookups. Legacy layer hooks were kept as standalone hooks because the Forge layer API no longer exists.
- **Meshes/VBOs**: migrated `VertexFormat`/`VertexFormatElement`/`BufferBuilder` calls to `com.mojang.blaze3d.vertex`, and removed `VertexBuffer`/`OpenGlHelper.useVbo()` in favor of raw GL15 VBOs.
- **Images/textures**: replaced removed `DynamicTexture`, `TextureManager.bindTexture` and `TextureUtil.processPixelValues` paths with `EfficientTexture.getGlTextureId()` and a local pixel-value helper.
- **Shaders**: replaced fixed-function window-size reads with `Window`/`DrawContext` access and replaced the removed `Window.isActive()` check with GLFW window attributes.
- **Splash screen**: `ForgeSplashHelper` is unavailable on Fabric, so `SplashScreenHelper` uses a reflective bridge to Forge's `ProgressManager` only when a Forge environment is detected; behavior on Fabric is unchanged (no-op).
- **Small API fixes**: `SimpleOption.getValue()`, `Entity.getEntityPos()`, `new Frustum(new Matrix4f(), new Matrix4f())`, integer coordinates for `RenderAdapter.fill/gradient`, and explicit `Quaternionf.rotateAxis` rotations.

## Verification method

- Used the regenerated BOM-free `%TEMP%\\opencode\\javac-agent.args` (original `-cp` header plus all current `src/main/java` `.java` paths, quoted).
- Ran `%TEMP%\\opencode\\compile-scope.ps1` with `javac 21.0.12` and filtered errors for the two assigned package trees.
- Verified APIs against `javap` on the cached named Minecraft jar and the Fabric API classpath, and against `API_MIGRATION.md`.

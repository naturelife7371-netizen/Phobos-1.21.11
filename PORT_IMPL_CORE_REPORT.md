# `impl/core` port report

## Scope

Source: `3arthh4ck-1.8.5/src/main/java/me/earth/earthhack/impl/core`
Target: `src/main/java/me/earth/earthhack/impl/core`

All **196** Java files from the archive were copied into the target tree, preserving package paths,
class names, method names, field names, and control flow.

## Transformations applied

1. **Bulk MCP 1.12.2 → Yarn 1.21.11 class renames** across imports, type references,
   class literals, and `@Mixin` targets, covering 208 distinct Minecraft imports and
   165 of 196 files.
2. **Mixin descriptor renames** in 45 files: slash-separated JVM descriptors such as
   `Lnet/minecraft/client/Minecraft;` were rewritten to Yarn 1.21.11 internal names.
3. **Conservative member renames** in 22 files: unambiguous method invocations and
   field accesses (e.g. `getEntityWorld()` → `getWorld()`, `.isRemote` → `.isClient`)
   were translated without touching project-defined declarations.

## Verification performed

- Target file count: 196 Java files.
- Package/class names match the archive exactly (no files renamed, removed, or added).
- No Gradle build was run, per instructions.
- Remaining suspicious 1.12-era imports are 3 (`net.minecraft.init.Bootstrap`,
  `net.minecraft.world.chunk.Chunk`, `net.minecraft.world.chunk.EmptyChunk`), all of
  which have no direct Yarn 1.21.11 equivalent.

## Blockers / remaining work

A complete faithful API conversion of 196 files across the 1.12.2 → 1.21.11 gap is
**not achievable** by pure mechanical translation. The following categories require
per-file semantic rewrites and could not be completed without violating the
"preserve control flow exactly / no stubs" constraint:

1. **Forge/LegacyModLauncher bootstrap coremod APIs are gone in Fabric 1.21.11:**
   - `Core.java` uses `MixinBootstrap`, `MixinEnvironment.Phase.PREINIT/INIT`,
     `setObfuscationContext("searge"/"notch")`, and Forge-side mixin config selection.
   - `EarthhackTransformer.java` implements `net.minecraft.launchwrapper.IClassTransformer`,
     which does not exist in Fabric. The entire ASM patch pipeline
     (`transfomer/**`, 14 files) targets 1.12 obfuscated bytecode and searge names.
2. **Removed or structurally changed Minecraft systems** referenced by mixins:
   - Legacy rendering: `GlStateManager`, `OpenGlHelper`, `RenderHelper`,
     `Tessellator` vertex formats, `ModelRenderer`, legacy `Render`/`RenderLiving`
     hierarchies, `ActiveRenderInfo`, `VisGraph`, legacy shader and framebuffer APIs.
   - Legacy GUI: `GuiScreen`, `Gui`, `ScaledResolution`, `GuiButton`, `GuiTextField`,
     legacy `TextComponent*`/`Style`/`ClickEvent`/`HoverEvent` APIs.
   - Legacy networking: `NetworkManager`, packet classes (`CPacket*`, `SPacket*`),
     `INetHandlerPlayServer`, `EnumConnectionState`, Netty handler classes.
   - Legacy data/world APIs: `DataParameter`, `EntityDataManager`, `ChunkProviderClient`,
     `MovementInputFromOptions`, old `TickEvent`/`GameLoopEvent` injection points.
3. **Mixin injection targets still encode 1.12 method names and signatures** (e.g.
   `method = "handleMaterialAcceleration"`, `method = "checkLightFor"`,
   `target = "Lnet/minecraft/entity/Entity;isPushedByWater()Z"`). ~208 `@Inject`,
   142 `@Redirect`, 149 `@Shadow`, and 141 `@Mixin` annotations were preserved
   verbatim; their targets must be remapped to the corresponding 1.21.11 Yarn
   methods, signatures, and injection points. Many of these methods no longer exist.
4. **Legacy LWJGL 2 input/OpenGL APIs** in 9 files (`org.lwjgl.input.Mouse`,
   `org.lwjgl.opengl.Display/GL`) require conversion to LWJGL 3 + Fabric key/input
   callbacks and modern `RenderSystem` calls.
5. **No direct MCP → Yarn member-name mapping exists** for the 1.12 → 1.21 bridge.
   Yarn 1.12 branch mappings use MCP names but version-specific intermediary IDs
   (`ve`, `a`, `p`), while Yarn 1.21.11 uses `class_????`/`field_????`/`method_????`.
   Therefore member-level conversion beyond common well-known names was manual and
   is necessarily incomplete.
6. **Out-of-scope dependencies remain unported:** all consumer classes outside
   `impl/core` (notably `api/**`, `event/**`, `managers/**`, `modules/**`, `gui/**`,
   `fabric/**`, `client/gui/**`, and flat module stubs) still contain many 1.12-era
   MCP names and will not compile against Yarn 1.21.11. This was left untouched by
   design.

## Result

The target tree contains all 196 archive files with a broad first-pass class/descriptor
translation, but the port is **not compile-ready**. Completing it faithfully requires
a semantic, per-mixin and per-patch rewrite of the removed/renamed Minecraft APIs
listed above, plus porting the out-of-scope consumer code that this core code depends on.

# PORT_COMPAT_AUDIT.md — archive `installer/**` + `tweaker/**` → Fabric 1.21.11

## 1. Scope and verification basis

Audited all **39** Java sources under:

- `3arthh4ck-1.8.5/src/main/java/me/earth/earthhack/installer/**` — 31 files
- `3arthh4ck-1.8.5/src/main/java/me/earth/earthhack/tweaker/**` — 8 files

Target: `src/main/java/me/earth/earthhack/`. Config: Fabric Loom 1.19.4, MC 1.21.11/Yarn build.6, Loader 0.20.1, Fabric API 0.141.6, Java 21. No Gradle tasks were run and no Java file was modified by the audit.

**Current target state:** `src/main/java/me/earth/earthhack/installer` and `.../tweaker` do not exist yet, but these target files already import from them:

| Target file | Required archive FQCN |
|---|---|
| `impl/managers/client/PluginRemapper.java` | `me.earth.earthhack.installer.service.Srg2NotchService`, `me.earth.earthhack.installer.srg2notch.Mapping`; extends the former and overrides `protected void handleEntry(JarEntry, JarOutputStream, JarFile, Mapping)` |
| `impl/util/render/mutables/MutableBB.java` | `me.earth.earthhack.installer.srg2notch.RemapFieldName` (6 usages) |
| `impl/managers/thread/lookup/LookUpManager.java` | `me.earth.earthhack.tweaker.launch.Argument`, `me.earth.earthhack.tweaker.launch.DevArguments` |
| `impl/managers/minecraft/combat/TotemDebugService.java` | same two |
| `impl/commands/JavaScriptCommand.java` | same two |

So the 11 A-classes in the remap stack and 6 A-classes in the lazy-argument stack are **hard compile requirements**, not optional cleanup.

## 2. Ownership-safe package plan

Owned by other agents (do not place anything there): `api/**`, `impl/**`, `fabric/**`, `client/gui/**`, `modules/**`, `mixin/**`.

Recommended free roots:

1. `me.earth.earthhack.installer.service`, `me.earth.earthhack.installer.srg2notch`, `me.earth.earthhack.installer.srg2notch.remappers` — keep these FQCNs exactly. They already match the existing imports, and `FieldRemapper` hard-codes the descriptor `Lme/earth/earthhack/installer/srg2notch/RemapFieldName;`; moving it silently breaks `@RemapFieldName` handling.
2. `me.earth.earthhack.tweaker.launch` / `.arguments` — keep original FQCN so the three `impl/**` files above need zero edits. A new `compat.launch` root would require coordinated import rewrites.
3. `installer/gui`, `installer/main`, `installer/version`, and most of `installer/service` — only if a separate non-compiled installer tool source set is created. Do not ship them inside the Fabric jar.

## 3. Cross-cutting blockers

- **ASM availability:** `build.gradle` declares no explicit `org.ow2.asm:asm-tree`. Add explicit ASM 9.x (`asm` + `asm-tree`) compile dependencies; do NOT use `asm-debug-all:5.2`, which cannot read Java 21 class files.
- **`AsmUtil` absent:** `ASMRemapper` calls `me.earth.earthhack.impl.core.util.AsmUtil.read/write`, which exists only in the archive and whose package is `impl/**` (owned). Provide a compat-local `ClassReader`/`ClassWriter` helper under `me.earth.earthhack.installer.srg2notch`, or ask the `impl/**` agent to port `AsmUtil`.
- **Missing resource:** `Mapping.fromResource("mappings/mappings.csv")` and target `impl/util/mcp/MappingProvider.java` need `mappings/mappings.csv`. The archive has it; target resources currently had only `fabric.mod.json` (resources agent is copying it).
- **Dev-argument registration:** defaults (`inventory`, `inventorymp`, `totems`, `dead`, `jsrn`, `jsnull`, `connection=800L`, `leijurvpos`, `splash`) are registered only inside `EarthhackTweaker.loadDevArguments()` (B-class). If that class is excluded, a Fabric-side initializer must register them, because `LookUpManager`'s static block calls `getValue()` without a null check. `DevArguments.addArgument()` throws on duplicates, so registration must be idempotent.
- **Pre-existing external gaps:** target files import `me.earth.earthhack.vanilla.Environment` and `me.earth.earthhack.impl.core.Core`, neither of which exists yet. Outside this audit but relevant to compile verification.
- **FlatLaf absent:** no `com.formdev.flatlaf` dependency; `InstallerFrame` cannot compile as-is.
- **No LaunchWrapper in Fabric:** `ITweaker`, `Launch`, `LaunchClassLoader`, `MixinTweaker`, `net.minecraft.launchwrapper.Launch` are unavailable. Fabric uses `fabric.mod.json` entrypoints (`fabric/EarthHackClient.java`, `fabric/Bootstrap.java`).

## 4. Per-class classification

Legend: **A** = API-independent, port faithfully; **B** = Forge/launcher-only, keep out of compiled jar; **C** = ambiguous/portable but launcher-scoped, exclude from Fabric jar.

### 4.1 `installer` root and gui/main/service/version

| Archive class | Verdict | Reason |
|---|---|---|
| `EarthhackInstaller` | B | Swing installer app, bootstrap classloader, legacy version JSON; no Fabric entrypoint. |
| `Installer` | C | Pure interface, but only consumers are launcher GUI/installer service; no Fabric semantic role. |
| `InstallerGlobals` | C | Atomic flags flipped only by `InstallerService.update`; launcher-only state. |
| `ErrorPanel` | B | Swing error panel; calls `System.exit(0)`. |
| `InstallerFrame` | B | Swing `JFrame`/FlatLaf, `EXIT_ON_CLOSE`; not a Minecraft `Screen`. |
| `VersionMouseAdapter` | B | Mouse adapter for launcher `JTable` of 1.12.2 versions. |
| `VersionPanel` | B | Swing install/uninstall/update buttons using `VersionUtil.hasForge`. |
| `Library` | C | DTO used only by launcher bootstrap DTOs. |
| `LibraryClassLoader` | B | Downloads jars and hijacks class loading; incompatible with Fabric Loader. |
| `LibraryFinder` | B | Hard-codes ASM 5.2/Gson 2.8.0 Maven URLs for old launcher layout. |
| `Main` | B | Standalone `main()` reflecting into installer; Fabric already has an entrypoint. |
| `MinecraftFiles` | C | OS path detection for `.minecraft`; compiles, but only launcher tooling consumes it. |
| `InstallerService` | B | Copies/remaps jar into legacy `libraries/...1.12.2`; edits version JSON. |
| `InstallerUtil` | B | Injects `--tweakClass ...EarthhackTweaker` and LaunchWrapper libs; actively wrong on Fabric. |
| `OptifineService` | C | Empty TODO stub. |
| `Srg2NotchService` | **A** | Pure `java.util.jar` + `StreamUtil` pipeline; **required** by `PluginRemapper`. Keep FQCN and `protected void handleEntry(JarEntry, JarOutputStream, JarFile, Mapping)`. |
| `VersionService` | C | Empty TODO stub. |
| `Version` | C | DTO for legacy version JSON. |
| `VersionFinder` | C | Scans `versions/` for names starting with `1.12.2`. |
| `VersionUtil` | C | LaunchWrapper-only constants; `hasLaunchWrapper`/`hasForge`. |

### 4.2 `installer/srg2notch/**` + `.../remappers/**` — port as one unit

| Archive class | Verdict | Reason |
|---|---|---|
| `ASMRemapper` | **A** | ASM-tree orchestration over five remappers. Blocker: calls absent `AsmUtil.read/write`; provide compat-local helper. |
| `Mapping` | **A** | Pure CSV parsing; **required** by `PluginRemapper` and `MappingProvider`. Needs `mappings/mappings.csv`. |
| `MappingUtil` | **A** | Pure string/ASM `Type`/`Handle` helpers; depends only on already-ported `ArrayUtil.contains`. |
| `MethodMapping` | **A** | Immutable owner/name/desc DTO. |
| `RemapFieldName` | **A** | Marker annotation; **required** by `MutableBB`; descriptor hard-coded in `FieldRemapper` — keep exact FQCN. |
| `remappers.Remapper` | **A** | `void remap(ClassNode, Mapping)` interface. |
| `remappers.ClassRemapper` | **A** | Rewrites `superName`, interfaces, signatures. |
| `remappers.FieldRemapper` | **A** | Rewrites field descriptors/signatures and shadow/remap names by string descriptor. |
| `remappers.MethodRemapper` | **A** | Rewrites method names/descriptions/signatures, try-catch types, exceptions, locals. |
| `remappers.InstructionRemapper` | **A** | Handles method/field/type/indy/ldc/frame nodes; verify against ASM 9 API. |
| `remappers.AnnotationRemapper` | **A** | Remaps `Type` values in annotations; type annotations intentionally skipped — preserve. |

### 4.3 `tweaker/**`

| Archive class | Verdict | Reason |
|---|---|---|
| `EarthhackTweaker` | B | Implements `ITweaker`, wraps `MixinTweaker`, uses `Launch.blackboard`; impossible on Fabric. Only its 9 default argument registrations are worth extracting. |
| `TweakerCore` | B | Transformer SPI cast from `impl.core.Core`; Fabric uses mixins from `fabric.mod.json`. |
| `launch.Argument<T>` | **A** | Tiny interface extending already-ported `Jsonable`; **required** in 3 target files. |
| `launch.ArgumentManager` | **A** | Pure interface (`loadArguments`, `addArgument`, `getArgument`). |
| `launch.DevArguments` | **A** | Singleton map + Gson load from `earthhack/dev.json`; **required** in 3 target files. Needs defaults registered elsewhere. |
| `launch.arguments.AbstractArgument<T>` | **A** | Holds `T value`, implements `Argument`/`Jsonable`. |
| `launch.arguments.BooleanArgument` | **A** | Gson `getAsBoolean()`. |
| `launch.arguments.LongArgument` | **A** | Gson `getAsLong()`. |

## 5. Summary

| Verdict | Count | Classes |
|---|---:|---|
| **A** | 18 | `Srg2NotchService`, `ASMRemapper`, `Mapping`, `MappingUtil`, `MethodMapping`, `RemapFieldName`, 6 remappers, `Argument`, `ArgumentManager`, `DevArguments`, `AbstractArgument`, `BooleanArgument`, `LongArgument` |
| **B** | 12 | `EarthhackInstaller`, 4 GUI classes, `LibraryClassLoader`, `LibraryFinder`, `Main`, `InstallerService`, `InstallerUtil`, `EarthhackTweaker`, `TweakerCore` |
| **C** | 9 | `Installer`, `InstallerGlobals`, `Library`, `MinecraftFiles`, `OptifineService`, `VersionService`, `Version`, `VersionFinder`, `VersionUtil` |

**Minimum safe port set:** the 18 A-classes, as two atomic groups (`installer.srg2notch(.remappers)` + `installer.service.Srg2NotchService`; and the `launch` argument stack). Keep existing FQCNs. Add `mappings/mappings.csv` to target resources, provide ASM 9 + a compat-local replacement for `AsmUtil.read/write`, and register the nine dev arguments from a Fabric-side initializer. Ship **no** B-class and no C-class in the Fabric jar.

# PORT_COMPAT_IMPL_REPORT.md — A-class port into Fabric target

## Status

Ported exactly the **18 class-A files** from `PORT_COMPAT_AUDIT.md`, plus one
compat-local helper. No B-class or C-class was ported. No source file outside
the owned target paths was modified (this report is the only other new file).
No Gradle task was run.

Scope owned and written:

- `src/main/java/me/earth/earthhack/installer/service/Srg2NotchService.java`
- `src/main/java/me/earth/earthhack/installer/srg2notch/**`
- `src/main/java/me/earth/earthhack/tweaker/launch/**`

## Ported files (18)

### `installer.service` (1)

1. `src/main/java/me/earth/earthhack/installer/service/Srg2NotchService.java`
   - FQCN and `protected void handleEntry(JarEntry, JarOutputStream, JarFile, Mapping)` preserved for `PluginRemapper`.
   - Byte-identical to archive (verified against archive source).

### `installer.srg2notch` (5)

2. `src/main/java/me/earth/earthhack/installer/srg2notch/ASMRemapper.java`
   - The only source differences from the archive are the `AsmUtilCompat` import
     and the two `AsmUtilCompat.read/write` calls described below.
3. `src/main/java/me/earth/earthhack/installer/srg2notch/Mapping.java`
4. `src/main/java/me/earth/earthhack/installer/srg2notch/MappingUtil.java`
5. `src/main/java/me/earth/earthhack/installer/srg2notch/MethodMapping.java`
6. `src/main/java/me/earth/earthhack/installer/srg2notch/RemapFieldName.java`

Items 3–6 are byte-identical to the archive.

### `installer.srg2notch.remappers` (6)

7. `src/main/java/me/earth/earthhack/installer/srg2notch/remappers/Remapper.java`
8. `src/main/java/me/earth/earthhack/installer/srg2notch/remappers/ClassRemapper.java`
9. `src/main/java/me/earth/earthhack/installer/srg2notch/remappers/FieldRemapper.java`
10. `src/main/java/me/earth/earthhack/installer/srg2notch/remappers/MethodRemapper.java`
11. `src/main/java/me/earth/earthhack/installer/srg2notch/remappers/InstructionRemapper.java`
12. `src/main/java/me/earth/earthhack/installer/srg2notch/remappers/AnnotationRemapper.java`

All six are byte-identical to the archive. `FieldRemapper` still matches the
literal descriptor `Lme/earth/earthhack/installer/srg2notch/RemapFieldName;`,
and `RemapFieldName` keeps its exact FQCN for `MutableBB`. Type annotations
remain intentionally skipped in `AnnotationRemapper`, as in the archive.

### `tweaker.launch` (3)

13. `src/main/java/me/earth/earthhack/tweaker/launch/Argument.java`
14. `src/main/java/me/earth/earthhack/tweaker/launch/ArgumentManager.java`
15. `src/main/java/me/earth/earthhack/tweaker/launch/DevArguments.java`
    - Original methods/fields/control flow unchanged; adds only the required
      `public static void registerDefaults()` (see below).

### `tweaker.launch.arguments` (3)

16. `src/main/java/me/earth/earthhack/tweaker/launch/arguments/AbstractArgument.java`
17. `src/main/java/me/earth/earthhack/tweaker/launch/arguments/BooleanArgument.java`
18. `src/main/java/me/earth/earthhack/tweaker/launch/arguments/LongArgument.java`

Items 13–14 and 16–18 are byte-identical to the archive.

## Compat helper

Added **one** extra file inside the owned package:

- `src/main/java/me/earth/earthhack/installer/srg2notch/AsmUtilCompat.java`
  - FQCN: `me.earth.earthhack.installer.srg2notch.AsmUtilCompat`
  - `public static ClassNode read(byte[] clazz, int... flags)` —
    `new ClassNode(Opcodes.ASM9)` + `new ClassReader(clazz).accept(node, toFlag(flags))`.
  - `public static byte[] write(ClassNode classNode, int... flags)` —
    `new ClassWriter(toFlag(flags))` + `classNode.accept(writer)` + `toByteArray()`.
  - Mirrors the archive `AsmUtil.read/write` semantics, including OR-ing varargs flags.
  - `org.objectweb.asm.ClassReader`, `ClassWriter`, `Opcodes`, and ASM-tree `ClassNode` are used throughout.

`ASMRemapper` is the **only** class pointed at this helper:

- archive: `me.earth.earthhack.impl.core.util.AsmUtil.read/write`
- target: `AsmUtilCompat.read/write`

Nothing was added under `impl/**`. The archive's `IllegalArgumentException`
catch around `read(...)` and the `return clazz` bad-class-version fallback are
preserved verbatim.

## `DevArguments.registerDefaults()`

`me.earth.earthhack.tweaker.launch.DevArguments` gained an idempotent
`public static void registerDefaults()` extracted from the excluded
`EarthhackTweaker.loadDevArguments()`. It contains exactly the nine archive
defaults, with original names and values:

| Name | Archive registration |
|---|---|
| `inventory` | `new BooleanArgument()` (true) |
| `inventorymp` | `new BooleanArgument()` (true) |
| `totems` | `new BooleanArgument()` (true) |
| `dead` | `new BooleanArgument(Boolean.FALSE)` |
| `jsrn` | `new BooleanArgument()` (true) |
| `jsnull` | `new BooleanArgument(Boolean.FALSE)` |
| `connection` | `new LongArgument(800L)` |
| `leijurvpos` | `new BooleanArgument(Boolean.TRUE)` |
| `splash` | `new BooleanArgument(Boolean.TRUE)` |

Idempotence is implemented with `if (dev.getArgument(name) == null)`
before each `addArgument(...)`, so repeated calls never throw the archive's
duplicate-name `IllegalStateException` and never overwrite values already
loaded from `earthhack/dev.json`.

The original `loadArguments()`, `addArgument()`, `getArgument()`, `getInstance()`,
`LOGGER`, `INSTANCE`, `PATH`, and `arguments` members are unchanged.

## Verification performed

- Read `PORT_COMPAT_AUDIT.md` first and used its A/B/C classification.
- Compared 16 unmodified A-files against the archive after normalizing line
  endings: **16/16 identical**. The two intentionally changed files are
  `ASMRemapper` (helper swap only) and `DevArguments` (new method + two imports only).
- Confirmed ASM-tree 9.9 in the Gradle cache exposes `ClassNode()` and
  `ClassNode(int)`, so the helper uses the explicit `Opcodes.ASM9` constructor.
- Confirmed target already contains `impl/util/misc/StreamUtil.java`,
  `impl/util/misc/collections/ArrayUtil.java`, `api/config/Jsonable.java`,
  `mappings/mappings.csv`, and `org.ow2.asm:asm`/`asm-tree` 9.9 in `build.gradle`.
- No Gradle invocation, no archive/zip modification, no resources/build files touched.

## Blockers / handoff items (outside owned paths)

1. **Fabric entrypoint must call the new method.** Because `EarthhackTweaker`
   is excluded, the Fabric initializer must call
   `DevArguments.registerDefaults()` before any class whose static initializer
   reads an argument — notably `LookUpManager`, which calls
   `DevArguments.getInstance().getArgument("connection").getValue()` and has
   no null check. To preserve the archive's full `loadDevArguments()` behavior,
   call `DevArguments.getInstance().loadArguments()` once after registration.
   `fabric/**` was not touched by this subagent.
2. **ASM dependencies:** already declared in `build.gradle` by the coordinator
   (`asm:9.9`, `asm-tree:9.9`). I did not edit `build.gradle`. If those lines
   are removed, the 11 remap-stack classes will not compile.
3. **Mapping resource:** `mappings/mappings.csv` is present in target resources;
   `Mapping.fromResource("mappings/mappings.csv")` depends on it staying there.
4. **Pre-existing external gaps noted by the audit** (`me.earth.earthhack.vanilla.Environment`,
   `me.earth.earthhack.impl.core.Core`) are owned elsewhere and were not touched
   or re-evaluated here.
5. **Javadoc only:** `RemapFieldName` retains the archive's
   `{@link org.spongepowered.asm.mixin.Shadow}` reference. Normal `javac`
   compilation ignores doc comments; strict Javadoc/doclint generation could
   warn or fail, but changing it would violate the faithful-port requirement.
6. **No compile verification:** per instructions, no Gradle task was run. The
   parent session should compile after all agents finish.

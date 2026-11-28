# Forge/LaunchWrapper coremod quarantine

Scope: only `src/main/java/me/earth/earthhack/impl/core/Core.java`,
`impl/core/transfomer/**`, `impl/core/mixins/init/**` and
`impl/core/mixins/headlessmc/**` were inspected. No Gradle task was run.
The archive, zip, gameplay mixins, resources, build files and all other
packages were untouched.

## Moved (byte-for-byte)

Each file was moved (not copied) from `src/main/java/...` to the parallel
path under `src/forgeonly/java/...`. SHA-256 was compared before and after
every move; all 14 matched. `src/forgeonly` is not a Gradle sourceSet, so
these sources are preserved but no longer compiled.

- `src/forgeonly/java/me/earth/earthhack/impl/core/Core.java`
- `src/forgeonly/java/me/earth/earthhack/impl/core/transfomer/EarthhackTransformer.java`
- `src/forgeonly/java/me/earth/earthhack/impl/core/transfomer/Patch.java`
- `src/forgeonly/java/me/earth/earthhack/impl/core/transfomer/PatchManager.java`
- `src/forgeonly/java/me/earth/earthhack/impl/core/transfomer/patch/AbstractPatch.java`
- `src/forgeonly/java/me/earth/earthhack/impl/core/transfomer/patch/ArgumentPatch.java`
- `src/forgeonly/java/me/earth/earthhack/impl/core/transfomer/patch/EarthhackPatcher.java`
- `src/forgeonly/java/me/earth/earthhack/impl/core/transfomer/patch/FinishingPatch.java`
- `src/forgeonly/java/me/earth/earthhack/impl/core/transfomer/patch/patches/BlockPosPatch.java`
- `src/forgeonly/java/me/earth/earthhack/impl/core/transfomer/patch/patches/EntityPatch.java`
- `src/forgeonly/java/me/earth/earthhack/impl/core/transfomer/patch/patches/EnumFacingPatch.java`
- `src/forgeonly/java/me/earth/earthhack/impl/core/transfomer/patch/patches/InventoryPlayerPatch.java`
- `src/forgeonly/java/me/earth/earthhack/impl/core/transfomer/patch/patches/PlayerControllerMPPatch.java`
- `src/forgeonly/java/me/earth/earthhack/impl/core/transfomer/patch/patches/Vec3iPatch.java`

Why these qualify:

- `EarthhackTransformer` implements `net.minecraft.launchwrapper.IClassTransformer`
  and drives the legacy ASM patch pipeline against 1.12/searge bytecode.
- `Core` implements `TweakerCore` (LaunchWrapper), returns the transformer name
  from `getTransformers()`, manually calls `MixinBootstrap.init()`, selects
  `mixins.forge.json` vs `mixins.vanilla.json`, and sets the `searge`/`notch`
  obfuscation context. It is not a Fabric entrypoint; `fabric.mod.json` only
  registers `me.earth.earthhack.fabric.EarthHackClient`.
- The remaining `transfomer/**` files exist solely to support that patch pipeline.

## Intentionally left in `src/main/java`

- `src/main/java/me/earth/earthhack/impl/core/mixins/init/MixinBootstrap.java`
  — this is a regular runtime mixin, not a Forge/LaunchWrapper coremod. It is
  registered in `earthhack.mixins.json` and redirects vanilla
  `net.minecraft.init.Bootstrap.register` so `AdvancementArgument.MANAGER`
  is the client-side manager. It is still needed by the command argument code.
  Its 1.12 target is a separate Fabric migration problem; I did not quarantine
  or alter it because it is not provably Forge-only.
- `src/main/java/me/earth/earthhack/impl/core/mixins/headlessmc/MixinCommandContext.java`
  — an optional `@Pseudo` mixin for HeadlessMC command passthrough, also
  registered in `earthhack.mixins.json`. It targets a string class name and is
  not a Forge coremod, so it was left in place for the Fabric runtime.

## `earthhack.mixins.json` entries to remove

**None.** I checked both the `mixins` and `client` arrays. The only entries
corresponding to files in my ownership are the two below, and both source
files were left in place:

- `impl.core.mixins.init.MixinBootstrap` — keep (file left in place).
- `impl.core.mixins.headlessmc.MixinCommandContext` — keep (file left in place).

No entry references `me.earth.earthhack.impl.core.Core` or
`me.earth.earthhack.impl.core.transfomer.*`, so no config edit is required
for this quarantine.

## Parent follow-up outside my ownership

`Core.java` was moved because the class itself is coremod bootstrap code, but
non-owned sources still reference its logger:

- `src/main/java/me/earth/earthhack/impl/managers/client/PluginManager.java`
  (`Core.LOGGER` at lines 67, 95, 175, 205 and in the `Core#init` Javadoc)
- `src/main/java/me/earth/earthhack/impl/managers/client/PluginRemapper.java`
  (`Core.LOGGER` at line 26)

Those files were explicitly out of scope and were not edited. The parent must
either introduce a small Fabric-compatible `Core` logger holder at the original
path or repoint those references to another logger; otherwise the compile will
still report missing `Core` symbols. `MixinBootstrap.java` also still imports
1.12 `net.minecraft.init.Bootstrap`, which has no direct Yarn 1.21.11
equivalent; that needs a separate migration/removal decision and was not part
of this Forge-only quarantine.

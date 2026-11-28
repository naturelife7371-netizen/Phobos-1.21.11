# CORE API Port Report (1.12.2 archive -> Fabric 1.21.11)

## Scope

Ported the archived `me.earth.earthhack` core layers into the Fabric 1.21.11 project:

| Area | Archive files | Ported files | Target path |
|---|---:|---:|---|
| `api/**` | 65 | 68 | `src/main/java/me/earth/earthhack/api/**` |
| `impl/managers/**` | 95 | 95 | `src/main/java/me/earth/earthhack/impl/managers/**` |
| `impl/util/**` | 212 | 213 | `src/main/java/me/earth/earthhack/impl/util/**` |

The archive at `3arthh4ck-1.8.5/` and its ZIP were only read; they were not modified.
No files under `client/gui/**`, `fabric/**`, or `modules/**` were touched.

The three extra `api` files are portability helpers required by the new platform:
`api/util/bind/Keyboard.java`, `api/util/PingBypassSupport.java`, and
`impl/util/minecraft/MovementInput.java` (counted in the util total).

## What was ported

### API (full coverage)

- Event bus (`api/event/bus/**`), observable/config, registers, commands, plugin API, caches,
  settings and all setting implementations, bind/toggle utilities, module data,
  presets and config helpers — source structure, names and control flow preserved.
- `api/module/Module.java`: archived fields/listeners/lifecycle retained
  (`enable`, `disable`, `toggle`, `load`, `onEnable`, `onDisable`, `onLoad`,
  `getBind`, `setBind`, `getCategory`, `getData`, `setData`, `setHidden`, `isHidden`, etc.).
  Added a compatibility bridge (`name()`, `description()`, `category()`, `key()`, `key(int)`,
  `settings()`) and a 3-argument constructor so the existing GUI and module shells compile
  unchanged.
- `api/setting/Setting.java`: archived observable/config behavior retained; added
  `name()`, `value()`, `value(T)` and `display()` aliases for the GUI-side surface.

### Utilities (full source coverage, partial standalone compilation)

All 212 archived util sources were copied and mechanically migrated to Yarn names.
Representative mappings:

| MCP 1.12 | Yarn 1.21.11 |
|---|---|
| `net.minecraft.client.Minecraft` | `net.minecraft.client.MinecraftClient` |
| `EnumFacing` | `Direction` |
| `IBlockState` | `BlockState` |
| `AxisAlignedBB` | `Box` |
| `EntityPlayer` / `EntityPlayerSP` | `PlayerEntity` / `ClientPlayerEntity` |
| `EntityLivingBase` | `LivingEntity` |
| `IBlockAccess` | `BlockView` |
| `TileEntity` | `BlockEntity` |
| `RayTraceResult` | `net.minecraft.util.hit.BlockHitResult` |
| `NBTTagCompound` | `NbtCompound` |
| `PotionEffect` | `StatusEffectInstance` |
| `ChatFormatting` | `Formatting` |
| `SharedMonsterAttributes` | `EntityAttributes` |
| `Blocks` / `Items` / `MobEffects` / `Enchantments` | `net.minecraft.block.Blocks`, `net.minecraft.item.Items`, `StatusEffects`, `Enchantments` |
| `EntityEnderCrystal`, `EntityDragon`, `EntityBoat`, ... | `EndCrystalEntity`, `EnderDragonEntity`, `BoatEntity`, ... |
| `getDirectionVec()` / `getEntityBoundingBox()` / `isAirBlock()` | `getVector()` / `getBoundingBox()` / `isAir()` |

Vanilla `PlayerInput` is now a record, so the mutable archived `MovementInput` was preserved
as `impl/util/minecraft/MovementInput.java` and `MovementInputFromRemotePlayer` extends it.

### Managers (full source coverage, blocked compilation)

All 95 manager sources were copied and migrated where the mapping is purely mechanical.
Notable substitutions: `PingBypass.isServer()/isConnected()` -> `PingBypassSupport`,
`me.earth.earthhack.pingbypass.input.Keyboard` -> `api/util/bind/Keyboard`.

## API substitutions

- **Gson**: `new JsonParser().parse(...)` -> `JsonParser.parseReader(...)` in `Jsonable`.
- **Keyboard**: LWJGL2 `org.lwjgl.input.Keyboard` replaced by
  `api/util/bind/Keyboard`, backed by GLFW key constants plus `InputUtil` name lookup and
  `InputUtil.isKeyPressed(window, code)`. `Bind` and `BindSetting` keep their original logic.
- **PingBypass**: unported server feature replaced by `PingBypassSupport` hooks
  (`isServer() == false`, `isConnected() == false`, name-based module check) in settings,
  presets, managers and utils. No bypass logic was added or removed.
- **Category**: archive `api/module/util/Category` (class) retained; the existing
  `api/module/Category` enum is bridged in both directions inside `Module`.
- **GUI compatibility**: `key(int)` uses `Bind.fromKey(code)` instead of the removed
  mutable `Bind#setKey`.

## Verification

No Gradle task was run. Standalone `javac` 21.0.12 was used against the loom-cached remapped
Minecraft 1.21.11 jar and cached dependency jars (Gson, Guava, LWJGL, Fabric Loader/API,
Authlib, Brigadier, JOML).

- **API**: compiles cleanly (`api/**` + `impl/managers/config/util/ConfigDeleteException.java`).
  Only a deprecation note remains for `Jsonable`'s legacy parser field.
- **Clean core subset**: 148 files (all 68 API files, 79 util files and
  `ConfigDeleteException`) compile with zero errors.
- **GUI/module shells**: compiled together with the ported API. No errors originate in the
  ported API. Three pre-existing errors remain in `fabric/EarthHackClient.java`
  (`isKeyPressed` signature / `net.minecraft.class_310` access) which is outside the owned
  directories and was not modified.

## Blockers / remaining work

The remaining util and manager sources are present and mechanically migrated, but cannot
compile standalone until the other agents' packages land. The blocking imports are:

- `me.earth.earthhack.impl.event.events.*` and `impl.event.listeners.*`
  (`PacketEvent`, `TickEvent`, `WorldClientEvent`, `MotionUpdateEvent`, `MoveEvent`,
  `ModuleListener`, `ReceiveListener`, ...).
- `me.earth.earthhack.impl.core.ducks.*` and `impl.core.mixins.*`
  (`IEntityLivingBase`, `IPlayerControllerMP`, `IBlock`, `IItemTool`, `IMinecraft`, ...).
- `me.earth.earthhack.impl.modules.*` (`Caches`, `Freecam`, `AutoCrystal`, `KillAura`,
  `EntityPlayerNoInterp`, concrete module classes used by config/managers).
- `me.earth.earthhack.pingbypass.*`, `me.earth.earthhack.forge.*`,
  `me.earth.earthhack.tweaker.launch.*`, `impl.commands.hidden.*`, `impl.gui.chat.*`.
- LWJGL2 render stack (`org.lwjgl.opengl.GL11/GL20/Display`,
  `org.lwjgl.util.vector.*`, `net.minecraft.client.renderer.GlStateManager`,
  `OpenGlHelper`, `Tessellator`, legacy `Framebuffer`, shader classes) in `impl/util/render/**`.
- Legacy network packets (`net.minecraft.network.play.client.CPacket*`,
  `net.minecraft.network.play.server.SPacket*`) used by network/packet utils and managers.

These are dependency boundaries outside the owned `api`, `impl/managers` and `impl/util`
trees, so they were deliberately left unresolved rather than replaced with stubs or stripped
logic. Once the event, mixin/duck, module and render layers are ported, the remaining files
can be finished by mapping those types and re-running the same standalone compile check.

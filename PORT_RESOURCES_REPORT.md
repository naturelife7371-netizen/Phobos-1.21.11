# Resource port report — 3arthh4ck 1.8.5 (Forge 1.12.2) → Fabric 1.21.11

Source (read only): `3arthh4ck-1.8.5/src/main/resources/**`
Destination (owned): `src/main/resources/**`

All listed files were copied byte-for-byte and verified with SHA-256. No visual
redesign was performed; the original 1.12.2 look/feel assets are preserved as-is.

`fabric.mod.json`, all `.java` files, `build.gradle`, and the archive were not
modified. Gradle was not run.

---

## 1. Copied files (41 files)

### `assets/earthhack/**` (12 files)

- `assets/earthhack/shaders/blur.json`
- `assets/earthhack/shaders/glow.fsh`
- `assets/earthhack/shaders/item.fsh`
- `assets/earthhack/shaders/passthrough.vsh`
- `assets/earthhack/textures/client/crystal.png`
- `assets/earthhack/textures/client/galaxy.jpg`
- `assets/earthhack/textures/client/lightning.png`
- `assets/earthhack/textures/gui/black.png`
- `assets/earthhack/textures/gui/gui_textures.png`
- `assets/earthhack/textures/gui/left_ear.png`
- `assets/earthhack/textures/gui/monstermode.png`
- `assets/earthhack/textures/gui/right_ear.png`

### `assets/minecraft/earthhack/**` (6 files)

- `assets/minecraft/earthhack/shaders/vertex.vert`
- `assets/minecraft/earthhack/shaders/frag/glow.frag`
- `assets/minecraft/earthhack/shaders/frag/itemglow.frag`
- `assets/minecraft/earthhack/shaders/frag/rainbow.frag`
- `assets/minecraft/earthhack/shaders/frag/rainbowchams.frag`
- `assets/minecraft/earthhack/shaders/vert/chams.vert` (empty in the archive; copied unchanged)

### `assets/minecraft/textures/` (1 file)

- `assets/minecraft/textures/rainbow.png`

### `configs/**` (2 files)

- `configs/3arthconfig.json`
- `configs/dev.json`

### `mappings/` (1 file)

- `mappings/mappings.csv`

### `shaders/**` (19 files)

- `shaders/alpha.shader`
- `shaders/armorimage.shader`
- `shaders/blur.shader`
- `shaders/cape.shader`
- `shaders/chams.shader`
- `shaders/cool.shader`
- `shaders/default.shader`
- `shaders/framebufferimage.shader`
- `shaders/image.shader`
- `shaders/item.shader`
- `shaders/model.shader`
- `shaders/modelrender.shader`
- `shaders/modelrenderboneless.shader`
- `shaders/newimage.shader`
- `shaders/outlineglow.shader`
- `shaders/stars.shader`
- `shaders/stencil.shader`
- `shaders/testing.shader`
- `shaders/water.shader`

Not copied (intentionally, outside the requested set / Forge metadata):
`mcmod.info`, `pack.mcmeta`, and the three original `mixins.*.json` files
(replaced by the single config below).

Note: the `.shader` / `.fsh` / `.vsh` / `.frag` / `.vert` files are legacy
1.12.2 GLSL/OpenGL sources. They are preserved verbatim as requested; adapting
their shader pipeline to Fabric 1.21.11 rendering is a Java/runtime task and is
out of scope for this resource-only port.

---

## 2. Generated mixin config

File: `src/main/resources/earthhack.mixins.json` (new file)

Translation decisions:

- The three archive configs are merged into one Fabric config. The `package`
  is widened to `me.earth.earthhack`, and each entry is qualified with its
  original sub-package (`impl.core.mixins.*`, `vanilla.mixins.*`). This keeps
  all 140 non-Forge mixin classes distinct and preserves their original names
  so the config binds to the archive-derived Java sources being ported.
- `mixins` = 131 entries from `mixins.earth.json` + 9 entries from
  `mixins.vanilla.json` (140 total). Order is preserved.
- `client` = the 9 environment-specific entries from `mixins.earth.json`
  (Fabric's client array).
- Priorities and injection settings are unchanged: `priority` and
  `mixinPriority` = `2147483645`, `injectors.maxShiftBy` = `10`.
- `required: true` and `minVersion: "0.7.11"` are preserved; `refmap` keeps the
  original `mixins.earth.refmap.json` name (Loom will generate that refmap from
  this config's `refmap` key).
- `compatibilityLevel` was updated from `JAVA_8` to `JAVA_21` to match the
  project's Java 21 / Minecraft 1.21.11 target.
- Forge-specific `mixins.forge.json` entries were not carried over (see §3).
- `fabric.mod.json` still needs to register `"mixins": ["earthhack.mixins.json"]`;
  that file was deliberately left untouched.

```json
{
  "required": true,
  "minVersion": "0.7.11",
  "package": "me.earth.earthhack",
  "refmap": "mixins.earth.refmap.json",
  "priority": 2147483645,
  "mixinPriority": 2147483645,
  "compatibilityLevel": "JAVA_21",
  "mixins": [
    "impl.core.mixins.MixinMain",
    "impl.core.mixins.MixinMinecraft",
    "impl.core.mixins.MixinWorld",
    "impl.core.mixins.MixinWorldClient",
    "impl.core.mixins.audio.ISoundHandler",
    "impl.core.mixins.audio.MixinSoundManager",
    "impl.core.mixins.block.ITileEntity",
    "impl.core.mixins.block.MixinAvoid",
    "impl.core.mixins.block.MixinBlock",
    "impl.core.mixins.block.MixinBlockFluidRenderer",
    "impl.core.mixins.block.MixinBlockLiquid",
    "impl.core.mixins.block.MixinBlockModelRenderer",
    "impl.core.mixins.block.MixinBlockSoulSand",
    "impl.core.mixins.block.MixinTileEntityEndGateway",
    "impl.core.mixins.block.MixinTileEntityShulkerBox",
    "impl.core.mixins.entity.IEntityArrow",
    "impl.core.mixins.entity.MixinEntity",
    "impl.core.mixins.entity.MixinEntityBoat",
    "impl.core.mixins.entity.MixinEntityEnderCrystal",
    "impl.core.mixins.entity.MixinEntityTracker",
    "impl.core.mixins.entity.living.IEntityFireworkRocket",
    "impl.core.mixins.entity.living.IEntityWolf",
    "impl.core.mixins.entity.living.MixinAbstractHorse",
    "impl.core.mixins.entity.living.MixinEntityLivingBase",
    "impl.core.mixins.entity.living.MixinEntityLlama",
    "impl.core.mixins.entity.living.MixinEntityPig",
    "impl.core.mixins.entity.living.player.IEntityPlayer",
    "impl.core.mixins.entity.living.player.MixinAbstractClientPlayer",
    "impl.core.mixins.entity.living.player.MixinEntityOtherPlayerMP",
    "impl.core.mixins.entity.living.player.MixinEntityPlayer",
    "impl.core.mixins.entity.living.player.MixinEntityPlayerSP",
    "impl.core.mixins.entity.living.player.MixinInventoryPlayer",
    "impl.core.mixins.entity.living.player.MixinPlayerControllerMP",
    "impl.core.mixins.gui.IGuiContainer",
    "impl.core.mixins.gui.IGuiShulkerBox",
    "impl.core.mixins.gui.MixinChatLine",
    "impl.core.mixins.gui.MixinGuiBossOverlay",
    "impl.core.mixins.gui.MixinGuiChat",
    "impl.core.mixins.gui.MixinGuiIngame",
    "impl.core.mixins.gui.MixinGuiInventory",
    "impl.core.mixins.gui.MixinGuiMainMenu",
    "impl.core.mixins.gui.MixinGuiMultiPlayer",
    "impl.core.mixins.gui.MixinGuiNewChat",
    "impl.core.mixins.gui.MixinGuiPlayerTabOverlay",
    "impl.core.mixins.gui.MixinGuiScreen",
    "impl.core.mixins.gui.MixinGuiSubtitleOverlay",
    "impl.core.mixins.gui.MixinGuiToast",
    "impl.core.mixins.gui.util.IGuiDisconnected",
    "impl.core.mixins.gui.util.MixinContainer",
    "impl.core.mixins.headlessmc.MixinCommandContext",
    "impl.core.mixins.init.MixinBootstrap",
    "impl.core.mixins.item.IITemFood",
    "impl.core.mixins.item.IItemTool",
    "impl.core.mixins.item.MixinItemBlock",
    "impl.core.mixins.item.MixinItemEnderCrystal",
    "impl.core.mixins.item.MixinItemExpBottle",
    "impl.core.mixins.item.MixinItemFood",
    "impl.core.mixins.network.IEnumConnectionState",
    "impl.core.mixins.network.MixinEnumConnectionState",
    "impl.core.mixins.network.MixinNetHandlerPlayClient",
    "impl.core.mixins.network.MixinNettyCompressionDecoder",
    "impl.core.mixins.network.MixinNettyPacketDecoder",
    "impl.core.mixins.network.MixinNettyPacketEncoder",
    "impl.core.mixins.network.MixinNetworkManager",
    "impl.core.mixins.network.client.ICPacketClientSettings",
    "impl.core.mixins.network.client.ICPacketCloseWindow",
    "impl.core.mixins.network.client.ICPacketCustomPayload",
    "impl.core.mixins.network.client.ICPacketLoginStart",
    "impl.core.mixins.network.client.ICPacketPlayer",
    "impl.core.mixins.network.client.ICPacketPlayerTryUseItemOnBlock",
    "impl.core.mixins.network.client.ICPacketVehicleMove",
    "impl.core.mixins.network.client.MixinC00Handshake",
    "impl.core.mixins.network.client.MixinCPacketCustomPayload",
    "impl.core.mixins.network.client.MixinCPacketPlayerDigging",
    "impl.core.mixins.network.client.MixinCPacketUseEntity",
    "impl.core.mixins.network.server.ISPacketEntity",
    "impl.core.mixins.network.server.ISPacketEntityHeadLook",
    "impl.core.mixins.network.server.ISPacketEntityStatus",
    "impl.core.mixins.network.server.ISPacketEntityVelocity",
    "impl.core.mixins.network.server.ISPacketExplosion",
    "impl.core.mixins.network.server.ISPacketMultiBlockChange",
    "impl.core.mixins.network.server.ISPacketPlayerPosLook",
    "impl.core.mixins.network.server.ISPacketSetSlot",
    "impl.core.mixins.network.server.MixinSPacketChunkData",
    "impl.core.mixins.network.server.MixinSPacketEntityTeleport",
    "impl.core.mixins.network.server.MixinSPacketResourcePack",
    "impl.core.mixins.network.server.MixinSPacketSpawnMob",
    "impl.core.mixins.network.server.MixinSPacketSpawnObject",
    "impl.core.mixins.network.server.MixinSPacketSpawnPlayer",
    "impl.core.mixins.render.MixinActiveRenderInfo",
    "impl.core.mixins.render.MixinBlockModelRenderer",
    "impl.core.mixins.render.MixinBlockRendererDispatcher",
    "impl.core.mixins.render.MixinBufferBuilder",
    "impl.core.mixins.render.MixinFontRenderer",
    "impl.core.mixins.render.MixinItemRenderer",
    "impl.core.mixins.render.MixinLayerArmorBase",
    "impl.core.mixins.render.MixinRender",
    "impl.core.mixins.render.MixinRenderGlobal",
    "impl.core.mixins.render.MixinRenderLivingBase",
    "impl.core.mixins.render.MixinRenderManager",
    "impl.core.mixins.render.MixinShaderGroup",
    "impl.core.mixins.render.MixinThreadDownloadImageData",
    "impl.core.mixins.render.chunk.MixinRenderChunk",
    "impl.core.mixins.render.chunk.MixinVisGraph",
    "impl.core.mixins.render.entity.IEntityRenderer",
    "impl.core.mixins.render.entity.IRenderPlayer",
    "impl.core.mixins.render.entity.MixinEntityRenderer",
    "impl.core.mixins.render.entity.MixinRenderDragon",
    "impl.core.mixins.render.entity.MixinRenderEnderCrystal",
    "impl.core.mixins.render.entity.MixinRenderGuardian",
    "impl.core.mixins.render.entity.MixinRenderItem",
    "impl.core.mixins.render.entity.MixinRenderLiving",
    "impl.core.mixins.render.entity.MixinRenderLivingBase",
    "impl.core.mixins.render.entity.MixinRenderMinecart",
    "impl.core.mixins.render.entity.MixinRenderPlayer",
    "impl.core.mixins.resources.MixinSimpleReloadableResourceManager",
    "impl.core.mixins.settings.MixinKeyBinding",
    "impl.core.mixins.util.ITimer",
    "impl.core.mixins.util.MixinChunkProviderClient",
    "impl.core.mixins.util.MixinClickEvent",
    "impl.core.mixins.util.MixinHoverEvent",
    "impl.core.mixins.util.MixinKeyBinding",
    "impl.core.mixins.util.MixinMovementInputFromOptions",
    "impl.core.mixins.util.MixinOptions",
    "impl.core.mixins.util.MixinScreenShotHelper",
    "impl.core.mixins.util.MixinStyle",
    "impl.core.mixins.util.MixinTabCompleter",
    "impl.core.mixins.util.MixinTextComponentBase",
    "impl.core.mixins.util.MixinTextFormatting",
    "impl.core.mixins.world.MixinChunk",
    "impl.core.mixins.world.MixinEmptyChunk",
    "vanilla.mixins.MixinActiveRenderInfo",
    "vanilla.mixins.MixinGuiScreen",
    "vanilla.mixins.MixinItemBlock",
    "vanilla.mixins.MixinItemStack",
    "vanilla.mixins.MixinPlayerControllerMP",
    "vanilla.mixins.MixinRenderChunk",
    "vanilla.mixins.MixinRenderGlobal",
    "vanilla.mixins.MixinWorld",
    "vanilla.mixins.MixinMinecraft"
  ],
  "client": [
    "impl.core.mixins.gui.MixinGuiConnecting",
    "impl.core.mixins.gui.MixinGuiIngameMenu",
    "impl.core.mixins.render.MixinFramebuffer",
    "impl.core.mixins.render.MixinProfile",
    "impl.core.mixins.render.MixinTextureManager",
    "impl.core.mixins.render.MixinTileEntityRendererDispatcher",
    "impl.core.mixins.render.entity.IRenderEnderCrystal",
    "impl.core.mixins.render.model.MixinModelEnderCrystal",
    "impl.core.mixins.util.IChunkProviderClient"
  ],
  "injectors": {
    "maxShiftBy": 10
  }
}
```

---

## 3. Dropped entries (all 13 entries from `mixins.forge.json`)

Every entry in `mixins.forge.json` lives in `me.earth.earthhack.forge.mixins`,
depends on Forge-only classes or Forge-only injection points, and therefore
cannot exist in Fabric. None was silently renamed; each is listed here. Where
an equivalent vanilla-target mixin already exists in the config, it is named
so the injection intent is not lost.

| Dropped entry (package `me.earth.earthhack.forge.mixins`) | Why it cannot exist in Fabric | Retained equivalent / replacement |
|---|---|---|
| `minecraftforge.MixinFMLClientHandler` | Mixes into `net.minecraftforge.fml.client.FMLClientHandler` | Entrypoint replaces this (`fabric.mod.json` client entrypoint / mod init) |
| `minecraftforge.MixinForgeHooks` | Mixes into `net.minecraftforge.common.ForgeHooks` and `InventoryPlayer.currentItem` | `impl.core.mixins.entity.living.player.MixinInventoryPlayer` |
| `minecraftforge.MixinGameData` | Mixes into `net.minecraftforge.registries.GameData` | No Fabric equivalent needed (registries are built by Minecraft) |
| `minecraftforge.MixinGuiUtils` | Mixes into FML `GuiUtils` and Forge's `EventBus` | `impl.core.mixins.gui.MixinGuiScreen`, `vanilla.mixins.MixinGuiScreen` (tooltip intent) |
| `MixinWorld` | Injects into Forge-modified `World.setBlockState` with Forge `BlockSnapshot` local capture | `impl.core.mixins.MixinWorld`, `vanilla.mixins.MixinWorld` |
| `block.MixinBlock` | Forge `BlockRenderLayer` hook (`canRenderInLayer`) does not exist in Yarn; `RenderLayer` API replaced it | `impl.core.mixins.block.MixinBlock`, `vanilla.mixins.MixinRenderChunk` |
| `entity.MixinPlayerControllerMP` | Forge-specific `onPlayerDestroyBlock` hook into `Block.removedByPlayer` | `impl.core.mixins.entity.living.player.MixinPlayerControllerMP`, `vanilla.mixins.MixinPlayerControllerMP` |
| `gui.MixinGuiConnectingThread` | Targets inner class `net.minecraft.client.multiplayer.GuiConnecting$1` (removed/renamed) and Forge-era disconnect text handling | `impl.core.mixins.gui.MixinGuiConnecting` (plus Fabric connection lifecycle events in Java) |
| `item.MixinItemBlock` | Forge-era `ItemBlock.placeBlockAt(..., IBlockState, ...)` signature is gone | `impl.core.mixins.item.MixinItemBlock`, `vanilla.mixins.MixinItemBlock` |
| `item.MixinItemStack` | Forge-era NBT/meta damage fields (`itemDamage`, `NBTTagCompound`) replaced by components | `vanilla.mixins.MixinItemStack` |
| `network.MixinNethandlerPlayClient` | Redirects Forge `NetworkDispatcher` / `FMLNetworkHandler` handshake | `impl.core.mixins.network.MixinNetHandlerPlayClient` |
| `render.MixinActiveRenderInfo` | Uses `MinecraftForgeClient.getRenderPass()`; `ActiveRenderInfo.updateRenderInfo` removed | `impl.core.mixins.render.MixinActiveRenderInfo`, `vanilla.mixins.MixinActiveRenderInfo` |
| `render.MixinRenderGlobal` | Calls `MinecraftForgeClient.getRenderPass()` for multi-pass rendering | `impl.core.mixins.render.MixinRenderGlobal`, `vanilla.mixins.MixinRenderGlobal` |

---

## 4. Yarn / Fabric target-name notes (for the Java mixin port)

The config deliberately keeps the archive's mixin class names, because those
are the class names of the Java sources being ported. The table below records
the **target** classes each family should retarget to under Yarn
`1.21.11+build.6` (verified names from `API_MIGRATION.md` plus well-known Yarn
names). No target names were hard-coded into the JSON — Mixin reads them from
the Java `@Mixin` annotations.

| Legacy target (1.12.2) | Yarn / Fabric 1.21.11 target |
|---|---|
| `Minecraft` | `net.minecraft.client.MinecraftClient` |
| `WorldClient` | `net.minecraft.client.world.ClientWorld` |
| `World` | `net.minecraft.world.World` |
| `Chunk` / `EmptyChunk` | `net.minecraft.world.chunk.WorldChunk` / `EmptyChunk` |
| `EntityLivingBase` | `net.minecraft.entity.LivingEntity` |
| `EntityPlayer` | `net.minecraft.entity.player.PlayerEntity` |
| `EntityPlayerSP` | `net.minecraft.client.network.ClientPlayerEntity` |
| `EntityOtherPlayerMP` | `net.minecraft.client.network.OtherClientPlayerEntity` |
| `AbstractClientPlayer` | `net.minecraft.client.network.AbstractClientPlayerEntity` |
| `InventoryPlayer` | `net.minecraft.entity.player.PlayerInventory` |
| `PlayerControllerMP` | `net.minecraft.client.network.ClientPlayerInteractionManager` |
| `EntityEnderCrystal` | `net.minecraft.entity.decoration.EndCrystalEntity` |
| `EntityBoat` | `net.minecraft.entity.vehicle.BoatEntity` |
| `EntityArrow` | `net.minecraft.entity.projectile.ArrowEntity` |
| `GuiScreen` | `net.minecraft.client.gui.screen.Screen` |
| `GuiIngame` | `net.minecraft.client.gui.hud.InGameHud` |
| `GuiNewChat` | `net.minecraft.client.gui.hud.ChatHud` |
| `GuiPlayerTabOverlay` | `net.minecraft.client.gui.hud.PlayerListHud` |
| `GuiMainMenu` | `net.minecraft.client.gui.screen.TitleScreen` |
| `GuiMultiPlayer` | `net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen` |
| `GuiConnecting` | `net.minecraft.client.gui.screen.multiplayer.ConnectScreen` |
| `FontRenderer` | `net.minecraft.client.font.TextRenderer` |
| `RenderManager` | `net.minecraft.client.render.entity.EntityRenderDispatcher` |
| `RenderGlobal` | `net.minecraft.client.render.WorldRenderer` |
| `ActiveRenderInfo` | replaced by `net.minecraft.client.render.Camera` via `GameRenderer.getCamera()` |
| `ItemBlock` | `net.minecraft.item.BlockItem` |
| `TileEntityShulkerBox` | `net.minecraft.block.entity.ShulkerBoxBlockEntity` |
| `TileEntityEndGateway` | `net.minecraft.block.entity.EndGatewayBlockEntity` |
| `BlockLiquid` | `net.minecraft.block.FluidBlock` |
| `KeyBinding` / `GameSettings` | `net.minecraft.client.option.KeyBinding` / `GameOptions` |
| `TextFormatting` | `net.minecraft.util.Formatting` |
| `ClickEvent` / `HoverEvent` / `Style` | `net.minecraft.text.ClickEvent` / `HoverEvent` / `Style` |
| `CPacketPlayer` | `net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket` (nested variants) |
| `CPacketPlayerDigging` | `net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket` |
| `CPacketPlayerTryUseItemOnBlock` | `net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket` |
| `CPacketUseEntity` | `net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket` |
| `SPacketPlayerPosLook` | `net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket` |
| `SPacketEntityVelocity` | `net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket` |

Verifications performed: JSON parses; `mixins` = 140, `client` = 9; priority
fields, `maxShiftBy`, and all copied file hashes match the archive.

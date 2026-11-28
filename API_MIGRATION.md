# API_MIGRATION.md — 3arthh4ck 1.8.5 (Forge 1.12.2) → Fabric/Yarn 1.21.11

## 0. Verification basis

All signatures below were checked with JDK 21 `javap` against the cached named jars, plus Fabric API sources in the remapped cache:

- `C:\Users\husey\.gradle\caches\fabric-loom\minecraftMaven\net\minecraft\minecraft-clientonly\1.21.11-net.fabricmc.yarn.1_21_11.1.21.11+build.6-v2\minecraft-clientonly-1.21.11-net.fabricmc.yarn.1_21_11.1.21.11+build.6-v2.jar`
- `C:\Users\husey\.gradle\caches\fabric-loom\minecraftMaven\net\minecraft\minecraft-common\1.21.11-net.fabricmc.yarn.1_21_11.1.21.11+build.6-v2\minecraft-common-1.21.11-net.fabricmc.yarn.1_21_11.1.21.11+build.6-v2.jar`
- `C:\Users\husey\OneDrive\Desktop\Yeni klasör\build\loom-cache\remapped_working\*sources.jar` (Fabric API `0.141.6+1.21.11`)
- `C:\Users\husey\.gradle\caches\modules-2\files-2.1\com.mojang\authlib\7.0.61\...\authlib-7.0.61.jar`

Target config: MC `1.21.11`, Yarn `1.21.11+build.6`, Java 21, Loader `0.20.1`, Fabric API `0.141.6+1.21.11`.

## 1. Current tree state

| Area | Absolute path | State |
|---|---|---|
| Archive modules (~1020 Java files) | `3arthh4ck-1.8.5/src/main/java/me/earth/earthhack/impl/modules` | Forge 1.12.2 source of truth |
| Archive utilities | `3arthh4ck-1.8.5/src/main/java/me/earth/earthhack/impl/util` | Port these first |
| Target module shells (115) | `src/main/java/me/earth/earthhack/modules` | Empty shells; logic not ported yet |
| Target utilities (213 files) | `src/main/java/me/earth/earthhack/impl/util` | Mixed — some already 1.21.11, some still 1.12.2 |
| Module API | `src/main/java/me/earth/earthhack/api/module/Module.java` | Ported bridge: `name()`, `description()`, `category()`, `key()`, `key(int)`, `settings()`, `toggle()`, `enable()`, `disable()`; `onEnable/onDisable/onLoad` |
| Custom event bus | `src/main/java/me/earth/earthhack/api/event/bus/EventListener.java`, `.../api/event/bus/instance/Bus.java` | Restored (`EventListener<T>(Class<T>)`, `Bus.EVENT_BUS`) |
| Client entrypoint | `src/main/java/me/earth/earthhack/fabric/EarthHackClient.java` | `ClientTickEvents.END_CLIENT_TICK` + `InputUtil.isKeyPressed(window, key)` |
| GUI | `src/main/java/me/earth/earthhack/client/gui/ClickGuiScreen.java` | `DrawContext` rendering; no-op `applyBlur(DrawContext)` |
| Bootstrap | `src/main/java/me/earth/earthhack/fabric/Bootstrap.java` | Registers all shells including PingBypass/Server shells |

Concrete evidence that utility porting is incomplete in the early skeleton:

- `impl/util/minecraft/InventoryUtil.java` still imports `net.minecraft.client.Minecraft`, `net.minecraft.client.gui.inventory.GuiContainer`, `InventoryPlayer`, and uses `player.inventory.currentItem`.
- `impl/util/math/position/PositionUtil.java` still uses `entity.posX`, `entity.posY`, `entity.posZ`.
- `impl/util/minecraft/entity/EntityUtil.java` still uses `entity.isDead` / `IEntity` mixin duck.
- `impl/util/math/rotation/RotationUtil.java`, `impl/util/math/raytrace/RayTracer.java`, `impl/util/minecraft/DamageUtil.java`, `impl/util/network/PacketUtil.java`, and most `impl/util/render/*.java` still contain legacy API usage.
- Clean examples already ported: `impl/util/math/MathUtil.java`, `impl/util/math/StopWatch.java`.

## 2. Mapping tables

### 2.1 Entity (`net.minecraft.entity.*`)

| Forge 1.12.2 | Yarn 1.21.11 | Verified notes / replacement calls |
|---|---|---|
| `net.minecraft.entity.Entity` | `net.minecraft.entity.Entity` | Package unchanged |
| `entity.isDead` | `entity.isRemoved()` / `entity.getHealth() <= 0` | No public mutable `isDead` field |
| `entity.posX / posY / posZ` | `entity.getX() / getY() / getZ()`, `entity.getPos()` | Positions immutable in 1.21.11 |
| `entity.setPosition(x,y,z)` | `entity.setPos(x,y,z)` | |
| `entity.rotationYaw / rotationPitch` | `entity.getYaw() / getPitch()`, `setYaw(float) / setPitch(float)` | |
| `entity.motionX/Y/Z` | `getVelocity()`, `setVelocity(Vec3d)`, `setVelocity(double,double,double)`, `addVelocity(Vec3d)` | |
| `entity.moveEntity` / `moveForward` | `entity.move(MovementType, Vec3d)` | |
| `entity.getEntityBoundingBox()` | `entity.getBoundingBox()` | Returns `net.minecraft.util.math.Box` |
| `entity.getEyeLocation()` | `entity.getEyePos()` | Returns `Vec3d` |
| `entity.getUniqueID()` | `entity.getUuid()` | |
| `entity.getEntityWorld()` | `entity.getWorld()` | |
| `entity.getDistanceToEntity` | `squaredDistanceTo(Entity)` / `distanceTo(Entity)` | |
| `entity.rayTrace(distance, partialTicks)` | `entity.raycast(double, float, boolean)` | |
| `entity.getLookVec()` | `entity.getRotationVec(float)` / `getRotationVector()` | |
| `EntityLivingBase` | `net.minecraft.entity.LivingEntity` | `getHealth()`, `getAbsorptionAmount()` |
| `EntityPlayer` | `net.minecraft.entity.player.PlayerEntity` | |
| `EntityPlayerSP` | `net.minecraft.client.network.ClientPlayerEntity` | **Not** `net.minecraft.client.entity.player.*` |
| `EntityEnderCrystal` | `net.minecraft.entity.decoration.EndCrystalEntity` | |
| `EntityXPOrb` | `net.minecraft.entity.ExperienceOrbEntity` | |
| `EntityItem` | `net.minecraft.entity.ItemEntity` | |
| `EntityArrow` | `net.minecraft.entity.projectile.ArrowEntity` | |
| `EntityEnderPearl` | `net.minecraft.entity.projectile.thrown.EnderPearlEntity` | |
| `EntityBoat` / `EntityMinecart` | `net.minecraft.entity.vehicle.BoatEntity` / `MinecartEntity` | |
| `world.getEntitiesWithinAABB(Class, AxisAlignedBB, predicate)` | `world.getEntitiesByClass(Class<T>, Box, Predicate<T>)` / `getOtherEntities(Entity, Box, Predicate)` | `EntityView` also has `getPlayers()`, `getNonSpectatingEntities(...)` |

### 2.2 `entity.player.*` / inventory

| Forge 1.12.2 | Yarn 1.21.11 |
|---|---|
| `InventoryPlayer` | `net.minecraft.entity.player.PlayerInventory` |
| `player.inventory.currentItem` | `player.getInventory().getSelectedSlot()` / `setSelectedSlot(int)` |
| `player.inventory.getStackInSlot(i)` | `getStack(int)` |
| `player.inventory.setInventorySlotContents(i,s)` | `setStack(int, ItemStack)` |
| `player.inventory.mainInventory` | `getMainStacks()` |
| `player.inventory.getFirstEmptyStack()` | `getEmptySlot()` |
| `player.inventory.findSlotMatchingItem(stack)` | `getSlotWithStack(ItemStack)` |
| `player.inventory.swapInventory(i)` | `swapSlotWithHotbar(int)` |
| `player.getHeldItem(EnumHand.MAIN_HAND)` | `player.getMainHandStack()` / `getStackInHand(Hand.MAIN_HAND)` |
| `player.getHeldItemOffhand()` | `player.getOffHandStack()` / `getStackInHand(Hand.OFF_HAND)` |
| `player.getGameProfile()` | `player.getGameProfile()` → **use `profile.name()` and `profile.id()`** (authlib 7.x) |
| `player.capabilities.isCreativeMode` | `player.getAbilities().creativeMode` / `player.isInCreativeMode()` |
| `player.sendMessage(Text)` | `player.sendMessage(Text, boolean)` |
| `player.swingArm(hand)` | `player.swingHand(Hand)` |
| `player.isSneaking()` / `isSprinting()` | unchanged names on `Entity` |
| `player.connection` (client) | `clientPlayer.networkHandler` |

### 2.3 Items, blocks, `util.math.*`, world/hit

| Forge 1.12.2 | Yarn 1.21.11 |
|---|---|
| `net.minecraft.item.ItemStack` | `net.minecraft.item.ItemStack` — `getItem()`, `isOf(Item)`, `getCount()`, `setCount(int)`, `isEmpty()`, `copyWithCount(int)`; **NBT replaced by components** (`getComponents()`, `set(ComponentType<T>,T)`, `remove(...)`) |
| `Items.END_CRYSTAL`, `Items.DIAMOND_SWORD`, `Items.OBSIDIAN`, `Items.END_PORTAL_FRAME`, `Items.TOTEM_OF_UNDYING`, `Items.ENDER_PEARL`, `Items.EXP...` | Same constant names exist in `net.minecraft.item.Items`; `Blocks.OBSIDIAN`, `Blocks.BEDROCK`, `Blocks.AIR`, `Blocks.WATER`, `Blocks.FIRE`, `Blocks.COBWEB` exist in `net.minecraft.block.Block` |
| `Item.getIdFromItem(item)` | `Registries.ITEM.getRawId(item)` |
| `Block.getIdFromBlock(block)` | `Registries.BLOCK.getRawId(block)` |
| `Item.getByNameOrId("minecraft:...")` | `Registries.ITEM.get(Identifier.of("minecraft", "..."))` |
| `new ResourceLocation(ns,path)` | `net.minecraft.util.Identifier.of(ns, path)` |
| `EnumFacing` | `net.minecraft.util.math.Direction` (`UP/DOWN/NORTH/SOUTH/EAST/WEST`, `getOpposite()`, `getAxis()`, `getVector()`, `fromVector(...)`) |
| `EnumHand` | `net.minecraft.util.Hand` (`MAIN_HAND`, `OFF_HAND`) |
| `IBlockState` | `net.minecraft.block.BlockState` (`getBlock()`, `isAir()`, `isSolid()`, `isLiquid()`, `isReplaceable()`, `getCollisionShape(...)`, property `get(...)` inherited from `AbstractBlock.AbstractBlockState`) |
| `BlockPos` | `net.minecraft.util.math.BlockPos` — `new BlockPos(x,y,z)`, `BlockPos.ofFloored(Vec3d/doubles)`, `up()/down()/offset(Direction,int)`, `getX/Y/Z()` |
| `Vec3d` | unchanged package — `add/subtract/multiply/normalize/distanceTo/squaredDistanceTo/crossProduct/dotProduct/lerp/rotateX/Y/Z`, `Vec3d.ofCenter(BlockPos)` |
| `AxisAlignedBB` | `net.minecraft.util.math.Box` — `new Box(x1,y1,z1,x2,y2,z2)`, `Box.of(Vec3d,dx,dy,dz)`, `expand/shrink/contract/stretch/offset/intersects/contains/getCenter` |
| `MathHelper` | `net.minecraft.util.math.MathHelper` — `clamp`, `floor`, `ceil`, `wrapDegrees`, `subtractAngles`, `lerp`, `sqrt`, `sin`, `cos`, `atan2` |
| `StopWatch` | no MC equivalent; keep local utility (`System.currentTimeMillis()`) |
| `world.getBlockState(pos)` | `World.getBlockState(BlockPos)` |
| `world.setBlockState(pos,state,flags)` | `World.setBlockState(BlockPos, BlockState, int)` |
| `world.getTileEntity(pos)` | `world.getBlockEntity(BlockPos)` |
| `world.rayTraceBlocks(start,end,...)` | `BlockView.raycast(RaycastContext)`; `new RaycastContext(Vec3d, Vec3d, ShapeType, FluidHandling, Entity)` |
| `MovingObjectPosition` | `net.minecraft.util.hit.BlockHitResult` / `EntityHitResult`; `HitResult.getType()`, `getPos()`, `BlockHitResult.getBlockPos()/getSide()` |
| `world.playerEntities` | `EntityView.getPlayers()` |
| `world.loadedEntityList` | prefer `World.getEntitiesByClass(...)` / `getOtherEntities(...)` |

### 2.4 Play packets (`net.minecraft.network.packet.c2s.play.*`)

| Forge 1.12.2 packet | Yarn 1.21.11 | Verified constructor / API |
|---|---|---|
| `CPacketPlayer` (generic) | `PlayerMoveC2SPacket.Full` / `PositionAndOnGround` / `LookAndOnGround` / `OnGroundOnly` | `Full(Vec3d,float,float,boolean,boolean)`, `Full(double,double,double,float,float,boolean,boolean)`, `PositionAndOnGround(Vec3d,boolean,boolean)`, `LookAndOnGround(float,float,boolean,boolean)`, `OnGroundOnly(boolean)` |
| `CPacketPlayerDigging` | `PlayerActionC2SPacket` | `(Action, BlockPos, Direction, int)`; actions: `START_DESTROY_BLOCK`, `ABORT_DESTROY_BLOCK`, `STOP_DESTROY_BLOCK`, `DROP_ITEM`, `RELEASE_USE_ITEM`, `SWAP_ITEM_WITH_OFFHAND`, `DROP_ALL_ITEMS`, `STAB` |
| `CPacketPlayerTryUseItemOnBlock` | `PlayerInteractBlockC2SPacket` | `(Hand, BlockHitResult, int)` |
| `CPacketUseEntity` (attack) | `PlayerInteractEntityC2SPacket.attack(Entity, boolean)` | static factory |
| `CPacketAnimation` | `HandSwingC2SPacket` | `(Hand)` |
| `CPacketHeldItemChange` | `UpdateSelectedSlotC2SPacket` | `(int)` |
| `CPacketClickWindow` | `ClickSlotC2SPacket` | `(int syncId, int revision, short slot, byte button, SlotActionType, Int2ObjectMap<ItemStackHash>, ItemStackHash)` |
| `CPacketChatMessage` | `ChatMessageC2SPacket` | |
| `CPacketClientStatus` (respawn) | `ClientStatusC2SPacket` | |
| `C00PacketKeepAlive` | `net.minecraft.network.packet.c2s.common.KeepAliveC2SPacket` | `(long)` |
| `SPacketPlayerPosLook` | `PlayerPositionLookS2CPacket` (record) | `teleportId()`, `change()`, `relatives()` |
| `SPacketEntityVelocity` | `EntityVelocityUpdateS2CPacket` | `(int, Vec3d)`, `getEntityId()`, `getVelocity()` |
| Sprinting / fall-flying | `ClientCommandC2SPacket` | `(Entity, Mode.START_SPRINTING / STOP_SPRINTING / START_FALL_FLYING / OPEN_INVENTORY)` |
| Send from client | `clientPlayer.networkHandler.sendPacket(Packet<?>)` | `sendPacket` inherited from `ClientCommonNetworkHandler` |

### 2.5 `GuiScreen` / GUI / input

| Forge 1.12.2 | Yarn 1.21.11 |
|---|---|
| `GuiScreen` | `net.minecraft.client.gui.screen.Screen` |
| `drawScreen(mouseX,mouseY,partialTicks)` | `render(DrawContext context, int mouseX, int mouseY, float deltaTicks)` |
| `drawString` / `drawStringWithShadow` | `context.drawText(TextRenderer, ...)`, `context.drawTextWithShadow(TextRenderer, ...)`, `drawCenteredTextWithShadow(...)` |
| `drawRect` | `context.fill(x1,y1,x2,y2,argb)` / `fillGradient` |
| `drawHorizontalLine` / `drawVerticalLine` | `context.drawHorizontalLine(x1,x2,y,color)` / `drawVerticalLine(x,y1,y2,color)` |
| `drawItemStack` | `context.drawItem(ItemStack, int, int)` |
| `initGui()` | `protected void init()`; `width`/`height` fields |
| `keyTyped(int, int, int)` | `boolean keyPressed(KeyInput input)` — `input.getKeycode()`, `input.key()`, `input.scancode()` |
| `mouseClicked(double,double,int)` | `boolean mouseClicked(Click click, boolean doubled)` — `click.x()`, `click.y()`, `click.button()` |
| `mouseReleased(double,double,int)` | `mouseReleased(Click click)` |
| `mouseScrollWheel` | `mouseScrolled(double x, double y, double horizontalAmount, double verticalAmount)` |
| `onGuiClosed()` | `removed()`; `close()` to close |
| `FontRenderer` | `net.minecraft.client.font.TextRenderer` (`client.textRenderer`) |
| `Screen.applyBlur(DrawContext)` | `protected void applyBlur(DrawContext)` — override as a no-op (double-call throws) |

**Current code note:** the early `ClickGuiScreen` uses stale `keyPressed(int,int,int)` / `mouseClicked(double,double,int)` / `mouseReleased(double,double,int)` / `mouseScrolled(double,double,double)` shapes; the GUI port agent must migrate to the record-based signatures above.

### 2.6 `GlStateManager` / rendering pipeline

| Forge 1.12.2 | Yarn 1.21.11 replacement |
|---|---|
| `GlStateManager.disableDepth/enableDepth` | No direct calls; depth state is part of `RenderPipeline` (`getDepthTestFunction`, `isWriteDepth`), built with `RenderPipeline.builder(...)` |
| `GlStateManager.color(...)` | Per-vertex `VertexConsumer.color(int argb)` / `color(r,g,b,a)` |
| `GlStateManager.glLineWidth(width)` | `VertexConsumer.lineWidth(float)` on the line consumer; static layers in `net.minecraft.client.render.RenderLayers` |
| `GL11.glPushMatrix/glPopMatrix/glTranslate` | `MatrixStack.push()/pop()/translate(...)/scale(...)/multiply(Quaternionfc)`; `MatrixStack.Entry` for vertex/normal transforms |
| `RenderGlobal.drawSelectionBox` | `WorldRenderEvents` + `RenderLayers.LINES` / `lines()` / `LINES_TRANSLUCENT` |
| `Tessellator.getInstance().getBuffer()` | `VertexConsumerProvider.immediate(allocator)` → `getBuffer(RenderLayer)`; in world events use `context.consumers().getBuffer(...)`, `context.matrices()` |
| `RenderLayer.getEntityCutoutNoCull(rl)` | `net.minecraft.client.render.RenderLayers.entityCutoutNoCull(Identifier)` |
| `GlStateManager.enableBlend/blendFunc` | `com.mojang.blaze3d.pipeline.BlendFunction` configured on the pipeline |
| `com.mojang.blaze3d.systems.RenderSystem` | In 1.21.11 only fog/light uniform + scissor helpers; no legacy `enable`/`disable`/`lineWidth` |

### 2.7 `RenderManager`, `Minecraft`/`MinecraftClient`

| Forge 1.12.2 | Yarn 1.21.11 |
|---|---|
| `Minecraft.getMinecraft()` | `net.minecraft.client.MinecraftClient.getInstance()` |
| `mc.thePlayer` | `mc.player` (`ClientPlayerEntity`) |
| `mc.theWorld` | `mc.world` (`ClientWorld`) |
| `mc.currentScreen` | `mc.currentScreen` (`Screen`) |
| `mc.gameSettings` | `mc.options` (`GameOptions`) |
| `mc.displayGuiScreen(screen)` | `mc.setScreen(screen)` |
| `mc.getRenderManager()` | `mc.worldRenderer` / `mc.gameRenderer`; entity renderer lookup: `net.minecraft.client.render.entity.EntityRenderManager.getRenderer(Entity)`, `getPlayerRenderer(...)`, `getLight(Entity,float)` |
| old `RenderManager.renderEntity...` hooks | `EntityRenderManager.getAndUpdateRenderState(Entity,float)` + render states; camera via `GameRenderer.getCamera()` (`Camera.getCameraPos()`, `getYaw()`, `getPitch()`); commands via `GameRenderer.getEntityRenderDispatcher()` / `getEntityRenderCommandQueue()` |
| `mc.objectMouseOver` | `mc.crosshairTarget` (`HitResult`), `mc.targetedEntity` |
| `mc.getRenderViewEntity()` | `mc.gameRenderer.getCamera().getFocusedEntity()` |
| `mc.addScheduledTask` | `mc.execute(Runnable)` |

### 2.8 `@SubscribeEvent` → Fabric / project events

**Verified fact:** the archive contains **zero** `@SubscribeEvent` annotations and zero Forge event imports in `impl/modules`. 3arthh4ck uses its own `EventListener<T>` + `Bus.EVENT_BUS` system, which is already restored in the target. Port listeners as `new EventListener<ArchiveEvent>(ArchiveEvent.class) { ... }` added to `Module.listeners`; subscribe/unsubscribe is handled by `Module` enable/disable. Fabric hooks are needed only for the engine-level event sources:

| Archive event class (count in archive) | Fabric/replacement registration |
|---|---|
| `TickEvent`, `GameLoopEvent`, `UpdateEvent` | `ClientTickEvents.START_CLIENT_TICK` / `END_CLIENT_TICK` (`net.fabricmc.fabric.api.client.event.lifecycle.v1`) |
| `Render3DEvent`, `Render2DEvent` | `WorldRenderEvents.AFTER_ENTITIES`, `BEFORE_TRANSLUCENT`, `END_MAIN`; HUD via `HudRenderCallback` / `Screen.render` |
| `ClickLeftEvent`, `ClickRightEvent`, `ClickMiddleEvent`, `MouseEvent`, `KeyboardEvent` | `ScreenKeyboardEvents.beforeKeyPress(screen)` / `allowKeyPress`, `ScreenMouseEvents`; global keys via `InputUtil.isKeyPressed` (current `EarthHackClient`) or `KeyBinding` + `KeyBindingHelper.registerKeyBinding` |
| `PacketEvent` (send/receive) | Outbound: wrap in `networkHandler.sendPacket(...)` helper; inbound: `ClientPlayConnectionEvents.INIT` + `ClientPlayNetworking.registerReceiver(...)` for custom payloads; vanilla packets need a mixin into `ClientCommonNetworkHandler.onPacketReceived` (no Forge-style packet bus) |
| `MotionUpdateEvent`, `UpdateEntitiesEvent` | mixin into `ClientPlayerEntity.tickMovement()` / `ClientWorld.tickEntities()`; bridge into `Bus.EVENT_BUS.post(...)` |
| `WorldClientEvent.Load`, `DeathEvent`, `TotemPopEvent` | `ClientPlayConnectionEvents.JOIN` / `DISCONNECT`; entity events via `ServerLivingEntityEvents` where server-side, otherwise client mixins |
| `ClickBlockEvent`, `DamageBlockEvent`, `BlockDestroyEvent`, `RightClickItemEvent` | `AttackBlockCallback.EVENT`, `UseBlockCallback.EVENT`, `AttackEntityCallback.EVENT`, `UseEntityCallback.EVENT`, `ClientPlayerBlockBreakEvents.AFTER` (`net.fabricmc.fabric.api.event.player.*`) |
| `GuiScreenEvent` equivalents | `ScreenEvents.beforeInit/afterInit`, `ScreenKeyboardEvents`, `ScreenMouseEvents` |
| `ShutDownEvent` | `ClientTickEvents` + lifecycle shutdown / `MinecraftClient.stop` mixin |

Useful verified Fabric signatures:

- `AttackBlockCallback.interact(PlayerEntity, World, Hand, BlockPos, Direction)` → `ActionResult`
- `UseBlockCallback.interact(PlayerEntity, World, Hand, BlockHitResult)` → `ActionResult`
- `AttackEntityCallback.interact(PlayerEntity, World, Hand, Entity, EntityHitResult)` → `ActionResult`
- `WorldRenderEvents.AFTER_ENTITIES` callback: `void afterEntities(WorldRenderContext context)`
- `WorldRenderContext` provides `matrices()`, `consumers()`, `commandQueue()`, `worldRenderer()`, `gameRenderer()`; `WorldExtractionContext` provides `world()`, `camera()`, `frustum()`.
- `ClientPlayNetworking.registerReceiver(CustomPayload.Id<T>, (payload, context) -> ...)`, `ClientPlayNetworking.send(CustomPayload)`.
- `KeyBindingHelper.registerKeyBinding(KeyBinding)`; `new KeyBinding(String translationKey, int code, KeyBinding.Category)`.

## 3. Copyable 1.21.11 call patterns

### 3.1 Rotation (client + server sync)

```java
ClientPlayerEntity p = MinecraftClient.getInstance().player;
float yaw = p.getYaw();
float pitch = p.getPitch();
p.setYaw(newYaw);                 // client-side only
p.setPitch(newPitch);
p.networkHandler.sendPacket(
    new PlayerMoveC2SPacket.LookAndOnGround(newYaw, newPitch, p.isOnGround(), false));
```

Use `PlayerMoveC2SPacket.Full(x, y, z, yaw, pitch, onGround, horizontalCollision)` when position is also changed. For silent rotations, send only a look packet and restore client yaw/pitch with `setYaw/setPitch` after the action.

### 3.2 Movement / velocity

```java
Vec3d v = p.getVelocity();
p.setVelocity(v.x * factor, v.y, v.z * factor);
p.addVelocity(0.0, 0.08, 0.0);
p.move(MovementType.SELF, new Vec3d(0, 0.1, 0));
p.networkHandler.sendPacket(new ClientCommandC2SPacket(p,
    ClientCommandC2SPacket.Mode.START_SPRINTING));
```

### 3.3 Block break / place

```java
BlockPos pos = new BlockPos(x, y, z);
Direction side = Direction.UP;

// start / cancel / finish break
p.networkHandler.sendPacket(new PlayerActionC2SPacket(
    PlayerActionC2SPacket.Action.START_DESTROY_BLOCK, pos, side, 0));
p.networkHandler.sendPacket(new PlayerActionC2SPacket(
    PlayerActionC2SPacket.Action.STOP_DESTROY_BLOCK, pos, side, 0));

// client-only visual removal
mc.world.setBlockState(pos, Blocks.AIR.getDefaultState(), 3);

// place / right-click a block
BlockHitResult hit = new BlockHitResult(Vec3d.ofCenter(pos).add(0, 0.5, 0),
                                        side, pos, false);
p.networkHandler.sendPacket(new PlayerInteractBlockC2SPacket(Hand.MAIN_HAND, hit, 0));
p.swingHand(Hand.MAIN_HAND);

// attack an entity
p.networkHandler.sendPacket(PlayerInteractEntityC2SPacket.attack(target, p.isSneaking()));
p.networkHandler.sendPacket(new HandSwingC2SPacket(Hand.MAIN_HAND));
```

### 3.4 Raytraces

```java
Vec3d start = p.getEyePos();
Vec3d end   = start.add(p.getRotationVec(1.0F).multiply(6.0));
BlockHitResult blockHit = (BlockHitResult) mc.world.raycast(new RaycastContext(
    start, end, RaycastContext.ShapeType.OUTLINE,
    RaycastContext.FluidHandling.NONE, p));

HitResult entityHit = p.raycast(6.0, 1.0F, false);
if (entityHit.getType() == HitResult.Type.ENTITY) {
    Entity e = ((EntityHitResult) entityHit).getEntity();
}
```

`Box` has its own `raycast(Vec3d, Vec3d)` → `Optional<Vec3d>` for local AABB checks.

### 3.5 Inventory

```java
PlayerInventory inv = p.getInventory();
int slot = inv.getSelectedSlot();
inv.setSelectedSlot(3);
p.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(3));

ItemStack stack = inv.getStack(slot);
int empty = inv.getEmptySlot();
int matching = inv.getSlotWithStack(new ItemStack(Items.END_CRYSTAL));
inv.swapSlotWithHotbar(matching);

// container click
p.networkHandler.sendPacket(new ClickSlotC2SPacket(
    syncId, revision, (short) slot, (byte) button,
    SlotActionType.PICKUP, Int2ObjectMaps.emptyMap(), ItemStackHash.EMPTY));
```

### 3.6 World rendering: lines and boxes

```java
WorldRenderEvents.AFTER_ENTITIES.register(context -> {
    MatrixStack matrices = context.matrices();
    VertexConsumerProvider vcp = context.consumers();
    VertexConsumer line = vcp.getBuffer(RenderLayers.LINES); // or RenderLayers.lines()

    matrices.push();
    Box box = target.getBoundingBox().expand(0.02);
    Vec3d cam = context.worldRenderer() != null
        ? mc.gameRenderer.getCamera().getCameraPos() : Vec3d.ZERO;

    // VertexConsumer.vertex(MatrixStack.Entry, x, y, z) subtracts camera position internally
    MatrixStack.Entry e = matrices.peek();
    line.vertex(e, (float)(box.min.x - cam.x), (float)(box.min.y - cam.y), (float)(box.min.z - cam.z))
        .color(255, 0, 0, 255)
        .normal(0.0F, 1.0F, 0.0F)   // required: LINES pipeline expects a normal
        .lineWidth(2.0F);           // keep thickness consistent across a single line
    // ... emit remaining corners/edges with the same normal + lineWidth pattern
    matrices.pop();
});
```

Rules learned from the pipeline: always emit `normal(...)` for line vertices; choose one `lineWidth(...)` per batch rather than switching mid-line; use `RenderLayers.linesTranslucent()` for see-through boxes. For GUI 2D use `DrawContext.fill(...)`/`drawHorizontalLine(...)` rather than GL calls.

### 3.7 Key input

```java
long window = mc.getWindow().getHandle();
if (InputUtil.isKeyPressed(window, GLFW.GLFW_KEY_G)) { /* held */ }

// edge detection, as in EarthHackClient.java
boolean now = InputUtil.isKeyPressed(window, module.key());
if (now && !previous) module.toggle();
previous = now;

// screen-scoped input (1.21.11 record signatures)
@Override
public boolean keyPressed(KeyInput input) {
    if (input.getKeycode() == GLFW.GLFW_KEY_ESCAPE) { close(); return true; }
    return super.keyPressed(input);
}
@Override
public boolean mouseClicked(Click click, boolean doubled) {
    double x = click.x(), y = click.y();
    int button = click.button();
    return super.mouseClicked(click, doubled);
}
```

## 4. Utilities to port first (dependency-ranked)

Ranked by number of distinct archive module imports; status reflects the early target tree:

| Priority | Utility (under `impl/util/`) | Uses | Target status |
|---|---|---:|---|
| 1 | `math\rotation\RotationUtil.java` | 83 | Present, still legacy — rewrite rotation math + `getRotations` to Yaw/Pitch + look packets |
| 2 | `minecraft\InventoryUtil.java` | 81 | **Must port**: `InventoryPlayer`, `currentItem`, `GuiContainer`, `ClickType` → `PlayerInventory`, `UpdateSelectedSlotC2SPacket`, `ClickSlotC2SPacket` |
| 3 | `math\MathUtil.java` | 71 | Already clean; extend as needed |
| 4 | `math\StopWatch.java` | 68 | Already clean |
| 5 | `minecraft\entity\EntityUtil.java` | 57 | Still uses `isDead`/ducks — port to `isRemoved()`/health |
| 6 | `minecraft\blocks\BlockUtil.java` | 38 | Present, legacy bits — port with `BlockState`, `Direction`, `BlockHitResult`, break/place packets |
| 7 | `minecraft\MovementUtil.java` | 34 | Legacy field access — port to `getVelocity`/`setVelocity`/`move` |
| 8 | `minecraft\DamageUtil.java` | 32 | Legacy damage calc — port using `LivingEntity`, `DamageSource`, `EntityTypes` |
| 9 | `network\PacketUtil.java` | 30 | Replace with `networkHandler.sendPacket(...)` wrappers |
| 10 | `math\RayTraceUtil.java`, `math\raytrace\RayTracer.java`, `math\raytrace\Ray.java`, `math\raytrace\RayTraceFactory.java` | 27/11/6/5 | Port to `RaycastContext`, `Box.raycast`, `BlockHitResult`, `EntityHitResult` |
| 11 | `render\RenderUtil.java`, `render\Render2DUtil.java`, `render\Interpolation.java`, `render\WorldRenderUtil.java` | 26/5/22/3 | Heaviest GL rewrite — `DrawContext`, `WorldRenderEvents`, `VertexConsumer`, `MatrixStack` |
| 12 | `network\NetworkUtil.java`, `thread\Locks.java`, `text\ChatUtil.java`, `text\TextColor.java`, `client\SimpleData.java`, `math\position\PositionUtil.java` | 24/51/28/66/56/52 | Port after the core set; `PositionUtil` still uses `posX/Y/Z` |
| 13 | `minecraft\blocks\states\BlockStateHelper.java`, `minecraft\blocks\SpecialBlocks.java`, `minecraft\blocks\HoleUtil.java`, `minecraft\blocks\mine\MineUtil.java` | 13/9/6/17 | Port on top of `BlockState`/`Registries` |
| 14 | `minecraft\Swing.java`, `minecraft\ArmUtil.java`, `minecraft\PlayerUtil.java`, `minecraft\KeyBoardUtil.java` | 20/2/17/8 | Small; use `HandSwingC2SPacket`, `InputUtil` |

Do **not** port: `impl\util\network\ServerUtil.java`, archive `impl\managers\server\*`, PingBypass/proxy/server socket code into executable behavior. Target shells must stay inert unless the faithful-port agents explicitly restore the original archive behavior.

## 5. Pitfalls checklist

1. **Line rendering:** `RenderLayers.LINES`/`lines()` pipeline expects `normal(...)` on every vertex; set `lineWidth(float)` once per batch. `RenderSystem.glLineWidth` no longer exists; use `net.minecraft.client.render.RenderLayers`.
2. **`Screen.applyBlur(DrawContext)`:** keep the no-op override in `ClickGuiScreen`; calling `DrawContext.applyBlur()` twice in one frame throws.
3. **`GameProfile`:** authlib 7.0.61 exposes `name()` and `id()`, **not** `getName()`/`getId()`.
4. **Input signatures are record-based:** `Screen.keyPressed(KeyInput)`, `Element.mouseClicked(Click, boolean)`, `mouseReleased(Click)`, `mouseScrolled(double,double,double,double)`.
5. **`ClientPlayerEntity` location:** `net.minecraft.client.network.ClientPlayerEntity`; `networkHandler` is a public field, `sendPacket` inherited.
6. **Items/blocks/NBT:** `ItemStack.setTag`/`getTag` gone → `ComponentType`/`ComponentChanges`; item equality via `areItemsEqual`/`areItemsAndComponentsEqual`.
7. **Positions and velocities immutable:** no `posX/motionX/rotationYaw` fields; use accessors and `Vec3d`.
8. **`Entity.isDead`, `EntityLivingBase`, `AxisAlignedBB`, `EnumFacing`, `IBlockState`, `ResourceLocation`, `GuiScreen`, `GlStateManager`, `Tessellator.getBuffer`** are all invalid imports in this target.
9. **Custom event bus already exists:** do not reintroduce Forge annotations; post into `Bus.EVENT_BUS` and register Fabric listeners only where an engine hook is required.
10. **Module shells:** `Module` enable/disable subscribes/unsubscribes listeners; do not duplicate subscription in module constructors.

## 6. Authoritative reference paths

- Target API: `src/main/java/me/earth/earthhack/api/module/Module.java`
- Target entrypoint: `src/main/java/me/earth/earthhack/fabric/EarthHackClient.java`
- Target bootstrap: `src/main/java/me/earth/earthhack/fabric/Bootstrap.java`
- Target GUI: `src/main/java/me/earth/earthhack/client/gui/ClickGuiScreen.java`
- Archive event classes: `3arthh4ck-1.8.5/src/main/java/me/earth/earthhack/impl/event/events/*`
- Mapping data: `C:\Users\husey\.gradle\caches\fabric-loom\1.21.11\net.fabricmc.yarn.1_21_11.1.21.11+build.6-v2\mappings.tiny`
- JDK 21 javap: `C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot\bin\javap.exe`

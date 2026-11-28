# MixinMinecraft / IMinecraft 1.21.11 port notes

## Mappings applied

| 1.12.2 / archived hook | 1.21.11 Yarn target |
| --- | --- |
| `leftClickCounter` | `MinecraftClient.attackCooldown` |
| `rightClickDelayTimer` | `MinecraftClient.itemUseCooldown` |
| `scheduledTasks` | inherited `ThreadExecutor.tasks`, drained with the public `runTask()` pump (Mixin shadows only see target-declared fields; reflection by source name would not survive remapping) |
| `rightClickMouse()` | `MinecraftClient.doItemUse()` |
| `clickMouse()` | `MinecraftClient.doAttack()` |
| `middleClickMouse()` | `MinecraftClient.doItemPick()` |
| `runGameLoop()` / `render` | `MinecraftClient.run()` (loop counter), `MinecraftClient.render(boolean)` (render/game-loop events) |
| `runTick()` | `MinecraftClient.tick()` |
| `displayGuiScreen()` | `MinecraftClient.setScreen(Screen)` |
| `shutdownMinecraftApplet()` | `MinecraftClient.stop()` |
| `sendClickBlockToController()` | `MinecraftClient.handleBlockBreaking(boolean)` |
| `loadWorld()` | `MinecraftClient.joinWorld(ClientWorld)` and `disconnect(Screen,boolean,boolean)` |
| `getRenderViewEntity()` | `MinecraftClient.getCameraEntity()` |
| `launchIntegratedServer()` | `MinecraftClient.startIntegratedServer(LevelStorage.Session,ResourcePackManager,SaveLoader,boolean)` |
| `currentItem` / `changeCurrentItem()` | `PlayerInventory.setSelectedSlot(int)` |
| `runTickKeyboard` `KeyboardEvent` | `input.MixinKeyboardEvents` -> `Keyboard.onKey`/`onChar` |
| `runTickMouse` scroll mapping | `input.MixinMouseScroll` -> `Mouse.onMouseScroll` / `Scroller.scrollCycling` |
| `Profiler.startSection/endSection` | `Profiler.push/pop` |

All `@Shadow`, `@Inject` and `@Redirect` targets were checked with `javap -p -c -constants` against the authoritative 1.21.11 merged Yarn jar. `javac -proc:none` also compiles both rewritten files cleanly against the existing dev jar (no Gradle was run).

## Removed, moved, or adapted with a caveat

- `init` hook: removed. `Earthhack.preInit()` is called once from `fabric/EarthHackClient.onInitializeClient()`; `init()`/`postInit()` remain in `vanilla.mixins.MixinMinecraft`. This mixin does not call `preInit()`.
- `getMetadataSerializer()` / `metadataSerializer`: removed from `IMinecraft`; no callers and no 1.21.11 target.
- `displayWidth` / `displayHeight` shadows: removed; the fields no longer exist.
- Log4j `LOGGER` shadow: removed; `MinecraftClient.LOGGER` is now SLF4J and the hook was unused.
- `runTickKeyboard` key-press `KeyboardEvent`: restored in `input.MixinKeyboardEvents` through `Keyboard.onKey(J,I,KeyInput)` and `Keyboard.onChar(J,CharInput)`. LWJGL2 `Keyboard.getEventKeyState()`/`getEventKey()`/`getEventCharacter()` no longer exist, so key/state comes from the GLFW action and the character is carried from the preceding char callback. `KeyboardEvent.Post` stays in `MixinMinecraft` at the late tick point.
- `runTickMouse` `changeCurrentItem()` scroll mapping: restored in `input.MixinMouseScroll` by redirecting `Scroller.scrollCycling(D,I,I)` inside `Mouse.onMouseScroll(J,D,D)` and applying `Sorter.getHotbarMapping`. Number-key mapping remains in `MixinMinecraft.handleInputEvents()`.

## Duck interface

All methods used by existing modules remain implemented with real behavior: `getTimer()`, `getRightClickDelay()`, `setRightClickDelay(int)`, `click(Click.RIGHT/LEFT/MIDDLE)`, `getGameLoop()`, `runScheduledTasks()`, `isEarthhackRunning()`.

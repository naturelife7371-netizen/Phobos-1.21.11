# Mixin Duck Fix — Agent A Report

## Summary

All owned interface ducks that targeted **classes** were converted to plain interfaces.
Each `@Accessor` was moved (unchanged, with `@Override`) into a class mixin targeting the
same Yarn class. Method names, signatures, control flow, event timing and cancellation were
preserved. No bypass/evasion code, stubs or semantic changes were introduced.
`earthhack.mixins.json`, `ICPacketPlayer.java` and `ICPacketPlayerTryUseItemOnBlock.java`
were not touched. No UTF-8 BOM was found or introduced in any owned file.

## Changed files

### Ducks converted to plain interfaces (removed `@Mixin` + Mixin imports/annotations)
- `src/main/java/me/earth/earthhack/impl/core/mixins/network/IEnumConnectionState.java`
- `src/main/java/me/earth/earthhack/impl/core/mixins/network/client/ICPacketCloseWindow.java`
- `src/main/java/me/earth/earthhack/impl/core/mixins/network/client/ICPacketCustomPayload.java`
- `src/main/java/me/earth/earthhack/impl/core/mixins/network/server/ISPacketEntity.java`
- `src/main/java/me/earth/earthhack/impl/core/mixins/network/server/ISPacketEntityHeadLook.java`
- `src/main/java/me/earth/earthhack/impl/core/mixins/network/server/ISPacketEntityStatus.java`
- `src/main/java/me/earth/earthhack/impl/core/mixins/network/server/ISPacketSetSlot.java`
- `src/main/java/me/earth/earthhack/impl/core/mixins/audio/ISoundHandler.java`
- `src/main/java/me/earth/earthhack/impl/core/mixins/util/ITimer.java`
- `src/main/java/me/earth/earthhack/impl/core/mixins/util/IChunkProviderClient.java`
- `src/main/java/me/earth/earthhack/impl/core/mixins/block/ITileEntity.java`

`ISPacketSetSlot` keeps its `WINDOW_ID_OVERRIDES` map, default setter and static helper
unchanged; it no longer carries `@Mixin`.

### Existing class mixins adapted to implement the duck and host the accessor
- `src/main/java/me/earth/earthhack/impl/core/mixins/network/MixinEnumConnectionState.java` — implements `IEnumConnectionState`, adds `@Accessor("state") getState()` (target `EncoderHandler`); existing `encodeCustomPacket` redirect untouched.
- `src/main/java/me/earth/earthhack/impl/core/mixins/network/client/MixinCPacketCustomPayload.java` — implements `ICPacketCustomPayload`, adds `@Accessor("payload") setData(...)`; existing PingBypass `apply` injection untouched.
- `src/main/java/me/earth/earthhack/impl/core/mixins/audio/MixinSoundManager.java` — implements `ISoundHandler`, adds `getManager()` / `getRegistry()` accessors; existing `playSound` cancellation hook untouched.
- `src/main/java/me/earth/earthhack/impl/core/mixins/util/MixinChunkProviderClient.java` — implements `IChunkProviderClient`, adds `@Accessor("loadedChunks") getLoadedChunks()`; existing `unload` redirect untouched.

### New class mixin files created
- `src/main/java/me/earth/earthhack/impl/core/mixins/network/client/MixinCloseHandledScreenC2SPacket.java`
- `src/main/java/me/earth/earthhack/impl/core/mixins/network/server/MixinEntityS2CPacket.java`
- `src/main/java/me/earth/earthhack/impl/core/mixins/network/server/MixinEntitySetHeadYawS2CPacket.java`
- `src/main/java/me/earth/earthhack/impl/core/mixins/network/server/MixinEntityStatusS2CPacket.java`
- `src/main/java/me/earth/earthhack/impl/core/mixins/network/server/MixinScreenHandlerSlotUpdateS2CPacket.java`
- `src/main/java/me/earth/earthhack/impl/core/mixins/util/MixinTimer.java`
- `src/main/java/me/earth/earthhack/impl/core/mixins/block/MixinBlockEntity.java`

## Mixin config actions for central registration

**ADD these new class mixin FQNs** (I did not edit `earthhack.mixins.json`):

1. `me.earth.earthhack.impl.core.mixins.network.client.MixinCloseHandledScreenC2SPacket`
2. `me.earth.earthhack.impl.core.mixins.network.server.MixinEntityS2CPacket`
3. `me.earth.earthhack.impl.core.mixins.network.server.MixinEntitySetHeadYawS2CPacket`
4. `me.earth.earthhack.impl.core.mixins.network.server.MixinEntityStatusS2CPacket`
5. `me.earth.earthhack.impl.core.mixins.network.server.MixinScreenHandlerSlotUpdateS2CPacket`
6. `me.earth.earthhack.impl.core.mixins.util.MixinTimer`
7. `me.earth.earthhack.impl.core.mixins.block.MixinBlockEntity`

**REMOVE these duck FQNs from the mixin lists** — they are now plain interfaces with no
`@Mixin` annotation and must not be loaded as mixins:

- `me.earth.earthhack.impl.core.mixins.network.IEnumConnectionState`
- `me.earth.earthhack.impl.core.mixins.network.client.ICPacketCloseWindow`
- `me.earth.earthhack.impl.core.mixins.network.client.ICPacketCustomPayload`
- `me.earth.earthhack.impl.core.mixins.network.server.ISPacketEntity`
- `me.earth.earthhack.impl.core.mixins.network.server.ISPacketEntityHeadLook`
- `me.earth.earthhack.impl.core.mixins.network.server.ISPacketEntityStatus`
- `me.earth.earthhack.impl.core.mixins.network.server.ISPacketSetSlot`
- `me.earth.earthhack.impl.core.mixins.audio.ISoundHandler`
- `me.earth.earthhack.impl.core.mixins.util.ITimer`
- `me.earth.earthhack.impl.core.mixins.util.IChunkProviderClient`
- `me.earth.earthhack.impl.core.mixins.block.ITileEntity`

Already registered and reused, so no config change needed for:
`MixinEnumConnectionState`, `MixinCPacketCustomPayload`, `MixinSoundManager`,
`MixinChunkProviderClient`.

## Verification

Standalone compilation with JDK 21
(`C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot\bin\javac.exe`), using
`@%TEMP%\opencode\javac-status.args` plus the seven new source files appended on the
command line:

- **0 errors in any owned file.**
- Overall javac exit code `1` because of **9 pre-existing errors** in
  `src/main/java/me/earth/earthhack/impl/util/discord/DiscordPresence.java`
  (missing `club.minnced.discord.rpc` dependency on the standalone classpath). The same
  errors were present in the pre-change baseline.
- Raw compiler log: `%TEMP%\opencode\duck-after-raw.txt`.
- All 22 owned files checked: no UTF-8 BOM.

## Follow-up risk observed (not changed — outside this assignment)

Several accessor field names were already stale against 1.21.11 Yarn. I moved them
verbatim to avoid semantic changes, but they may cause a separate Mixin "field not found"
failure later:

- `ISoundHandler`/`MixinSoundManager`: `sndManager`, `soundRegistry`, and the pre-existing
  `@Shadow loaded` do not exist on `SoundManager` (it has `soundSystem`; no `loaded`).
- `ITimer`/`MixinTimer`: `@Accessor("tickLength")` on `net.minecraft.world.timer.Timer`
  (no such field). Runtime timer type is `net.minecraft.client.render.RenderTickCounter`,
  an interface whose `Dynamic` implementation has `tickTime`.
- `IChunkProviderClient`: `loadedChunks` does not exist on `ClientChunkManager`
  (field is `chunks`, a `ClientChunkMap`).
- `ITileEntity`: `blockType` does not exist on `BlockEntity` (field is `type`, a
  `BlockEntityType<?>`).

These need a separate semantic port decision; they are deliberately untouched here.

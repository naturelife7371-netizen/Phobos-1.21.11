# Network mixin port report (Fabric 1.21.11 / Yarn 1.21.11+build.6)

## Scope

Only files under `src/main/java/me/earth/earthhack/impl/core/mixins/network/**`
and this report were changed. No build files, resources, settings/strings,
render/event/manager/module/pingbypass sources were edited.

## Result

- Standalone JDK 21 compile:
  `& 'C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot\bin\javac.exe' "@$env:TEMP\opencode\javac-status.args"`
- Authoritative log: `%TEMP%\opencode\javac-status-raw.log`
- Final tally: `TOTAL_ERRORS=9`, `NETWORK_ERRORS=0`.
- The 9 remaining errors are pre-existing out-of-scope render/discord errors.
- No UTF-8 BOM in any network mixin file.

The standalone Mixin AP run still emits `Unable to locate obfuscation mapping`
and interface-mixin validation diagnostics because it is not using the project's
Loom refmap/mapping setup. Those diagnostics were not treated as authoritative.
Injection targets, descriptors, ordinals and locals were verified manually with
`javap` against the named 1.21.11 merged jar.

## Files changed

### Core event bridge

- `MixinNetworkManager.java`
- `MixinNetHandlerPlayClient.java`
- `MixinEnumConnectionState.java`
- `IEnumConnectionState.java`
- `MixinNettyPacketEncoder.java`
- `MixinNettyPacketDecoder.java`
- `MixinNettyCompressionDecoder.java`

### Client packet accessors / hooks

- `ICPacketClientSettings.java`
- `ICPacketCloseWindow.java`
- `ICPacketCustomPayload.java`
- `ICPacketLoginStart.java`
- `ICPacketPlayer.java`
- `ICPacketPlayerTryUseItemOnBlock.java`
- `ICPacketVehicleMove.java`
- `MixinC00Handshake.java`
- `MixinCPacketCustomPayload.java`
- `MixinCPacketUseEntity.java`

### Server packet accessors / hooks

- `ISPacketEntity.java`
- `ISPacketEntityStatus.java`
- `ISPacketEntityVelocity.java`
- `ISPacketExplosion.java`
- `ISPacketMultiBlockChange.java`
- `ISPacketPlayerPosLook.java`
- `ISPacketSetSlot.java`
- `MixinSPacketChunkData.java`
- `MixinSPacketResourcePack.java`
- `MixinSPacketSpawnMob.java`
- `MixinSPacketSpawnPlayer.java`

## Event bridge behaviour preserved

### Send path

`ClientConnection` now funnels every public `send(...)` overload into:

`send(Packet, ChannelFutureListener, boolean)`.

`PacketEvent.Send` is posted once at the HEAD of that overload. `PacketEvent.Post`
is posted at its RETURN. A per-connection `ThreadLocal` records HEAD cancellation
so a cancelled or delayed send cannot emit a Post event; this replaces the old
event split where cancellation happened before `dispatchPacket` and Post was
hooked on `dispatchPacket` RETURN.

`sendPacketNoEvent` calls `sendInternal(Packet, ChannelFutureListener, boolean)`
directly. It still posts `PacketEvent.NoEvent`, and manually posts
`PacketEvent.Post` only when `post == true`, matching the legacy `dispatchPacket`
behaviour.

### Receive path

The receive hook targets `ClientConnection.channelRead0(ChannelHandlerContext,
Packet)` immediately before `ClientConnection.handlePacket(Packet,
PacketListener)`. Cancellation uses `info.cancel()`; queued `PacketEvent.Receive`
post-runnables are skipped on cancellation, and are executed through
`MinecraftClient.getInstance().execute(Runnable)` otherwise. The legacy
`ThreadQuickExitException` / `addScheduledTask` pair was replaced with
`OffThreadException` / `execute(Runnable)`.

Resource-pack validation runs in the same window (after Receive, before apply).

### Disconnect path

`disconnect(Text)` delegates to `disconnect(DisconnectionInfo)` in 1.21.11, so the
hook was moved to the single `DisconnectionInfo` overload, guarded by `isOpen()`,
posting `getDisconnect(info.reason())`. This avoids the legacy double-post risk
from two overloads.

### PingBypass

The PingBypass short-circuit in `CustomPayloadC2SPacket.apply` still detects
`IPbNetHandler` and cancels before the payload can be released. `PbPacket`
instances are converted with `toPacket()` in `EncoderHandler.encode` before the
state codec serialises them.

## Real 1.21.11 API substitutions

- `NetworkManager` / `isChannelOpen()` / `flushOutboundQueue()` ->
  `ClientConnection` / `isOpen()` / `flush()`.
- `dispatchPacket` / silent dispatch -> `sendInternal(...)`.
- `INetHandler`, `Packet.processPacket`, `ThreadQuickExitException` ->
  `PacketListener`, `Packet.apply`, `OffThreadException`.
- `EnumConnectionState.getFromPacket`, `getPacketId`, `STATES_BY_CLASS`,
  `PROTOCOL_ATTRIBUTE_KEY`, `setConnectionState` are gone; typed
  `Packet.getPacketType()` and `NetworkState.codec()` are used instead.
- `SPacket*`/`CPacket*` targets became Yarn `*S2CPacket`/`*C2SPacket` targets:
  `ResourcePackSendS2CPacket`, `ChunkDataS2CPacket`, `EntityTrackerUpdateS2CPacket`,
  `CustomPayloadC2SPacket`, `HandshakeC2SPacket`, `PlayerInteractEntityC2SPacket`,
  `EntityVelocityUpdateS2CPacket`, `ExplosionS2CPacket`, `BlockUpdateS2CPacket`,
  `PlayerPositionLookS2CPacket`, `ScreenHandlerSlotUpdateS2CPacket`, etc.
- `PacketByteBuf.writePacketData` / `readPacketData` -> codec-based `write` /
  decode handling at `EncoderHandler.encode` and `DecoderHandler.decode`.
- `NBTTagCompound` -> `NbtCompound` / `ChunkData.CODEC`.
- `NetworkState` / `EncoderHandler` fields use `state`, `side()` and `codec()`.
- Compression limit constant updated from `0x200000` to `0x800000`
  (`PacketInflater.MAXIMUM_PACKET_SIZE = 8388608`).

## Active mutation strategy

Several legacy duck setters targeted fields that are now `final` record
components or immutable strategy objects. Rather than weakening the duck
interfaces, the setters record overrides and reconstruction happens at the last
safe point:

- `ICPacketPlayer.setX/Y/Z/Yaw/Pitch/setOnGround` store overrides in a weak map;
  `MixinEnumConnectionState` rebuilds the correct `PlayerMoveC2SPacket`
  subtype (`Full`, `PositionAndOnGround`, `LookAndOnGround`, `OnGroundOnly`)
  before encoding. `isMoving()`/`isRotating()` read `changePosition`/`changeLook`.
- `ICPacketPlayerTryUseItemOnBlock.setFacing/setHand` store overrides; the
  encoder rebuilds `PlayerInteractBlockC2SPacket` with
  `BlockHitResult.withSide(...)` and the current hand/sequence.
- `ISPacketSetSlot.setWindowId(-1)` records the legacy window id;
  `MixinNetHandlerPlayClient.onScreenHandlerSlotUpdate` translates it to
  `onSetCursorItem(new SetCursorItemS2CPacket(packet.getStack()))`, preserving
  the old "set mouse slot" behaviour.
- Unused obsolete setters (`PlayerInteractEntityC2SPacket.action/hitVec/hand`,
  chunk-data section setters) keep their duck signatures but fail explicitly or
  are documented no-ops instead of writing non-existent fields.

## Invalid or removed hooks

- `MixinSPacketResourcePack` no longer hooks a raw reader index. It filters
  decoded `ResourcePackSendS2CPacket` instances from `DecoderHandler.decode`
  output while `Packets.areCCResourcesActive()` is true.
- `MixinSPacketChunkData.copy()` serialises through `ChunkDataS2CPacket.CODEC`
  and `RegistryByteBuf`, then decodes the copy; obsolete setters remain for
  compatibility but no longer mutate immutable data.
- Legacy spawn-mob/spawn-player metadata is no longer embedded in spawn packets.
  Both mixins now target `EntityTrackerUpdateS2CPacket.write(List,
  RegistryByteBuf)`: one handles a null entry list, the other filters null
  entries. The conditions are mutually exclusive to avoid duplicate writes.
- `MixinC00Handshake` redirects `PacketByteBuf.writeString` in the modern private
  `write(PacketByteBuf)` method; `ip` became `address`.
- `MixinCPacketCustomPayload` targets
  `apply(ServerCommonPacketListener)`; `setData` accesses the typed `payload`
  component.
- `MixinCPacketUseEntity` getters read `PlayerInteractEntityC2SPacket.Handler`
  callbacks because the old `action`/`hitVec`/`hand` fields became a private
  immutable `InteractTypeHandler`.

## Semantic gaps / notes

- The legacy silent-send connection-state switching cannot be reproduced:
  1.21.11 transports the packet identity in `Packet.getPacketType()` and no
  longer exposes the protocol attribute or a mutable connection state on
  `ClientConnection`. Event suppression is preserved; state switching is no
  longer needed by the codec path.
- Legacy short-scale velocity integers are exposed through `Vec3d` with the
  historical 8000-units-per-block conversion.
- Legacy explosion knockback floats are exposed through `Optional<Vec3d>`;
  empty knockback reads as zero.
- Multi-block change is now a single-block `BlockUpdateS2CPacket`; `chunkPos` is
  derived from the block position.
- Client settings are folded into one `SyncedClientOptions` record; login start
  uses `name` plus `profileId` instead of one `GameProfile` field.

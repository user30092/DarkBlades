# Tall World Network

Status: custom full-chunk snapshots, revisioned block-state deltas, resync requests and TileEntity NBT in snapshots/deltas are implemented in source. Protocol handshake and standalone light/section update messages remain outstanding; live multiplayer validation is pending.

## Requirements

Server authoritative; clients must negotiate the tall-world protocol before receiving tall chunks. The protocol is restricted to dimension IDs 71, 72 and 73. Other dimensions continue to use vanilla packets.

## Handshake

The server sends a dimension descriptor on dimension entry containing protocol version, dimension ID, minY, maxY-exclusive, section size and section count. The client must reject unsupported versions or inconsistent values and disconnect with a readable message rather than interpret tall data as vanilla chunks.

## Chunk payload

A dedicated message contains chunk X/Z, dimension ID, payload version, a 24-bit section mask, biome payload, height-map payload, and length-prefixed section records. Each record identifies its section index and contains palette, packed block-state indices and light arrays. Empty sections are represented by absent mask bits. Validate dimension, section index, declared lengths and maximum packet size before allocation.

## Section-mask utility

`TallSectionMask` maps bits 0..23 to the 24 logical sections and rejects any bits outside that range. It is not yet used by the current snapshot packet encoder; the current snapshot sends the versioned chunk NBT payload as a bounded Forge NBT message.

## Updates

A full chunk snapshot is sent on `ChunkWatchEvent.Watch`, including TileEntity NBT for the chunk's tall range. Server-authoritative block-state deltas carry the resulting chunk revision and the affected TileEntity NBT; clients accept only the next contiguous revision and request a full snapshot after a gap. Standalone section refresh and light-update messages remain planned. Dimension identity and player proximity are checked for resync requests.

## Forge 1.12.2 integration

The vanilla chunk packet and client handler have a fixed section-mask/data contract and must be inspected at the exact Forge build before modification. Do not assume increasing a mask from 16 to 24 is sufficient. The custom channel must be registered on both sides and all packet handlers must schedule world mutation on the correct main thread.

## Security and robustness

Reject malformed coordinates, unknown dimensions, duplicate section indices, truncated payloads, oversized lengths and mismatched protocol versions. Never trust a client-provided block state as authoritative. The current packets do not negotiate a protocol version and do not yet synchronize standalone light changes. A full dimension handshake, stricter packet-size limits and live multiplayer validation remain required.


## TileEntity synchronization extension

TallChunkSyncMessage now includes a TallTileEntities NBTTagList containing every TileEntity in the chunk's Y=0..383 range. The client restores TallChunkData first, then clears stale tall TileEntity instances from the chunk map and world tick lists, recreates entries against the now-available tall block states, and reads their NBT.

TallBlockUpdateMessage carries the affected TileEntity's NBT alongside block-state NBT for incremental changes. This avoids depending on vanilla's 16-bit section mask for tall-section updates.

Still verify the ordering against the actual 1.12.2 NetHandlerPlayClient/SPacketChunkData path, pending TileEntity queues, packet size, and save/unload/reload on both client and dedicated server.


## Client prediction and authoritative revisions

Client-side vanilla block placement/digging can invoke the transformed Chunk block setter before the server responds. Such predicted mutations must not increment the authoritative per-chunk revision or mark persistent chunk data dirty. The client stores the predicted state and waits for the server delta.

A server delta may therefore repeat the same block state already present in the client prediction. The client must still consume that contiguous revision and apply the authoritative TileEntity NBT, if present. Otherwise the next legitimate delta would appear to have a revision gap and trigger an unnecessary full-chunk resynchronization. The current implementation separates predicted writes from authoritative writes and accepts same-state authoritative confirmations.


Client snapshot application also validates chunk-coordinate bounds and requires the destination chunk to already be loaded. A delayed or stale custom snapshot is discarded rather than causing the client to force-load a chunk it no longer tracks.


Before replacing the client's existing tall TileEntity set, snapshot application now requires the TileEntity list and bounds its entry count. Individual entries must have integer coordinates inside the addressed chunk and vertical range; duplicate positions are ignored. This prevents a malformed or incomplete snapshot from clearing the client TileEntity set or creating duplicate instances.

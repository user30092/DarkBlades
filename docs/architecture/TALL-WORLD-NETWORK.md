# Tall World Network

Status: initial custom chunk snapshot and block-state delta packets registered; handshake, section/light/TileEntity deltas and revision ordering remain outstanding.

## Requirements

Server authoritative; clients must negotiate the tall-world protocol before receiving tall chunks. The protocol is restricted to dimension IDs 71, 72 and 73. Other dimensions continue to use vanilla packets.

## Handshake

The server sends a dimension descriptor on dimension entry containing protocol version, dimension ID, minY, maxY-exclusive, section size and section count. The client must reject unsupported versions or inconsistent values and disconnect with a readable message rather than interpret tall data as vanilla chunks.

## Chunk payload

A dedicated message contains chunk X/Z, dimension ID, payload version, a 24-bit section mask, biome payload, height-map payload, and length-prefixed section records. Each record identifies its section index and contains palette, packed block-state indices and light arrays. Empty sections are represented by absent mask bits. Validate dimension, section index, declared lengths and maximum packet size before allocation.

## Section-mask utility

`TallSectionMask` maps bits 0..23 to the 24 logical sections and rejects any bits outside that range. It is not yet used by the current snapshot packet encoder; the current snapshot sends the versioned chunk NBT payload as a bounded Forge NBT message.

## Updates

A full chunk snapshot is sent on `ChunkWatchEvent.Watch`. `TallWorldAccess` sends server-authoritative block-state deltas to players tracking the affected area. Separate section refresh, light updates and TileEntity updates remain planned. Chunk unload/dimension change invalidates pending updates for the old dimension. Sequence numbers or revision counters prevent stale queued data from overwriting newer section state.

## Forge 1.12.2 integration

The vanilla chunk packet and client handler have a fixed section-mask/data contract and must be inspected at the exact Forge build before modification. Do not assume increasing a mask from 16 to 24 is sufficient. The custom channel must be registered on both sides and all packet handlers must schedule world mutation on the correct main thread.

## Security and robustness

Reject malformed coordinates, unknown dimensions, duplicate section indices, truncated payloads, oversized lengths and mismatched protocol versions. Never trust a client-provided block state as authoritative. The current packets do not negotiate a protocol version and do not yet synchronize standalone light or TileEntity changes. A full dimension handshake and packet-size hardening remain required.


## TileEntity synchronization extension

TallChunkSyncMessage now includes a TallTileEntities NBTTagList containing every TileEntity in the chunk's Y=0..383 range. The client restores TallChunkData first, then clears stale tall TileEntity instances from the chunk map and world tick lists, recreates entries against the now-available tall block states, and reads their NBT.

TallBlockUpdateMessage carries the affected TileEntity's NBT alongside block-state NBT for incremental changes. This avoids depending on vanilla's 16-bit section mask for tall-section updates.

Still verify the ordering against the actual 1.12.2 NetHandlerPlayClient/SPacketChunkData path, pending TileEntity queues, packet size, and save/unload/reload on both client and dedicated server.

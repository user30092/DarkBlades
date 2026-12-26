# Tall World Network

Status: protocol design and validated 24-bit section-mask utility implemented; no custom packets are registered yet.

## Requirements

Server authoritative; clients must negotiate the tall-world protocol before receiving tall chunks. The protocol is restricted to dimension IDs 71, 72 and 73. Other dimensions continue to use vanilla packets.

## Handshake

The server sends a dimension descriptor on dimension entry containing protocol version, dimension ID, minY, maxY-exclusive, section size and section count. The client must reject unsupported versions or inconsistent values and disconnect with a readable message rather than interpret tall data as vanilla chunks.

## Chunk payload

A dedicated message contains chunk X/Z, dimension ID, payload version, a 24-bit section mask, biome payload, height-map payload, and length-prefixed section records. Each record identifies its section index and contains palette, packed block-state indices and light arrays. Empty sections are represented by absent mask bits. Validate dimension, section index, declared lengths and maximum packet size before allocation.

## Section-mask utility

`TallSectionMask` maps bits 0..23 to the 24 logical sections and rejects any bits outside that range. It is not yet connected to a packet codec or Forge SimpleNetworkWrapper channel.

## Updates

Separate bounded messages are planned for block-state changes, section refresh, light updates and TileEntity updates. Chunk unload/dimension change invalidates pending updates for the old dimension. Sequence numbers or revision counters prevent stale queued data from overwriting newer section state.

## Forge 1.12.2 integration

The vanilla chunk packet and client handler have a fixed section-mask/data contract and must be inspected at the exact Forge build before modification. Do not assume increasing a mask from 16 to 24 is sufficient. The custom channel must be registered on both sides and all packet handlers must schedule world mutation on the correct main thread.

## Security and robustness

Reject malformed coordinates, unknown dimensions, duplicate section indices, truncated payloads, oversized lengths and mismatched protocol versions. Never trust a client-provided block state as authoritative. No custom packet implementation is present yet.

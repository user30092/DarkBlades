# Tall World Storage

Status: 24-section capability is attached to Forge Chunk and serialized through the chunk capability lifecycle; vanilla Chunk section replacement is not implemented.

## Coordinate model

The three DarkBlades realms use Y=0..383, with 24 logical 16³ sections. Logical section index is (Y - minY) >> 4. Local section Y is (Y - minY) & 15.

## Implemented adapter

`TallChunkStorage` owns a fixed 24-slot array of vanilla `ExtendedBlockStorage` objects. Sections are allocated lazily on the first non-air write. Empty allocated sections are retained because their light arrays may still contain data until a future relighting pass reconciles them. It validates chunk-local X/Z, dimension identity and world Y. The adapter exposes block get/set, section access, a defensive array copy and allocation count.

`TallChunkCapabilityEvents` attaches `TallChunkData` to chunks in dimensions 71–73 using Forge's `AttachCapabilitiesEvent<Chunk>`. The capability provider serializes the versioned payload through Forge's chunk capability NBT lifecycle, and mutations notify the owning chunk's dirty state. The 24-section capability remains parallel to vanilla Chunk's own 16-entry block array; the engine does not replace the global vanilla storage array because doing so would also affect Anvil serialization and vanilla packet formats. Dimension-gated Mixins route the principal Chunk block reads/writes, height/precipitation queries, light reads, section emptiness and selected World/ChunkCache paths into the capability. WorldServer random block ticks receive the capability's 24-slot section view. Chunk entity-section buckets are expanded to 24 for tall dimensions. These are targeted facade integrations, not proof that every vanilla internal path has been migrated.

## Additional implemented data structures

- `TallHeightMap`: 256 unsigned-short-compatible entries storing exclusive top Y in the range 0..384, with strict versioned NBT validation.
- `TallChunkData`: dimension-bound logical chunk owner, block/light access facade, height-map maintenance, dirty tracking and transactional section decode.
- `TallChunkSectionCodec`: palette-encodes all 4096 block states using registry-name/property NBT, stores block/light arrays, and validates palette indices, registry entries, fixed array lengths and a CRC32 checksum.
- `TallChunkData.writeToNBT/readFromNBT`: stores all allocated sections in a versioned `DarkBladesTall` compound. Decode builds temporary sections, rejects duplicates/corruption and checks the decoded height map against actual block contents before replacing live storage.
- `TallChunkPos`: checked world/chunk-local X/Z conversion helper.
- `TallChunkStorage`: block-light and skylight nibble access, geometric column-height rescanning, validated section restoration and occupancy-mask generation.

`TallWorldAccess` exposes explicit get/set methods for opted-in systems, and `TallBlockAccess` adapts the logical layer to `IBlockAccess`. Tall block mutations route through World/Chunk hooks; the current bridge creates/removes TileEntities through vanilla World and Chunk maps, while the adapter now exposes their lookup above Y=255 as well. This lifecycle is still awaiting live server/client validation, including unload/reload and ticking. `TallChunkCapabilityEvents` sends a full custom snapshot when a player begins watching a tall chunk; block-state changes are sent as server-authoritative revisioned deltas.

These are an auxiliary capability storage and access path, not a replacement for vanilla chunk sections, physics, lighting, or rendering.

## Vanilla baseline

In Forge 1.12.2, Chunk owns an ExtendedBlockStorage[] and exposes getBlockStorageArray()/setStorageArrays(). ExtendedBlockStorage contains BlockStateContainer, block-light nibble data and optional sky-light nibble data. Chunk also owns height-map, biome, entity and tile-entity bookkeeping. An auxiliary NBT blob alone is not a storage replacement.

## Planned format (version 1 proposal)

A namespaced compound DarkBladesTall attached to the chunk's existing NBTTagCompound:

- FormatVersion: integer, initially 1.
- MinY: integer, must equal 0 for this format.
- Height: integer, must equal 384.
- SectionCount: integer, must equal 24.
- Sections: list of compounds keyed by section index; empty sections may be omitted.
- Per section: palette of registry-name plus metadata/state properties; packed palette indices; block-light nibble array; sky-light nibble array only for dimensions with skylight.
- Biomes: versioned biome identifiers or a documented compatible biome encoding.
- HeightMap: 256 values using a width sufficient for 0..384.
- TileEntities: vanilla-compatible NBT list with coordinates validated against chunk and Y range.
- Entities: retain vanilla chunk entity serialization; no second competing entity authority.

The exact palette codec, bit packing and registry remapping policy must be implemented and tested before the format version is frozen. Do not serialize transient numeric block-state IDs as stable cross-installation identities.

## Integrity and writes

- Validate required scalar fields, list lengths, palette references and packed-array lengths before constructing live storage.
- Include a payload checksum and explicit codec version in the finalized format.
- Write a complete replacement compound before marking the chunk dirty; never expose a half-decoded section.
- Preserve unknown future versions untouched where possible and refuse to load them into the active engine.
- Keep vanilla Level/chunk NBT fields and all Overworld saves unchanged.

## Migration

No automatic conversion is allowed for unknown CubicChunks or third-party chunk formats. Migration must be an explicit offline, backup-first tool with a format detector and dry-run report. Vanilla-height saves remain vanilla-height saves.

## Outstanding implementation

The logical section serializer and Forge Chunk capability persistence path are implemented. The capability is attached to the owning chunk and participates in its NBT lifecycle. Migration tooling, full entity persistence audit and runtime validation of the TileEntity lifecycle remain outstanding. Unit tests cover coordinate bounds, section layout, revisions, persistence round trips, section iteration and light math; they must still be supplemented by live client/server tests.


Tall entity-section buckets are expanded at both vanilla Chunk constructor overloads (the empty-chunk convenience constructor and the ChunkPrimer-backed generation/load constructor). The expansion helper is idempotent so constructor delegation cannot allocate or overwrite the 24-section buckets twice.

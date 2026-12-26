# Tall World Storage

Status: design contract; native chunk persistence is not implemented yet.

## Coordinate model

The three DarkBlades realms use Y=0..383, with 24 logical 16³ sections. Logical section index is (Y - minY) >> 4. Local section Y is (Y - minY) & 15.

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

Serializer, migration, atomic save strategy, TileEntity lifecycle bridge, entity persistence audit and corruption tests are not implemented. Forge ChunkDataEvent is only a supplementary integration hook, not the complete persistence mechanism.

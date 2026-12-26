# Tall World Generation

Status: first deterministic base-terrain pass implemented for the native 24-section layer. Existing legacy surface/population generators are not yet migrated.

## Scope

`TallTerrainGenerator` runs only in DarkBlades dimensions 71, 72 and 73. It writes directly into the per-chunk `TallChunkData` capability and never changes vanilla dimension 0 or unrelated dimensions.

## Current terrain model

- Vertical contract: Y=0..383, 24 sections.
- Surface height is deterministic from world seed, dimension ID and world coordinates.
- Broad, medium and detail 2D value-noise layers shape terrain; a separate ridge field adds mountain forms.
- Abyss uses corrupted stone, darkstone and dead soil.
- Ashen Limit uses ashstone.
- Forgotten Kingdom uses ancient stone, ancient-stone brick filler and rootbound soil.
- Bedrock anchors the bottom.
- A 3D noise field carves underground cave pockets below the surface.
- Seven deterministic ore veins per chunk target the realm's native host rock and use realm-specific depth bands.
- Dimension-specific landmarks are generated directly in tall storage: Abyss monoliths, Ashen bastions and Forgotten Kingdom courts.
- Direct skylight is seeded in open air columns above the surface. Cave and lateral light propagation are not implemented.
- The 16×16 height map is set to the exclusive top Y for each column.
- The chunk is marked dirty once after generation rather than once per block.

## Current limitations

This creates the native terrain data only. It does not replace vanilla `Chunk` sections or make vanilla `World.getBlockState`, collision, entity movement, scheduled block ticks, precipitation, structure placement, or the renderer tall-aware. Existing legacy `IWorldGenerator` passes still use vanilla world block access and have not been ported to the native layer. TileEntity blocks are rejected by `TallWorldAccess` until their lifecycle bridge exists.

## Next work

1. Port biome strata, ores, caves, vegetation and structures to operate on `TallChunkData`.
2. Implement custom lighting propagation and section-boundary queues.
3. Build the client chunk mesh and vertical frustum integration using `TallBlockAccess`.
4. Connect `TallWorldAccess.addCollisionBoxes` and tall block queries to World/Entity collision paths.
5. Add protocol negotiation and revisioned section updates.

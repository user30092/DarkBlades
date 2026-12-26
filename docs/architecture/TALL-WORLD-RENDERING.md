# Tall World Rendering

Status: vanilla render pipeline is now extended in source through client Mixins; actual mesh compilation and runtime rendering remain unverified.

## Vanilla 1.12.2 surface

Forge Javadocs expose ViewFrustum(World, renderDistanceChunks, RenderGlobal, IRenderChunkFactory), a RenderChunk[] array and countChunksY. RenderChunk is a 16-block-high render unit in the vanilla pipeline. Vertical view-frustum construction and indexing are direct constraints, not merely a world-provider setting.

## Planned integration

- Keep all client references under a client-only package and load them only from the client proxy.
- TallViewFrustumMixin changes vanilla countChunksY from 16 to 24 only in dimensions 71–73; vanilla's existing RenderChunk allocation, indexing and update loops then use the expanded count.
- Recalculate section origin and index using shared TallWorldHeight conversions.
- Mark only affected sections dirty on block, neighbor and light changes.
- TallRenderGlobalMixin changes the fixed vertical render bound to the active dimension's build height. TileEntity render bounds and dispatcher visibility still need validation.
- Preserve frustum culling; do not force-render every section.
- On dimension change, rebuild the tall frustum and release old render resources.

## Required tests

Render at Y=0, 127, 255, 256, 319 and 383; move vertically while crossing section boundaries; place/remove blocks and TileEntities; test chunk borders and empty sections; compare frame time with a 16-section vanilla world. Dedicated-server class loading must not resolve client renderer classes.

## Implemented source hooks

- `TallViewFrustumMixin` changes the vertical render-section count from 16 to 24 for dimensions 71–73.
- `TallRenderGlobalMixin` changes the vertical adjacency bound to the active tall world's build height.
- `TallChunkCacheMixin` routes cached block-state and light queries through the tall-aware World/Chunk facade.
- `TallChunkStorageMixin` supplies tall-aware `Chunk.isEmptyBetween` results so upper render sections are not incorrectly classified as empty.
- The capability's 24-slot array is deliberately exposed only through explicit tall-aware hooks such as the server random-tick redirect. `Chunk.getBlockStorageArray()` remains vanilla because vanilla chunk serialization and loading also rely on that accessor; globally replacing it risks writing 24 sections into the legacy Anvil `Sections` format and breaking reload compatibility.
- `TallBlockAccess` now exposes tall block states, combined/channel light, TileEntity lookup and strong-power queries to callers that use this adapter.

## Outstanding

The stock renderer has not been demonstrated in a live client. The current Mixins do not constitute a custom mesh renderer and do not prove that every vanilla RenderChunk compilation, rebuild, visibility traversal, TileEntity render bound or dimension-transition path handles all 24 sections. Upper-block visibility remains an unverified runtime acceptance item.
